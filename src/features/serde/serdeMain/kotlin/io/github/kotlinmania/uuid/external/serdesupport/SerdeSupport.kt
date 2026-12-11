// port-lint: source external/serde_support.rs
package io.github.kotlinmania.uuid.external.serdesupport

import io.github.kotlinmania.rustlang.core.fmt.Formatter
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.serdecore.Deserialize
import io.github.kotlinmania.serdecore.Deserializer
import io.github.kotlinmania.serdecore.Serialize
import io.github.kotlinmania.serdecore.Serializer
import io.github.kotlinmania.serdecore.de
import io.github.kotlinmania.serdecore.de.Error
import io.github.kotlinmania.serdecore.de.SeqAccess
import io.github.kotlinmania.serdecore.de.Unexpected
import io.github.kotlinmania.uuid.Bytes
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.fromBytes
import io.github.kotlinmania.uuid.builder.fromSlice
import io.github.kotlinmania.uuid.fmt.Braced
import io.github.kotlinmania.uuid.fmt.Hyphenated
import io.github.kotlinmania.uuid.fmt.Simple
import io.github.kotlinmania.uuid.fmt.Urn
import io.github.kotlinmania.uuid.fmt.hyphenated
import io.github.kotlinmania.uuid.nonnil.NonNilUuid

public fun <S : Serializer> Uuid.serialize(serializer: S): Result<Ok, Error> =
    if (serializer.isHumanReadable()) {
        serializer.serializeStr(this.hyphenated().encodeLower(Uuid.encodeBuffer().toMutableList()))
    } else {
        serializer.serializeBytes(this.asBytes())
    }

public fun <S> NonNilUuid.serialize(serializer: S): Result<Ok, Error> where S : Serializer = Uuid.from(this).serialize(serializer)

public fun <S : Serializer> Hyphenated.serialize(serializer: S): Result<Ok, Error> = serializer.serializeStr(this.encodeLower(Uuid.encodeBuffer().toMutableList()))

public fun <S : Serializer> Simple.serialize(serializer: S): Result<Ok, Error> = serializer.serializeStr(this.encodeLower(Uuid.encodeBuffer().toMutableList()))

public fun <S : Serializer> Urn.serialize(serializer: S): Result<Ok, Error> = serializer.serializeStr(this.encodeLower(Uuid.encodeBuffer().toMutableList()))

public fun <S : Serializer> Braced.serialize(serializer: S): Result<Ok, Error> = serializer.serializeStr(this.encodeLower(Uuid.encodeBuffer().toMutableList()))

public open class UuidReadableVisitor<T>(
    internal var expecting: String,
    public var marker: PhantomData<T>,
) {
    public companion object
}

public fun <T : UuidDeserialize<T>> UuidReadableVisitor<T>.expecting(formatter: Formatter): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
    run {
        formatter.writeStr(this.expecting)
        Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
    }

public fun <T : UuidDeserialize<T>, E : Error> UuidReadableVisitor<T>.visitStr(value: String, fromStrTFn: (String) -> Result<T, Error>): Result<T, E> = fromStrTFn(value).mapErr(::deError)

public fun <T : UuidDeserialize<T>, E : Error> UuidReadableVisitor<T>.visitBytes(value: List<UByte>, fromSliceTFn: (List<UByte>) -> Result<T, Error>): Result<T, E> = fromSliceTFn(value).mapErr(::deError)

public fun <T : UuidDeserialize<T>, A> UuidReadableVisitor<T>.visitSeq(seq: A, fromBytesTFn: (Bytes) -> Result<T, Error>): Result<T, Error> where A : SeqAccess {
    val bytes =
        listOf(when (val matchVal = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(0, this))
            }
            else -> {
                val e = matchVal
                e
            }
        }, when (val matchVal1 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(1, this))
            }
            else -> {
                val e1 = matchVal1
                e1
            }
        }, when (val matchVal2 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(2, this))
            }
            else -> {
                val e2 = matchVal2
                e2
            }
        }, when (val matchVal3 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(3, this))
            }
            else -> {
                val e3 = matchVal3
                e3
            }
        }, when (val matchVal4 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(4, this))
            }
            else -> {
                val e4 = matchVal4
                e4
            }
        }, when (val matchVal5 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(5, this))
            }
            else -> {
                val e5 = matchVal5
                e5
            }
        }, when (val matchVal6 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(6, this))
            }
            else -> {
                val e6 = matchVal6
                e6
            }
        }, when (val matchVal7 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(7, this))
            }
            else -> {
                val e7 = matchVal7
                e7
            }
        }, when (val matchVal8 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(8, this))
            }
            else -> {
                val e8 = matchVal8
                e8
            }
        }, when (val matchVal9 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(9, this))
            }
            else -> {
                val e9 = matchVal9
                e9
            }
        }, when (val matchVal10 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(10, this))
            }
            else -> {
                val e10 = matchVal10
                e10
            }
        }, when (val matchVal11 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(11, this))
            }
            else -> {
                val e11 = matchVal11
                e11
            }
        }, when (val matchVal12 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(12, this))
            }
            else -> {
                val e12 = matchVal12
                e12
            }
        }, when (val matchVal13 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(13, this))
            }
            else -> {
                val e13 = matchVal13
                e13
            }
        }, when (val matchVal14 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(14, this))
            }
            else -> {
                val e14 = matchVal14
                e14
            }
        }, when (val matchVal15 = when (val tryResult = seq.nextElement()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<T, Error>(tryResult.errValue()) }) {
            null -> {
                return Result.Err<T, Error>(A.Error.invalidLength(15, this))
            }
            else -> {
                val e15 = matchVal15
                e15
            }
        })
    return fromBytesTFn(bytes).mapErr(::deError)
}

