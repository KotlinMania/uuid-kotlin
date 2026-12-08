// port-lint: source v8.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.v8

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.Builder

/**
 * Creates a custom UUID comprised almost entirely of user-supplied bytes.
 *
 * This will inject the UUID Version at 4 bits starting at the 48th bit
 * and the Variant into 2 bits 64th bit. Any existing bits in the user-supplied bytes
 * at those locations will be overridden.
 *
 * Note that usage of this method requires the `v8` feature of this crate
 * to be enabled.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val buf: UByteArray = "abcdefghijklmnop".encodeToByteArray().toUByteArray()
 * val uuid = Uuid.newV8(buf)
 * check(Version.Custom == uuid.getVersion())
 * ```
 *
 * # References
 *
 * * [UUID Version 8 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.8)
 */
public fun Uuid.Companion.newV8(buf: UByteArray): Uuid = Builder.fromCustomBytes(buf).intoUuid()
