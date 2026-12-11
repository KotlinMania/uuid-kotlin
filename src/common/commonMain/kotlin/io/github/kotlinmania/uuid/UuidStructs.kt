@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.uuid.builder.nil
import io.github.kotlinmania.uuid.fmt.Urn
import io.github.kotlinmania.uuid.timestamp.Timestamp
import io.github.kotlinmania.uuid.timestamp.decodeGregorianTimestamp
import io.github.kotlinmania.uuid.timestamp.decodeSortedGregorianTimestamp
import io.github.kotlinmania.uuid.timestamp.decodeUnixTimestampMillis

// NOTE: Also check `NonNilUuid` when ading new derives here

/**
 * A Universally Unique Identifier (UUID).
 *
 * # Examples
 *
 * Parse a UUID given in the simple format and print it as a urn:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result
 *
 * val myUuid = when (val tryResult = Uuid.parseStr("a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
 * println("${myUuid.urn()}")
 * return Result.Ok(Unit)
 * ```
 *
 * Create a new random (V4) UUID and print it out in hexadecimal form:
 *
 * ```kotlin
 * // Note that this requires the `v4` feature enabled in the uuid crate.
 * val myUuid = Uuid.newV4()
 * println("$myUuid")
 * ```
 *
 * # Formatting
 *
 * A UUID can be formatted in one of a few ways:
 *
 * * [`simple`](#method.simple): `a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8`.
 * * [`hyphenated`](#method.hyphenated):
 *   `a1a2a3a4 - b1b2 - c1c2 - d1d2 - d3d4d5d6d7d8`.
 * * [`urn`](#method.urn): `urn: uuid: A1A2A3A4 - B1B2 - C1C2 - D1D2 - D3D4D5D6D7D8`.
 * * [`braced`](#method.braced): `( a1a2a3a4 - b1b2 - c1c2 - d1d2 - d3d4d5d6d7d8 )`.
 *
 * The default representation when formatting a UUID with `Display` is
 * hyphenated:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result
 *
 * val myUuid = when (val tryResult = Uuid.parseStr("a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
 * check("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == myUuid.toString())
 * return Result.Ok(Unit)
 * ```
 *
 * Other formats can be specified using adapter methods on the UUID:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result
 *
 * val myUuid = when (val tryResult = Uuid.parseStr("a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
 * check("urn:uuid:a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8" == myUuid.urn().toString())
 * return Result.Ok(Unit)
 * ```
 *
 * # Endianness
 *
 * The specification for UUIDs encodes the integer fields that make up the
 * value in big-endian order. This crate assumes integer inputs are already in
 * the correct order by default, regardless of the endianness of the
 * environment. Most methods that accept integers have a `_le` variant (such as
 * `fromFieldsLe`) that assumes any integer values will need to have their
 * bytes flipped, regardless of the endianness of the environment.
 *
 * Most users won't need to worry about endianness unless they need to operate
 * on individual fields (such as when converting between Microsoft GUIDs). The
 * important things to remember are:
 *
 * - The endianness is in terms of the fields of the UUID, not the environment.
 * - The endianness is assumed to be big-endian when there's no `_le` suffix
 *   somewhere.
 * - Byte-flipping in `_le` methods applies to each integer.
 * - Endianness roundtrips, so if you create a UUID with `fromFieldsLe`
 *   you'll get the same values back out with `toFieldsLe`.
 *
 * # ABI
 *
 * The `Uuid` type is always guaranteed to be have the same ABI as [Bytes].
 */
