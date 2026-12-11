// port-lint: source external/serde_support.rs
package io.github.kotlinmania.uuid.external.serdesupport.braced

import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.serdecore.Deserialize
import io.github.kotlinmania.serdecore.Deserializer
import io.github.kotlinmania.serdecore.Serialize
import io.github.kotlinmania.serdecore.Serializer
import io.github.kotlinmania.serdecore.de
import io.github.kotlinmania.serdecore.de.Error
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.fmt.Braced
import io.github.kotlinmania.uuid.fmt.asBraced
import io.github.kotlinmania.uuid.fmt.fromUuid

// Serialize from a [Uuid] as a `uuid.fmt.Braced`
//
// [Uuid]: ../../struct.Uuid.html
//
// ## Example
//
// ```kotlin
// import uuid.Uuid
//
// open class StructA(
//     // This will change both serailization and deserialization
//     @serde(with = "uuid.serde.braced")
//     public var id: Uuid,
// )
// open class StructB(
//     // This will be serialized as uuid.fmt.Urn and deserialize from all valid formats
//     @serde(serializeWith = "uuid.serde.braced.serialize")
//     public var id: Uuid,
// )
// ```

/**
 * Serialize from a [Uuid] as a `uuid.fmt.Braced`
 *
 * [Uuid]: ../../struct.Uuid.html
 *
 * # Example
 *
 * ```kotlin
 * import uuid.Uuid
 *
 * open class Struct(
 *     // This will be serialize as uuid.fmt.Braced
 *     @serde(serializeWith = "uuid.serde.braced.serialize")
 *     public var id: Uuid,
 * )
 * ```
 */
public fun <S> serialize(u: Uuid, serializer: S): Result<Ok, Error> where S : Serializer = Serialize.serialize(u.asBraced(), serializer)

/**
 * Deserialize a braced Uuid string as a [Uuid]
 *
 * [Uuid]: ../../struct.Uuid.html
 */
public fun <D> deserialize(deserializer: D): Result<Uuid, Error> where D : Deserializer {
    return Result.Ok<Uuid, Error>(fromUuid((when (val tryResult = Braced.deserialize(deserializer)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Uuid, Error>(tryResult.errValue()) })))
}
