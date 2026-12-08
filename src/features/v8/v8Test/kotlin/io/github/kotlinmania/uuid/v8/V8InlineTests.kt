// port-lint: tests v8.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.v8

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.Variant
import io.github.kotlinmania.uuid.Version
import io.github.kotlinmania.uuid.fmt.hyphenated

public class V8InlineTests {
    @kotlin.test.Test
    public fun testNew() {
        val buf: UByteArray = ubyteArrayOf(0xfu.toUByte(), 0xeu.toUByte(), 0xdu.toUByte(), 0xcu.toUByte(), 0xbu.toUByte(), 0xau.toUByte(), 0x9u.toUByte(), 0x8u.toUByte(), 0x7u.toUByte(), 0x6u.toUByte(), 0x5u.toUByte(), 0x4u.toUByte(), 0x3u.toUByte(), 0x2u.toUByte(), 0x1u.toUByte(), 0x0u.toUByte())
        val uuid = Uuid.newV8(buf)
        check(uuid.getVersion() == Version.Custom)
        check(uuid.getVariant() == Variant.Rfc4122)
        check(uuid.getVersionNum() == 8)
        check(uuid.hyphenated().toString() == "0f0e0d0c-0b0a-8908-8706-050403020100")
    }
}
