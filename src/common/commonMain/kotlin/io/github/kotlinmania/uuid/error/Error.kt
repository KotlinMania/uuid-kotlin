// port-lint: source error.rs
package io.github.kotlinmania.uuid.error

import io.github.kotlinmania.rustlang.core.char.methods.isAsciiHexdigit
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.fromUtf8
import io.github.kotlinmania.rustlang.core.str.fromUtf8Unchecked
import io.github.kotlinmania.rustlang.core.str.len

/**
 * A general error that can occur when working with UUIDs.
 */
public open class Error(
    public var value: ErrorKind,
) {
    public var field0: ErrorKind
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Error = Error(value)

    // NOTE: This impl is part of the public API. Breaking changes to it should be carefully considered
    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        when (val matchVal = this.value) {
            is ErrorKind.ParseChar -> {
                val character = matchVal.character
                val index = matchVal.index
                run { f.append("invalid character: expected an optional prefix of `urn:uuid:` followed by [0-9a-fA-F-], found `$character` at $index"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            }
            is ErrorKind.ParseSimpleLength -> {
                val len = matchVal.len
                run { f.append("invalid length: expected length 32 for simple format, found $len"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            }
            is ErrorKind.ParseByteLength -> {
                val len1 = matchVal.len
                run { f.append("invalid length: expected 16 bytes, found $len1"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            }
            is ErrorKind.ParseGroupCount -> {
                val count = matchVal.count
                run { f.append("invalid group count: expected 5, found $count"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            }
            is ErrorKind.ParseGroupLength -> {
                val group = matchVal.group
                val len2 = matchVal.len
                val expected = listOf(8, 4, 4, 4, 12)[group]
                run { f.append("invalid group length in group $group: expected $expected, found $len2"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            }
            ErrorKind.ParseInvalidUTF8 -> run { f.append("non-UTF8 input"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            ErrorKind.Nil -> run { f.append("the UUID is nil"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            ErrorKind.ParseOther -> run { f.append("failed to parse a UUID"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            is ErrorKind.InvalidSystemTime -> {
                val (e) = matchVal
                run { f.append("the system timestamp is invalid: $e"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
            }
        }

    public companion object
}

public sealed class ErrorKind {
    /**
     * Invalid character in the [Uuid] string.
     *
     * [Uuid]: ../struct.Uuid.html
     */
    public data class ParseChar(public var character: Char, public var index: Int) : ErrorKind()
    /**
     * A simple [Uuid] didn't contain 32 characters.
     *
     * [Uuid]: ../struct.Uuid.html
     */
    public data class ParseSimpleLength(public var len: Int) : ErrorKind()
    /**
     * A byte array didn't contain 16 bytes
     */
    public data class ParseByteLength(public var len: Int) : ErrorKind()
    /**
     * A hyphenated [Uuid] didn't contain 5 groups
     *
     * [Uuid]: ../struct.Uuid.html
     */
    public data class ParseGroupCount(public var count: Int) : ErrorKind()
    /**
     * A hyphenated [Uuid] had a group that wasn't the right length
     *
     * [Uuid]: ../struct.Uuid.html
     */
    public data class ParseGroupLength(public var group: Int, public var len: Int, public var index: Int) : ErrorKind()
    /**
     * The input was not a valid UTF8 string
     */
    public data object ParseInvalidUTF8 : ErrorKind()
    /**
     * Some other parsing error occurred.
     */
    public data object ParseOther : ErrorKind()
    /**
     * The UUID is nil.
     */
    public data object Nil : ErrorKind()
    /**
     * A system time was invalid.
     */
    public data class InvalidSystemTime(public var value: String) : ErrorKind()

    public fun rustEquals(other: ErrorKind): Boolean = this == other
}

/**
 * A string that is guaranteed to fail to parse to a [Uuid].
 *
 * This type acts as a lightweight error indicator, suggesting
 * that the string cannot be parsed but offering no error
 * details. To get details, use `InvalidUuid.intoErr`.
 *
 * [Uuid]: ../struct.Uuid.html
 */
public open class InvalidUuid(
    public var value: List<UByte>,
) {
    public var field0: List<UByte>
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): InvalidUuid = InvalidUuid(value)

    /**
     * Converts the lightweight error type into detailed diagnostics.
     */
    public open fun intoErr(): Error {
        // Check whether or not the input was ever actually a valid UTF8 string
        val inputStr =
            run {
                val matchVal = fromUtf8(this.value)
                when (matchVal) { is Result.Ok -> {
                    val s = matchVal.okValue()
                    s
                }; is Result.Err -> {
                    return Error(ErrorKind.ParseInvalidUTF8)
                } }
            }
        val (uuidStr, offset, simple) =
            run {
                val matchVal1 = inputStr.encodeToByteArray().map { it.toUByte() }
                when {
                    matchVal1.size >= 2 && matchVal1[0] == 123u.toUByte() && matchVal1[matchVal1.size - 1] == 125u.toUByte() -> {
                        val s1 = matchVal1.subList(1, matchVal1.size - 1)
                        Triple(s1, 1, false)
                    }
                    matchVal1.size >= 9 && matchVal1[0] == 117u.toUByte() && matchVal1[1] == 114u.toUByte() && matchVal1[2] == 110u.toUByte() && matchVal1[3] == 58u.toUByte() && matchVal1[4] == 117u.toUByte() && matchVal1[5] == 117u.toUByte() && matchVal1[6] == 105u.toUByte() && matchVal1[7] == 100u.toUByte() && matchVal1[8] == 58u.toUByte() -> {
                        val s2 = matchVal1.subList(9, matchVal1.size)
                        Triple(s2, ("urn:uuid:").length, false)
                    }
                    else -> {
                        val s3 = matchVal1
                        Triple(s3, 0, true)
                    }
                }
            }
        var hyphenCount = 0
        val groupBounds = MutableList(4) { 0 }
        // SAFETY: the byte array came from a valid utf8 string,
        // and is aligned along char boundaries.
        val uuidStr1 = fromUtf8Unchecked(uuidStr)
        for ((index, character) in uuidStr1.charIndices()) {
            val byte = character.toUByte()
            if (character.toUInt() - byte.toUInt() > 0u) {
                // Multibyte char
                return Error(ErrorKind.ParseChar(character = character, index = index + offset + 1))
            } else if (byte == 45u.toUByte()) {
                // While we search, also count group breaks
                if (hyphenCount < 4) {
                    groupBounds[hyphenCount] = index
                }
                hyphenCount += 1
            } else if (!byte.isAsciiHexdigit()) {
                // Non-hex char
                return Error(ErrorKind.ParseChar(character = byte.toInt().toChar(), index = index + offset + 1))
            }
        }
        return if (hyphenCount == 0 && simple) {
            // This means that we tried and failed to parse a simple uuid.
            // Since we verified that all the characters are valid, this means
            // that it MUST have an invalid length.
            Error(ErrorKind.ParseSimpleLength(len = inputStr.len()))
        } else if (hyphenCount != 4) {
            // We tried to parse a hyphenated variant, but there weren't
            // 5 groups (4 hyphen splits).
            Error(ErrorKind.ParseGroupCount(count = hyphenCount + 1))
        } else {
            // There are 5 groups, one of them has an incorrect length
            val BLOCK_STARTS: IntArray = intArrayOf(0, 9, 14, 19, 24)
            for (i in 0 until 4) {
                if (groupBounds[i] != BLOCK_STARTS[i + 1] - 1) {
                    return Error(ErrorKind.ParseGroupLength(group = i, len = groupBounds[i] - BLOCK_STARTS[i], index = offset + BLOCK_STARTS[i] + 1))
                }
            }
            // The last group must be too long
            Error(ErrorKind.ParseGroupLength(group = 4, len = inputStr.len() - BLOCK_STARTS[4], index = offset + BLOCK_STARTS[4] + 1))
        }
    }

    public companion object
}
