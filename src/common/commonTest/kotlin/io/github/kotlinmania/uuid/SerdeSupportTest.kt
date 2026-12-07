// port-lint: tests external/serde_support.rs
package io.github.kotlinmania.uuid

import io.github.kotlinmania.serde.SerdeError
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.de.MapAccess
import io.github.kotlinmania.serdecore.de.SeqAccess
import io.github.kotlinmania.serdecore.de.SeqElement
import io.github.kotlinmania.serdecore.de.StringDeserialize
import io.github.kotlinmania.serdecore.de.Visitor
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer
import io.github.kotlinmania.serdetest.Token
import io.github.kotlinmania.serdetest.assertDeTokens
import io.github.kotlinmania.serdetest.assertDeTokensError
import io.github.kotlinmania.serdetest.assertSerTokens
import io.github.kotlinmania.serdetest.compact
import io.github.kotlinmania.serdetest.readable
import io.github.kotlinmania.uuid.external.SerdeSupport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun deserializeUuid(block: (Deserializer) -> SerdeResult<Uuid>): Deserialize<Uuid> =
    object : Deserialize<Uuid> {
        override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Uuid> = block(deserializer)
    }

class SerdeSupportTest {
    private data class UuidContainer(
        val u: Uuid,
    ) : Serialize {
        override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> {
            val s =
                serializer.serializeStruct("UuidContainer", 1).getOrNull()
                    ?: return SerdeResult.failure(SerdeError.custom("failed to serialize struct"))
            val fieldRes =
                s.serializeField(
                    "u",
                    object : Serialize {
                        override fun <Ok2> serialize(serializer: Serializer<Ok2>): SerdeResult<Ok2> =
                            SerdeSupport.Compact.serialize(u, serializer)
                    },
                )
            if (fieldRes.isFailure) return SerdeResult.failure(fieldRes.exceptionOrNull()!!)
            return s.end()
        }

        companion object : Deserialize<UuidContainer> {
            override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<UuidContainer> =
                deserializer.deserializeStruct(
                    "UuidContainer",
                    listOf("u"),
                    object : Visitor<UuidContainer> {
                        override fun expecting(): String = "struct UuidContainer"

                        override fun <A : MapAccess> visitMap(access: A): SerdeResult<UuidContainer> {
                            var u: Uuid? = null
                            while (true) {
                                val key = access.nextKey(StringDeserialize).getOrNull() ?: break
                                if (key == "u") {
                                    u =
                                        access
                                            .nextValue(
                                                deserializeUuid { SerdeSupport.Compact.deserialize(it) },
                                            ).getOrNull()
                                }
                            }
                            val uuid = u ?: return SerdeResult.failure(SerdeError.missingField("u"))
                            return SerdeResult.success(UuidContainer(uuid))
                        }
                    },
                )
        }
    }

    private data class SimpleStruct(
        val id: Uuid,
    ) : Serialize {
        override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
            serializer.serializeNewtypeStruct(
                "Struct",
                object : Serialize {
                    override fun <Ok2> serialize(serializer: Serializer<Ok2>): SerdeResult<Ok2> =
                        SerdeSupport.SimpleFormat.serialize(id, serializer)
                },
            )

        companion object : Deserialize<SimpleStruct> {
            override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<SimpleStruct> =
                deserializer.deserializeTupleStruct(
                    "Struct",
                    1,
                    object : Visitor<SimpleStruct> {
                        override fun expecting(): String = "tuple struct Struct"

                        override fun <A : SeqAccess> visitSeq(access: A): SerdeResult<SimpleStruct> {
                            val next =
                                access.nextElement(
                                    deserializeUuid { SerdeSupport.SimpleFormat.deserialize(it) },
                                )
                            if (next.isFailure) return SerdeResult.failure(next.exceptionOrNull()!!)
                            val uuid =
                                when (val seqElem = next.getOrNull()) {
                                    is SeqElement.Some -> seqElem.value
                                    else -> return SerdeResult.failure(SerdeError.invalidLength(0, this))
                                }
                            return SerdeResult.success(SimpleStruct(uuid))
                        }
                    },
                )
        }
    }

