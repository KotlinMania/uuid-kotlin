// port-lint: tests external/borsh_support.rs
package io.github.kotlinmania.uuid.external.borshsupport

import io.github.kotlinmania.borsh.fromSlice
import io.github.kotlinmania.borsh.toVec
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.parser.parseStr

public class BorshSupportBorshTestsInlineTests {
    @kotlin.test.Test
    public fun testSerialize() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val uuid = Uuid.parseStr(uuidStr).unwrap()
        val uuidBytes = Vec.from(uuid.asBytes())
        val borshBytes = toVec(uuid).unwrap()
        check(uuidBytes == borshBytes)
    }

    @kotlin.test.Test
    public fun testDeserialize() {
        val uuidStr = "f9168c5e-ceb2-4faa-b6bf-329bf39fa1e4"
        val uuid = Uuid.parseStr(uuidStr).unwrap()
        val uuidBytes = Vec.from(uuid.asBytes())
        val deserialized = fromSlice<Uuid>(uuidBytes).unwrap().toString()
        check(uuidStr == deserialized)
    }
}
