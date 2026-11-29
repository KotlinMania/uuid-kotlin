// port-lint: source parser.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.num.wrappingShl
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal fun parseUuidBytesRust(input: ByteArray): RustResult<ByteArray, InvalidUuid> =
    when {
        input.size == 32 -> parseSimpleRust(input)
        input.size == 36 -> parseHyphenatedRust(input)
        input.size == 38 && input.first() == OPEN_BRACE && input.last() == CLOSE_BRACE ->
            parseHyphenatedRust(input.copyOfRange(1, input.lastIndex))
        input.size == 45 && input.startsWith(URN_PREFIX) ->
            parseHyphenatedRust(input.copyOfRange(URN_PREFIX.size, input.size))
        else -> RustResult.Err(InvalidUuid(input))
    }

internal fun parseBracedRust(input: ByteArray): RustResult<ByteArray, InvalidUuid> =
    if (input.size == 38 && input.first() == OPEN_BRACE && input.last() == CLOSE_BRACE) {
        parseHyphenatedRust(input.copyOfRange(1, input.lastIndex))
    } else {
        RustResult.Err(InvalidUuid(input))
    }

internal fun parseUrnRust(input: ByteArray): RustResult<ByteArray, InvalidUuid> =
    if (input.size == 45 && input.startsWith(URN_PREFIX)) {
        parseHyphenatedRust(input.copyOfRange(URN_PREFIX.size, input.size))
    } else {
        RustResult.Err(InvalidUuid(input))
    }

internal fun parseSimpleRust(input: ByteArray): RustResult<ByteArray, InvalidUuid> {
    if (input.size != 32) return RustResult.Err(InvalidUuid(input))

    val out = UByteArray(16)
    for (i in 0 until 16) {
        val h1 = HEX_TABLE[input[i * 2].toInt() and 0xff]
        val h2 = HEX_TABLE[input[i * 2 + 1].toInt() and 0xff]
        if ((h1 or h2) == INVALID_HEX) return RustResult.Err(InvalidUuid(input))
        out[i] = SHL4_TABLE[h1.toInt()] or h2
    }
    return RustResult.Ok(out.asByteArray())
}

internal fun parseHyphenatedRust(input: ByteArray): RustResult<ByteArray, InvalidUuid> {
    if (input.size != 36) return RustResult.Err(InvalidUuid(input))
    if (input[8] != HYPHEN || input[13] != HYPHEN || input[18] != HYPHEN || input[23] != HYPHEN) {
        return RustResult.Err(InvalidUuid(input))
    }

    val positions = ubyteArrayOf(0u, 4u, 9u, 14u, 19u, 24u, 28u, 32u)
    val out = UByteArray(16)
    for (j in 0 until 8) {
        val i = positions[j].toInt()
        val h1 = HEX_TABLE[input[i].toInt() and 0xff]
        val h2 = HEX_TABLE[input[i + 1].toInt() and 0xff]
        val h3 = HEX_TABLE[input[i + 2].toInt() and 0xff]
        val h4 = HEX_TABLE[input[i + 3].toInt() and 0xff]
        if ((h1 or h2 or h3 or h4) == INVALID_HEX) return RustResult.Err(InvalidUuid(input))
        out[j * 2] = SHL4_TABLE[h1.toInt()] or h2
        out[j * 2 + 1] = SHL4_TABLE[h3.toInt()] or h4
    }
    return RustResult.Ok(out.asByteArray())
}

internal fun parseUuidBytes(input: ByteArray): Result<ByteArray> =
    parseUuidBytesRust(input).toKotlinResult()

internal fun parseBraced(input: ByteArray): Result<ByteArray> =
    parseBracedRust(input).toKotlinResult()

internal fun parseUrn(input: ByteArray): Result<ByteArray> =
    parseUrnRust(input).toKotlinResult()

internal fun parseSimple(input: ByteArray): Result<ByteArray> =
    parseSimpleRust(input).toKotlinResult()

internal fun parseHyphenated(input: ByteArray): Result<ByteArray> =
    parseHyphenatedRust(input).toKotlinResult()

internal fun tryParse(input: ByteArray): Result<ByteArray> = parseUuidBytes(input)

internal fun tryParseRust(input: ByteArray): RustResult<ByteArray, InvalidUuid> = parseUuidBytesRust(input)

internal fun tryParseAscii(input: ByteArray): Result<Uuid> = Uuid.tryParseAscii(input)

internal fun tryParseAsciiRust(input: ByteArray): RustResult<Uuid, Error> = Uuid.tryParseAsciiRust(input)

internal fun fromStr(uuidStr: String): Result<Uuid> = Uuid.tryParse(uuidStr)

internal fun fromStrRust(uuidStr: String): RustResult<Uuid, Error> = Uuid.parseStrRust(uuidStr)

internal fun tryFrom(uuidStr: String): Result<Uuid> = Uuid.tryParse(uuidStr)

internal fun tryFromRust(uuidStr: String): RustResult<Uuid, Error> = Uuid.parseStrRust(uuidStr)

internal fun parseStr(input: String): Result<Uuid> = runCatching { Uuid.parseStr(input) }

internal fun parseStrRust(input: String): RustResult<Uuid, Error> = Uuid.parseStrRust(input)

internal fun <T, E : Throwable> RustResult<T, E>.toKotlinResult(): Result<T> =
    when (this) {
        is RustResult.Ok -> Result.success(okValue())
        is RustResult.Err -> Result.failure(errValue())
    }

internal val HEX_TABLE: UByteArray =
    UByteArray(256) { index ->
        val i = index.toUByte()
        when (i) {
            in 48u.toUByte()..57u.toUByte() -> (i - 48u).toUByte()
            in 97u.toUByte()..102u.toUByte() -> (i - 97u + 10u).toUByte()
            in 65u.toUByte()..70u.toUByte() -> (i - 65u + 10u).toUByte()
            else -> INVALID_HEX
        }
    }

internal val SHL4_TABLE: UByteArray =
    UByteArray(256) { index ->
        index.toUByte().wrappingShl(4u)
    }

private val URN_PREFIX: ByteArray = "urn:uuid:".encodeToByteArray()
private const val HYPHEN: Byte = 45
private const val OPEN_BRACE: Byte = 123
private const val CLOSE_BRACE: Byte = 125
private const val INVALID_HEX: UByte = 0xffu

private fun ByteArray.startsWith(prefix: ByteArray): Boolean {
    if (size < prefix.size) return false
    for (i in prefix.indices) {
        if (this[i] != prefix[i]) return false
    }
    return true
}
