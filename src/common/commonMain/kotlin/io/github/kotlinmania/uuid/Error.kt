// port-lint: source error.rs
@file:OptIn(
    ExperimentalUnsignedTypes::class,
    kotlin.experimental.ExperimentalObjCRefinement::class,
)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.char.fromU32
import io.github.kotlinmania.rustlang.core.clone.Clone
import io.github.kotlinmania.rustlang.core.cmp.PartialEq
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.panic.unwindsafe.RefUnwindSafe
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.converts.fromUtf8
import io.github.kotlinmania.rustlang.core.str.converts.fromUtf8Unchecked
import io.github.kotlinmania.rustlang.core.str.len
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.error.Error as StdError
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * A general error that can occur when working with UUIDs.
 */
@HiddenFromObjC
public class Error internal constructor(
    internal val kind: ErrorKind,
) : Exception(),
    StdError,
    Clone<Error>,
    PartialEq<Error>,
    RefUnwindSafe {
    override fun clone(): Error = Error(kind)

    override fun eq(other: Error): Boolean = kind == other.kind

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
) : Exception(),
    Clone<InvalidUuid>,
    PartialEq<InvalidUuid>,
    RefUnwindSafe {
    override fun clone(): InvalidUuid = InvalidUuid(bytes.copyOf())

    override fun eq(other: InvalidUuid): Boolean = bytes.contentEquals(other.bytes)

    override fun equals(other: Any?): Boolean = other is InvalidUuid && bytes.contentEquals(other.bytes)

    override fun hashCode(): Int = bytes.contentHashCode()

    /**
     * Converts the lightweight error type into detailed diagnostics.
     */
    public fun intoErr(): Error {
        val rawBytes = bytes.map { it.toUByte() }
        val inputString =
            when (val utf8Result = fromUtf8(rawBytes)) {
                is RustResult.Ok -> utf8Result.okValue()
                is RustResult.Err -> return Error(ErrorKind.ParseInvalidUtf8)
            }

        val inputBytes = inputString.encodeToByteArray().map { it.toUByte() }
        val (uuidBytes, offset, simple) =
            when {
                inputBytes.len() >= 2 &&
                    inputBytes[0] == OPEN_BRACE_UBYTE &&
                    inputBytes[inputBytes.len() - 1] == CLOSE_BRACE_UBYTE ->
                    Triple(inputBytes.subList(1, inputBytes.len() - 1), 1, false)

                startsWithUrnPrefix(inputBytes) ->
                    Triple(inputBytes.subList(URN_PREFIX_STR.len(), inputBytes.len()), URN_PREFIX_STR.len(), false)

                else -> Triple(inputBytes, 0, true)
            }

        var hyphenCount = 0
        val groupBounds = IntArray(4)
        var byteIndex = 0
        val uuidString = fromUtf8Unchecked(uuidBytes)

        for (character in uuidString) {
            val byteWidth = character.toString().encodeToByteArray().size
            val byte = character.code
            if (fromU32(byte.toUInt())?.isAscii() != true) {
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
            } else if (HEX_TABLE[byte].toInt() == INVALID_HEX_CODE) {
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
            Error(ErrorKind.ParseSimpleLength(len = inputString.len()))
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
                    len = inputString.len() - blockStarts[4],
                    index = offset + blockStarts[4] + 1,
                ),
            )
        }
    }
}

private const val URN_PREFIX_STR: String = "urn:uuid:"
private const val HYPHEN_CODE: Int = 45
private const val INVALID_HEX_CODE: Int = 0xff
private const val OPEN_BRACE_UBYTE: UByte = 123u
private const val CLOSE_BRACE_UBYTE: UByte = 125u

private fun startsWithUrnPrefix(bytes: List<UByte>): Boolean {
    if (bytes.len() < URN_PREFIX_STR.len()) return false
    for (i in 0 until URN_PREFIX_STR.len()) {
        if (bytes[i] != URN_PREFIX_STR[i].code.toUByte()) return false
    }
    return true
}
