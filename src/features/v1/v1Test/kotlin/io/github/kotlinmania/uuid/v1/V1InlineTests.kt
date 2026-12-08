// port-lint: tests v1.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.v1

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.Variant
import io.github.kotlinmania.uuid.Version
import io.github.kotlinmania.uuid.fmt.hyphenated
import io.github.kotlinmania.uuid.parser.parseStr
import io.github.kotlinmania.uuid.timestamp.Context
import io.github.kotlinmania.uuid.timestamp.Timestamp

// The implementation for Version 1 UUIDs.
//
// This module is soft-deprecated. Instead of using the `Context` type re-exported here,
// use the one from the crate root.

public class V1InlineTests {
    @kotlin.test.Test
    public fun testNew() {
        val time: ULong = 1496854535uL
        val timeFraction: UInt = 812946000u
        val node = ubyteArrayOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte())
        val context = Context.new(0u.toUShort())
        val uuid = Uuid.newV1(Timestamp.fromUnix(context, time, timeFraction), node)
        check(uuid.getVersion() == Version.Mac)
        check(uuid.getVariant() == Variant.Rfc4122)
        check(uuid.hyphenated().toString() == "20616934-4ba2-11e7-8000-010203040506")
        val ts = uuid.getTimestamp()!!.toGregorian()
        check(ts.first - 0x01B21DD213814000uL == 14968545358129460uL)
        check((node).contentEquals(uuid.getNodeId()))
        // Ensure parsing the same UUID produces the same timestamp
        val parsed = Uuid.parseStr("20616934-4ba2-11e7-8000-010203040506").unwrap()
        check(uuid.getTimestamp()!! == parsed.getTimestamp()!!)
        check((uuid.getNodeId()!!).contentEquals(parsed.getNodeId()!!))
    }
}
