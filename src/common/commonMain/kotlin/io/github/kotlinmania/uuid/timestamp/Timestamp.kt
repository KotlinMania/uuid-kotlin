// port-lint: source timestamp.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.timestamp

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.cmp.min
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.num.wrappingMul
import io.github.kotlinmania.rustlang.core.num.wrappingSub
import io.github.kotlinmania.rustlang.core.panic.unwindsafe.AssertUnwindSafe
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.sync.Mutex
import io.github.kotlinmania.rustlang.core.thread.LocalKey
import io.github.kotlinmania.rustlang.core.time.Duration
import io.github.kotlinmania.rustlang.core.time.SystemTime
import io.github.kotlinmania.rustlang.core.time.UNIX_EPOCH
import io.github.kotlinmania.stdsupport.*
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.fromFields
import io.github.kotlinmania.uuid.error.Error
import io.github.kotlinmania.uuid.error.ErrorKind

// Generating UUIDs from timestamps.
//
// Timestamps are used in a few UUID versions as a source of decentralized
// uniqueness (as in versions 1 and 6), and as a way to enable sorting (as
// in versions 6 and 7). Timestamps aren't encoded the same way by all UUID
// versions so this module provides a single [Timestamp] type that can
// convert between them.
//
// # Timestamp representations in UUIDs
//
// Versions 1 and 6 UUIDs use a bespoke timestamp that consists of the
// number of 100ns ticks since `1582 - 10 - 15 00: 00: 00`, along with
// a counter value to avoid duplicates.
//
// Version 7 UUIDs use a more standard timestamp that consists of the
// number of millisecond ticks since the Unix epoch (`1970 - 01 - 01 00: 00: 00`).
//
// # References
//
// * [UUID Version 1 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.1)
// * [UUID Version 7 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.7)
// * [Timestamp Considerations in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-6.1)

/**
 * The number of 100 nanosecond ticks between the RFC 9562 epoch
 * (`1582 - 10 - 15 00: 00: 00`) and the Unix epoch (`1970 - 01 - 01 00: 00: 00`).
 */
public val UUID_TICKS_BETWEEN_EPOCHS: ULong = 0x01B21DD213814000uL

/**
 * A timestamp that can be encoded into a UUID.
 *
 * This type abstracts the specific encoding, so versions 1, 6, and 7
 * UUIDs can both be supported through the same type, even
 * though they have a different representation of a timestamp.
 *
 * # References
 *
 * * [Timestamp Considerations in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-6.1)
 * * [UUID Generator States in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-6.3)
 */
