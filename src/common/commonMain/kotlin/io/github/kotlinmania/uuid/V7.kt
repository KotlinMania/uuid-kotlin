// port-lint: source v7.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.num.overflowingShl
import io.github.kotlinmania.rustlang.core.num.overflowingShr
import io.github.kotlinmania.rustlang.core.num.saturatingAdd
import io.github.kotlinmania.rustlang.core.num.saturatingMul
import io.github.kotlinmania.rustlang.core.num.saturatingSub

/**
 * Creates a new version 7 UUID using the current time value.
 */
public fun Uuid.Companion.nowV7(): Uuid =
    newV7(Timestamp.now(Timestamp.sharedContextV7()))

/**
 * Creates a new version 7 UUID using a time value and random bytes.
 */
public fun Uuid.Companion.newV7(ts: Timestamp): Uuid {
    val (secs, nanos) = ts.toUnix()
    val millis = secs.saturatingMul(1000uL).saturatingAdd(nanos.toULong() / 1_000_000uL)

    var counterAndRandom = Rng.u128Value()
    var (counter, counterBitsByte) = ts.counter128()
    check(counterBitsByte <= 128u)
    var counterBits = counterBitsByte.toUInt()

    if (counterBits > 12u) {
        val mask = U128.MAX_VALUE shl (counterBits - 12u).toInt()
        counter = (counter and mask.inv()) or ((counter and mask) shl 2)
        counterBits += 2u
    }

    counterAndRandom = counterAndRandom and U128.MAX_VALUE.overflowingShr(counterBits).first
    counterAndRandom = counterAndRandom or counter.overflowingShl(128u.saturatingSub(counterBits)).first

    val randomAndCounterBytes = counterAndRandom.toBeBytes().asByteArray().copyOfRange(0, 10)
    return Builder.fromUnixTimestampMillis(millis, randomAndCounterBytes).intoUuid()
}
