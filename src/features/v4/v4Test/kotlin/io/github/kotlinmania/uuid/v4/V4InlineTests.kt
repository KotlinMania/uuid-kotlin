// port-lint: tests v4.rs
package io.github.kotlinmania.uuid.v4

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.Variant
import io.github.kotlinmania.uuid.Version

public class V4InlineTests {
    @kotlin.test.Test
    public fun testNew() {
        val uuid = Uuid.newV4()
        check(uuid.getVersion() == Version.Random)
        check(uuid.getVariant() == Variant.Rfc4122)
    }

    @kotlin.test.Test
    public fun testGetVersion() {
        val uuid = Uuid.newV4()
        check(uuid.getVersion() == Version.Random)
        check(uuid.getVersionNum() == 4)
    }
}
