@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.clone.Clone
import io.github.kotlinmania.rustlang.core.cmp.Ord
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.cmp.cmp
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.default.Default
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.num.swapBytes
import io.github.kotlinmania.rustlang.core.panic.unwindsafe.RefUnwindSafe
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer
import io.github.kotlinmania.uuid.external.UuidBytesVisitor
import io.github.kotlinmania.uuid.external.UuidReadableVisitor
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Two 64-bit unsigned words representing a 128-bit UUID value.
 */
public data class UuidU64Pair(
    public val high: ULong,
    public val low: ULong,
)

/**
 * A Universally Unique Identifier.
 */
public class Uuid private constructor(
    private val bytes: ByteArray,
) : Comparable<Uuid>,
    Clone<Uuid>,
    AsRef<ByteArray>,
    Ord<Uuid>,
    RefUnwindSafe,
    Serialize {
    override fun clone(): Uuid = fromBytes(bytes)

    /**
     * Returns the variant of the UUID structure.
     */
    public fun getVariant(): Variant {
        val x = bytes[8].toInt() and 0xff
        return when {
            x and 0x80 == 0x00 -> Variant.NCS
            x and 0xc0 == 0x80 -> Variant.RFC4122
            x and 0xe0 == 0xc0 -> Variant.Microsoft
            else -> Variant.Future
        }
    }

    /**
     * Returns the version number of the UUID.
     */
    public fun getVersionNum(): Int = (bytes[6].toInt() and 0xff) ushr 4

    /**
     * Returns the version of the UUID, if the version field is recognized.
     */
    public fun getVersion(): Version? =
        when (getVersionNum()) {
            0 -> if (isNil()) Version.Nil else null
            1 -> Version.Mac
            2 -> Version.Dce
            3 -> Version.Md5
            4 -> Version.Random
            5 -> Version.Sha1
            6 -> Version.SortMac
            7 -> Version.SortRand
            8 -> Version.Custom
            0xf -> Version.Max
            else -> null
        }

    /**
     * If the UUID is the correct version (v1, v6, or v7) this will return the
     * timestamp and counter used to create it. For other versions, or if the timestamp
     * cannot be decoded, this will return null.
     */
    public fun getTimestamp(): Timestamp? =
        when (getVersion()) {
            Version.Mac -> {
                val (ticks, counter) = decodeGregorianTimestamp(this)
                Timestamp.fromGregorian(ticks, counter)
            }
            Version.SortMac -> {
                val (ticks, counter) = decodeSortedGregorianTimestamp(this)
                Timestamp.fromGregorian(ticks, counter)
            }
            Version.SortRand -> {
                val millis = decodeUnixTimestampMillis(this)
                val seconds = millis / 1000uL
                val nanos = ((millis % 1000uL) * 1_000_000uL).toUInt()
                Timestamp.fromUnixTime(seconds, nanos, 0uL, 0u)
            }
            else -> null
        }

    /**
     * If the UUID is the correct version (v1 or v6) this will return the
     * node value as a 6-byte array. For other versions this will return null.
     */
    public fun getNodeId(): ByteArray? =
        when (getVersion()) {
            Version.Mac, Version.SortMac -> bytes.copyOfRange(10, 16)
            else -> null
        }

    /**
     * Returns the four field values of the UUID.
     */
    public fun asFields(): UuidFields {
        val d1 =
            ((bytes[0].toInt() and 0xff).toUInt() shl 24) or
                ((bytes[1].toInt() and 0xff).toUInt() shl 16) or
                ((bytes[2].toInt() and 0xff).toUInt() shl 8) or
                (bytes[3].toInt() and 0xff).toUInt()
        val d2 =
            (((bytes[4].toInt() and 0xff) shl 8) or (bytes[5].toInt() and 0xff)).toUShort()
        val d3 =
            (((bytes[6].toInt() and 0xff) shl 8) or (bytes[7].toInt() and 0xff)).toUShort()
        return UuidFields(d1, d2, d3, bytes.copyOfRange(8, 16))
    }

    /**
     * Returns the four field values of the UUID in little-endian order.
     */
    public fun toFieldsLe(): UuidFields {
        val d1 =
            (bytes[0].toInt() and 0xff).toUInt() or
                ((bytes[1].toInt() and 0xff).toUInt() shl 8) or
                ((bytes[2].toInt() and 0xff).toUInt() shl 16) or
                ((bytes[3].toInt() and 0xff).toUInt() shl 24)
        val d2 =
            ((bytes[4].toInt() and 0xff) or ((bytes[5].toInt() and 0xff) shl 8)).toUShort()
        val d3 =
            ((bytes[6].toInt() and 0xff) or ((bytes[7].toInt() and 0xff) shl 8)).toUShort()
        return UuidFields(d1, d2, d3, bytes.copyOfRange(8, 16))
    }

    /**
     * Returns two 64-bit values containing the UUID value.
     */
    @HiddenFromObjC
    public fun asU64Pair(): Pair<ULong, ULong> =
        readU64(0) to readU64(8)

    /**
     * Returns two 64-bit values containing the UUID value as a [UuidU64Pair].
     */
    public fun u64Pair(): UuidU64Pair = UuidU64Pair(readU64(0), readU64(8))

    /**
     * Returns the 128-bit integer value in big-endian order as a (high, low) 64-bit word pair.
     */
    @HiddenFromObjC
    public fun asU128(): Pair<ULong, ULong> = asU64Pair()

    /**
     * Returns the 128-bit integer value in big-endian order as a [UuidU64Pair].
     */
    public fun u128Words(): UuidU64Pair = u64Pair()

    /**
     * Returns the 128-bit [U128] integer value in big-endian order.
     */
    @HiddenFromObjC
    public fun asU128Value(): U128 = U128(readU64(0), readU64(8))

    /**
     * Returns the 128-bit integer value in little-endian order as a (high, low) 64-bit word pair.
     */
    @HiddenFromObjC
    public fun toU128Le(): Pair<ULong, ULong> {
        val low = readU64Le(bytes, 0)
        val high = readU64Le(bytes, 8)
        return high to low
    }

    /**
     * Returns the 128-bit integer value in little-endian order as a [UuidU64Pair].
     */
    public fun u128LeWords(): UuidU64Pair = UuidU64Pair(readU64Le(bytes, 8), readU64Le(bytes, 0))

    /**
     * Returns the 128-bit [U128] integer value in little-endian order.
     */
    @HiddenFromObjC
    public fun toU128LeValue(): U128 = U128(readU64Le(bytes, 8), readU64Le(bytes, 0))

    /**
     * Returns a copy of the 16 octets containing the UUID value.
     */
    public fun asBytes(): ByteArray = bytes.copyOf()

    internal fun rawBytes(): ByteArray = bytes

    /**
     * Consumes the UUID value and returns a copy of its bytes.
     */
    public fun intoBytes(): ByteArray = asBytes()

    /**
     * Returns the bytes of the UUID in little-endian field order.
     */
    public fun toBytesLe(): ByteArray =
        byteArrayOf(
            bytes[3],
            bytes[2],
            bytes[1],
            bytes[0],
            bytes[5],
            bytes[4],
            bytes[7],
            bytes[6],
            bytes[8],
            bytes[9],
            bytes[10],
            bytes[11],
            bytes[12],
            bytes[13],
            bytes[14],
            bytes[15],
        )

    /**
     * Tests if the UUID is nil, meaning all bytes are zero.
     */
    public fun isNil(): Boolean = bytes.all { it == 0.toByte() }

    /**
     * Tests if the UUID is max, meaning all bytes are one.
     */
    public fun isMax(): Boolean = bytes.all { (it.toInt() and 0xff) == 0xff }

    override fun compareTo(other: Uuid): Int {
        for (i in bytes.indices) {
            val left = bytes[i].toInt() and 0xff
            val right = other.bytes[i].toInt() and 0xff
            if (left != right) return left - right
        }
        return 0
    }

    override fun equals(other: Any?): Boolean =
        other is Uuid && bytes.contentEquals(other.bytes)

    /**
     * Compares two UUIDs for equality.
     */
    override fun eq(other: Uuid): Boolean = this == other

    override fun cmp(other: Uuid): Ordering {
        for (i in bytes.indices) {
            val ord = bytes[i].toUByte().cmp(other.bytes[i].toUByte())
            if (ord != Ordering.Equal) return ord
        }
        return Ordering.Equal
    }

    override fun partialCmp(other: Uuid): Ordering = cmp(other)

    override fun max(other: Uuid): Uuid =
        if (cmp(other) == Ordering.Greater) this else other

    override fun min(other: Uuid): Uuid =
        if (cmp(other) == Ordering.Greater) other else this

    override fun clamp(min: Uuid, max: Uuid): Uuid {
        require(min <= max) { "min must be less than or equal to max" }
        return when {
            this < min -> min
            this > max -> max
            else -> this
        }
    }

    /**
     * Computes the hash code of the UUID.
     */
    public fun hash(): Int = hashCode()

    /**
     * Returns the UUID byte slice.
     */
    override fun asRef(): ByteArray = asBytes()

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        out.append(hyphenated().toString())
    }

    public fun debugString(): String = hyphenated().toString()

    override fun hashCode(): Int = bytes.contentHashCode()

    override fun toString(): String = hyphenated().toString()

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        if (serializer.isHumanReadable()) {
            serializer.serializeStr(hyphenated().toString())
        } else {
            serializer.serializeBytes(asBytes())
        }

    private fun readU64(offset: Int): ULong {
        var value = 0UL
        for (i in 0 until 8) {
            value = (value shl 8) or (bytes[offset + i].toInt() and 0xff).toULong()
        }
        return value
    }

    private fun readU64Le(data: ByteArray, offset: Int): ULong {
        var value = 0UL
        for (i in 7 downTo 0) {
            value = (value shl 8) or (data[offset + i].toInt() and 0xff).toULong()
        }
        return value
    }

    public companion object :
        Deserialize<Uuid>,
        Default<Uuid> {
        /**
         * The nil UUID, with all bits set to zero.
         */
        public val NIL: Uuid = fromBytes(ByteArray(16))

        /**
         * The max UUID, with all bits set to one.
         */
        public val MAX: Uuid = fromBytes(ByteArray(16) { 0xFF.toByte() })

        /**
         * UUID namespace for Domain Name System.
         */
        public val NAMESPACE_DNS: Uuid =
            fromBytes(
                byteArrayOf(
                    0x6b,
                    0xa7.toByte(),
                    0xb8.toByte(),
                    0x10,
                    0x9d.toByte(),
                    0xad.toByte(),
                    0x11,
                    0xd1.toByte(),
                    0x80.toByte(),
                    0xb4.toByte(),
                    0x00,
                    0xc0.toByte(),
                    0x4f,
                    0xd4.toByte(),
                    0x30,
                    0xc8.toByte(),
                ),
            )

        /**
         * UUID namespace for ISO Object Identifiers.
         */
        public val NAMESPACE_OID: Uuid =
            fromBytes(
                byteArrayOf(
                    0x6b,
                    0xa7.toByte(),
                    0xb8.toByte(),
                    0x12,
                    0x9d.toByte(),
                    0xad.toByte(),
                    0x11,
                    0xd1.toByte(),
                    0x80.toByte(),
                    0xb4.toByte(),
                    0x00,
                    0xc0.toByte(),
                    0x4f,
                    0xd4.toByte(),
                    0x30,
                    0xc8.toByte(),
                ),
            )

        /**
         * UUID namespace for Uniform Resource Locators.
         */
        public val NAMESPACE_URL: Uuid =
            fromBytes(
                byteArrayOf(
                    0x6b,
                    0xa7.toByte(),
                    0xb8.toByte(),
                    0x11,
                    0x9d.toByte(),
                    0xad.toByte(),
                    0x11,
                    0xd1.toByte(),
                    0x80.toByte(),
                    0xb4.toByte(),
                    0x00,
                    0xc0.toByte(),
                    0x4f,
                    0xd4.toByte(),
                    0x30,
                    0xc8.toByte(),
                ),
            )

        /**
         * UUID namespace for X.500 Distinguished Names.
         */
        public val NAMESPACE_X500: Uuid =
            fromBytes(
                byteArrayOf(
                    0x6b,
                    0xa7.toByte(),
                    0xb8.toByte(),
                    0x14,
                    0x9d.toByte(),
                    0xad.toByte(),
                    0x11,
                    0xd1.toByte(),
                    0x80.toByte(),
                    0xb4.toByte(),
                    0x00,
                    0xc0.toByte(),
                    0x4f,
                    0xd4.toByte(),
                    0x30,
                    0xc8.toByte(),
                ),
            )

        /**
         * Parses a UUID from a string of hexadecimal digits with optional hyphens.
         */
        public fun parseStr(input: String): Uuid =
            when (val res = parseStrRust(input)) {
                is RustResult.Ok -> res.okValue()
                is RustResult.Err -> throw res.errValue()
            }

        /**
         * Parses a UUID from a string of hexadecimal digits with optional hyphens, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun parseStrRust(input: String): RustResult<Uuid, Error> =
            parseUuidBytesRust(input.encodeToByteArray())
                .map(::fromBytes)
                .mapErr(InvalidUuid::intoErr)

        /**
         * Parses a UUID from a string, returning null on invalid input.
         */
        public fun tryParseOrNull(input: String): Uuid? = tryParse(input).getOrNull()

        /**
         * Parses a UUID from ASCII bytes, returning null on invalid input.
         */
        public fun tryParseAsciiOrNull(input: ByteArray): Uuid? = tryParseAscii(input).getOrNull()

        /**
         * Parses a UUID from a string of hexadecimal digits with optional hyphens.
         */
        @HiddenFromObjC
        public fun tryParse(input: String): Result<Uuid> = tryParseRust(input).toKotlinResult()

        /**
         * Parses a UUID from a string of hexadecimal digits with optional hyphens, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun tryParseRust(input: String): RustResult<Uuid, Error> =
            tryParseAsciiRust(input.encodeToByteArray())

        /**
         * Parses a UUID from ASCII bytes containing hexadecimal digits with optional hyphens.
         */
        @HiddenFromObjC
        public fun tryParseAscii(input: ByteArray): Result<Uuid> =
            tryParseAsciiRust(input).toKotlinResult()

        /**
         * Parses a UUID from ASCII bytes containing hexadecimal digits with optional hyphens, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun tryParseAsciiRust(input: ByteArray): RustResult<Uuid, Error> =
            when (val res = parseUuidBytesRust(input)) {
                is RustResult.Ok -> RustResult.Ok(fromBytes(res.okValue()))
                is RustResult.Err -> RustResult.Err(Error(ErrorKind.ParseOther))
            }

        /**
         * Returns the default nil UUID.
         */
        override fun default(): Uuid = NIL

        /**
         * Creates a UUID from 16 bytes.
         */
        public fun from(bytes: ByteArray): Uuid = fromBytes(bytes)

        /**
         * Attempts to create a UUID from a byte slice.
         */
        @HiddenFromObjC
        public fun tryFrom(bytes: ByteArray): Result<Uuid> = fromSlice(bytes)

        /**
         * Attempts to create a UUID from a byte slice, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun tryFromRust(bytes: ByteArray): RustResult<Uuid, Error> = fromSliceRust(bytes)

        /**
         * Constructs a UUID from 16 bytes.
         */
        public fun new(bytes: ByteArray): Uuid = fromBytes(bytes)

        /**
         * Constructs a UUID from two 64-bit unsigned integers.
         */
        public fun new2(d1: ULong, d2: ULong): Uuid = fromU64Pair(d1, d2)

        /**
         * Creates a UUID from 16 bytes.
         */
        public fun fromBytes(bytes: ByteArray): Uuid {
            require(bytes.size == UUID_LENGTH) { "expected 16 bytes, found ${bytes.size}" }
            return Uuid(bytes.copyOf())
        }

        /**
         * Creates a UUID from a 16-byte array reference.
         */
        public fun fromBytesRef(bytes: ByteArray): Uuid = fromBytes(bytes)

        /**
         * Creates a UUID from 16 bytes in little-endian field order.
         */
        public fun fromBytesLe(bytes: ByteArray): Uuid {
            require(bytes.size == UUID_LENGTH) { "expected 16 bytes, found ${bytes.size}" }
            return fromBytes(
                byteArrayOf(
                    bytes[3],
                    bytes[2],
                    bytes[1],
                    bytes[0],
                    bytes[5],
                    bytes[4],
                    bytes[7],
                    bytes[6],
                    bytes[8],
                    bytes[9],
                    bytes[10],
                    bytes[11],
                    bytes[12],
                    bytes[13],
                    bytes[14],
                    bytes[15],
                ),
            )
        }

        /**
         * Creates a UUID from a byte slice.
         */
        @HiddenFromObjC
        public fun fromSlice(bytes: ByteArray): Result<Uuid> =
            fromSliceRust(bytes).toKotlinResult()

        /**
         * Creates a UUID from a byte slice, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun fromSliceRust(bytes: ByteArray): RustResult<Uuid, Error> =
            if (bytes.size == UUID_LENGTH) {
                RustResult.Ok(fromBytes(bytes))
            } else {
                RustResult.Err(Error(ErrorKind.ParseByteLength(bytes.size)))
            }

        /**
         * Creates a UUID from a byte slice, returning null if length is not 16.
         */
        public fun fromSliceOrNull(bytes: ByteArray): Uuid? = fromSlice(bytes).getOrNull()

        /**
         * Creates a UUID from a byte slice in little-endian field order.
         */
        @HiddenFromObjC
        public fun fromSliceLe(bytes: ByteArray): Result<Uuid> =
            fromSliceLeRust(bytes).toKotlinResult()

        /**
         * Creates a UUID from a byte slice in little-endian field order, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun fromSliceLeRust(bytes: ByteArray): RustResult<Uuid, Error> =
            if (bytes.size == UUID_LENGTH) {
                RustResult.Ok(fromBytesLe(bytes))
            } else {
                RustResult.Err(Error(ErrorKind.ParseByteLength(bytes.size)))
            }

        /**
         * Creates a UUID from a little-endian byte slice, returning null if length is not 16.
         */
        public fun fromSliceLeOrNull(bytes: ByteArray): Uuid? = fromSliceLe(bytes).getOrNull()

        /**
         * Creates a UUID from its four field values.
         */
        public fun fromFields(
            d1: UInt,
            d2: UShort,
            d3: UShort,
            d4: ByteArray,
        ): Uuid {
            require(d4.size == 8) { "expected 8 bytes in the final UUID field, found ${d4.size}" }
            return fromBytes(
                byteArrayOf(
                    ((d1 shr 24) and 0xffu).toByte(),
                    ((d1 shr 16) and 0xffu).toByte(),
                    ((d1 shr 8) and 0xffu).toByte(),
                    (d1 and 0xffu).toByte(),
                    ((d2.toUInt() shr 8) and 0xffu).toByte(),
                    (d2.toUInt() and 0xffu).toByte(),
                    ((d3.toUInt() shr 8) and 0xffu).toByte(),
                    (d3.toUInt() and 0xffu).toByte(),
                    d4[0],
                    d4[1],
                    d4[2],
                    d4[3],
                    d4[4],
                    d4[5],
                    d4[6],
                    d4[7],
                ),
            )
        }

        /**
         * Creates a UUID from its four field values in little-endian order.
         */
        public fun fromFieldsLe(
            d1: UInt,
            d2: UShort,
            d3: UShort,
            d4: ByteArray,
        ): Uuid =
            fromFields(
                d1.swapBytes(),
                d2.swapBytes(),
                d3.swapBytes(),
                d4,
            )

        /**
         * Creates a UUID from two 64-bit values.
         */
        public fun fromU64Pair(high: ULong, low: ULong): Uuid {
            val out = ByteArray(UUID_LENGTH)
            writeU64(out, 0, high)
            writeU64(out, 8, low)
            return fromBytes(out)
        }

        /**
         * Creates a UUID from a 128-bit value (high and low 64-bit words).
         */
        public fun fromU128(high: ULong, low: ULong): Uuid = fromU64Pair(high, low)

        /**
         * Creates a UUID from a 128-bit [U128] value.
         */
        @HiddenFromObjC
        public fun fromU128(value: U128): Uuid = fromU64Pair(value.high, value.low)

        /**
         * Creates a UUID from a 128-bit value in little-endian order.
         */
        public fun fromU128Le(high: ULong, low: ULong): Uuid {
            val out = ByteArray(UUID_LENGTH)
            writeU64Le(out, 0, low)
            writeU64Le(out, 8, high)
            return fromBytes(out)
        }

        /**
         * Creates a UUID from a 128-bit [U128] value in little-endian order.
         */
        @HiddenFromObjC
        public fun fromU128Le(value: U128): Uuid = fromU128Le(value.high, value.low)

        /**
         * Returns the nil UUID.
         */
        public fun nil(): Uuid = fromU128(U128.MIN_VALUE)

        /**
         * Returns the max UUID.
         */
        public fun max(): Uuid = fromU128(U128.MAX_VALUE)

        /**
         * Returns a buffer long enough for any format adapter.
         */
        public fun encodeBuffer(): ByteArray = ByteArray(Urn.LENGTH)

        override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Uuid> =
            if (deserializer.isHumanReadable()) {
                deserializer.deserializeStr(
                    UuidReadableVisitor(
                        expectingMessage = "a formatted UUID string",
                        fromStr = { str -> runCatching { parseStr(str) } },
                        fromSlice = { slice -> fromSlice(slice) },
                        fromBytes = { b -> Result.success(fromBytes(b)) },
                    ),
                )
            } else {
                deserializer.deserializeBytes(
                    UuidBytesVisitor(
                        fromSlice = { slice -> fromSlice(slice) },
                    ),
                )
            }

        private fun writeU64(
            target: ByteArray,
            offset: Int,
            value: ULong,
        ) {
            for (i in 0 until 8) {
                val shift = (7 - i) * 8
                target[offset + i] = ((value shr shift) and 0xffu).toByte()
            }
        }

        private fun writeU64Le(
            target: ByteArray,
            offset: Int,
            value: ULong,
        ) {
            for (i in 0 until 8) {
                val shift = i * 8
                target[offset + i] = ((value shr shift) and 0xffu).toByte()
            }
        }
    }
}

/**
 * The UUID fields returned by [Uuid.asFields] and [Uuid.toFieldsLe].
 */
public data class UuidFields(
    public val d1: UInt,
    public val d2: UShort,
    public val d3: UShort,
    public val d4: ByteArray,
) {
    override fun equals(other: Any?): Boolean =
        other is UuidFields &&
            d1 == other.d1 &&
            d2 == other.d2 &&
            d3 == other.d3 &&
            d4.contentEquals(other.d4)

    override fun hashCode(): Int {
        var result = d1.hashCode()
        result = 31 * result + d2.hashCode()
        result = 31 * result + d3.hashCode()
        result = 31 * result + d4.contentHashCode()
        return result
    }

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        DebugTuple(out, "UuidFields")
            .field(d1)
            .field(d2)
            .field(d3)
            .field(d4.contentToString())
            .finish()
    }
}

private const val UUID_LENGTH = 16

public typealias Bytes = ByteArray
