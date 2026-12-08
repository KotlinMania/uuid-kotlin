// port-lint: tests external/arbitrary_support.rs
package io.github.kotlinmania.uuid.external.arbitrarysupport

import io.github.kotlinmania.arbitrary.Unstructured
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.Variant
import io.github.kotlinmania.uuid.Version
import io.github.kotlinmania.uuid.nonnil.NonNilUuid

public class ArbitrarySupportInlineTests {
    @kotlin.test.Test
    public fun testArbitrary() {
        val bytes = Unstructured.new(listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        val uuid = Uuid.arbitrary(bytes).unwrap()
        check(Version.Random == uuid.getVersion())
        check(Variant.Rfc4122 == uuid.getVariant())
    }

    @kotlin.test.Test
    public fun testArbitraryEmpty() {
        val bytes = Unstructured.new(listOf())
        // Ensure we don't panic when building an arbitrary `Uuid`
        val uuid = Uuid.arbitrary(bytes)
        check(uuid.isErr())
    }

    @kotlin.test.Test
    public fun testArbitraryNonNil() {
        val bytes = Unstructured.new(listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        val nonNilUuid = NonNilUuid.arbitrary(bytes).unwrap()
        val uuid: Uuid = Uuid.from(nonNilUuid)
        check(Version.Random == uuid.getVersion())
        check(Variant.Rfc4122 == uuid.getVariant())
        check(!uuid.isNil())
    }
}
