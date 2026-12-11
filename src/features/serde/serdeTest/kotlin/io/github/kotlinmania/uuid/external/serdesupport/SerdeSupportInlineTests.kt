// port-lint: tests external/serde_support.rs
package io.github.kotlinmania.uuid.external.serdesupport

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.serdecore.de
import io.github.kotlinmania.serderive.*
import io.github.kotlinmania.serdetest.Compact
import io.github.kotlinmania.serdetest.Configure
import io.github.kotlinmania.serdetest.Readable
import io.github.kotlinmania.serdetest.Token
import io.github.kotlinmania.serdetest.assertDeTokens
import io.github.kotlinmania.serdetest.assertDeTokensError
import io.github.kotlinmania.serdetest.assertSerTokens
import io.github.kotlinmania.serdetest.assertTokens
import io.github.kotlinmania.uuid.Bytes
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.fromSlice
import io.github.kotlinmania.uuid.error.Error
import io.github.kotlinmania.uuid.fmt.braced
import io.github.kotlinmania.uuid.fmt.hyphenated
import io.github.kotlinmania.uuid.fmt.simple
import io.github.kotlinmania.uuid.fmt.urn
import io.github.kotlinmania.uuid.nonnil.NonNilUuid
import io.github.kotlinmania.uuid.parser.parseStr

public class SerdeSupportCompactInlineTests {
    @kotlin.test.Test
    public fun testSerializeCompact() {
        TestSerializeCompactScope.run()
    }
}

public val HYPHENATED_UUID_STR: String = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"

public val SIMPLE_UUID_STR: String = "f9168c5eceb24faab6bf329bf39fa1e4"

public class SerdeSupportSimpleInlineTests {
    @kotlin.test.Test
    public fun testSerializeAsSimple() {
        TestSerializeAsSimpleScope.run()
    }

    @kotlin.test.Test
    public fun testDeFromSimple() {
        TestDeFromSimpleScope.run()
    }

    @kotlin.test.Test
    public fun testDeRejectHypenated() {
        TestDeRejectHypenatedScope.run()
    }
}

public val HYPHENATED_UUID_STR1: String = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"

public val BRACED_UUID_STR: String = "{f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4}"

public class SerdeSupportBracedInlineTests {
    @kotlin.test.Test
    public fun testSerializeAsBraced() {
        TestSerializeAsBracedScope.run()
    }

    @kotlin.test.Test
    public fun testDeFromBraced() {
        TestDeFromBracedScope.run()
    }

    @kotlin.test.Test
    public fun testDeRejectHypenated() {
        TestDeRejectHypenatedScope2.run()
    }
}

public val HYPHENATED_UUID_STR2: String = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"

public val URN_UUID_STR: String = "urn:uuid:f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"

public class SerdeSupportUrnInlineTests {
    @kotlin.test.Test
    public fun testSerializeAsUrn() {
        TestSerializeAsUrnScope.run()
    }

    @kotlin.test.Test
    public fun testDeFromUrn() {
        TestDeFromUrnScope.run()
    }

    @kotlin.test.Test
    public fun testDeRejectHypenated() {
        TestDeRejectHypenatedScope3.run()
    }
}

