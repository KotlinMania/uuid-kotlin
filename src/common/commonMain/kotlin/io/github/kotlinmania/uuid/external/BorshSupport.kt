// port-lint: source external/borsh_support.rs

package io.github.kotlinmania.uuid.external

import io.github.kotlinmania.uuid.Error
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Borsh binary serialization support for UUID.
 */
public object BorshSupport {
    public fun toBytes(uuid: Uuid): ByteArray = uuid.asBytes()

    public fun fromBytes(bytes: ByteArray): Uuid = Uuid.fromBytes(bytes)

    public fun tryFromBytes(bytes: ByteArray): RustResult<Uuid, Error> =
        Uuid.fromSliceRust(bytes)
}
