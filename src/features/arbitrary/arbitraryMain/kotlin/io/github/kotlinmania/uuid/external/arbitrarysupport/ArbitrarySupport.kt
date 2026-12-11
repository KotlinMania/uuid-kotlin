// port-lint: source external/arbitrary_support.rs
package io.github.kotlinmania.uuid.external.arbitrarysupport

import io.github.kotlinmania.arbitrary.Arbitrary
import io.github.kotlinmania.arbitrary.Error
import io.github.kotlinmania.arbitrary.Unstructured
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.Builder
import io.github.kotlinmania.uuid.nonnil.NonNilUuid

public fun arbitraryUuid(u: Unstructured): io.github.kotlinmania.arbitrary.Result<Uuid> {
    val b = when (val tryResult = when (val tryResult = u.bytes(16)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }.tryInto().mapErr({ Error.NotEnoughData })) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Uuid, Error>(tryResult.errValue()) }
    return Result.Ok<Uuid, Error>(Builder.fromRandomBytes(b).intoUuid())
}

public fun arbitrarySizeHintUuid(arg0: Int): Pair<Int, Int?> = Pair(16, 16)

public fun arbitraryNonNilUuid(u: Unstructured): io.github.kotlinmania.arbitrary.Result<NonNilUuid> {
    val uuid = when (val tryResult = Uuid.arbitrary(u)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<NonNilUuid, Error>(tryResult.errValue()) }
    return NonNilUuid.tryFrom(uuid).mapErr({ Error.IncorrectFormat })
}

public fun arbitrarySizeHintNonNilUuid(arg0: Int): Pair<Int, Int?> = Pair(16, 16)