public class SerdeSupportSerdeTestsInlineTests {
    @kotlin.test.Test
    public fun testSerializeReadableString() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val u = Uuid.parseStr(uuidStr).unwrap()
        assertTokens(u.readable(), listOf(Token.Str(uuidStr)))
    }

    @kotlin.test.Test
    public fun testDeserializeReadableCompact() {
        val uuidBytes = "F9168C5E-CEB2-4F".encodeToByteArray()
        val u = Uuid.fromSlice(uuidBytes).unwrap()
        assertDeTokens(u.readable(), listOf(
            Token.Tuple(len = 16),
            Token.U8(uuidBytes[0]),
            Token.U8(uuidBytes[1]),
            Token.U8(uuidBytes[2]),
            Token.U8(uuidBytes[3]),
            Token.U8(uuidBytes[4]),
            Token.U8(uuidBytes[5]),
            Token.U8(uuidBytes[6]),
            Token.U8(uuidBytes[7]),
            Token.U8(uuidBytes[8]),
            Token.U8(uuidBytes[9]),
            Token.U8(uuidBytes[10]),
            Token.U8(uuidBytes[11]),
            Token.U8(uuidBytes[12]),
            Token.U8(uuidBytes[13]),
            Token.U8(uuidBytes[14]),
            Token.U8(uuidBytes[15]),
            Token.TupleEnd,
        ))
    }

    @kotlin.test.Test
    public fun testDeserializeReadableBytes() {
        val uuidBytes = "F9168C5E-CEB2-4F".encodeToByteArray()
        val u = Uuid.fromSlice(uuidBytes).unwrap()
        assertDeTokens(u.readable(), listOf(Token.Bytes(uuidBytes)))
    }

    @kotlin.test.Test
    public fun testSerializeHyphenated() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val u = Uuid.parseStr(uuidStr).unwrap()
        assertSerTokens(u.hyphenated(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u.hyphenated(), listOf(Token.Str(uuidStr)))
    }

    @kotlin.test.Test
    public fun testSerializeSimple() {
        val uuidStr = "f9168c5eceb24faab6bf329bf39fa1e4"
        val u = Uuid.parseStr(uuidStr).unwrap()
        assertSerTokens(u.simple(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u.simple(), listOf(Token.Str(uuidStr)))
    }

    @kotlin.test.Test
    public fun testSerializeUrn() {
        val uuidStr = "urn:uuid:f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val u = Uuid.parseStr(uuidStr).unwrap()
        assertSerTokens(u.urn(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u.urn(), listOf(Token.Str(uuidStr)))
    }

    @kotlin.test.Test
    public fun testSerializeBraced() {
        val uuidStr = "{f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4}"
        val u = Uuid.parseStr(uuidStr).unwrap()
        assertSerTokens(u.braced(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u.braced(), listOf(Token.Str(uuidStr)))
    }

    @kotlin.test.Test
    public fun testSerializeNonHumanReadable() {
        val uuidBytes = "F9168C5E-CEB2-4F".encodeToByteArray()
        val u = Uuid.fromSlice(uuidBytes).unwrap()
        assertTokens(u.compact(), listOf(Token.Bytes(listOf(70, 57, 49, 54, 56, 67, 53, 69, 45, 67, 69, 66, 50, 45, 52, 70))))
    }

    @kotlin.test.Test
    public fun testDeFailure() {
        assertDeTokensError<Readable<Uuid>>(listOf(Token.Str("hello_world")), "UUID parsing failed: invalid character: expected an optional prefix of `urn:uuid:` followed by [0-9a-fA-F-], found `h` at 1")
        assertDeTokensError<Compact<Uuid>>(listOf(Token.Bytes("hello_world".encodeToByteArray())), "UUID parsing failed: invalid length: expected 16 bytes, found 11")
    }

    @kotlin.test.Test
    public fun testSerdeNonNilUuid() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val uuid = Uuid.parseStr(uuidStr).unwrap()
        val nonNilUuid = NonNilUuid.tryFrom(uuid).unwrap()
        assertSerTokens(nonNilUuid.readable(), listOf(Token.Str(uuidStr)))
        assertDeTokens(nonNilUuid.readable(), listOf(Token.Str(uuidStr)))
    }
}

private object TestSerializeCompactScope {
    public open class UuidContainer(
        public var u: Uuid,
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is UuidContainer) return false
            if (this.u != other.u) return false
            return true
        }

        override fun hashCode(): Int = this.u.hashCode()

        override fun toString(): String = "UuidContainer(u=$u)"

        public companion object
    }

    internal fun run() {
        val uuidBytes = "F9168C5E-CEB2-4F".encodeToByteArray()
        val container = UuidContainer(u = Uuid.fromSlice(uuidBytes).unwrap())
        // more complex because of the struct wrapping the actual UUID
        // serialization
        assertTokens(container.compact(), listOf(
            Token.Struct(name = "UuidContainer", len = 1),
            Token.Str("u"),
            Token.Tuple(len = 16),
            Token.U8(uuidBytes[0]),
            Token.U8(uuidBytes[1]),
            Token.U8(uuidBytes[2]),
            Token.U8(uuidBytes[3]),
            Token.U8(uuidBytes[4]),
            Token.U8(uuidBytes[5]),
            Token.U8(uuidBytes[6]),
            Token.U8(uuidBytes[7]),
            Token.U8(uuidBytes[8]),
            Token.U8(uuidBytes[9]),
            Token.U8(uuidBytes[10]),
            Token.U8(uuidBytes[11]),
            Token.U8(uuidBytes[12]),
            Token.U8(uuidBytes[13]),
            Token.U8(uuidBytes[14]),
            Token.U8(uuidBytes[15]),
            Token.TupleEnd,
            Token.StructEnd,
        ))
    }
}