public open class Uuid(
    public var value: Bytes,
) : AsRef<Uuid> {
    public var field0: Bytes
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Uuid = Uuid(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Uuid) return false
        if (!this.value.contentEquals(other.value)) return false
        return true
    }

    override fun hashCode(): Int = this.value.contentHashCode()

    /**
     * Returns the variant of the UUID structure.
     *
     * This determines the interpretation of the structure of the UUID.
     * This method simply reads the value of the variant byte. It doesn't
     * validate the rest of the UUID as conforming to that variant.
     *
     * # Examples
     *
     * Basic usage:
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val myUuid = when (val tryResult = Uuid.parseStr("02f09a3f-1624-3b1d-8409-44eff7708208")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(Variant.Rfc4122 == myUuid.getVariant())
     * return Result.Ok(Unit)
     * ```
     *
     * # References
     *
     * * [Variant Field in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-4.1)
     */
    public open fun getVariant(): Variant =
        run {
            val matchVal = this.asBytes()[8]
            when {
                matchVal and 0x80u.toUByte() == 0x00u.toUByte() -> Variant.Ncs
                matchVal and 0xc0u.toUByte() == 0x80u.toUByte() -> Variant.Rfc4122
                matchVal and 0xe0u.toUByte() == 0xc0u.toUByte() -> Variant.Microsoft
                matchVal and 0xe0u.toUByte() == 0xe0u.toUByte() -> Variant.Future
                // The above match arms are actually exhaustive
                // We just return `Future` here because we can't
                // use `unreachable()` in a `const fun`
                else -> Variant.Future
            }
        }

    /**
     * Returns the version number of the UUID.
     *
     * This represents the algorithm used to generate the value.
     * This method is the future-proof alternative to [Uuid.getVersion].
     *
     * # Examples
     *
     * Basic usage:
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val myUuid = when (val tryResult = Uuid.parseStr("02f09a3f-1624-3b1d-8409-44eff7708208")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(3 == myUuid.getVersionNum())
     * return Result.Ok(Unit)
     * ```
     *
     * # References
     *
     * * [Version Field in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-4.2)
     */
    public open fun getVersionNum(): Int = ((this.asBytes()[6].toUInt() shr 4).toUByte()).toInt()

    /**
     * Returns the version of the UUID.
     *
     * This represents the algorithm used to generate the value.
     * If the version field doesn't contain a recognized version then `None`
     * is returned. If you're trying to read the version for a future extension
     * you can also use [Uuid.getVersionNum] to unconditionally return a
     * number. Future extensions may start to return `Some` once they're
     * standardized and supported.
     *
     * # Examples
     *
     * Basic usage:
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val myUuid = when (val tryResult = Uuid.parseStr("02f09a3f-1624-3b1d-8409-44eff7708208")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(Version.Md5 == myUuid.getVersion())
     * return Result.Ok(Unit)
     * ```
     *
     * # References
     *
     * * [Version Field in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-4.2)
     */
    public open fun getVersion(): Version? =
        run {
            val matchVal = this.getVersionNum()
            when {
                matchVal == 0 && this.isNil() -> Version.Nil
                matchVal == 1 -> Version.Mac
                matchVal == 2 -> Version.Dce
                matchVal == 3 -> Version.Md5
                matchVal == 4 -> Version.Random
                matchVal == 5 -> Version.Sha1
                matchVal == 6 -> Version.SortMac
                matchVal == 7 -> Version.SortRand
                matchVal == 8 -> Version.Custom
                matchVal == 0xf -> Version.Max
                else -> null
            }
        }

    /**
     * Returns the four field values of the UUID.
     *
     * These values can be passed to the [Uuid.fromFields] method to get
     * the original `Uuid` back.
     *
     * * The first field value represents the first group of (eight) hex
     *   digits, taken as a big-endian `UInt` value.  For V1 UUIDs, this field
     *   represents the low 32 bits of the timestamp.
     * * The second field value represents the second group of (four) hex
     *   digits, taken as a big-endian `UShort` value.  For V1 UUIDs, this field
     *   represents the middle 16 bits of the timestamp.
     * * The third field value represents the third group of (four) hex digits,
     *   taken as a big-endian `UShort` value.  The 4 most significant bits give
     *   the UUID version, and for V1 UUIDs, the last 12 bits represent the
     *   high 12 bits of the timestamp.
     * * The last field value represents the last two groups of four and twelve
     *   hex digits, taken in order.  The first 1-3 bits of this indicate the
     *   UUID variant, and for V1 UUIDs, the next 13-15 bits indicate the clock
     *   sequence and the last 48 bits indicate the node ID.
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val uuid = Uuid.nil()
     * check(uuid.asFields() == listOf(0, 0, 0, UByteArray(8) { 0u.toUByte() }))
     * val uuid1 = when (val tryResult = Uuid.parseStr("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(uuid1.asFields() == listOf(0xa1a2a3a4, 0xb1b2, 0xc1c2, listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)))
     * return Result.Ok(Unit)
     * ```
     */
    public open fun asFields(): List<Any?> {
        val bytes = this.asBytes()
        val d1 = (bytes[0].toUInt()) shl 24 or (bytes[1].toUInt()) shl 16 or (bytes[2].toUInt()) shl 8 or (bytes[3].toUInt())
        val d2 = ((bytes[4].toUShort()).toUInt() shl 8).toUShort() or (bytes[5].toUShort())
        val d3 = ((bytes[6].toUShort()).toUInt() shl 8).toUShort() or (bytes[7].toUShort())
        val d4: UByteArray = bytes[8 until 16].toUByteArray()
        return listOf(d1, d2, d3, d4)
    }

    /**
     * Returns the four field values of the UUID in little-endian order.
     *
     * The bytes in the returned integer fields will be converted from
     * big-endian order. This is based on the endianness of the UUID,
     * rather than the target environment so bytes will be flipped on both
     * big and little endian machines.
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val uuid = when (val tryResult = Uuid.parseStr("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(uuid.toFieldsLe() == listOf(0xa4a3a2a1, 0xb2b1, 0xc2c1, listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)))
     * return Result.Ok(Unit)
     * ```
     */
    public open fun toFieldsLe(): List<Any?> {
        val d1 = (this.asBytes()[0].toUInt()) or (this.asBytes()[1].toUInt()) shl 8 or (this.asBytes()[2].toUInt()) shl 16 or (this.asBytes()[3].toUInt()) shl 24
        val d2 = (this.asBytes()[4].toUShort()) or ((this.asBytes()[5].toUShort()).toUInt() shl 8).toUShort()
        val d3 = (this.asBytes()[6].toUShort()) or ((this.asBytes()[7].toUShort()).toUInt() shl 8).toUShort()
        val d4: UByteArray = this.asBytes()[8 until 16].toUByteArray()
        return listOf(d1, d2, d3, d4)
    }

    /**
     * Returns a 128bit value containing the value.
     *
     * The bytes in the UUID will be packed directly into a `ULong`.
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val uuid = when (val tryResult = Uuid.parseStr("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(uuid.asU128() == U128(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL))
     * return Result.Ok(Unit)
     * ```
     */
    public open fun asU128(): U128 = U128.fromBeBytes(this.asBytes())

    /**
     * Returns a 128bit little-endian value containing the value.
     *
     * The bytes in the `ULong` will be flipped to convert into big-endian
     * order. This is based on the endianness of the UUID, rather than the
     * target environment so bytes will be flipped on both big and little
     * endian machines.
     *
     * Note that this will produce a different result than
     * [Uuid.toFieldsLe], because the entire UUID is reversed, rather
     * than reversing the individual fields in-place.
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val uuid = when (val tryResult = Uuid.parseStr("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(uuid.toU128Le() == U128(0xd8d7d6d5d4d3d2d1uL, 0xc2c1b2b1a4a3a2a1uL))
     * return Result.Ok(Unit)
     * ```
     */
    public open fun toU128Le(): U128 = U128.fromLeBytes(this.asBytes())

    /**
     * Returns two 64bit values containing the value.
     *
     * The bytes in the UUID will be split into two `ULong`.
     * The first u64 represents the 64 most significant bits,
     * the second one represents the 64 least significant.
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val uuid = when (val tryResult = Uuid.parseStr("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(uuid.asU64Pair() == Pair(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL))
     * return Result.Ok(Unit)
     * ```
     */
    public open fun asU64Pair(): Pair<ULong, ULong> {
        val value = this.asU128()
        return Pair((value shr 64).toULong(), value.toULong())
    }

    /**
     * Returns a slice of 16 octets containing the value.
     *
     * This method borrows the underlying byte value of the UUID.
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.std.ptr.eq
     *
     * withStackFrame { stackFrame ->
     *     val localStorageL3C0 = (intArrayOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)).let { initSlice -> stackFrame.allocSlice(PrimitiveLayouts.I32, initSlice.size) { initSlice[it] } }
     *     var bytes1 = localStorageL3C0
     *     val uuid1 = Uuid.fromBytesRef(bytes1)
     *     val bytes2 = uuid1.encodeToByteArray().map { it.toUByte() }
     *     val uuid2 = Uuid.fromBytesRef(bytes2)
     *     check(uuid1 == uuid2)
     *     check(eq((constPtrFromRustCast(uuid2)).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }, (ConstPtr(localStorageL3C0.rawAddress)).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }))
     * }
     * ```
     */
    public open fun asBytes(): Bytes = this.value

    /**
     * Consumes self and returns the underlying byte value of the UUID.
     *
     * # Examples
     *
     * ```kotlin
     * val bytes = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
     * val uuid = Uuid.fromBytes(bytes)
     * check(bytes == uuid.intoBytes())
     * ```
     */
    public open fun intoBytes(): Bytes = this.value

    /**
     * Returns the bytes of the UUID in little-endian order.
     *
     * The bytes for each field will be flipped to convert into little-endian order.
     * This is based on the endianness of the UUID, rather than the target environment
     * so bytes will be flipped on both big and little endian machines.
     *
     * Note that ordering is applied to each _field_, rather than to the bytes as a whole.
     * This ordering is compatible with Microsoft's mixed endian GUID format.
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val uuid = when (val tryResult = Uuid.parseStr("a1a2a3a4-b1b2-c1c2-d1d2-d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * check(uuid.toBytesLe() == (listOf(0xa4, 0xa3, 0xa2, 0xa1, 0xb2, 0xb1, 0xc2, 0xc1, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)))
     * return Result.Ok(Unit)
     * ```
     */
    public open fun toBytesLe(): Bytes = ubyteArrayOf(this.value[3], this.value[2], this.value[1], this.value[0], this.value[5], this.value[4], this.value[7], this.value[6], this.value[8], this.value[9], this.value[10], this.value[11], this.value[12], this.value[13], this.value[14], this.value[15])

    /**
     * Tests if the UUID is nil (all zeros).
     */
    public open fun isNil(): Boolean = this.asU128() == U128.MIN_VALUE

    /**
     * Tests if the UUID is max (all ones).
     */
    public open fun isMax(): Boolean = this.asU128() == U128.MAX_VALUE

    /**
     * If the UUID is the correct version (v1, v6, or v7) this will return
     * the timestamp in a version-agnostic [Timestamp]. For other versions
     * this will return `None`.
     *
     * # Roundtripping
     *
     * This method is unlikely to roundtrip a timestamp in a UUID due to the way
     * UUIDs encode timestamps. The timestamp returned from this method will be truncated to
     * 100ns precision for version 1 and 6 UUIDs, and to millisecond precision for version 7 UUIDs.
     */
    public open fun getTimestamp(): Timestamp? =
        when (this.getVersion()) {
            Version.Mac -> {
                val (ticks, counter) = decodeGregorianTimestamp(this)
                Timestamp.fromGregorian(ticks, counter)
            }
            Version.SortMac -> {
                val (ticks1, counter1) = decodeSortedGregorianTimestamp(this)
                Timestamp.fromGregorian(ticks1, counter1)
            }
            Version.SortRand -> {
                val millis = decodeUnixTimestampMillis(this)
                val seconds = millis / 1000uL
                val nanos = ((millis % 1000uL) * 1000000uL).toUInt()
                Timestamp.fromUnixTime(seconds, nanos, U128(0x0uL, 0x0uL), 0u.toUByte())
            }
            else -> null
        }

    /**
     * If the UUID is the correct version (v1, or v6) this will return the
     * node value as a 6-byte array. For other versions this will return `None`.
     */
    public open fun getNodeId(): UByteArray? =
        when (this.getVersion()) {
            Version.Mac -> {
                val nodeId = MutableList(6) { 0 }
                nodeId[0] = this.value[10]
                nodeId[1] = this.value[11]
                nodeId[2] = this.value[12]
                nodeId[3] = this.value[13]
                nodeId[4] = this.value[14]
                nodeId[5] = this.value[15]
                nodeId
            }
            Version.SortMac -> {
                val nodeId1 = MutableList(6) { 0 }
                nodeId1[0] = this.value[10]
                nodeId1[1] = this.value[11]
                nodeId1[2] = this.value[12]
                nodeId1[3] = this.value[13]
                nodeId1[4] = this.value[14]
                nodeId1[5] = this.value[15]
                nodeId1
            }
            else -> null
        }

    public override fun asRef(): Uuid = this

    public open fun asRefUByteSlice(): List<UByte> = this.value

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Uuid> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Uuid",
                    fields = listOf(
                        FieldSpec("value", 16L, 1L),
                    ),
                    repr = ReprKind.TRANSPARENT,
                ),
                { addr ->
                    Uuid(
                        (PrimitiveArrayLayouts.uByteArray(16)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(16)).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Uuid> = TYPE_LAYOUT

        /**
         * UUID namespace for Domain Name System (DNS).
         */
        public val NAMESPACE_DNS: Uuid
            get() = Uuid(listOf(0x6b, 0xa7, 0xb8, 0x10, 0x9d, 0xad, 0x11, 0xd1, 0x80, 0xb4, 0x00, 0xc0, 0x4f, 0xd4, 0x30, 0xc8))

        /**
         * UUID namespace for ISO Object Identifiers (OIDs).
         */
        public val NAMESPACE_OID: Uuid
            get() = Uuid(listOf(0x6b, 0xa7, 0xb8, 0x12, 0x9d, 0xad, 0x11, 0xd1, 0x80, 0xb4, 0x00, 0xc0, 0x4f, 0xd4, 0x30, 0xc8))

        /**
         * UUID namespace for Uniform Resource Locators (URLs).
         */
        public val NAMESPACE_URL: Uuid
            get() = Uuid(listOf(0x6b, 0xa7, 0xb8, 0x11, 0x9d, 0xad, 0x11, 0xd1, 0x80, 0xb4, 0x00, 0xc0, 0x4f, 0xd4, 0x30, 0xc8))

        /**
         * UUID namespace for X.500 Distinguished Names (DNs).
         */
        public val NAMESPACE_X500: Uuid
            get() = Uuid(listOf(0x6b, 0xa7, 0xb8, 0x14, 0x9d, 0xad, 0x11, 0xd1, 0x80, 0xb4, 0x00, 0xc0, 0x4f, 0xd4, 0x30, 0xc8))

        /**
         * A buffer that can be used for `encode_ ...` calls, that is
         * guaranteed to be long enough for any of the format adapters.
         *
         * # Examples
         *
         * ```kotlin
         * val uuid = Uuid.nil()
         * check(uuid.simple().encodeLower(Uuid.encodeBuffer()) == "00000000000000000000000000000000")
         * check(uuid.hyphenated().encodeLower(Uuid.encodeBuffer()) == "00000000-0000-0000-0000-000000000000")
         * check(uuid.urn().encodeLower(Uuid.encodeBuffer()) == "urn:uuid:00000000-0000-0000-0000-000000000000")
         * ```
         */
        public fun encodeBuffer(): UByteArray = UByteArray((Urn.LENGTH).toInt()) { 0u.toUByte() }

        public fun default(): Uuid = Uuid.nil()
    }
}