    private data class BracedStruct(
        val id: Uuid,
    ) : Serialize {
        override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
            serializer.serializeNewtypeStruct(
                "Struct",
                object : Serialize {
                    override fun <Ok2> serialize(serializer: Serializer<Ok2>): SerdeResult<Ok2> =
                        SerdeSupport.BracedFormat.serialize(id, serializer)
                },
            )

        companion object : Deserialize<BracedStruct> {
            override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<BracedStruct> =
                deserializer.deserializeTupleStruct(
                    "Struct",
                    1,
                    object : Visitor<BracedStruct> {
                        override fun expecting(): String = "tuple struct Struct"

                        override fun <A : SeqAccess> visitSeq(access: A): SerdeResult<BracedStruct> {
                            val next =
                                access.nextElement(
                                    deserializeUuid { SerdeSupport.BracedFormat.deserialize(it) },
                                )
                            if (next.isFailure) return SerdeResult.failure(next.exceptionOrNull()!!)
                            val uuid =
                                when (val seqElem = next.getOrNull()) {
                                    is SeqElement.Some -> seqElem.value
                                    else -> return SerdeResult.failure(SerdeError.invalidLength(0, this))
                                }
                            return SerdeResult.success(BracedStruct(uuid))
                        }
                    },
                )
        }
    }

    private data class UrnStruct(
        val id: Uuid,
    ) : Serialize {
        override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
            serializer.serializeNewtypeStruct(
                "Struct",
                object : Serialize {
                    override fun <Ok2> serialize(serializer: Serializer<Ok2>): SerdeResult<Ok2> =
                        SerdeSupport.UrnFormat.serialize(id, serializer)
                },
            )

        companion object : Deserialize<UrnStruct> {
            override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<UrnStruct> =
                deserializer.deserializeTupleStruct(
                    "Struct",
                    1,
                    object : Visitor<UrnStruct> {
                        override fun expecting(): String = "tuple struct Struct"

                        override fun <A : SeqAccess> visitSeq(access: A): SerdeResult<UrnStruct> {
                            val next =
                                access.nextElement(
                                    deserializeUuid { SerdeSupport.UrnFormat.deserialize(it) },
                                )
                            if (next.isFailure) return SerdeResult.failure(next.exceptionOrNull()!!)
                            val uuid =
                                when (val seqElem = next.getOrNull()) {
                                    is SeqElement.Some -> seqElem.value
                                    else -> return SerdeResult.failure(SerdeError.invalidLength(0, this))
                                }
                            return SerdeResult.success(UrnStruct(uuid))
                        }
                    },
                )
        }
    }

    @Test
    fun testSerializeCompact() {
        val uuidBytes = "F9168C5E-CEB2-4F".encodeToByteArray()
        val container = UuidContainer(Uuid.fromSlice(uuidBytes).getOrThrow())
        val tokens =
            mutableListOf<Token>(
                Token.Struct("UuidContainer", 1),
                Token.Str("u"),
                Token.Tuple(16),
            )
        for (b in uuidBytes) {
            tokens.add(Token.U8(b.toUByte()))
        }
        tokens.add(Token.TupleEnd)
        tokens.add(Token.StructEnd)

        assertSerTokens(container.compact(), tokens)
        assertDeTokens(container, UuidContainer.compact(), tokens)
    }

    @Test
    fun testSerializeAsSimple() {
        val u = SimpleStruct(Uuid.parseStr(HYPHENATED_UUID_STR))
        assertSerTokens(
            u,
            listOf(
                Token.NewtypeStruct("Struct"),
                Token.Str(SIMPLE_UUID_STR),
            ),
        )
    }

