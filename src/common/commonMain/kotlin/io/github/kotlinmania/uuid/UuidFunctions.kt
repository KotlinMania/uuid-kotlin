package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.vec.Vec

public fun fromVecUByte(value: Uuid): Vec<UByte, Global> = value.value.toVec()
