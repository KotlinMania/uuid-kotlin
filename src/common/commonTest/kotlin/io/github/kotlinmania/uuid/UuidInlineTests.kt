@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.char.methods.isAsciiDigit
import io.github.kotlinmania.rustlang.core.char.methods.isAsciiHexdigit
import io.github.kotlinmania.rustlang.core.char.rustChars
import io.github.kotlinmania.rustlang.core.fmt.Write
import io.github.kotlinmania.rustlang.core.num.swapBytes
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.uuid.builder.Builder
import io.github.kotlinmania.uuid.builder.fromBytes
import io.github.kotlinmania.uuid.builder.fromBytesLe
import io.github.kotlinmania.uuid.builder.fromFields
import io.github.kotlinmania.uuid.builder.fromFieldsLe
import io.github.kotlinmania.uuid.builder.fromSlice
import io.github.kotlinmania.uuid.builder.fromU128
import io.github.kotlinmania.uuid.builder.fromU128Le
import io.github.kotlinmania.uuid.builder.fromU64Pair
import io.github.kotlinmania.uuid.builder.max
import io.github.kotlinmania.uuid.builder.nil
import io.github.kotlinmania.uuid.fmt.hyphenated
import io.github.kotlinmania.uuid.fmt.simple
import io.github.kotlinmania.uuid.fmt.urn
import io.github.kotlinmania.uuid.parser.parseStr

