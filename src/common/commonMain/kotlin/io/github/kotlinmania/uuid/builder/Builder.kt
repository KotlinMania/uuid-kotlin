// port-lint: source builder.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.builder

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.mem.transmute
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.copyFromSlice
import io.github.kotlinmania.uuid.Bytes
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.Variant
import io.github.kotlinmania.uuid.Version
import io.github.kotlinmania.uuid.error.Error
import io.github.kotlinmania.uuid.timestamp.encodeGregorianTimestamp
import io.github.kotlinmania.uuid.timestamp.encodeSortedGregorianTimestamp
import io.github.kotlinmania.uuid.timestamp.encodeUnixTimestampMillis

// A Builder type for [Uuid]s.
//
// [Uuid]: ../struct.Uuid.html

/**
 * A builder for creating a UUID.
 *
 * This type is useful if you need to mutate individual fields of a [Uuid]
 * while constructing it. Since the [Uuid] type is `Copy`, it doesn't offer
 * any methods to mutate in place. They live on the `Builder` instead.
 *
 * The `Builder` type also always exposes APIs to construct [Uuid]s for any
 * version without needing crate features or additional dependencies. It's a
 * lower-level API than the methods on [Uuid].
 *
 * # Examples
 *
 * Creating a version 4 UUID from externally generated random bytes:
 *
 * ```kotlin
 * val randomBytes = rng()
 * val uuid = Builder.fromRandomBytes(randomBytes).intoUuid()
 * check(Version.Random == uuid.getVersion())
 * check(Variant.RFC4122 == uuid.getVariant())
 * ```
 */
