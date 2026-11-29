// port-lint: source external/slog_support.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid.external

import io.github.kotlinmania.uuid.Error
import io.github.kotlinmania.uuid.NonNilUuid
import io.github.kotlinmania.uuid.Uuid
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Structured logging support for UUID.
 */
public object SlogSupport {
    public fun formatLogValue(uuid: Uuid): String = uuid.toString()

    public fun formatLogValue(nonNil: NonNilUuid): String = nonNil.toString()

    @HiddenFromObjC
    public fun emitLogValue(uuid: Uuid, out: StringBuilder): RustResult<Unit, Error> {
        out.append(uuid.toString())
        return RustResult.Ok(Unit)
    }

    @HiddenFromObjC
    public fun emitLogValue(nonNil: NonNilUuid, out: StringBuilder): RustResult<Unit, Error> {
        out.append(nonNil.toString())
        return RustResult.Ok(Unit)
    }
}
