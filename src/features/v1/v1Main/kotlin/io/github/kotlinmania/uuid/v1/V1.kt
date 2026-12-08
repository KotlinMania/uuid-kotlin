// port-lint: source v1.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.v1

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.Builder
import io.github.kotlinmania.uuid.timestamp.Timestamp

// The implementation for Version 1 UUIDs.
//
// This module is soft-deprecated. Instead of using the `Context` type re-exported here,
// use the one from the crate root.

/**
 * Create a new version 1 UUID using the given timestamp and node ID.
 *
 * Also see [Uuid.nowV1] for a convenient way to generate version 1
 * UUIDs using the current system time.
 *
 * When generating [Timestamp]s using a [ClockSequence], this function
 * is only guaranteed to produce unique values if the following conditions
 * hold:
 *
 * 1. The *node ID* is unique for this process,
 * 2. The *context* is shared across all threads which are generating version 1
 *    UUIDs,
 * 3. The [ClockSequence] implementation reliably returns unique
 *    clock sequences (this crate provides [Context] for this
 *    purpose. However you can create your own [ClockSequence]
 *    implementation, if [Context] does not meet your needs).
 *
 * Note that usage of this method requires the `v1` feature of this crate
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
 * val uuid = Uuid.newV1(ts, listOf(1, 2, 3, 4, 5, 6))
 * check(uuid.hyphenated().toString() == "f3b4958c-52a1-11e7-802a-010203040506")
 * ```
 *
 * The timestamp can also be created manually as per RFC 9562:
 *
 * ```kotlin
 * val context = Context.new(42)
 * val ts = Timestamp.fromGregorian(14976234442241191232uL, context.generateSequence(0, 0))
 * val uuid = Uuid.newV1(ts, listOf(1, 2, 3, 4, 5, 6))
 * check(uuid.hyphenated().toString() == "b2c1ad40-45e0-1fd6-802a-010203040506")
 * ```
 *
 * # References
 *
 * * [UUID Version 1 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.1)
 *
 * [Timestamp]: v1/struct.Timestamp.html
 * [ClockSequence]: v1/trait.ClockSequence.html
 * [Context]: v1/struct.Context.html
 */
public fun Uuid.Companion.newV1(ts: Timestamp, nodeId: UByteArray): Uuid {
    val (ticks, counter) = ts.toGregorian()
    return Builder.fromGregorianTimestamp(ticks, counter, nodeId).intoUuid()
}
