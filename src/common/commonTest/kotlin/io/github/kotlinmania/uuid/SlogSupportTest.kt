// port-lint: tests external/slog_support.rs
package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.uuid.external.SlogSupport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SlogSupportTest {
    @Test
    fun testSlogKv() {
        val u1 = new()
        val nonNil = NonNilUuid.new(u1)!!
        assertEquals(u1.toString(), SlogSupport.formatLogValue(u1))
        assertEquals(u1.toString(), SlogSupport.formatLogValue(nonNil))

        val out1 = StringBuilder()
        val res1: Result<Unit, Error> = SlogSupport.emitLogValue(u1, out1)
        assertTrue(res1.isOk())
        assertEquals(u1.toString(), out1.toString())

        val out2 = StringBuilder()
        assertTrue(SlogSupport.emitLogValue(nonNil, out2).isOk())
        assertEquals(u1.toString(), out2.toString())
    }
}
