// port-lint: tests v7.rs
package io.github.kotlinmania.uuid.v7

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.Variant
import io.github.kotlinmania.uuid.Version
import io.github.kotlinmania.uuid.fmt.hyphenated
import io.github.kotlinmania.uuid.parser.parseStr
import io.github.kotlinmania.uuid.timestamp.ClockSequence
import io.github.kotlinmania.uuid.timestamp.NoContext
import io.github.kotlinmania.uuid.timestamp.Timestamp

// The implementation for Version 7 UUIDs.
//
// Note that you need to enable the `v7` Cargo feature
// in order to use this module.

public typealias Output = U128

public class V7InlineTests {
    @kotlin.test.Test
    public fun testNew() {
        val ts: ULong = 1645557742000uL
        val seconds = ts / 1000uL
        val nanos = ((ts % 1000uL) * 1000000uL).toUInt()
        val uuid = Uuid.newV7(Timestamp.fromUnix(NoContext(), seconds, nanos))
        val uustr = uuid.hyphenated().toString()
        check(uuid.getVersion() == Version.SortRand)
        check(uuid.getVariant() == Variant.Rfc4122)
        check(uuid.hyphenated().toString().startsWith("017f22e2-79b0-7"))
        // Ensure parsing the same UUID produces the same timestamp
        val parsed = Uuid.parseStr(uustr).unwrap()
        check(uuid == parsed)
    }

    @kotlin.test.Test
    public fun testSorting() {
        val time1: ULong = 1496854535uL
        val timeFraction1: UInt = 812000000u
        val time2 = time1 + 4000uL
        val timeFraction2 = timeFraction1
        val uuid1 = Uuid.newV7(Timestamp.fromUnix(NoContext(), time1, timeFraction1))
        val uuid2 = Uuid.newV7(Timestamp.fromUnix(NoContext(), time2, timeFraction2))
        check(uuid1.asBytes() < uuid2.asBytes())
        check(uuid1.toString() < uuid2.toString())
    }

    @kotlin.test.Test
    public fun testNewTimestampRoundtrip() {
        val time: ULong = 1496854535uL
        val timeFraction: UInt = 812000000u
        val ts = Timestamp.fromUnix(NoContext(), time, timeFraction)
        val uuid = Uuid.newV7(ts)
        val decodedTs = uuid.getTimestamp()!!
        check(ts.toUnix() == decodedTs.toUnix())
    }

    @kotlin.test.Test
    public fun testNewMaxContext() {
        TestNewMaxContextScope.run()
    }
}

private object TestNewMaxContextScope {
    public open class MaxContext : ClockSequence<U128> {
        public override fun generateSequence(seconds: ULong, subsecNanos: UInt): U128 = U128.MAX_VALUE

        public override fun usableBits(): Int = 128

        public companion object {
            public val TYPE_LAYOUT: StructTypeLayout<MaxContext> =
                StructTypeLayout(
                    StructLayout.compute(
                        name = "MaxContext",
                        fields = emptyList(),
                        repr = ReprKind.RUST,
                    ),
                    { addr ->
                        MaxContext()
                    },
                    { addr, value ->
                    },
                )

            public fun typeLayout(): StructTypeLayout<MaxContext> = TYPE_LAYOUT
        }
    }

    internal fun run() {
        val time: ULong = 1496854535uL
        val timeFraction: UInt = 812000000u
        // Ensure we don't overflow here
        val ts = Timestamp.fromUnix(MaxContext(), time, timeFraction)
        val uuid = Uuid.newV7(ts)
        check(uuid.getVersion() == Version.SortRand)
        check(uuid.getVariant() == Variant.Rfc4122)
        val decodedTs = uuid.getTimestamp()!!
        check(ts.toUnix() == decodedTs.toUnix())
    }
}
