// port-lint: source v7.rs
package io.github.kotlinmania.uuid.v7

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.num.overflowingShl
import io.github.kotlinmania.rustlang.core.num.overflowingShr
import io.github.kotlinmania.rustlang.core.num.saturatingAdd
import io.github.kotlinmania.rustlang.core.num.saturatingSub
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.Builder
import io.github.kotlinmania.uuid.rng.u128
import io.github.kotlinmania.uuid.timestamp.Timestamp

// The implementation for Version 7 UUIDs.
//
// Note that you need to enable the `v7` Cargo feature
// in order to use this module.

/**
 * Create a new version 7 UUID using a time value and random bytes.
 *
 * When the `std` feature is enabled, you can also use [Uuid.nowV7].
 *
 * Note that usage of this method requires the `v7` feature of this crate
 * to be enabled.
 *
 * Also see [Uuid.nowV7] for a convenient way to generate version 7
 * UUIDs using the current system time.
 *
 * # Examples
 *
 * A v7 UUID can be created from a unix [Timestamp] plus a 128 bit
 * random number. When supplied as such, the data will be combined
 * to ensure uniqueness and sortability at millisecond granularity.
 *
 * ```kotlin
 * val ts = Timestamp.fromUnix(NoContext, 1497624119, 1234)
 * val uuid = Uuid.newV7(ts)
 * check(uuid.hyphenated().toString().startsWith("015cb15a-86d8-7"))
 * ```
 *
 * A v7 UUID can also be created with a counter to ensure batches of
 * UUIDs created together remain sortable:
 *
 * ```kotlin
 * val context = ContextV7.new()
 * val uuid1 = Uuid.newV7(Timestamp.fromUnix(context, 1497624119, 1234))
 * val uuid2 = Uuid.newV7(Timestamp.fromUnix(context, 1497624119, 1234))
 * check(uuid1 < uuid2)
 * ```
 *
 * # References
 *
 * * [UUID Version 7 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.7)
 */
public fun Uuid.Companion.newV7(ts: Timestamp): Uuid {
    val (secs, nanos) = ts.toUnix()
    val millis = (secs * 1000uL).saturatingAdd(nanos.toULong() / 1000000uL)
    var counterAndRandom = u128()
    var (counter, counterBits) = ts.counter()
    check(counterBits <= 128u.toUByte())
    var counterBits1 = counterBits.toUInt()
    // If the counter intersects the variant field then shift around it.
    // This ensures that any bits set in the counter that would intersect
    // the variant are still preserved
    if (counterBits1 > 12u) {
        val mask = U128.MAX_VALUE shl (counterBits1 - 12u).toInt()
        counter = (counter and mask.inv()) or ((counter and mask) shl 2)
        counterBits1 += 2u
    }
    counterAndRandom = counterAndRandom and U128.MAX_VALUE.overflowingShr(counterBits1).first
    counterAndRandom = counterAndRandom or counter.overflowingShl(128u.saturatingSub(counterBits1)).first
    return Builder.fromUnixTimestampMillis(millis, ((counterAndRandom.toBeBytes()).sliceArray(0 until 10))).intoUuid()
}
