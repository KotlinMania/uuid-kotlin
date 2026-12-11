// port-lint: tests fmt.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.fmt

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.nil

// Adapters for alternative string formats.

public class FmtInlineTests {
    @kotlin.test.Test
    public fun hyphenatedTrailing() {
        val buf = UByteArray(100) { 120u.toUByte() }
        val len =
            (Uuid
                .nil()
                .hyphenated()
                .encodeLower(buf.toMutableList())).length
        check(len == Hyphenated.LENGTH)
        check(((buf).sliceArray(len until buf.size)).all({ x -> x == 120u.toUByte() }))
    }

    @kotlin.test.Test
    public fun hyphenatedRefTrailing() {
        val buf = UByteArray(100) { 120u.toUByte() }
        val len =
            (Uuid
                .nil()
                .asHyphenated()
                .encodeLower(buf.toMutableList())).length
        check(len == Hyphenated.LENGTH)
        check(((buf).sliceArray(len until buf.size)).all({ x -> x == 120u.toUByte() }))
    }

    @kotlin.test.Test
    public fun simpleTrailing() {
        val buf = UByteArray(100) { 120u.toUByte() }
        val len =
            (Uuid
                .nil()
                .simple()
                .encodeLower(buf.toMutableList())).length
        check(len == Simple.LENGTH)
        check(((buf).sliceArray(len until buf.size)).all({ x -> x == 120u.toUByte() }))
    }

    @kotlin.test.Test
    public fun simpleRefTrailing() {
        val buf = UByteArray(100) { 120u.toUByte() }
        val len =
            (Uuid
                .nil()
                .asSimple()
                .encodeLower(buf.toMutableList())).length
        check(len == Simple.LENGTH)
        check(((buf).sliceArray(len until buf.size)).all({ x -> x == 120u.toUByte() }))
    }

    @kotlin.test.Test
    public fun urnTrailing() {
        val buf = UByteArray(100) { 120u.toUByte() }
        val len =
            (Uuid
                .nil()
                .urn()
                .encodeLower(buf.toMutableList())).length
        check(len == Urn.LENGTH)
        check(((buf).sliceArray(len until buf.size)).all({ x -> x == 120u.toUByte() }))
    }

    @kotlin.test.Test
    public fun urnRefTrailing() {
        val buf = UByteArray(100) { 120u.toUByte() }
        val len =
            (Uuid
                .nil()
                .asUrn()
                .encodeLower(buf.toMutableList())).length
        check(len == Urn.LENGTH)
        check(((buf).sliceArray(len until buf.size)).all({ x -> x == 120u.toUByte() }))
    }

    @kotlin.test.Test
    public fun bracedTrailing() {
        val buf = UByteArray(100) { 120u.toUByte() }
        val len =
            (Uuid
                .nil()
                .braced()
                .encodeLower(buf.toMutableList())).length
        check(len == Braced.LENGTH)
        check(((buf).sliceArray(len until buf.size)).all({ x -> x == 120u.toUByte() }))
    }

    @kotlin.test.Test
    public fun bracedRefTrailing() {
        val buf = UByteArray(100) { 120u.toUByte() }
        val len =
            (Uuid
                .nil()
                .asBraced()
                .encodeLower(buf.toMutableList())).length
        check(len == Braced.LENGTH)
        check(((buf).sliceArray(len until buf.size)).all({ x -> x == 120u.toUByte() }))
    }

    @kotlin.test.Test
    public fun hyphenatedTooSmall() {
        kotlin.test.assertFails(block = fun() {
            Uuid.nil().hyphenated().encodeLower(MutableList(35) { 0u.toUByte() })
        })
    }

    @kotlin.test.Test
    public fun simpleTooSmall() {
        kotlin.test.assertFails(block = fun() {
            Uuid.nil().simple().encodeLower(MutableList(31) { 0u.toUByte() })
        })
    }

    @kotlin.test.Test
    public fun urnTooSmall() {
        kotlin.test.assertFails(block = fun() {
            Uuid.nil().urn().encodeLower(MutableList(44) { 0u.toUByte() })
        })
    }

    @kotlin.test.Test
    public fun bracedTooSmall() {
        kotlin.test.assertFails(block = fun() {
            Uuid.nil().braced().encodeLower(MutableList(37) { 0u.toUByte() })
        })
    }

    @kotlin.test.Test
    public fun hyphenatedToInner() {
        val hyphenated = Uuid.nil().hyphenated()
        check(Uuid.from(hyphenated) == Uuid.nil())
    }

    @kotlin.test.Test
    public fun simpleToInner() {
        val simple = Uuid.nil().simple()
        check(Uuid.from(simple) == Uuid.nil())
    }

    @kotlin.test.Test
    public fun urnToInner() {
        val urn = Uuid.nil().urn()
        check(Uuid.from(urn) == Uuid.nil())
    }

    @kotlin.test.Test
    public fun bracedToInner() {
        val braced = Uuid.nil().braced()
        check(Uuid.from(braced) == Uuid.nil())
    }
}