public open class Timestamp(
    public var seconds: ULong,
    public var subsecNanos: UInt,
    public var counter: U128,
    public var usableCounterBits: UByte,
) {
    public open fun clone(): Timestamp = Timestamp(seconds, subsecNanos, counter, usableCounterBits)

    /**
     * Get the value of the timestamp as the number of 100 nanosecond ticks since 00:00:00.00,
     * 15 October 1582 and a 14-bit counter, as used in versions 1 and 6 UUIDs.
     *
     * # Overflow
     *
     * If conversion from the internal timestamp format to ticks would overflow
     * then it will wrap.
     *
     * If the internal counter is wider than 14 bits then it will be truncated to 14 bits.
     */
    public open fun toGregorian(): Pair<ULong, UShort> = Pair(Timestamp.unixToGregorianTicks(this.seconds, this.subsecNanos), (this.counter.toUShort()) and 0x3FFFu.toUShort())

    /**
     * Get the value of the timestamp as a Unix timestamp, as used in version 7 UUIDs.
     */
    public open fun toUnix(): Pair<ULong, UInt> = Pair(this.seconds, this.subsecNanos)

    public open fun toRfc4122(): Pair<ULong, UShort> = this.toGregorian()

    public open fun toUnixNanos(): UInt {
        error("`Timestamp::to_unix_nanos()` is deprecated and will be removed: use `Timestamp::to_unix()`")
    }

    public companion object {
        public fun typeLayout(): TypeLayout<Timestamp> =
            object : TypeLayout<Timestamp> {
                override val alignBytes: Long = 16L
                override val sizeBytes: Long = 48L
                override fun readNative(addr: Long): Timestamp =
                    Timestamp(
                        (PrimitiveLayouts.U64).readNative(addr),
                        (PrimitiveLayouts.U32).readNative(addr + 8L),
                        (PrimitiveLayouts.u128Layout(::U128, { it.high }, { it.low })).readNative(addr + 16L),
                        (PrimitiveLayouts.U8).readNative(addr + 32L),
                    )
                override fun writeNative(addr: Long, value: Timestamp) {
                    (PrimitiveLayouts.U64).writeNative(addr, value.seconds)
                    (PrimitiveLayouts.U32).writeNative(addr + 8L, value.subsecNanos)
                    (PrimitiveLayouts.u128Layout(::U128, { it.high }, { it.low })).writeNative(addr + 16L, value.counter)
                    (PrimitiveLayouts.U8).writeNative(addr + 32L, value.usableCounterBits)
                }
                override fun readBytes(buf: ByteArray, offset: Int): Timestamp =
                    Timestamp(
                        (PrimitiveLayouts.U64).readBytes(buf, offset),
                        (PrimitiveLayouts.U32).readBytes(buf, offset + 8),
                        (PrimitiveLayouts.u128Layout(::U128, { it.high }, { it.low })).readBytes(buf, offset + 16),
                        (PrimitiveLayouts.U8).readBytes(buf, offset + 32),
                    )
                override fun writeBytes(buf: ByteArray, offset: Int, value: Timestamp) {
                    (PrimitiveLayouts.U64).writeBytes(buf, offset, value.seconds)
                    (PrimitiveLayouts.U32).writeBytes(buf, offset + 8, value.subsecNanos)
                    (PrimitiveLayouts.u128Layout(::U128, { it.high }, { it.low })).writeBytes(buf, offset + 16, value.counter)
                    (PrimitiveLayouts.U8).writeBytes(buf, offset + 32, value.usableCounterBits)
                }
            }

        /**
         * Get a timestamp representing the current system time and up to a 128-bit counter.
         *
         * This method defers to the standard library's `SystemTime` type.
         */
        public fun now(context: ClockSequence<Any>): Timestamp {
            val (seconds, subsecNanos) = io.github.kotlinmania.uuid.timestamp.now()
            val (counter, seconds1, subsecNanos1) = context.generateTimestampSequence(seconds, subsecNanos)
            val counter1 = counter.into()
            val usableCounterBits = context.usableBits().toUByte()
            return Timestamp(seconds = seconds1, subsecNanos = subsecNanos1, counter = counter1, usableCounterBits = usableCounterBits)
        }

        /**
         * Construct a `Timestamp` from the number of 100 nanosecond ticks since 00:00:00.00,
         * 15 October 1582 (the date of Gregorian reform to the Christian calendar) and a 14-bit
         * counter, as used in versions 1 and 6 UUIDs.
         *
         * # Overflow
         *
         * If conversion from RFC 9562 ticks to the internal timestamp format would overflow
         * it will wrap.
         */
        public fun fromGregorian(ticks: ULong, counter: UShort): Timestamp {
            val (seconds, subsecNanos) = Timestamp.gregorianToUnix(ticks)
            return Timestamp(seconds = seconds, subsecNanos = subsecNanos, counter = U128.fromUShort(counter), usableCounterBits = 14u.toUByte())
        }

        /**
         * Construct a `Timestamp` from a Unix timestamp and up to a 128-bit counter, as used in version 7 UUIDs.
         */
        public fun fromUnixTime(seconds: ULong, subsecNanos: UInt, counter: U128, usableCounterBits: UByte): Timestamp = Timestamp(seconds = seconds, subsecNanos = subsecNanos, counter = counter, usableCounterBits = usableCounterBits)

        /**
         * Construct a `Timestamp` from a Unix timestamp and up to a 128-bit counter, as used in version 7 UUIDs.
         */
        public fun fromUnix(context: ClockSequence<Any>, seconds: ULong, subsecNanos: UInt): Timestamp {
            val (counter, seconds1, subsecNanos1) = context.generateTimestampSequence(seconds, subsecNanos)
            val counter1 = counter.into()
            val usableCounterBits = context.usableBits().toUByte()
            return Timestamp(seconds = seconds1, subsecNanos = subsecNanos1, counter = counter1, usableCounterBits = usableCounterBits)
        }

        public fun unixToGregorianTicks(seconds: ULong, nanos: UInt): ULong = UUID_TICKS_BETWEEN_EPOCHS.wrappingAdd(seconds.wrappingMul(10000000uL)).wrappingAdd(nanos.toULong() / 100uL)

        public fun gregorianToUnix(ticks: ULong): Pair<ULong, UInt> = Pair(ticks.wrappingSub(UUID_TICKS_BETWEEN_EPOCHS) / 10000000uL, (ticks.wrappingSub(UUID_TICKS_BETWEEN_EPOCHS) % 10000000uL).toUInt() * 100u)

        public fun fromRfc4122(ticks: ULong, counter: UShort): Timestamp = Timestamp.fromGregorian(ticks, counter)

        /**
         * Perform the conversion.
         *
         * This method will fail if the system time is earlier than the Unix Epoch.
         * On some platforms it may panic instead.
         */
        public fun tryFrom(st: SystemTime): Result<Timestamp, Error> {
            val dur =
                when (val tryResult = st.durationSince(UNIX_EPOCH).mapErr({
                    Error(ErrorKind.InvalidSystemTime("unable to convert the system tie into a Unix timestamp"))
                })) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Timestamp, Error>(tryResult.errValue()) }
            return Result.Ok<Timestamp, Error>(Timestamp.fromUnixTime(dur.asSecs(), dur.subsecNanos(), U128(0x0uL, 0x0uL), 0u.toUByte()))
        }
    }
}

