// port-lint: tests fmt.rs
package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.cmp.Ordering
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FmtTest {
    @Test
    fun hyphenatedTrailing() {
        val buf = ByteArray(100) { 'x'.code.toByte() }
        val len =
            Uuid
                .nil()
                .hyphenated()
                .encodeLower(buf)
                .length
        assertEquals(Hyphenated.LENGTH, len)
        assertTrue(buf.drop(len).all { it == 'x'.code.toByte() })
    }

    @Test
    fun hyphenatedRefTrailing() {
        val buf = ByteArray(100) { 'x'.code.toByte() }
        val len =
            Uuid
                .nil()
                .asHyphenated()
                .encodeLower(buf)
                .length
        assertEquals(Hyphenated.LENGTH, len)
        assertTrue(buf.drop(len).all { it == 'x'.code.toByte() })
    }

    @Test
    fun simpleTrailing() {
        val buf = ByteArray(100) { 'x'.code.toByte() }
        val len =
            Uuid
                .nil()
                .simple()
                .encodeLower(buf)
                .length
        assertEquals(Simple.LENGTH, len)
        assertTrue(buf.drop(len).all { it == 'x'.code.toByte() })
    }

    @Test
    fun simpleRefTrailing() {
        val buf = ByteArray(100) { 'x'.code.toByte() }
        val len =
            Uuid
                .nil()
                .asSimple()
                .encodeLower(buf)
                .length
        assertEquals(Simple.LENGTH, len)
        assertTrue(buf.drop(len).all { it == 'x'.code.toByte() })
    }

    @Test
    fun urnTrailing() {
        val buf = ByteArray(100) { 'x'.code.toByte() }
        val len =
            Uuid
                .nil()
                .urn()
                .encodeLower(buf)
                .length
        assertEquals(Urn.LENGTH, len)
        assertTrue(buf.drop(len).all { it == 'x'.code.toByte() })
    }

    @Test
    fun urnRefTrailing() {
        val buf = ByteArray(100) { 'x'.code.toByte() }
        val len =
            Uuid
                .nil()
                .asUrn()
                .encodeLower(buf)
                .length
        assertEquals(Urn.LENGTH, len)
        assertTrue(buf.drop(len).all { it == 'x'.code.toByte() })
    }

    @Test
    fun bracedTrailing() {
        val buf = ByteArray(100) { 'x'.code.toByte() }
        val len =
            Uuid
                .nil()
                .braced()
                .encodeLower(buf)
                .length
        assertEquals(Braced.LENGTH, len)
        assertTrue(buf.drop(len).all { it == 'x'.code.toByte() })
    }

    @Test
    fun bracedRefTrailing() {
        val buf = ByteArray(100) { 'x'.code.toByte() }
        val len =
            Uuid
                .nil()
                .asBraced()
                .encodeLower(buf)
                .length
        assertEquals(Braced.LENGTH, len)
        assertTrue(buf.drop(len).all { it == 'x'.code.toByte() })
    }

    @Test
    fun hyphenatedTooSmall() {
        assertFailsWith<IllegalArgumentException> {
            Uuid.nil().hyphenated().encodeLower(ByteArray(35))
        }
    }

    @Test
    fun simpleTooSmall() {
        assertFailsWith<IllegalArgumentException> {
            Uuid.nil().simple().encodeLower(ByteArray(31))
        }
    }

    @Test
    fun urnTooSmall() {
        assertFailsWith<IllegalArgumentException> {
            Uuid.nil().urn().encodeLower(ByteArray(44))
        }
    }

    @Test
    fun bracedTooSmall() {
        assertFailsWith<IllegalArgumentException> {
            Uuid.nil().braced().encodeLower(ByteArray(37))
        }
    }

    @Test
    fun hyphenatedToInner() {
        val hyphenated = Uuid.nil().hyphenated()
        assertEquals(Uuid.from(hyphenated), Uuid.nil())
    }

    @Test
    fun simpleToInner() {
        val simple = Uuid.nil().simple()
        assertEquals(Uuid.from(simple), Uuid.nil())
    }

    @Test
    fun urnToInner() {
        val urn = Uuid.nil().urn()
        assertEquals(Uuid.from(urn), Uuid.nil())
    }

    @Test
    fun bracedToInner() {
        val braced = Uuid.nil().braced()
        assertEquals(Uuid.from(braced), Uuid.nil())
    }

    @Test
    fun formattersDefaultCompareAndDebug() {
        assertEquals(Uuid.nil(), Hyphenated.default().asRef())
        assertEquals(Uuid.nil(), Simple.default().asRef())
        assertEquals(Uuid.nil(), Urn.default().asRef())
        assertEquals(Uuid.nil(), Braced.default().asRef())

        val u1 = Uuid.parseStr("01020304-0506-0708-090a-0b0c0d0e0f10")
        val u2 = Uuid.parseStr("11020304-0506-0708-090a-0b0c0d0e0f10")
        assertTrue(u1.hyphenated() < u2.hyphenated())
        assertTrue(u1.simple() < u2.simple())
        assertTrue(u1.urn() < u2.urn())
        assertTrue(u1.braced() < u2.braced())

        assertEquals("Hyphenated(01020304-0506-0708-090a-0b0c0d0e0f10)", u1.hyphenated().debugString())
        assertEquals(u1.hyphenated(), Hyphenated.parseOrNull(u1.hyphenated().toString()))
        assertEquals(u1.simple(), Simple.parseOrNull(u1.simple().toString()))
        assertEquals(u1.urn(), Urn.parseOrNull(u1.urn().toString()))
        assertEquals(u1.braced(), Braced.parseOrNull(u1.braced().toString()))

        assertEquals(u1, u1.hyphenated().borrow())
        assertEquals(u1, u1.simple().borrow())
        assertEquals(u1, u1.urn().borrow())
        assertEquals(u1, u1.braced().borrow())
        assertEquals(Ordering.Less, u1.hyphenated().cmp(u2.hyphenated()))
        assertEquals(Ordering.Less, u1.simple().cmp(u2.simple()))
        assertEquals(Ordering.Less, u1.urn().cmp(u2.urn()))
        assertEquals(Ordering.Less, u1.braced().cmp(u2.braced()))
        assertTrue(Hyphenated.fromStrRust(u1.hyphenated().toString()).isOk())
        assertTrue(Simple.fromStrRust(u1.simple().toString()).isOk())
        assertTrue(Urn.fromStrRust(u1.urn().toString()).isOk())
        assertTrue(Braced.fromStrRust(u1.braced().toString()).isOk())
    }
}