public open class Builder(
    public var value: Uuid,
) {
    public var field0: Uuid
        get() = value
        set(v) {
            value = v
        }

    override fun toString(): String = "Builder(value=$value)"

    /**
     * Specifies the variant of the UUID.
     */
    public open fun setVariant(v: Variant): Builder {
        run {
            val nextSelf = Builder(this.value).withVariant(v)
            this.value = nextSelf.value
        }
        return this
    }

    /**
     * Specifies the variant of the UUID.
     */
    public open fun withVariant(v: Variant): Builder {
        val byte = (this.value).value[8]
        (this.value).value[8] = when (v) {
            Variant.Ncs -> byte and 0x7fu.toUByte()
            Variant.Rfc4122 -> (byte and 0x3fu.toUByte()) or 0x80u.toUByte()
            Variant.Microsoft -> (byte and 0x1fu.toUByte()) or 0xc0u.toUByte()
            Variant.Future -> byte or 0xe0u.toUByte()
        }
        return this
    }

    /**
     * Specifies the version number of the UUID.
     */
    public open fun setVersion(v: Version): Builder {
        run {
            val nextSelf = Builder(this.value).withVersion(v)
            this.value = nextSelf.value
        }
        return this
    }

    /**
     * Specifies the version number of the UUID.
     */
    public open fun withVersion(v: Version): Builder {
        (this.value).value[6] = ((this.value).value[6] and 0x0fu.toUByte()) or (((v.toUByte()).toUInt() shl 4).toUByte())
        return this
    }

    /**
     * Get a reference to the underlying [Uuid].
     *
     * # Examples
     *
     * Basic usage:
     *
     * ```kotlin
     * val builder = Builder.nil()
     * val uuid1 = builder.asUuid()
     * val uuid2 = builder.asUuid()
     * check(uuid1 == uuid2)
     * ```
     */
    public open fun asUuid(): Uuid = this.value

    /**
     * Convert the builder into a [Uuid].
     *
     * # Examples
     *
     * Basic usage:
     *
     * ```kotlin
     * val uuid = Builder.nil().intoUuid()
     * check(uuid.hyphenated().toString() == "00000000-0000-0000-0000-000000000000")
     * ```
     */
    public open fun intoUuid(): Uuid = this.value

    public companion object {
        /**
         * Creates a `Builder` using the supplied bytes.
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
         * val uuid = Builder.fromBytes(bytes).intoUuid()
         * check("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
         * ```
         */
        public fun fromBytes(b: Bytes): Builder = Builder(Uuid.fromBytes(b))

        /**
         * Creates a `Builder` using the supplied bytes in little endian order.
         *
         * The individual fields encoded in the buffer will be flipped.
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
         * val uuid = Builder.fromBytesLe(bytes).intoUuid()
         * check("a4a3a2a1-b2b1-c2c1-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
         * ```
         */
        public fun fromBytesLe(b: Bytes): Builder = Builder(Uuid.fromBytesLe(b))

        /**
         * Creates a `Builder` for a version 1 UUID using the supplied timestamp, counter, and node ID.
         */
        public fun fromGregorianTimestamp(ticks: ULong, counter: UShort, nodeId: UByteArray): Builder = Builder(encodeGregorianTimestamp(ticks, counter, nodeId))

        /**
         * Creates a `Builder` for a version 3 UUID using the supplied MD5 hashed bytes.
         */
        public fun fromMd5Bytes(md5Bytes: Bytes): Builder = Builder(Uuid.fromBytes(md5Bytes)).withVariant(Variant.Rfc4122).withVersion(Version.Md5)

        /**
         * Creates a `Builder` for a version 4 UUID using the supplied random bytes.
         *
         * This method assumes the bytes are already sufficiently random, it will only
         * set the appropriate bits for the UUID version and variant.
         *
         * # Examples
         *
         * ```kotlin
         * val randomBytes = rng()
         * val uuid = Builder.fromRandomBytes(randomBytes).intoUuid()
         * check(Version.Random == uuid.getVersion())
         * check(Variant.RFC4122 == uuid.getVariant())
         * ```
         */
        public fun fromRandomBytes(randomBytes: Bytes): Builder = Builder(Uuid.fromBytes(randomBytes)).withVariant(Variant.Rfc4122).withVersion(Version.Random)

        /**
         * Creates a `Builder` for a version 5 UUID using the supplied SHA-1 hashed bytes.
         *
         * This method assumes the bytes are already a SHA-1 hash, it will only set the appropriate
         * bits for the UUID version and variant.
         */
        public fun fromSha1Bytes(sha1Bytes: Bytes): Builder = Builder(Uuid.fromBytes(sha1Bytes)).withVariant(Variant.Rfc4122).withVersion(Version.Sha1)

        /**
         * Creates a `Builder` for a version 6 UUID using the supplied timestamp, counter, and node ID.
         *
         * This method will encode the ticks, counter, and node ID in a sortable UUID.
         */
        public fun fromSortedGregorianTimestamp(ticks: ULong, counter: UShort, nodeId: UByteArray): Builder = Builder(encodeSortedGregorianTimestamp(ticks, counter, nodeId))

        /**
         * Creates a `Builder` for a version 7 UUID using the supplied Unix timestamp and counter bytes.
         *
         * This method will set the variant field within the counter bytes without attempting to shift
         * the data around it. Callers using the counter as a monotonic value should be careful not to
         * store significant data in the 2 least significant bits of the 3rd byte.
         *
         * # Examples
         *
         * Creating a UUID using the current system timestamp:
         *
         * ```kotlin
         * import io.github.kotlinmania.rustlang.core.result.Result
         * import io.github.kotlinmania.rustlang.core.time.Duration
         * import io.github.kotlinmania.rustlang.std.time.SystemTime
         *
         * val ts = when (val tryResult = SystemTime.now().durationSince(SystemTime.UNIX_EPOCH)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
         * val randomBytes = rng()
         * val uuid = Builder.fromUnixTimestampMillis(when (val tryResult = ts.asMillis().tryInto()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }, randomBytes).intoUuid()
         * check(Version.SortRand == uuid.getVersion())
         * check(Variant.RFC4122 == uuid.getVariant())
         * return Result.Ok(Unit)
         * ```
         */
        public fun fromUnixTimestampMillis(millis: ULong, counterRandomBytes: UByteArray): Builder = Builder(encodeUnixTimestampMillis(millis, counterRandomBytes))

        /**
         * Creates a `Builder` for a version 8 UUID using the supplied user-defined bytes.
         *
         * This method won't interpret the given bytes in any way, except to set the appropriate
         * bits for the UUID version and variant.
         */
        public fun fromCustomBytes(customBytes: Bytes): Builder = Builder.fromBytes(customBytes).withVariant(Variant.Rfc4122).withVersion(Version.Custom)

        /**
         * Creates a `Builder` using the supplied bytes.
         *
         * # Errors
         *
         * This function will return an error if `b` has any length other than 16.
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * import io.github.kotlinmania.rustlang.core.result.Result
         *
         * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
         * val uuid = when (val tryResult = Builder.fromSlice(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }.intoUuid()
         * check("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
         * return Result.Ok(Unit)
         * ```
         */
        public fun fromSlice(b: List<UByte>): Result<Builder, Error> {
            return Result.Ok<Builder, Error>(Builder(when (val tryResult = Uuid.fromSlice(b)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Builder, Error>(tryResult.errValue()) }))
        }

        /**
         * Creates a `Builder` using the supplied bytes in little endian order.
         *
         * The individual fields encoded in the buffer will be flipped.
         *
         * # Errors
         *
         * This function will return an error if `b` has any length other than 16.
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * import io.github.kotlinmania.rustlang.core.result.Result
         *
         * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
         * val uuid = when (val tryResult = Builder.fromSliceLe(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }.intoUuid()
         * check("a4a3a2a1-b2b1-c2c1-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
         * return Result.Ok(Unit)
         * ```
         */
        public fun fromSliceLe(b: List<UByte>): Result<Builder, Error> {
            return Result.Ok<Builder, Error>(Builder(when (val tryResult = Uuid.fromSliceLe(b)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Builder, Error>(tryResult.errValue()) }))
        }

        /**
         * Creates a `Builder` from four field values.
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * val d1 = 0xa1a2a3a4
         * val d2 = 0xb1b2
         * val d3 = 0xc1c2
         * val d4 = listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
         * val uuid = Builder.fromFields(d1, d2, d3, d4).intoUuid()
         * check(uuid.hyphenated().toString() == "a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")
         * ```
         */
        public fun fromFields(d1: UInt, d2: UShort, d3: UShort, d4: UByteArray): Builder = Builder(Uuid.fromFields(d1, d2, d3, d4))

        /**
         * Creates a `Builder` from four field values.
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * val d1 = 0xa1a2a3a4
         * val d2 = 0xb1b2
         * val d3 = 0xc1c2
         * val d4 = listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
         * val uuid = Builder.fromFieldsLe(d1, d2, d3, d4).intoUuid()
         * check(uuid.hyphenated().toString() == "a4a3a2a1-b2b1-c2c1-d1d2-d3d4d5d6d7d8")
         * ```
         */
        public fun fromFieldsLe(d1: UInt, d2: UShort, d3: UShort, d4: UByteArray): Builder = Builder(Uuid.fromFieldsLe(d1, d2, d3, d4))

        /**
         * Creates a `Builder` from a 128bit value.
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * val v = U128(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL)
         * val uuid = Builder.fromU128(v).intoUuid()
         * check("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
         * ```
         */
        public fun fromU128(v: U128): Builder = Builder(Uuid.fromU128(v))

        /**
         * Creates a UUID from a 128bit value in little-endian order.
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * val v = U128(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL)
         * val uuid = Builder.fromU128Le(v).intoUuid()
         * check("d8d7d6d5-d4d3-d2d1-c2c1-b2b1a4a3a2a1" == uuid.hyphenated().toString())
         * ```
         */
        public fun fromU128Le(v: U128): Builder = Builder(Uuid.fromU128Le(v))

        /**
         * Creates a `Builder` with an initial [Uuid.nil].
         *
         * # Examples
         *
         * Basic usage:
         *
         * ```kotlin
         * val uuid = Builder.nil().intoUuid()
         * check("00000000-0000-0000-0000-000000000000" == uuid.hyphenated().toString())
         * ```
         */
        public fun nil(): Builder = Builder(Uuid.nil())

        public fun fromRfc4122Timestamp(ticks: ULong, counter: UShort, nodeId: UByteArray): Builder = Builder.fromGregorianTimestamp(ticks, counter, nodeId)

        public fun fromSortedRfc4122Timestamp(ticks: ULong, counter: UShort, nodeId: UByteArray): Builder = Builder.fromSortedGregorianTimestamp(ticks, counter, nodeId)
    }
}

