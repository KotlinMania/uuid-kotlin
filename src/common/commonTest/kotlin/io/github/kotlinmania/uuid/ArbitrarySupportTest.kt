// port-lint: tests external/arbitrary_support.rs
package io.github.kotlinmania.uuid

import io.github.kotlinmania.uuid.external.ArbitrarySupport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

class ArbitrarySupportTest {
    @Test
    fun testArbitrary() {
        val bytes = ByteArray(16)
        val uuid = ArbitrarySupport.arbitraryUuid(bytes)

        assertEquals(Version.Random, uuid.getVersion())
        assertEquals(Variant.RFC4122, uuid.getVariant())
    }

    @Test
    fun testArbitraryEmpty() {
        assertFailsWith<IllegalArgumentException> {
            ArbitrarySupport.arbitraryUuid(ByteArray(0))
        }
    }

    @Test
    fun testArbitraryNonNil() {
        val bytes = ByteArray(16)
        val nonNilUuid = ArbitrarySupport.arbitraryNonNilUuid(bytes)
        assertNotNull(nonNilUuid)
        val uuid = nonNilUuid.get()

        assertEquals(Version.Random, uuid.getVersion())
        assertEquals(Variant.RFC4122, uuid.getVariant())
        assertFalse(uuid.isNil())
    }
}