private object TestSerializeAsSimpleScope {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        public companion object
    }

    internal fun run() {
        val u = Struct(Uuid.parseStr(HYPHENATED_UUID_STR).unwrap())
        assertSerTokens(u, listOf(Token.NewtypeStruct(name = "Struct"), Token.Str(SIMPLE_UUID_STR)))
    }
}

private object TestDeFromSimpleScope {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Struct) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        override fun toString(): String = "Struct(value=$value)"

        public companion object
    }

    internal fun run() {
        val s = Struct(Uuid.fromStr(HYPHENATED_UUID_STR).unwrap())
        assertDeTokens<Struct>(s, listOf(Token.TupleStruct(name = "Struct", len = 1), Token.BorrowedStr(SIMPLE_UUID_STR), Token.TupleStructEnd))
    }
}

private object TestDeRejectHypenatedScope {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Struct) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        override fun toString(): String = "Struct(value=$value)"

        public companion object
    }

    internal fun run() {
        assertDeTokensError<Readable<Struct>>(listOf(Token.TupleStruct(name = "Struct", len = 1), Token.BorrowedStr(HYPHENATED_UUID_STR), Token.TupleStructEnd), RustAllocString.from((io.github.kotlinmania.serdecore.de.value.Error.custom("UUID parsing failed: invalid group length in group 4: expected 12, found 12")).toString()))
    }
}

private object TestSerializeAsBracedScope {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        public companion object
    }

    internal fun run() {
        val u = Struct(Uuid.parseStr(HYPHENATED_UUID_STR).unwrap())
        assertSerTokens(u, listOf(Token.NewtypeStruct(name = "Struct"), Token.Str(BRACED_UUID_STR)))
    }
}

private object TestDeFromBracedScope {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Struct) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        override fun toString(): String = "Struct(value=$value)"

        public companion object
    }

    internal fun run() {
        val s = Struct(Uuid.fromStr(HYPHENATED_UUID_STR).unwrap())
        assertDeTokens<Struct>(s, listOf(Token.TupleStruct(name = "Struct", len = 1), Token.BorrowedStr(BRACED_UUID_STR), Token.TupleStructEnd))
    }
}

private object TestDeRejectHypenatedScope2 {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Struct) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        override fun toString(): String = "Struct(value=$value)"

        public companion object
    }

    internal fun run() {
        assertDeTokensError<Readable<Struct>>(listOf(Token.TupleStruct(name = "Struct", len = 1), Token.BorrowedStr(HYPHENATED_UUID_STR), Token.TupleStructEnd), RustAllocString.from((io.github.kotlinmania.serdecore.de.value.Error.custom("UUID parsing failed: invalid group length in group 4: expected 12, found 12")).toString()))
    }
}

private object TestSerializeAsUrnScope {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        public companion object
    }

    internal fun run() {
        val u = Struct(Uuid.parseStr(HYPHENATED_UUID_STR).unwrap())
        assertSerTokens(u, listOf(Token.NewtypeStruct(name = "Struct"), Token.Str(URN_UUID_STR)))
    }
}

private object TestDeFromUrnScope {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Struct) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        override fun toString(): String = "Struct(value=$value)"

        public companion object
    }

    internal fun run() {
        val s = Struct(Uuid.fromStr(HYPHENATED_UUID_STR).unwrap())
        assertDeTokens<Struct>(s, listOf(Token.TupleStruct(name = "Struct", len = 1), Token.BorrowedStr(URN_UUID_STR), Token.TupleStructEnd))
    }
}

private object TestDeRejectHypenatedScope3 {
    public open class Struct(
        public var value: Uuid,
    ) {
        public var field0: Uuid
            get() = value
            set(v) {
                value = v
            }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Struct) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        override fun toString(): String = "Struct(value=$value)"

        public companion object
    }

    internal fun run() {
        assertDeTokensError<Readable<Struct>>(listOf(Token.TupleStruct(name = "Struct", len = 1), Token.BorrowedStr(HYPHENATED_UUID_STR), Token.TupleStructEnd), RustAllocString.from((io.github.kotlinmania.serdecore.de.value.Error.custom("UUID parsing failed: invalid group length in group 4: expected 12, found 12")).toString()))
    }
}