public fun fromSystemTime(ts: Timestamp): SystemTime {
    val (seconds, subsecNanos) = ts.toUnix()
    return SystemTime.UNIX_EPOCH + Duration.new(seconds, subsecNanos)
}

public fun encodeGregorianTimestamp(ticks: ULong, counter: UShort, nodeId: UByteArray): Uuid {
    val timeLow = (ticks and 0xFFFFFFFFuL).toUInt()
    val timeMid = ((ticks shr 32) and 0xFFFFuL).toUShort()
    val timeHighAndVersion = (((ticks shr 48) and 0x0FFFuL).toUShort()) or (((1u.toUShort()).toUInt() shl 12).toUShort())
    val d4 = UByteArray(8) { 0u.toUByte() }
    d4[0] = ((((counter and 0x3F00u.toUShort()).toUInt() shr 8).toUShort()).toUByte()) or 0x80u.toUByte()
    d4[1] = (counter and 0xFFu.toUShort()).toUByte()
    d4[2] = nodeId[0]
    d4[3] = nodeId[1]
    d4[4] = nodeId[2]
    d4[5] = nodeId[3]
    d4[6] = nodeId[4]
    d4[7] = nodeId[5]
    return Uuid.fromFields(timeLow, timeMid, timeHighAndVersion, d4)
}

public fun decodeGregorianTimestamp(uuid: Uuid): Pair<ULong, UShort> {
    val bytes = uuid.asBytes()
    val ticks: ULong = ((bytes[6] and 0x0Fu.toUByte()).toULong()) shl 56 or (bytes[7].toULong()) shl 48 or (bytes[4].toULong()) shl 40 or (bytes[5].toULong()) shl 32 or (bytes[0].toULong()) shl 24 or (bytes[1].toULong()) shl 16 or (bytes[2].toULong()) shl 8 or (bytes[3].toULong())
    val counter: UShort = (((bytes[8] and 0x3Fu.toUByte()).toUShort()).toUInt() shl 8).toUShort() or (bytes[9].toUShort())
    return Pair(ticks, counter)
}

public fun encodeSortedGregorianTimestamp(ticks: ULong, counter: UShort, nodeId: UByteArray): Uuid {
    val timeHigh = ((ticks shr 28) and 0xFFFFFFFFuL).toUInt()
    val timeMid = ((ticks shr 12) and 0xFFFFuL).toUShort()
    val timeLowAndVersion = ((ticks and 0x0FFFuL).toUShort()) or (((0x6u.toUShort()).toUInt() shl 12).toUShort())
    val d4 = UByteArray(8) { 0u.toUByte() }
    d4[0] = ((((counter and 0x3F00u.toUShort()).toUInt() shr 8).toUShort()).toUByte()) or 0x80u.toUByte()
    d4[1] = (counter and 0xFFu.toUShort()).toUByte()
    d4[2] = nodeId[0]
    d4[3] = nodeId[1]
    d4[4] = nodeId[2]
    d4[5] = nodeId[3]
    d4[6] = nodeId[4]
    d4[7] = nodeId[5]
    return Uuid.fromFields(timeHigh, timeMid, timeLowAndVersion, d4)
}

