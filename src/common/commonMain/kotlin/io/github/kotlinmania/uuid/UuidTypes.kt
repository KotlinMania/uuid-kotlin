@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout

/**
 * A 128-bit (16 byte) buffer containing the UUID.
 *
 * # ABI
 *
 * The `Bytes` type is always guaranteed to be have the same ABI as [Uuid].
 */
public typealias Bytes = UByteArray

/**
 * The version of the UUID, denoting the generating algorithm.
 *
 * # References
 *
 * * [Version Field in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-4.2)
 */
public sealed class Version(
    public val value: UByte,
) {
    /**
     * The "nil" (all zeros) UUID.
     */
    public data object Nil : Version(0u.toUByte())

    /**
     * Version 1: Timestamp and node ID.
     */
    public data object Mac : Version(1u.toUByte())

    /**
     * Version 2: DCE Security.
     */
    public data object Dce : Version(2u.toUByte())

    /**
     * Version 3: MD5 hash.
     */
    public data object Md5 : Version(3u.toUByte())

    /**
     * Version 4: Random.
     */
    public data object Random : Version(4u.toUByte())

    /**
     * Version 5: SHA-1 hash.
     */
    public data object Sha1 : Version(5u.toUByte())

    /**
     * Version 6: Sortable Timestamp and node ID.
     */
    public data object SortMac : Version(6u.toUByte())

    /**
     * Version 7: Timestamp and random.
     */
    public data object SortRand : Version(7u.toUByte())

    /**
     * Version 8: Custom.
     */
    public data object Custom : Version(8u.toUByte())

    /**
     * The "max" (all ones) UUID.
     */
    public data object Max : Version(0xffu.toUByte())

    public fun rustEquals(other: Version): Boolean = this == other

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value.toInt()

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public companion object {
        public fun typeLayout(): TypeLayout<Version> =
            TransparentTypeLayout<Version, UByte>(PrimitiveLayouts.U8, { discriminant ->
                when (discriminant) {
                    Version.Nil.value -> Version.Nil
                    Version.Mac.value -> Version.Mac
                    Version.Dce.value -> Version.Dce
                    Version.Md5.value -> Version.Md5
                    Version.Random.value -> Version.Random
                    Version.Sha1.value -> Version.Sha1
                    Version.SortMac.value -> Version.SortMac
                    Version.SortRand.value -> Version.SortRand
                    Version.Custom.value -> Version.Custom
                    Version.Max.value -> Version.Max
                    else -> throw IllegalArgumentException("Invalid Version discriminant: " + discriminant)
                }
            }, { it.value })
    }
}

/**
 * The reserved variants of UUIDs.
 *
 * # References
 *
 * * [Variant Field in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-4.1)
 */
public sealed class Variant(
    public val value: UByte,
) {
    /**
     * Reserved by the NCS for backward compatibility.
     */
    public data object Ncs : Variant(0u.toUByte())

    /**
     * As described in the RFC 9562 Specification (default).
     * (for backward compatibility it is not yet renamed)
     */
    public data object Rfc4122 : Variant((Ncs.value + 1u).toUByte())

    /**
     * Reserved by Microsoft for backward compatibility.
     */
    public data object Microsoft : Variant((Rfc4122.value + 1u).toUByte())

    /**
     * Reserved for future expansion.
     */
    public data object Future : Variant((Microsoft.value + 1u).toUByte())

    public fun rustEquals(other: Variant): Boolean = this == other

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value.toInt()

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public companion object {
        public fun typeLayout(): TypeLayout<Variant> =
            TransparentTypeLayout<Variant, UByte>(PrimitiveLayouts.U8, { discriminant ->
                when (discriminant) {
                    Variant.Ncs.value -> Variant.Ncs
                    Variant.Rfc4122.value -> Variant.Rfc4122
                    Variant.Microsoft.value -> Variant.Microsoft
                    Variant.Future.value -> Variant.Future
                    else -> throw IllegalArgumentException("Invalid Variant discriminant: " + discriminant)
                }
            }, { it.value })
    }
}
