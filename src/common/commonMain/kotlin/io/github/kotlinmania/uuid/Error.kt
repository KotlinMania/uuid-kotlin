// port-lint: source error.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.error.Error as StdError

/**
 * A general error that can occur when working with UUIDs.
 */
@HiddenFromObjC
public class Error internal constructor(
    internal val kind: ErrorKind,
) : Exception(),
    StdError {
    public fun clone(): Error = Error(kind)

    override fun description(): String = fmt()

    override fun equals(other: Any?): Boolean = other is Error && kind == other.kind

    override fun hashCode(): Int = kind.hashCode()

    override val message: String get() = fmt()

    override fun toString(): String = fmt()

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        DebugTuple(out, "Error")
            .fieldWith { kind.fmtDebug(it) }
            .finish()
    }

    public fun debugString(): String = buildString { fmtDebug(this) }

    internal fun fmt(): String =
        when (val current = kind) {
            is ErrorKind.ParseChar ->
                "invalid character: expected an optional prefix of `urn:uuid:` followed by [0-9a-fA-F-], " +
                    "found `${current.character}` at ${current.index}"

            is ErrorKind.ParseSimpleLength ->
                "invalid length: expected length 32 for simple format, found ${current.len}"

            is ErrorKind.ParseByteLength ->
                "invalid length: expected 16 bytes, found ${current.len}"

            is ErrorKind.ParseGroupCount ->
                "invalid group count: expected 5, found ${current.count}"

            is ErrorKind.ParseGroupLength -> {
                val expected = intArrayOf(8, 4, 4, 4, 12)[current.group]
                "invalid group length in group ${current.group}: expected $expected, found ${current.len}"
            }

            ErrorKind.ParseInvalidUtf8 -> "non-UTF8 input"
            ErrorKind.Nil -> "the UUID is nil"
            ErrorKind.ParseOther -> "failed to parse a UUID"
            is ErrorKind.InvalidSystemTime -> "the system timestamp is invalid: ${current.reason}"
        }
}

internal sealed class ErrorKind {
    abstract fun fmtDebug(out: StringBuilder)

    /**
     * Invalid character in the UUID string.
     */
    data class ParseChar(
        val character: Char,
        val index: Int,
    ) : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            DebugStruct(out, "ParseChar")
                .field("character", character)
                .field("index", index)
                .finish()
        }
    }

    /**
     * A simple UUID did not contain 32 characters.
     */
    data class ParseSimpleLength(
        val len: Int,
    ) : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            DebugStruct(out, "ParseSimpleLength")
                .field("len", len)
                .finish()
        }
    }

    /**
     * A byte array did not contain 16 bytes.
     */
    data class ParseByteLength(
        val len: Int,
    ) : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            DebugStruct(out, "ParseByteLength")
                .field("len", len)
                .finish()
        }
    }

    /**
     * A hyphenated UUID did not contain 5 groups.
     */
    data class ParseGroupCount(
        val count: Int,
    ) : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            DebugStruct(out, "ParseGroupCount")
                .field("count", count)
                .finish()
        }
    }

    /**
     * A hyphenated UUID had a group that was not the right length.
     */
    data class ParseGroupLength(
        val group: Int,
        val len: Int,
        val index: Int,
    ) : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            DebugStruct(out, "ParseGroupLength")
                .field("group", group)
                .field("len", len)
                .field("index", index)
                .finish()
        }
    }

    /**
     * The input was not a valid UTF-8 string.
     */
    data object ParseInvalidUtf8 : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            out.append("ParseInvalidUTF8")
        }
    }

    /**
     * Some other parsing error occurred.
     */
    data object ParseOther : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            out.append("ParseOther")
        }
    }

    /**
     * The UUID is nil.
     */
    data object Nil : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            out.append("Nil")
        }
    }

    /**
     * A system time was invalid.
     */
    data class InvalidSystemTime(
        val reason: String,
    ) : ErrorKind() {
        override fun fmtDebug(out: StringBuilder) {
            DebugTuple(out, "InvalidSystemTime")
                .field(reason)
                .finish()
        }
    }
}

/**
 * A string that is guaranteed to fail to parse to a [Uuid].
 *
 * This type acts as a lightweight error indicator, suggesting that the string
 * cannot be parsed but offering no error details. To get details, use
 * [InvalidUuid.intoErr].
 */
