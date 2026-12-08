// port-lint: tests external/borsh_support.rs
package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.uuid.external.BorshSupport
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BorshSupportTest {
    @Test
    fun testSerialize() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val uuid = Uuid.parseStr(uuidStr)
        val uuidBytes = uuid.asBytes()
        val borshBytes = BorshSupport.toBytes(uuid)
        assertContentEquals(uuidBytes, borshBytes)
    }

    @Test
    fun testDeserialize() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val uuid = Uuid.parseStr(uuidStr)
        val uuidBytes = uuid.asBytes()
        val deserialized = BorshSupport.fromBytes(uuidBytes).toString()
        assertEquals(uuidStr, deserialized)
        val okRes: Result<Uuid, Error> = BorshSupport.tryFromBytes(uuidBytes)
        assertEquals(uuid, okRes.unwrap())
        assertTrue(BorshSupport.tryFromBytes(byteArrayOf(1, 2, 3)).isErr())
    }
}