public open class UuidBytesVisitor<T>(
    public var marker: PhantomData<T>,
) {
    public companion object
}

public fun <T : UuidDeserialize<T>> UuidBytesVisitor<T>.expecting(formatter: Formatter): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = formatter.writeStr("a 16 byte array")

public fun <T : UuidDeserialize<T>, E : Error> UuidBytesVisitor<T>.visitBytes(value: List<UByte>, fromSliceTFn: (List<UByte>) -> Result<T, Error>): Result<T, E> = fromSliceTFn(value).mapErr(::deError)

internal fun <E : Error> deError(e: Error, customEFn: (String) -> E): E = customEFn("UUID parsing failed: $e")

public interface UuidDeserialize<T> {
    public fun fromStr(formatted: String): Result<T, Error>

    public fun fromSlice(bytes: List<UByte>): Result<T, Error>

    public fun fromBytes(bytes: Bytes): Result<T, Error>
}

public fun uuidDeserializeFromStrUuid(formatted: String): Result<Uuid, Error> = Uuid.fromStr(formatted)

public fun uuidDeserializeFromSliceUuid(bytes: List<UByte>): Result<Uuid, Error> = Uuid.fromSlice(bytes)

public fun uuidDeserializeFromBytesUuid(bytes: Bytes): Result<Uuid, Error> = Result.Ok<Uuid, Error>(Uuid.fromBytes(bytes))

public fun <D : Deserializer> deserializeUuid(deserializer: D): Result<Uuid, Error> =
    if (deserializer.isHumanReadable()) {
        deserializer.deserializeStr(UuidReadableVisitor(expecting = "a formatted UUID string", marker = PhantomData()))
    } else {
        deserializer.deserializeBytes(UuidBytesVisitor(marker = PhantomData()))
    }

public fun uuidDeserializeFromStrBraced(formatted: String): Result<Braced, Error> = Braced.fromStr(formatted)

public fun uuidDeserializeFromSliceBraced(bytes: List<UByte>): Result<Braced, Error> {
    return Result.Ok<Braced, Error>(Braced.from((when (val tryResult = Uuid.fromSlice(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Braced, Error>(tryResult.errValue()) })))
}

public fun uuidDeserializeFromBytesBraced(bytes: Bytes): Result<Braced, Error> = Result.Ok<Braced, Error>(Uuid.fromBytes(bytes).into())

public fun <D : Deserializer> deserializeBraced(deserializer: D): Result<Braced, Error> = deserializer.deserializeStr(UuidReadableVisitor(expecting = "a UUID string in the braced format", marker = PhantomData()))

public fun uuidDeserializeFromStrHyphenated(formatted: String): Result<Hyphenated, Error> = Hyphenated.fromStr(formatted)

public fun uuidDeserializeFromSliceHyphenated(bytes: List<UByte>): Result<Hyphenated, Error> {
    return Result.Ok<Hyphenated, Error>(Hyphenated.from((when (val tryResult = Uuid.fromSlice(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Hyphenated, Error>(tryResult.errValue()) })))
}

public fun uuidDeserializeFromBytesHyphenated(bytes: Bytes): Result<Hyphenated, Error> = Result.Ok<Hyphenated, Error>(Uuid.fromBytes(bytes).into())

public fun <D : Deserializer> deserializeHyphenated(deserializer: D): Result<Hyphenated, Error> = deserializer.deserializeStr(UuidReadableVisitor(expecting = "a UUID string in the hyphenated format", marker = PhantomData()))

public fun uuidDeserializeFromStrSimple(formatted: String): Result<Simple, Error> = Simple.fromStr(formatted)

public fun uuidDeserializeFromSliceSimple(bytes: List<UByte>): Result<Simple, Error> {
    return Result.Ok<Simple, Error>(Simple.from((when (val tryResult = Uuid.fromSlice(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Simple, Error>(tryResult.errValue()) })))
}

public fun uuidDeserializeFromBytesSimple(bytes: Bytes): Result<Simple, Error> = Result.Ok<Simple, Error>(Uuid.fromBytes(bytes).into())

public fun <D : Deserializer> deserializeSimple(deserializer: D): Result<Simple, Error> = deserializer.deserializeStr(UuidReadableVisitor(expecting = "a UUID string in the simple format", marker = PhantomData()))

public fun uuidDeserializeFromStrUrn(formatted: String): Result<Urn, Error> = Urn.fromStr(formatted)

public fun uuidDeserializeFromSliceUrn(bytes: List<UByte>): Result<Urn, Error> {
    return Result.Ok<Urn, Error>(Urn.from((when (val tryResult = Uuid.fromSlice(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Urn, Error>(tryResult.errValue()) })))
}

public fun uuidDeserializeFromBytesUrn(bytes: Bytes): Result<Urn, Error> = Result.Ok<Urn, Error>(Uuid.fromBytes(bytes).into())

public fun <D : Deserializer> deserializeUrn(deserializer: D): Result<Urn, Error> = deserializer.deserializeStr(UuidReadableVisitor(expecting = "a UUID string in the URN format", marker = PhantomData()))

public fun <D> deserializeNonNilUuid(deserializer: D): Result<NonNilUuid, Error> where D : Deserializer {
    val uuid = when (val tryResult = Uuid.deserialize(deserializer)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<NonNilUuid, Error>(tryResult.errValue()) }
    return NonNilUuid.tryFrom(uuid).mapErr({
        Error.invalidValue(Unexpected.Other("nil UUID"), "a non-nil UUID")
    })
}
