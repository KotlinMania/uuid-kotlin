// port-lint: tests timestamp.rs
package io.github.kotlinmania.uuid.timestamp

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.num.checkedSub
import io.github.kotlinmania.rustlang.core.time.Duration
import io.github.kotlinmania.rustlang.std.time.SystemTime
import io.github.kotlinmania.stdsupport.*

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

// Components of an arbitrary timestamp with non-zero nanoseconds.
public val KNOWN_SECONDS: ULong = 1501520400uL

public val KNOWN_NANOS: UInt = 1000u

internal fun knownSystemTime(): SystemTime = SystemTime.UNIX_EPOCH.checkedAdd(Duration.new(KNOWN_SECONDS, KNOWN_NANOS))!!

internal fun knownTimestamp(): Timestamp = Timestamp.fromUnixTime(KNOWN_SECONDS, KNOWN_NANOS, U128(0x0uL, 0x0uL), 0u.toUByte())

public class TimestampStdTestConversionInlineTests {
    @kotlin.test.Test
    public fun toSystemTime() {
        val st: SystemTime = fromSystemTime(knownTimestamp())
        check(knownSystemTime() == st)
    }

    @kotlin.test.Test
    public fun fromSystemTime() {
        val ts: Timestamp = knownSystemTime().tryInto().unwrap()
        check(knownTimestamp() == ts)
    }

    @kotlin.test.Test
    public fun fromSystemTimeBeforeEpoch() {
        val beforeEpoch =
            when (val matchVal = SystemTime.UNIX_EPOCH.checkedSub(Duration.fromNanos(1000uL))) {
                null -> { return }
                else -> {
                    val st = matchVal
                    st
                }
            }
        Timestamp.tryFrom(beforeEpoch).expectErr("Timestamp should not be created from before epoch")
    }
}
