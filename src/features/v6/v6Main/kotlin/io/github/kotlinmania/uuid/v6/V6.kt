// port-lint: source v6.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.v6

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.Builder
import io.github.kotlinmania.uuid.timestamp.Timestamp

// The implementation for Version 6 UUIDs.
//
// Note that you need to enable the `v6` Cargo feature
// in order to use this module.

/**
 * Create a new version 6 UUID using the given timestamp and a node ID.
 *
 * This is similar to version 1 UUIDs, except that it is lexicographically sortable by timestamp.
 *
 * Also see [Uuid.nowV6] for a convenient way to generate version 6
 * UUIDs using the current system time.
 *
 * When generating [Timestamp]s using a [ClockSequence], this function
 * is only guaranteed to produce unique values if the following conditions
 * hold:
 *
 * 1. The *node ID* is unique for this process,
 * 2. The *context* is shared across all threads which are generating version 6
 *    UUIDs,
 * 3. The [ClockSequence] implementation reliably returns unique
 *    clock sequences (this crate provides [Context] for this
 *    purpose. However you can create your own [ClockSequence]
 *    implementation, if [Context] does not meet your needs).
 *
 * The NodeID must be exactly 6 bytes long.
 *
 * Note that usage of this method requires the `v6` feature of this crate
 * to be enabled.
 *
 * # Examples
 *
 * A UUID can be created from a unix [Timestamp] with a
 * [ClockSequence]. RFC 9562 requires the clock sequence
 * is seeded with a random value:
 *
 * ```kotlin
 * val context = Context.new(randomSeed())
 * val ts = Timestamp.fromUnix(context, 1497624119, 1234)
 * val uuid = Uuid.newV6(ts, listOf(1, 2, 3, 4, 5, 6))
 * check(uuid.hyphenated().toString() == "1e752a1f-3b49-658c-802a-010203040506")
 * ```
 *
 * The timestamp can also be created manually as per RFC 9562:
 *
 * ```kotlin
 * val context = Context.new(randomSeed())
 * val ts = Timestamp.fromGregorian(14976241191231231313uL, context.generateSequence(0, 0))
 * val uuid = Uuid.newV6(ts, listOf(1, 2, 3, 4, 5, 6))
 * check(uuid.hyphenated().toString() == "fd64c041-1e91-6551-802a-010203040506")
 * ```
 *
 * # References
 *
 * * [UUID Version 6 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.6)
 *
 * [Timestamp]: timestamp/struct.Timestamp.html
 * [ClockSequence]: timestamp/trait.ClockSequence.html
 * [Context]: timestamp/context/struct.Context.html
 */
public fun Uuid.Companion.newV6(ts: Timestamp, nodeId: UByteArray): Uuid {
    val (ticks, counter) = ts.toGregorian()
    return Builder.fromSortedGregorianTimestamp(ticks, counter, nodeId).intoUuid()
}