@HiddenFromObjC
public class InvalidUuid internal constructor(
    private val bytes: ByteArray,
) : Exception() {
    /**
     * Converts the lightweight error type into detailed diagnostics.
     */
    public fun intoErr(): Error {
        val inputString = decodeValidUtf8OrNull(bytes) ?: return Error(ErrorKind.ParseInvalidUtf8)

        val (uuidString, offset, simple) =
            when {
                inputString.length >= 2 && inputString.first() == '{' && inputString.last() == '}' ->
                    Triple(inputString.substring(1, inputString.length - 1), 1, false)

                inputString.startsWith("urn:uuid:") ->
                    Triple(inputString.substring("urn:uuid:".length), "urn:uuid:".length, false)

                else -> Triple(inputString, 0, true)
            }

        var hyphenCount = 0
        val groupBounds = IntArray(4)
        var byteIndex = 0

        for (character in uuidString) {
            val byteWidth = character.toString().encodeToByteArray().size
            val byte = character.code
            if (byte > ASCII_MAX) {
                return Error(
                    ErrorKind.ParseChar(
                        character = character,
                        index = byteIndex + offset + 1,
                    ),
                )
            } else if (byte == HYPHEN_CODE) {
                if (hyphenCount < 4) {
                    groupBounds[hyphenCount] = byteIndex
                }
                hyphenCount += 1
            } else if (!character.isAsciiHexDigit()) {
                return Error(
                    ErrorKind.ParseChar(
                        character = character,
                        index = byteIndex + offset + 1,
                    ),
                )
            }
            byteIndex += byteWidth
        }

        return if (hyphenCount == 0 && simple) {
            Error(ErrorKind.ParseSimpleLength(len = inputString.length))
        } else if (hyphenCount != 4) {
            Error(ErrorKind.ParseGroupCount(count = hyphenCount + 1))
        } else {
            val blockStarts = intArrayOf(0, 9, 14, 19, 24)
            for (i in 0 until 4) {
                if (groupBounds[i] != blockStarts[i + 1] - 1) {
                    return Error(
                        ErrorKind.ParseGroupLength(
                            group = i,
                            len = groupBounds[i] - blockStarts[i],
                            index = offset + blockStarts[i] + 1,
                        ),
                    )
                }
            }

            Error(
                ErrorKind.ParseGroupLength(
                    group = 4,
                    len = inputString.length - blockStarts[4],
                    index = offset + blockStarts[4] + 1,
                ),
            )
        }
    }
}

private fun decodeValidUtf8OrNull(bytes: ByteArray): String? {
    var i = 0
    val n = bytes.size
    while (i < n) {
        val b0 = bytes[i].toInt() and 0xFF
        when {
            b0 <= 0x7F -> i += 1
            b0 in 0xC2..0xDF -> {
                if (i + 1 >= n || !isUtf8Continuation(bytes[i + 1])) return null
                i += 2
            }
            b0 == 0xE0 -> {
                if (i + 2 >= n) return null
                val b1 = bytes[i + 1].toInt() and 0xFF
                if (b1 !in 0xA0..0xBF || !isUtf8Continuation(bytes[i + 2])) return null
                i += 3
            }
            b0 in 0xE1..0xEC || b0 in 0xEE..0xEF -> {
                if (i + 2 >= n || !isUtf8Continuation(bytes[i + 1]) || !isUtf8Continuation(bytes[i + 2])) return null
                i += 3
            }
            b0 == 0xED -> {
                if (i + 2 >= n) return null
                val b1 = bytes[i + 1].toInt() and 0xFF
                if (b1 !in 0x80..0x9F || !isUtf8Continuation(bytes[i + 2])) return null
                i += 3
            }
            b0 == 0xF0 -> {
                if (i + 3 >= n) return null
                val b1 = bytes[i + 1].toInt() and 0xFF
                if (b1 !in 0x90..0xBF || !isUtf8Continuation(bytes[i + 2]) || !isUtf8Continuation(bytes[i + 3])) {
                    return null
                }
                i += 4
            }
            b0 in 0xF1..0xF3 -> {
                if (
                    i + 3 >= n ||
                    !isUtf8Continuation(bytes[i + 1]) ||
                    !isUtf8Continuation(bytes[i + 2]) ||
                    !isUtf8Continuation(bytes[i + 3])
                ) {
                    return null
                }
                i += 4
            }
            b0 == 0xF4 -> {
                if (i + 3 >= n) return null
                val b1 = bytes[i + 1].toInt() and 0xFF
                if (b1 !in 0x80..0x8F || !isUtf8Continuation(bytes[i + 2]) || !isUtf8Continuation(bytes[i + 3])) {
                    return null
                }
                i += 4
            }
            else -> return null
        }
    }
    return bytes.decodeToString()
}

private fun isUtf8Continuation(b: Byte): Boolean = (b.toInt() and 0xC0) == 0x80

private const val ASCII_MAX: Int = 0x7f
private const val HYPHEN_CODE: Int = 45

private fun Char.isAsciiHexDigit(): Boolean =
    this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