public fun decodeSortedGregorianTimestamp(uuid: Uuid): Pair<ULong, UShort> {
    val bytes = uuid.asBytes()
    val ticks: ULong = ((bytes[0]).toULong()) shl 52 or (bytes[1].toULong()) shl 44 or (bytes[2].toULong()) shl 36 or (bytes[3].toULong()) shl 28 or (bytes[4].toULong()) shl 20 or (bytes[5].toULong()) shl 12 or ((bytes[6] and 0xFu.toUByte()).toULong()) shl 8 or (bytes[7].toULong())
    val counter: UShort = (((bytes[8] and 0x3Fu.toUByte()).toUShort()).toUInt() shl 8).toUShort() or (bytes[9].toUShort())
    return Pair(ticks, counter)
}

public fun encodeUnixTimestampMillis(millis: ULong, counterRandomBytes: UByteArray): Uuid {
    val millisHigh = ((millis shr 16) and 0xFFFFFFFFuL).toUInt()
    val millisLow = (millis and 0xFFFFuL).toUShort()
    val counterRandomVersion = (counterRandomBytes[1].toUShort() or (((counterRandomBytes[0].toUShort()).toUInt() shl 8).toUShort()) and 0x0FFFu.toUShort()) or (((0x7u.toUShort()).toUInt() shl 12).toUShort())
    val d4 = UByteArray(8) { 0u.toUByte() }
    d4[0] = (counterRandomBytes[2] and 0x3Fu.toUByte()) or 0x80u.toUByte()
    d4[1] = counterRandomBytes[3]
    d4[2] = counterRandomBytes[4]
    d4[3] = counterRandomBytes[5]
    d4[4] = counterRandomBytes[6]
    d4[5] = counterRandomBytes[7]
    d4[6] = counterRandomBytes[8]
    d4[7] = counterRandomBytes[9]
    return Uuid.fromFields(millisHigh, millisLow, counterRandomVersion, d4)
}

public fun decodeUnixTimestampMillis(uuid: Uuid): ULong {
    val bytes = uuid.asBytes()
    val millis: ULong = (bytes[0].toULong()) shl 40 or (bytes[1].toULong()) shl 32 or (bytes[2].toULong()) shl 24 or (bytes[3].toULong()) shl 16 or (bytes[4].toULong()) shl 8 or (bytes[5].toULong())
    return millis
}

internal fun now(): Pair<ULong, UInt> {
    val dur = SystemTime.UNIX_EPOCH.elapsed().expect("Getting elapsed time since UNIX_EPOCH. If this fails, we've somehow violated causality")
    return Pair(dur.asSecs(), dur.subsecNanos())
}

/**
 * A counter that can be used by versions 1 and 6 UUIDs to support
 * the uniqueness of timestamps.
 *
 * # References
 *
 * * [UUID Version 1 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.1)
 * * [UUID Version 6 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.6)
 * * [UUID Generator States in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-6.3)
 */
public interface ClockSequence<Output> {
    /**
     * Get the next value in the sequence to feed into a timestamp.
     *
     * This method will be called each time a [Timestamp] is constructed.
     *
     * Any bits beyond [ClockSequence.usableBits] in the output must be unset.
     */
    public fun generateSequence(seconds: ULong, subsecNanos: UInt): Output

    /**
     * Get the next value in the sequence, potentially also adjusting the timestamp.
     *
     * This method should be preferred over `generateSequence`.
     *
     * Any bits beyond [ClockSequence.usableBits] in the output must be unset.
     */
    public fun generateTimestampSequence(seconds: ULong, subsecNanos: UInt): Triple<Output, ULong, UInt> = Triple(this.generateSequence(seconds, subsecNanos), seconds, subsecNanos)

