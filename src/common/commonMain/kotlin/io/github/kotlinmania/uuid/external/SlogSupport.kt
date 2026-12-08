// port-lint: source external/slog_support.rs

package io.github.kotlinmania.uuid.external

import io.github.kotlinmania.uuid.Error
import io.github.kotlinmania.uuid.NonNilUuid
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Structured logging support for UUID.
 */
public object SlogSupport {
    public fun formatLogValue(uuid: Uuid): String = uuid.toString()

    public fun formatLogValue(nonNil: NonNilUuid): String = nonNil.toString()

    public fun emitLogValue(uuid: Uuid, out: StringBuilder): RustResult<Unit, Error> {
        out.append(uuid.toString())
        return RustResult.Ok(Unit)
    }

    public fun emitLogValue(nonNil: NonNilUuid, out: StringBuilder): RustResult<Unit, Error> {
        out.append(nonNil.toString())
        return RustResult.Ok(Unit)
    }
}
