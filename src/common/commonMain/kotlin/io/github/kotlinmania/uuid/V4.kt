// port-lint: source v4.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.U128

/**
 * Creates a random UUID (Version 4).
 */
public fun Uuid.Companion.newV4(): Uuid =
    newV4FromU128(Rng.u128Value())

internal fun newV4FromU128(random: U128): Uuid =
    Builder.fromRandomBytes(random.toBeBytes().asByteArray()).intoUuid()