    /**
     * The number of usable bits from the least significant bit in the result of [ClockSequence.generateSequence]
     * or [ClockSequence.generateTimestampSequence].
     *
     * The number of usable bits must not exceed 128.
     *
     * The number of usable bits is not expected to change between calls. An implementation of `ClockSequence` should
     * always return the same value from this method.
     */
    public fun usableBits(typeLayoutOutput: TypeLayout<Output> = UnresolvedTypeLayout()): Int = min(128, sizeOf<Output>(typeLayoutT = typeLayoutOutput))
}

/**
 * An empty counter that will always return the value `0`.
 *
 * This type can be used when constructing version 7 UUIDs. When used to
 * construct a version 7 UUID, the entire counter segment of the UUID will be
 * filled with a random value. This type does not maintain ordering of UUIDs
 * within a millisecond but is efficient.
 *
 * This type should not be used when constructing version 1 or version 6 UUIDs.
 * When used to construct a version 1 or version 6 UUID, the counter
 * segment will remain zero.
 */
public open class NoContext : ClockSequence<UShort> {
    public open fun clone(): NoContext = NoContext()

    public override fun generateSequence(seconds: ULong, subsecNanos: UInt): UShort = 0u.toUShort()

    public override fun usableBits(): Int = 0

    public companion object {
        public fun typeLayout(): TypeLayout<NoContext> =
            object : TypeLayout<NoContext> {
                override val alignBytes: Long = 1L
                override val sizeBytes: Long = 0L
                override fun readNative(addr: Long): NoContext =
                    NoContext()
                override fun writeNative(addr: Long, value: NoContext) {
                }
                override fun readBytes(buf: ByteArray, offset: Int): NoContext =
                    NoContext()
                override fun writeBytes(buf: ByteArray, offset: Int, value: NoContext) {
                }
            }

        public fun default(): NoContext = NoContext()
    }
}

/**
 * A wrapper for a context that uses thread-local storage.
 */
public open class ThreadLocalContext<C>(
    public var value: LocalKey<C>,
) : ClockSequence<Output> {
    public var field0: LocalKey<C>
        get() = value
        set(v) {
            value = v
        }

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { DebugStruct(f, "ThreadLocalContext").finishNonExhaustive(); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public override fun generateSequence(seconds: ULong, subsecNanos: UInt): Output = this.value.with({ ctxt -> ctxt.generateSequence(seconds, subsecNanos) })

    public override fun generateTimestampSequence(seconds: ULong, subsecNanos: UInt): Triple<Output, ULong, UInt> = this.value.with({ ctxt -> ctxt.generateTimestampSequence(seconds, subsecNanos) })

    public override fun usableBits(): Int = this.value.with({ ctxt -> ctxt.usableBits() })

    public companion object {
        /**
         * Wrap a thread-local container with a context.
         */
        public fun <C> new(localKey: LocalKey<C>): ThreadLocalContext<C> = ThreadLocalContext(localKey)
    }
}

public fun <Output, C : ClockSequence<Output>> AssertUnwindSafe<C>.generateSequence(seconds: ULong, subsecNanos: UInt): Output = this.value.generateSequence(seconds, subsecNanos)

public fun <Output, C : ClockSequence<Output>> AssertUnwindSafe<C>.generateTimestampSequence(seconds: ULong, subsecNanos: UInt): Triple<Output, ULong, UInt> = this.value.generateTimestampSequence(seconds, subsecNanos)

public fun <Output, C : ClockSequence<Output>> AssertUnwindSafe<C>.usableBits(): Int = this.value.usableBits()

public fun <Output, C : ClockSequence<Output>> Mutex<C>.generateSequence(seconds: ULong, subsecNanos: UInt): Output = this.lock().unwrapOrElse({ err -> err.intoInner() }).generateSequence(seconds, subsecNanos)

public fun <Output, C : ClockSequence<Output>> Mutex<C>.generateTimestampSequence(seconds: ULong, subsecNanos: UInt): Triple<Output, ULong, UInt> = this.lock().unwrapOrElse({ err -> err.intoInner() }).generateTimestampSequence(seconds, subsecNanos)

public fun <Output, C : ClockSequence<Output>> Mutex<C>.usableBits(): Int = this.lock().unwrapOrElse({ err -> err.intoInner() }).usableBits()