/**
 * The nil UUID' (all zeros).
 *
 * The nil UUID is a special form of UUID that is specified to have all
 * 128 bits set to zero.
 *
 * # References
 *
 * * [Nil UUID in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.9)
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val uuid = Uuid.nil()
 * check("00000000-0000-0000-0000-000000000000" == uuid.hyphenated().toString())
 * ```
 */
public fun Uuid.Companion.nil(): Uuid = Uuid.fromBytes(List(16) { 0 })

/**
 * The max UUID' (all ones).
 *
 * The max UUID is a special form of UUID that is specified to have all
 * 128 bits set to one.
 *
 * # References
 *
 * * [Max UUID in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.10)
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val uuid = Uuid.max()
 * check("ffffffff-ffff-ffff-ffff-ffffffffffff" == uuid.hyphenated().toString())
 * ```
 */
public fun Uuid.Companion.max(): Uuid = Uuid.fromBytes(List(16) { 0xFF })

/**
 * Creates a UUID from four field values.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val d1 = 0xa1a2a3a4
 * val d2 = 0xb1b2
 * val d3 = 0xc1c2
 * val d4 = listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
 * val uuid = Uuid.fromFields(d1, d2, d3, d4)
 * check("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
 * ```
 */
public fun Uuid.Companion.fromFields(d1: UInt, d2: UShort, d3: UShort, d4: UByteArray): Uuid = Uuid.fromBytes(ubyteArrayOf((d1 shr 24).toUByte(), (d1 shr 16).toUByte(), (d1 shr 8).toUByte(), d1.toUByte(), ((d2.toUInt() shr 8).toUShort()).toUByte(), d2.toUByte(), ((d3.toUInt() shr 8).toUShort()).toUByte(), d3.toUByte(), d4[0], d4[1], d4[2], d4[3], d4[4], d4[5], d4[6], d4[7]))