    @Test
    fun testDeFromSimple() {
        val s = SimpleStruct(Uuid.parseStr(HYPHENATED_UUID_STR))
        assertDeTokens(
            s,
            SimpleStruct,
            listOf(
                Token.TupleStruct("Struct", 1),
                Token.BorrowedStr(SIMPLE_UUID_STR),
                Token.TupleStructEnd,
            ),
        )
    }

    @Test
    fun testDeRejectHyphenatedSimple() {
        assertDeTokensError(
            SimpleStruct.readable(),
            listOf(
                Token.TupleStruct("Struct", 1),
                Token.BorrowedStr(HYPHENATED_UUID_STR),
                Token.TupleStructEnd,
            ),
            "UUID parsing failed: invalid group length in group 4: expected 12, found 12",
        )
    }

    @Test
    fun testSerializeAsBraced() {
        val u = BracedStruct(Uuid.parseStr(HYPHENATED_UUID_STR))
        assertSerTokens(
            u,
            listOf(
                Token.NewtypeStruct("Struct"),
                Token.Str(BRACED_UUID_STR),
            ),
        )
    }

    @Test
    fun testDeFromBraced() {
        val s = BracedStruct(Uuid.parseStr(HYPHENATED_UUID_STR))
        assertDeTokens(
            s,
            BracedStruct,
            listOf(
                Token.TupleStruct("Struct", 1),
                Token.BorrowedStr(BRACED_UUID_STR),
                Token.TupleStructEnd,
            ),
        )
    }

    @Test
    fun testDeRejectHyphenatedBraced() {
        assertDeTokensError(
            BracedStruct.readable(),
            listOf(
                Token.TupleStruct("Struct", 1),
                Token.BorrowedStr(HYPHENATED_UUID_STR),
                Token.TupleStructEnd,
            ),
            "UUID parsing failed: invalid group length in group 4: expected 12, found 12",
        )
    }

    @Test
    fun testSerializeAsUrn() {
        val u = UrnStruct(Uuid.parseStr(HYPHENATED_UUID_STR))
        assertSerTokens(
            u,
            listOf(
                Token.NewtypeStruct("Struct"),
                Token.Str(URN_UUID_STR),
            ),
        )
    }

    @Test
    fun testDeFromUrn() {
        val s = UrnStruct(Uuid.parseStr(HYPHENATED_UUID_STR))
        assertDeTokens(
            s,
            UrnStruct,
            listOf(
                Token.TupleStruct("Struct", 1),
                Token.BorrowedStr(URN_UUID_STR),
                Token.TupleStructEnd,
            ),
        )
    }

    @Test
    fun testDeRejectHyphenatedUrn() {
        assertDeTokensError(
            UrnStruct.readable(),
            listOf(
                Token.TupleStruct("Struct", 1),
                Token.BorrowedStr(HYPHENATED_UUID_STR),
                Token.TupleStructEnd,
            ),
            "UUID parsing failed: invalid group length in group 4: expected 12, found 12",
        )
    }

    @Test
    fun testSerializeReadableString() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val u = Uuid.parseStr(uuidStr)
        assertSerTokens(u.readable(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u, Uuid.readable(), listOf(Token.Str(uuidStr)))
    }

    @Test
    fun testDeserializeReadableCompact() {
        val uuidBytes = "F9168C5E-CEB2-4F".encodeToByteArray()
        val u = Uuid.fromSlice(uuidBytes).getOrThrow()
        val tokens = mutableListOf<Token>(Token.Tuple(16))
        for (b in uuidBytes) {
            tokens.add(Token.U8(b.toUByte()))
        }
        tokens.add(Token.TupleEnd)
        assertDeTokens(u, Uuid.readable(), tokens)
    }

