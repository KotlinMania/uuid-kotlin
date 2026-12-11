// port-lint: source external/serde_support.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.external.serdesupport.compact

import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.serdecore.Deserialize
import io.github.kotlinmania.serdecore.Deserializer
import io.github.kotlinmania.serdecore.Serialize
import io.github.kotlinmania.serdecore.Serializer
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.fromBytes

// Serialize a [Uuid] as a `[UByte; 16]`.
//
// [Uuid]: ../../struct.Uuid.html

/**
 * Serialize from a [Uuid] as a `[UByte; 16]`
 *
 * [Uuid]: ../../struct.Uuid.html
 */
public fun <S> serialize(u: Uuid, serializer: S): Result<Ok, Error> where S : Serializer = Serialize.serialize(u.asBytes(), serializer)

/**
 * Deserialize a `[UByte; 16]` as a [Uuid]
 *
 * [Uuid]: ../../struct.Uuid.html
 */
public fun <D> deserialize(deserializer: D): Result<Uuid, Error> where D : Deserializer {
    val bytes: UByteArray = when (val tryResult = Deserialize.deserialize(deserializer)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Uuid, Error>(tryResult.errValue()) }
    return Result.Ok<Uuid, Error>(Uuid.fromBytes(bytes))
}