/**
 * Creates a UUID from four field values in little-endian order.
 *
 * The bytes in the `d1`, `d2` and `d3` fields will be flipped to convert
 * into big-endian order. This is based on the endianness of the UUID,
 * rather than the target environment so bytes will be flipped on both
 * big and little endian machines.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val d1 = 0xa1a2a3a4
 * val d2 = 0xb1b2
 * val d3 = 0xc1c2
 * val d4 = listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
 * val uuid = Uuid.fromFieldsLe(d1, d2, d3, d4)
 * check("a4a3a2a1-b2b1-c2c1-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
 * ```
 */
public fun Uuid.Companion.fromFieldsLe(d1: UInt, d2: UShort, d3: UShort, d4: UByteArray): Uuid = Uuid.fromBytes(ubyteArrayOf(d1.toUByte(), (d1 shr 8).toUByte(), (d1 shr 16).toUByte(), (d1 shr 24).toUByte(), (d2).toUByte(), ((d2.toUInt() shr 8).toUShort()).toUByte(), d3.toUByte(), ((d3.toUInt() shr 8).toUShort()).toUByte(), d4[0], d4[1], d4[2], d4[3], d4[4], d4[5], d4[6], d4[7]))

/**
 * Creates a UUID from a 128bit value.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val v = U128(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL)
 * val uuid = Uuid.fromU128(v)
 * check("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
 * ```
 */
public fun Uuid.Companion.fromU128(v: U128): Uuid = Uuid.fromBytes(v.toBeBytes())

/**
 * Creates a UUID from a 128bit value in little-endian order.
 *
 * The entire value will be flipped to convert into big-endian order.
 * This is based on the endianness of the UUID, rather than the target
 * environment so bytes will be flipped on both big and little endian
 * machines.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val v = U128(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL)
 * val uuid = Uuid.fromU128Le(v)
 * check("d8d7d6d5-d4d3-d2d1-c2c1-b2b1a4a3a2a1" == uuid.hyphenated().toString())
 * ```
 */
