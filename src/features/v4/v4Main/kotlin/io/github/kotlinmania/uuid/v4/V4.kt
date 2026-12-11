// port-lint: source v4.rs
package io.github.kotlinmania.uuid.v4

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.fromU128
import io.github.kotlinmania.uuid.u128

/**
 * Creates a random UUID.
 *
 * This uses the [getrandom] crate to utilise the operating system's RNG
 * as the source of random numbers. If you'd like to use a custom
 * generator, don't use this method: generate random bytes using your
 * custom generator and pass them to the
 * [`uuid.Builder.fromRandomBytes`][fromRandomBytes] function
 * instead.
 *
 * Note that usage of this method requires the `v4` feature of this crate
 * to be enabled.
 *
 * # Examples
 *
 * Basic usage:
 *
 * ```kotlin
 * val uuid = Uuid.newV4()
 * check(Version.Random == uuid.getVersion())
 * ```
 *
 * # References
 *
 * * [UUID Version 4 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.4)
 *
 * [getrandom]: https://crates.io/crates/getrandom
 * [fromRandomBytes]: struct.Builder.html#method.fromRandomBytes
 */
public fun Uuid.Companion.newV4(): Uuid {
    // This is an optimized method for generating random UUIDs that just masks
    // out the bits for the version and variant and sets them both together
    return Uuid.fromU128(u128() and U128(0xffffffffffff4fffuL, 0xbfffffffffffffffuL) or U128(0x4000uL, 0x8000000000000000uL))
}