// Generate and parse universally unique identifiers (UUIDs).
//
// Here's an example of a UUID:
//
// ```text
// 67e55044-10b1-426f-9247-bb680e5fe0c8
// ```
//
// A UUID is a unique 128-bit value, stored as 16 octets, and regularly
// formatted as a hex string in five groups. UUIDs are used to assign unique
// identifiers to entities without requiring a central allocating authority.
//
// They are particularly useful in distributed systems, though can be used in
// disparate areas, such as databases and network protocols.  Typically a UUID
// is displayed in a readable string form as a sequence of hexadecimal digits,
// separated into groups by hyphens.
//
// The uniqueness property is not strictly guaranteed, however for all
// practical purposes, it can be assumed that an unintentional collision would
// be extremely unlikely.
//
// UUIDs have a number of standardized encodings that are specified in [RFC 9562](https://www.ietf.org/rfc/rfc9562.html).
//
// # Getting started
//
// Add the following to your `Cargo.toml`:
//
// ```toml
// [dependencies.uuid]
// version = "1.20.0"
// # Lets you generate random UUIDs
// features = [
//     "v4",
// ]
// ```
//
// When you want a UUID, you can generate one:
//
// ```kotlin
// val id = Uuid.newV4()
// ```
//
// If you have a UUID value, you can use its string literal form inline:
//
// ```kotlin
// import uuid.uuid
//
// val ID: Uuid = uuid("67e55044-10b1-426f-9247-bb680e5fe0c8")
// ```
//
// # Working with different UUID versions
//
// This library supports all standardized methods for generating UUIDs through individual Cargo features.
//
// By default, this crate depends on nothing but the Rust standard library and can parse and format
// UUIDs, but cannot generate them. Depending on the kind of UUID you'd like to work with, there
// are Cargo features that enable generating them:
//
// * `v1` - Version 1 UUIDs using a timestamp and monotonic counter.
// * `v3` - Version 3 UUIDs based on the MD5 hash of some data.
// * `v4` - Version 4 UUIDs with random data.
// * `v5` - Version 5 UUIDs based on the SHA1 hash of some data.
// * `v6` - Version 6 UUIDs using a timestamp and monotonic counter.
// * `v7` - Version 7 UUIDs using a Unix timestamp.
// * `v8` - Version 8 UUIDs using user-defined data.
//
// This library also includes a [Builder] type that can be used to help construct UUIDs of any
// version without any additional dependencies or features. It's a lower-level API than [Uuid]
// that can be used when you need control over implicit requirements on things like a source
// of randomness.
//
// ## Which UUID version should I use?
//
// If you just want to generate unique identifiers then consider version 4 (`v4`) UUIDs. If you want
// to use UUIDs as database keys or need to sort them then consider version 7 (`v7`) UUIDs.
// Other versions should generally be avoided unless there's an existing need for them.
//
// Some UUID versions supersede others. Prefer version 6 over version 1 and version 5 over version 3.
//
// # Other features
//
// Other crate features can also be useful beyond the version support:
//
// * `serde` - adds the ability to serialize and deserialize a UUID using
//   `serde`.
// * `borsh` - adds the ability to serialize and deserialize a UUID using
//   `borsh`.
// * `arbitrary` - adds an `Arbitrary` trait implementation to `Uuid` for
//   fuzzing.
// * `fast - rng` - uses a faster algorithm for generating random UUIDs when available.
//   This feature requires more dependencies to compile, but is just as suitable for
//   UUIDs as the default algorithm.
// * `rng - rand` - forces `rand` as the backend for randomness.
// * `rng - getrandom` - forces `getrandom` as the backend for randomness.
// * `bytemuck` - adds a `Pod` trait implementation to `Uuid` for byte manipulation
//
// # Unstable features
//
// Some features are unstable. They may be incomplete or depend on other
// unstable libraries. These include:
//
// * `zerocopy` - adds support for zero-copy deserialization using the
//   `zerocopy` library.
//
// Unstable features may break between minor releases.
//
// To allow unstable features, you'll need to enable the Cargo feature as
// normal, but also pass an additional flag through your environment to opt-in
// to unstable `uuid` features:
//
// ```text
// RUSTFLAGS="--cfg uuidUnstable"
// ```
//
// # Building for other targets
//
// ## WebAssembly
//
// For WebAssembly, enable the `js` feature:
//
// ```toml
// [dependencies.uuid]
// version = "1.20.0"
// features = [
//     "v4",
//     "v7",
//     "js",
// ]
// ```
//
// ## Embedded
//
// For embedded targets without the standard library, you'll need to
// disable default features when building `uuid`:
//
// ```toml
// [dependencies.uuid]
// version = "1.20.0"
// default-features = false
// ```
//
// Some additional features are supported in no-std environments:
//
// * `v1`, `v3`, `v5`, `v6`, and `v8`.
// * `serde`.
//
// If you need to use `v4` or `v7` in a no-std environment, you'll need to
// produce random bytes yourself and then pass them to [Builder.fromRandomBytes]
// without enabling the `v4` or `v7` features.
//
// If you're using `getrandom`, you can specify the `rng - getrandom` or `rng - rand`
// features of `uuid` and configure `getrandom`s provider per its docs. `uuid`
// may upgrade its version of `getrandom` in minor releases.
//
// # Examples
//
// Parse a UUID given in the simple format and print it as a URN:
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
//
// val myUuid = when (val tryResult = Uuid.parseStr("a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8")) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// println("${myUuid.urn()}")
// return Result.Ok(Unit)
// ```
//
// Generate a random UUID and print it out in hexadecimal form:
//
// ```kotlin
// // Note that this requires the `v4` feature to be enabled.
// val myUuid = Uuid.newV4()
// println("$myUuid")
// ```
//
// # References
//
// * [Wikipedia: Universally Unique Identifier](http://en.wikipedia.org/wiki/UniversallyUniqueIdentifier)
// * [RFC 9562: Universally Unique IDentifiers (UUID)](https://www.ietf.org/rfc/rfc9562.html).
//
// [wasm.bindgen]: https://crates.io/crates/wasm-bindgen

public fun new(): Uuid = Uuid.fromBytes(listOf(0xF9, 0x16, 0x8C, 0x5E, 0xCE, 0xB2, 0x4F, 0xAA, 0xB6, 0xBF, 0x32, 0x9B, 0xF3, 0x9F, 0xA1, 0xE4))

