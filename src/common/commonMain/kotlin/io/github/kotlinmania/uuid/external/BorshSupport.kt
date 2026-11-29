// port-lint: source external/borsh_support.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid.external

import io.github.kotlinmania.uuid.Error
import io.github.kotlinmania.uuid.Uuid
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Borsh binary serialization support for UUID.
 */
public object BorshSupport {
    public fun toBytes(uuid: Uuid): ByteArray = uuid.asBytes()

    public fun fromBytes(bytes: ByteArray): Uuid = Uuid.fromBytes(bytes)

    @HiddenFromObjC
    public fun tryFromBytes(bytes: ByteArray): RustResult<Uuid, Error> =
        Uuid.fromSliceRust(bytes)
}
