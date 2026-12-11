// port-lint: tests non_nil.rs
package io.github.kotlinmania.uuid.nonnil

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.fromU128
import io.github.kotlinmania.uuid.builder.nil

// A wrapper type for nil UUIDs that provides a more memory-efficient
// `Option<NonNilUuid>` representation.

public class NonNilInlineTests {
    @kotlin.test.Test
    public fun testNonNilWithOptionSize() {
        check(sizeOf<NonNilUuid?>(typeLayoutT = NativeHandleTypeLayout<NonNilUuid?>()) == sizeOf<Uuid>(typeLayoutT = NativeHandleTypeLayout<Uuid>()))
    }

    @kotlin.test.Test
    public fun testNonNil() {
        val uuid = Uuid.fromU128(U128(0x123456789abcdefuL, 0x123456789abcdefuL))
        check(Uuid.from(NonNilUuid.tryFrom(uuid).unwrap()) == uuid)
        check(NonNilUuid.new(uuid)!! == uuid)
        check(NonNilUuid.newUnchecked(uuid) == uuid)
        check(NonNilUuid.tryFrom(Uuid.nil()).isErr())
        check(NonNilUuid.new(Uuid.nil()) == null)
    }

    @kotlin.test.Test
    public fun testNonNilFormatting() {
        val uuid = Uuid.fromU128(U128(0x123456789abcdefuL, 0x123456789abcdefuL))
        val nonNil = NonNilUuid.tryFrom(uuid).unwrap()
        check(RustAllocString.from("$uuid") == RustAllocString.from("$nonNil"))
        check(RustAllocString.from("$uuid") == RustAllocString.from("$nonNil"))
    }

    @kotlin.test.Test
    public fun testNonNilOrd() {
        val uuid1 = Uuid.fromU128(U128(0x123456789abcdefuL, 0x123456789abcdefuL))
        val uuid2 = Uuid.fromU128(U128(0x123456789abcdefuL, 0x123456789abcdf0uL))
        val nonNil1 = NonNilUuid.tryFrom(uuid1).unwrap()
        val nonNil2 = NonNilUuid.tryFrom(uuid2).unwrap()
        // Ordering between NonNilUuid instances
        check(nonNil1 < nonNil2)
        check(nonNil2 > nonNil1)
        // Ordering between NonNilUuid and Uuid
        check(nonNil1 < uuid2)
        check(nonNil2 > uuid1)
        // Ordering between Uuid and NonNilUuid
        check(uuid1 < nonNil2)
        check(uuid2 > nonNil1)
        // Equality
        val nonNil1Copy = NonNilUuid.tryFrom(uuid1).unwrap()
        check(nonNil1 == nonNil1Copy)
        check(nonNil1 <= nonNil1Copy)
        check(nonNil1 >= nonNil1Copy)
        // Equality between NonNilUuid and Uuid
        check(nonNil1 == uuid1)
        check(uuid1 == nonNil1)
        check(nonNil1 >= uuid1)
        check(nonNil1 <= uuid1)
        check(uuid1 >= nonNil1)
        check(uuid1 <= nonNil1)
    }
}