public fun new2(): Uuid = Uuid.fromBytes(listOf(0xF9, 0x16, 0x8C, 0x5E, 0xCE, 0xB2, 0x4F, 0xAB, 0xB6, 0xBF, 0x32, 0x9B, 0xF3, 0x9F, 0xA1, 0xE4))

public class UuidInlineTests {
    @kotlin.test.Test
    public fun testUuidCompare() {
        val uuid1 = new()
        val uuid2 = new2()
        check(uuid1 == uuid1)
        check(uuid2 == uuid2)
        check(uuid1 != uuid2)
        check(uuid2 != uuid1)
    }

    @kotlin.test.Test
    public fun testUuidDefault() {
        val defaultUuid = Uuid.default()
        val nilUuid = Uuid.nil()
        check(defaultUuid == nilUuid)
    }

    @kotlin.test.Test
    public fun testUuidDisplay() {
        val uuid = new()
        val s = uuid.toString()
        val buffer = RustAllocString.new()
        check(s == uuid.hyphenated().toString())
        buffer.clear()
        buffer.pushStr("$uuid")
        check(buffer.len() == 36)
        check(buffer.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() || c == '-' })) { "$buffer" }
    }

    @kotlin.test.Test
    public fun testUuidLowerhex() {
        val buffer = RustAllocString.new()
        val uuid = new()
        buffer.clear()
        buffer.pushStr("$uuid")
        check(buffer.len() == 36)
        check(buffer.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() || c == '-' })) { "$buffer" }
    }

    // noinspection RsAssertEqual
    @kotlin.test.Test
    public fun testUuidOperatorEq() {
        val uuid1 = new()
        val uuid1Dup = uuid1
        val uuid2 = new2()
        check(uuid1 == uuid1)
        check(uuid1 == uuid1Dup)
        check(uuid1Dup == uuid1)
        check(uuid1 != uuid2)
        check(uuid2 != uuid1)
        check(uuid1Dup != uuid2)
        check(uuid2 != uuid1Dup)
    }

    @kotlin.test.Test
    public fun testUuidToString() {
        val uuid = new()
        val s = uuid.toString()
        val buffer = RustAllocString.new()
        check(s.length == 36)
        buffer.clear()
        buffer.pushStr("$s")
        check(buffer.len() == 36)
        check(buffer.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() || c == '-' })) { "$buffer" }
    }

    @kotlin.test.Test
    public fun testNonConforming() {
        val fromBytes = Uuid.fromBytes(listOf(4, 54, 67, 12, 43, 2, 2, 76, 32, 50, 87, 5, 1, 33, 43, 87))
        check(fromBytes.getVersion() == null)
    }

    @kotlin.test.Test
    public fun testNil() {
        val nil = Uuid.nil()
        val notNil = new()
        check(nil.isNil())
        check(!notNil.isNil())
        check(nil.getVersion() == Version.Nil)
        check(notNil.getVersion() == Version.Random)
        check(nil == Builder.fromBytes(List(16) { 0 }).withVersion(Version.Nil).intoUuid())
    }

    @kotlin.test.Test
    public fun testMax() {
        val max = Uuid.max()
        val notMax = new()
        check(max.isMax())
        check(!notMax.isMax())
        check(max.getVersion() == Version.Max)
        check(notMax.getVersion() == Version.Random)
        check(max == Builder.fromBytes(List(16) { 0xff }).withVersion(Version.Max).intoUuid())
    }

    @kotlin.test.Test
    public fun testPredefinedNamespaces() {
        check(Uuid.NAMESPACE_DNS.hyphenated().toString() == "6ba7b810-9dad-11d1-80b4-00c04fd430c8")
        check(Uuid.NAMESPACE_URL.hyphenated().toString() == "6ba7b811-9dad-11d1-80b4-00c04fd430c8")
        check(Uuid.NAMESPACE_OID.hyphenated().toString() == "6ba7b812-9dad-11d1-80b4-00c04fd430c8")
        check(Uuid.NAMESPACE_X500.hyphenated().toString() == "6ba7b814-9dad-11d1-80b4-00c04fd430c8")
    }

    @kotlin.test.Test
    public fun testGetTimestampUnsupportedVersion() {
        val uuid = new()
        check(Version.Mac != uuid.getVersion()!!)
        check(Version.SortMac != uuid.getVersion()!!)
        check(Version.SortRand != uuid.getVersion()!!)
        check(uuid.getTimestamp() == null)
    }

    @kotlin.test.Test
    public fun testGetNodeIdUnsupportedVersion() {
        val uuid = new()
        check(Version.Mac != uuid.getVersion()!!)
        check(Version.SortMac != uuid.getVersion()!!)
        check(uuid.getNodeId() == null)
    }

    @kotlin.test.Test
    public fun testGetVariant() {
        val uuid1 = new()
        val uuid2 = Uuid.parseStr("550e8400-e29b-41d4-a716-446655440000").unwrap()
        val uuid3 = Uuid.parseStr("67e55044-10b1-426f-9247-bb680e5fe0c8").unwrap()
        val uuid4 = Uuid.parseStr("936DA01F9ABD4d9dC0C702AF85C822A8").unwrap()
        val uuid5 = Uuid.parseStr("F9168C5E-CEB2-4faa-D6BF-329BF39FA1E4").unwrap()
        val uuid6 = Uuid.parseStr("f81d4fae-7dec-11d0-7765-00a0c91e6bf6").unwrap()
        check(uuid1.getVariant() == Variant.Rfc4122)
        check(uuid2.getVariant() == Variant.Rfc4122)
        check(uuid3.getVariant() == Variant.Rfc4122)
        check(uuid4.getVariant() == Variant.Microsoft)
        check(uuid5.getVariant() == Variant.Microsoft)
        check(uuid6.getVariant() == Variant.Ncs)
    }

    @kotlin.test.Test
    public fun testToSimpleString() {
        val uuid1 = new()
        val s = uuid1.simple().toString()
        check(s.length == 32)
        check(s.rustChars().all({ c -> c.isAsciiHexdigit() }))
    }

    @kotlin.test.Test
    public fun testHyphenatedString() {
        val uuid1 = new()
        val s = uuid1.hyphenated().toString()
        check(36 == s.length)
        check(s.rustChars().all({ c -> c.isAsciiHexdigit() || c == '-' }))
    }

    @kotlin.test.Test
    public fun testUpperLowerHex() {
        val buf = RustAllocString.new()
        val u = new()
        buf.clear()
        buf.pushStr("$u")
        check(36 == buf.len())
        check(buf.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() || c == '-' })) { "$buf" }
        buf.clear()
        buf.pushStr("$u")
        check(36 == buf.len())
        check(buf.chars().all({ c -> c.isUppercase() || c.isAsciiDigit() || c == '-' })) { "$buf" }
        buf.clear()
        buf.pushStr("$u")
        check(36 == buf.len())
        check(buf.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() || c == '-' })) { "$buf" }
        buf.clear()
        buf.pushStr("$u")
        check(36 == buf.len())
        check(buf.chars().all({ c -> c.isUppercase() || c.isAsciiDigit() || c == '-' })) { "$buf" }
        buf.clear()
        buf.pushStr("${u.hyphenated()}")
        check(36 == buf.len())
        check(buf.chars().all({ c -> c.isUppercase() || c.isAsciiDigit() || c == '-' })) { "$buf" }
        buf.clear()
        buf.pushStr("${u.simple()}")
        check(32 == buf.len())
        check(buf.chars().all({ c -> c.isUppercase() || c.isAsciiDigit() })) { "$buf" }
        buf.clear()
        buf.pushStr("${u.hyphenated()}")
        check(36 == buf.len())
        check(buf.chars().all({ c -> c.isUppercase() || c.isAsciiDigit() || c == '-' })) { "$buf" }
        buf.clear()
        buf.pushStr("${u.simple()}")
        check(32 == buf.len())
        check(buf.chars().all({ c -> c.isUppercase() || c.isAsciiDigit() })) { "$buf" }
        buf.clear()
        buf.pushStr("${u.hyphenated()}")
        check(36 == buf.len())
        check(buf.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() || c == '-' })) { "$buf" }
        buf.clear()
        buf.pushStr("${u.simple()}")
        check(32 == buf.len())
        check(buf.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() })) { "$buf" }
        buf.clear()
        buf.pushStr("${u.hyphenated()}")
        check(36 == buf.len())
        check(buf.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() || c == '-' })) { "$buf" }
        buf.clear()
        buf.pushStr("${u.simple()}")
        check(32 == buf.len())
        check(buf.chars().all({ c -> c.isLowercase() || c.isAsciiDigit() })) { "$buf" }
    }

    @kotlin.test.Test
    public fun testToUrnString() {
        val uuid1 = new()
        val ss = uuid1.urn().toString()
        val s = ss.substring(9)
        check(ss.startsWith("urn:uuid:"))
        check(s.length == 36)
        check(s.rustChars().all({ c -> c.isAsciiHexdigit() || c == '-' }))
    }

    @kotlin.test.Test
    public fun testToSimpleStringMatching() {
        val uuid1 = new()
        val hs = uuid1.hyphenated().toString()
        val ss = uuid1.simple().toString()
        val hsn = RustAllocString.from(hs.rustChars().filter({ c -> c != '-' }).joinToString(""))
        check(hsn == ss)
    }

    @kotlin.test.Test
    public fun testStringRoundtrip() {
        val uuid = new()
        val hs = uuid.hyphenated().toString()
        val uuidHs = Uuid.parseStr(hs).unwrap()
        check(uuidHs == uuid)
        val ss = uuid.toString()
        val uuidSs = Uuid.parseStr(ss).unwrap()
        check(uuidSs == uuid)
    }

    @kotlin.test.Test
    public fun testFromFields() {
        val d1: UInt = 0xa1a2a3a4u
        val d2: UShort = 0xb1b2u.toUShort()
        val d3: UShort = 0xc1c2u.toUShort()
        val d4 = ubyteArrayOf(0xd1u.toUByte(), 0xd2u.toUByte(), 0xd3u.toUByte(), 0xd4u.toUByte(), 0xd5u.toUByte(), 0xd6u.toUByte(), 0xd7u.toUByte(), 0xd8u.toUByte())
        val u = Uuid.fromFields(d1, d2, d3, d4)
        val expected = "a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8"
        val result = u.simple().toString()
        check(result == expected)
    }

    @kotlin.test.Test
    public fun testFromFieldsLe() {
        val d1: UInt = 0xa4a3a2a1u
        val d2: UShort = 0xb2b1u.toUShort()
        val d3: UShort = 0xc2c1u.toUShort()
        val d4 = ubyteArrayOf(0xd1u.toUByte(), 0xd2u.toUByte(), 0xd3u.toUByte(), 0xd4u.toUByte(), 0xd5u.toUByte(), 0xd6u.toUByte(), 0xd7u.toUByte(), 0xd8u.toUByte())
        val u = Uuid.fromFieldsLe(d1, d2, d3, d4)
        val expected = "a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8"
        val result = u.simple().toString()
        check(result == expected)
    }

    @kotlin.test.Test
    public fun testAsFields() {
        val u = new()
        val tupleVal = u.asFields()
        val d1 = tupleVal[0] as UInt
        val d2 = tupleVal[1] as UShort
        val d3 = tupleVal[2] as UShort
        val d4 = tupleVal[3] as UByteArray
        check(d1 != 0u)
        check(d2 != 0u.toUShort())
        check(d3 != 0u.toUShort())
        check(d4.size == 8)
        check(!d4.all({ b -> b == 0u.toUByte() }))
    }

    @kotlin.test.Test
    public fun testFieldsRoundtrip() {
        val d1In: UInt = 0xa1a2a3a4u
        val d2In: UShort = 0xb1b2u.toUShort()
        val d3In: UShort = 0xc1c2u.toUShort()
        val d4In = listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
        val u = Uuid.fromFields(d1In, d2In, d3In, d4In)
        val tupleVal = u.asFields()
        val d1Out = tupleVal[0] as UInt
        val d2Out = tupleVal[1] as UShort
        val d3Out = tupleVal[2] as UShort
        val d4Out = tupleVal[3] as UByteArray
        check(d1In == d1Out)
        check(d2In == d2Out)
        check(d3In == d3Out)
        check(d4In == d4Out)
    }

    @kotlin.test.Test
    public fun testFieldsLeRoundtrip() {
        val d1In: UInt = 0xa4a3a2a1u
        val d2In: UShort = 0xb2b1u.toUShort()
        val d3In: UShort = 0xc2c1u.toUShort()
        val d4In = listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
        val u = Uuid.fromFieldsLe(d1In, d2In, d3In, d4In)
        val tupleVal = u.toFieldsLe()
        val d1Out = tupleVal[0] as UInt
        val d2Out = tupleVal[1] as UShort
        val d3Out = tupleVal[2] as UShort
        val d4Out = tupleVal[3] as UByteArray
        check(d1In == d1Out)
        check(d2In == d2Out)
        check(d3In == d3Out)
        check(d4In == d4Out)
    }

    @kotlin.test.Test
    public fun testFieldsLeAreActuallyLe() {
        val d1In: UInt = 0xa1a2a3a4u
        val d2In: UShort = 0xb1b2u.toUShort()
        val d3In: UShort = 0xc1c2u.toUShort()
        val d4In = listOf(0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
        val u = Uuid.fromFields(d1In, d2In, d3In, d4In)
        val tupleVal = u.toFieldsLe()
        val d1Out = tupleVal[0] as UInt
        val d2Out = tupleVal[1] as UShort
        val d3Out = tupleVal[2] as UShort
        val d4Out = tupleVal[3] as UByteArray
        check(d1In == d1Out.swapBytes())
        check(d2In == d2Out.swapBytes())
        check(d3In == d3Out.swapBytes())
        check(d4In == d4Out)
    }

    @kotlin.test.Test
    public fun testFromU128() {
        val vIn: U128 = U128(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL)
        val u = Uuid.fromU128(vIn)
        val expected = "a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8"
        val result = u.simple().toString()
        check(result == expected)
    }

    @kotlin.test.Test
    public fun testFromU128Le() {
        val vIn: U128 = U128(0xd8d7d6d5d4d3d2d1uL, 0xc2c1b2b1a4a3a2a1uL)
        val u = Uuid.fromU128Le(vIn)
        val expected = "a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8"
        val result = u.simple().toString()
        check(result == expected)
    }

    @kotlin.test.Test
    public fun testFromU64Pair() {
        val highIn: ULong = 0xa1a2a3a4b1b2c1c2uL
        val lowIn: ULong = 0xd1d2d3d4d5d6d7d8uL
        val u = Uuid.fromU64Pair(highIn, lowIn)
        val expected = "a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8"
        val result = u.simple().toString()
        check(result == expected)
    }

    @kotlin.test.Test
    public fun testU128Roundtrip() {
        val vIn: U128 = U128(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL)
        val u = Uuid.fromU128(vIn)
        val vOut = u.asU128()
        check(vIn == vOut)
    }

    @kotlin.test.Test
    public fun testU128LeRoundtrip() {
        val vIn: U128 = U128(0xd8d7d6d5d4d3d2d1uL, 0xc2c1b2b1a4a3a2a1uL)
        val u = Uuid.fromU128Le(vIn)
        val vOut = u.toU128Le()
        check(vIn == vOut)
    }

    @kotlin.test.Test
    public fun testU64PairRoundtrip() {
        val highIn: ULong = 0xa1a2a3a4b1b2c1c2uL
        val lowIn: ULong = 0xd1d2d3d4d5d6d7d8uL
        val u = Uuid.fromU64Pair(highIn, lowIn)
        val (highOut, lowOut) = u.asU64Pair()
        check(highIn == highOut)
        check(lowIn == lowOut)
    }

    @kotlin.test.Test
    public fun testU128LeIsActuallyLe() {
        val vIn: U128 = U128(0xa1a2a3a4b1b2c1c2uL, 0xd1d2d3d4d5d6d7d8uL)
        val u = Uuid.fromU128(vIn)
        val vOut = u.toU128Le()
        check(vIn == vOut.swapBytes())
    }

    @kotlin.test.Test
    public fun testFromSlice() {
        val b =
            listOf(
                0xa1u.toUByte(),
                0xa2u.toUByte(),
                0xa3u.toUByte(),
                0xa4u.toUByte(),
                0xb1u.toUByte(),
                0xb2u.toUByte(),
                0xc1u.toUByte(),
                0xc2u.toUByte(),
                0xd1u.toUByte(),
                0xd2u.toUByte(),
                0xd3u.toUByte(),
                0xd4u.toUByte(),
                0xd5u.toUByte(),
                0xd6u.toUByte(),
                0xd7u.toUByte(),
                0xd8u.toUByte(),
            )
        val u = Uuid.fromSlice(b).unwrap()
        val expected = "a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8"
        check(u.simple().toString() == expected)
    }

    @kotlin.test.Test
    public fun testFromBytes() {
        val b = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
        val u = Uuid.fromBytes(b)
        val expected = "a1a2a3a4b1b2c1c2d1d2d3d4d5d6d7d8"
        check(u.simple().toString() == expected)
    }

    @kotlin.test.Test
    public fun testAsBytes() {
        val u = new()
        val ub = u.asBytes()
        val ur: List<UByte> = u.asRef()
        check(ub.size == 16)
        check(ur.size == 16)
        check(!ub.all({ b -> b == 0u.toUByte() }))
        check(!ur.all({ b -> b == 0u.toUByte() }))
    }

    @kotlin.test.Test
    public fun testBytesRoundtrip() {
        val bIn: Bytes = ubyteArrayOf(0xa1u.toUByte(), 0xa2u.toUByte(), 0xa3u.toUByte(), 0xa4u.toUByte(), 0xb1u.toUByte(), 0xb2u.toUByte(), 0xc1u.toUByte(), 0xc2u.toUByte(), 0xd1u.toUByte(), 0xd2u.toUByte(), 0xd3u.toUByte(), 0xd4u.toUByte(), 0xd5u.toUByte(), 0xd6u.toUByte(), 0xd7u.toUByte(), 0xd8u.toUByte())
        val u = Uuid.fromSlice(bIn).unwrap()
        val bOut = u.asBytes()
        check(bIn == bOut)
    }

    @kotlin.test.Test
    public fun testBytesLeRoundtrip() {
        val b = listOf(0xa1, 0xa2, 0xa3, 0xa4, 0xb1, 0xb2, 0xc1, 0xc2, 0xd1, 0xd2, 0xd3, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8)
        val u1 = Uuid.fromBytes(b)
        val bLe = u1.toBytesLe()
        val u2 = Uuid.fromBytesLe(bLe)
        check(u1 == u2)
    }

    @kotlin.test.Test
    public fun testIterbytesImplForUuid() {
        val set = mutableSetOf()
        val id1 = new()
        val id2 = new2()
        set.add(id1)
        check(set.contains(id1))
        check(!set.contains(id2))
    }
}