    @Test
    fun testDeserializeReadableBytes() {
        val uuidBytes = "F9168C5E-CEB2-4F".encodeToByteArray()
        val u = Uuid.fromSlice(uuidBytes).getOrThrow()
        assertDeTokens(u, Uuid.readable(), listOf(Token.Bytes(uuidBytes)))
    }

    @Test
    fun testSerializeHyphenated() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val u = Uuid.parseStr(uuidStr)
        assertSerTokens(u.hyphenated(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u.hyphenated(), Hyphenated, listOf(Token.Str(uuidStr)))
    }

    @Test
    fun testSerializeSimple() {
        val uuidStr = "f9168c5eceb24faab6bf329bf39fa1e4"
        val u = Uuid.parseStr(uuidStr)
        assertSerTokens(u.simple(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u.simple(), Simple, listOf(Token.Str(uuidStr)))
    }

    @Test
    fun testSerializeUrn() {
        val uuidStr = "urn:uuid:f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val u = Uuid.parseStr(uuidStr)
        assertSerTokens(u.urn(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u.urn(), Urn, listOf(Token.Str(uuidStr)))
    }

    @Test
    fun testSerializeBraced() {
        val uuidStr = "{f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4}"
        val u = Uuid.parseStr(uuidStr)
        assertSerTokens(u.braced(), listOf(Token.Str(uuidStr)))
        assertDeTokens(u.braced(), Braced, listOf(Token.Str(uuidStr)))
    }

    @Test
    fun testSerializeNonHumanReadable() {
        val uuidBytes = "F9168C5E-CEB2-4F".encodeToByteArray()
        val u = Uuid.fromSlice(uuidBytes).getOrThrow()
        val expectedBytes =
            byteArrayOf(
                70,
                57,
                49,
                54,
                56,
                67,
                53,
                69,
                45,
                67,
                69,
                66,
                50,
                45,
                52,
                70,
            )
        assertSerTokens(u.compact(), listOf(Token.Bytes(expectedBytes)))
        assertDeTokens(u, Uuid.compact(), listOf(Token.Bytes(expectedBytes)))
    }

    @Test
    fun testDeFailure() {
        assertDeTokensError(
            Uuid.readable(),
            listOf(Token.Str("hello_world")),
            "UUID parsing failed: invalid character: expected an optional prefix of `urn:uuid:` followed by [0-9a-fA-F-], found `h` at 1",
        )

        assertDeTokensError(
            Uuid.compact(),
            listOf(Token.Bytes("hello_world".encodeToByteArray())),
            "UUID parsing failed: invalid length: expected 16 bytes, found 11",
        )
    }

    @Test
    fun testSerdeNonNilUuid() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val uuid = Uuid.parseStr(uuidStr)
        val nonNilUuid = NonNilUuid.tryFrom(uuid).getOrThrow()

        assertSerTokens(nonNilUuid.readable(), listOf(Token.Str(uuidStr)))
        assertDeTokens(nonNilUuid, NonNilUuid.readable(), listOf(Token.Str(uuidStr)))
    }

    @Test
    fun testCompactByteRangeValidation() {
        assertDeTokensError(
            deserializeUuid { SerdeSupport.Compact.deserialize(it) },
            listOf(Token.Tuple(16), Token.I8(-1)),
            "invalid value: integer `-1`, expected u8",
        )
        assertDeTokensError(
            deserializeUuid { SerdeSupport.Compact.deserialize(it) },
            listOf(Token.Tuple(16), Token.I32(256)),
            "invalid value: integer `256`, expected u8",
        )
        assertDeTokensError(
            Uuid.readable(),
            listOf(Token.Seq(16), Token.I32(300)),
            "invalid value: integer `300`, expected u8",
        )
    }

    @Test
    fun testCompactSerializePropagatesTupleError() {
        val failingSerializer =
            object : Serializer<Unit> {
                override fun isHumanReadable(): Boolean = false

                override fun serializeBool(v: Boolean): SerdeResult<Unit> = error("unused")

                override fun serializeI8(v: Byte): SerdeResult<Unit> = error("unused")

                override fun serializeI16(v: Short): SerdeResult<Unit> = error("unused")

                override fun serializeI32(v: Int): SerdeResult<Unit> = error("unused")

                override fun serializeI64(v: Long): SerdeResult<Unit> = error("unused")

                override fun serializeU8(v: UByte): SerdeResult<Unit> = error("unused")

                override fun serializeU16(v: UShort): SerdeResult<Unit> = error("unused")

                override fun serializeU32(v: UInt): SerdeResult<Unit> = error("unused")

                override fun serializeU64(v: ULong): SerdeResult<Unit> = error("unused")

                override fun serializeF32(v: Float): SerdeResult<Unit> = error("unused")

                override fun serializeF64(v: Double): SerdeResult<Unit> = error("unused")

                override fun serializeChar(v: Char): SerdeResult<Unit> = error("unused")

                override fun serializeStr(v: String): SerdeResult<Unit> = error("unused")

                override fun serializeBytes(v: ByteArray): SerdeResult<Unit> = error("unused")

                override fun serializeNone(): SerdeResult<Unit> = error("unused")

                override fun <T : Serialize> serializeSome(value: T): SerdeResult<Unit> = error("unused")

                override fun serializeUnit(): SerdeResult<Unit> = error("unused")

                override fun serializeUnitStruct(name: String): SerdeResult<Unit> = error("unused")

                override fun serializeUnitVariant(name: String, variantIndex: UInt, variant: String): SerdeResult<Unit> =
                    error("unused")

                override fun <T : Serialize> serializeNewtypeStruct(name: String, value: T): SerdeResult<Unit> =
                    error("unused")

                override fun <T : Serialize> serializeNewtypeVariant(
                    name: String,
                    variantIndex: UInt,
                    variant: String,
                    value: T,
                ): SerdeResult<Unit> = error("unused")

                override fun serializeSeq(len: Int?): SerdeResult<io.github.kotlinmania.serdecore.ser.SerializeSeq<Unit>> =
                    error("unused")

                override fun serializeTuple(len: Int): SerdeResult<io.github.kotlinmania.serdecore.ser.SerializeTuple<Unit>> =
                    SerdeResult.failure(SerdeError.custom("upstream tuple failure"))

                override fun serializeTupleStruct(
                    name: String,
                    len: Int,
                ): SerdeResult<io.github.kotlinmania.serdecore.ser.SerializeTupleStruct<Unit>> = error("unused")

                override fun serializeTupleVariant(
                    name: String,
                    variantIndex: UInt,
                    variant: String,
                    len: Int,
                ): SerdeResult<io.github.kotlinmania.serdecore.ser.SerializeTupleVariant<Unit>> = error("unused")

                override fun serializeMap(len: Int?): SerdeResult<io.github.kotlinmania.serdecore.ser.SerializeMap<Unit>> =
                    error("unused")

                override fun serializeStruct(
                    name: String,
                    len: Int,
                ): SerdeResult<io.github.kotlinmania.serdecore.ser.SerializeStruct<Unit>> = error("unused")

                override fun serializeStructVariant(
                    name: String,
                    variantIndex: UInt,
                    variant: String,
                    len: Int,
                ): SerdeResult<io.github.kotlinmania.serdecore.ser.SerializeStructVariant<Unit>> = error("unused")
            }

        val res = SerdeSupport.Compact.serialize(Uuid.nil(), failingSerializer)
        assertTrue(res.isFailure)
        assertEquals("upstream tuple failure", res.exceptionOrNull()?.message)
    }

    companion object {
        private const val HYPHENATED_UUID_STR = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        private const val SIMPLE_UUID_STR = "f9168c5eceb24faab6bf329bf39fa1e4"
        private const val BRACED_UUID_STR = "{f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4}"
        private const val URN_UUID_STR = "urn:uuid:f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
    }
}
