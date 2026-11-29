// port-lint: tests external/slog_support.rs
package io.github.kotlinmania.uuid

import io.github.kotlinmania.uuid.external.SlogSupport
import kotlin.test.Test
import kotlin.test.assertEquals

class SlogSupportTest {
    @Test
    fun testSlogKv() {
        val u1 = new()
        val nonNil = NonNilUuid.new(u1)!!
        assertEquals(u1.toString(), SlogSupport.formatLogValue(u1))
        assertEquals(u1.toString(), SlogSupport.formatLogValue(nonNil))
    }
}