public fun Uuid.Companion.fromU128Le(v: U128): Uuid = Uuid.fromBytes(v.toLeBytes())

/**
 * Creates a UUID from two 64bit values.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val hi = 0xa1a2a3a4b1b2c1c2uL
 * val lo = 0xd1d2d3d4d5d6d7d8uL
 * val uuid = Uuid.fromU64Pair(hi, lo)
 * check("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
 * ```
 */
public fun Uuid.Companion.fromU64Pair(highBits: ULong, lowBits: ULong): Uuid = Uuid.fromU128(((U128.fromULong(highBits)) shl 64) or U128.fromULong(lowBits))

/**
 * Creates a UUID using the supplied bytes.
 *
 * # Errors
 *
 * This function will return an error if `b` has any length other than 16.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result
 *
 * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
 * val uuid = when (val tryResult = Uuid.fromSlice(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
 * check("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
 * return Result.Ok(Unit)
 * ```
 */
public fun Uuid.Companion.fromSlice(b: List<UByte>): Result<Uuid, Error> {
    if (b.size != 16) {
        return Result.Err<Uuid, Error>(Error(ErrorKind.ParseByteLength(len = b.size)))
    }
    val bytes: Bytes = List(16) { 0u.toUByte() }
    bytes.copyFromSlice(b)
    return Result.Ok<Uuid, Error>(Uuid.fromBytes(bytes))
}

/**
 * Creates a UUID using the supplied bytes in little endian order.
 *
 * The individual fields encoded in the buffer will be flipped.
 *
 * # Errors
 *
 * This function will return an error if `b` has any length other than 16.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result
 *
 * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
 * val uuid = when (val tryResult = Uuid.fromSliceLe(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
 * check(uuid.hyphenated().toString() == "a4a3a2a1-b2b1-c2c1-d1d2-d3d4d5d6d7d8")
 * return Result.Ok(Unit)
 * ```
 */
public fun Uuid.Companion.fromSliceLe(b: List<UByte>): Result<Uuid, Error> {
    if (b.size != 16) {
        return Result.Err<Uuid, Error>(Error(ErrorKind.ParseByteLength(len = b.size)))
    }
    val bytes: Bytes = List(16) { 0u.toUByte() }
    bytes.copyFromSlice(b)
    return Result.Ok<Uuid, Error>(Uuid.fromBytesLe(bytes))
}

/**
 * Creates a UUID using the supplied bytes.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
 * val uuid = Uuid.fromBytes(bytes)
 * check(uuid.hyphenated().toString() == "a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")
 * ```
 */
public fun Uuid.Companion.fromBytes(bytes: Bytes): Uuid = Uuid(bytes)

/**
 * Creates a UUID using the supplied bytes in little endian order.
 *
 * Note that ordering is applied to each _field_, rather than to the bytes as a whole.
 * This ordering is compatible with Microsoft's mixed endian GUID format.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
 * val uuid = Uuid.fromBytesLe(bytes)
 * check("a4a3a2a1-b2b1-c2c1-d1d2-d3d4d5d6d7d8" == uuid.hyphenated().toString())
 * ```
 */
public fun Uuid.Companion.fromBytesLe(b: Bytes): Uuid = Uuid(ubyteArrayOf(b[3], b[2], b[1], b[0], b[5], b[4], b[7], b[6], b[8], b[9], b[10], b[11], b[12], b[13], b[14], b[15]))

/**
 * Creates a reference to a UUID from a reference to the supplied bytes.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.std.ptr.eq
 *
 * withStackFrame { stackFrame ->
 *     val localStorageL3C0 = (intArrayOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)).let { initSlice -> stackFrame.allocSlice(PrimitiveLayouts.I32, initSlice.size) { initSlice[it] } }
 *     var bytes = localStorageL3C0
 *     val uuid = Uuid.fromBytesRef(bytes)
 *     check(uuid.hyphenated().toString() == "a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")
 *     check(eq((constPtrFromRustCast(uuid)).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }, (ConstPtr(localStorageL3C0.rawAddress)).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }))
 * }
 * ```
 */
public fun Uuid.Companion.fromBytesRef(bytes: Bytes): Uuid = transmute(bytes)
