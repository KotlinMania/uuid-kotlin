// port-lint: source external/arbitrary_support.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid.external

import io.github.kotlinmania.uuid.Builder
import io.github.kotlinmania.uuid.Error
import io.github.kotlinmania.uuid.ErrorKind
import io.github.kotlinmania.uuid.NonNilUuid
import io.github.kotlinmania.uuid.Uuid
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Arbitrary data generation support for UUID types.
 */
public object ArbitrarySupport {
    public fun arbitraryUuid(bytes: ByteArray): Uuid {
        require(bytes.size >= 16) { "Not enough data" }
        return Builder.fromRandomBytes(bytes.copyOfRange(0, 16)).intoUuid()
    }

    @HiddenFromObjC
    public fun tryArbitraryUuid(bytes: ByteArray): RustResult<Uuid, Error> =
        if (bytes.size >= 16) {
            RustResult.Ok(Builder.fromRandomBytes(bytes.copyOfRange(0, 16)).intoUuid())
        } else {
            RustResult.Err(Error(ErrorKind.ParseByteLength(bytes.size)))
        }

    public fun arbitraryNonNilUuid(bytes: ByteArray): NonNilUuid? {
        val uuid = arbitraryUuid(bytes)
        return NonNilUuid.new(uuid)
    }

    @HiddenFromObjC
    public fun tryArbitraryNonNilUuid(bytes: ByteArray): RustResult<NonNilUuid, Error> =
        when (val res = tryArbitraryUuid(bytes)) {
            is RustResult.Ok -> NonNilUuid.tryFromRust(res.okValue())
            is RustResult.Err -> RustResult.Err(res.errValue())
        }
}
