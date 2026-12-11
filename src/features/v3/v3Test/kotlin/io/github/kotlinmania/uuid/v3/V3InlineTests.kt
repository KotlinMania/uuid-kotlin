// port-lint: tests v3.rs
package io.github.kotlinmania.uuid.v3

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.Variant
import io.github.kotlinmania.uuid.Version
import io.github.kotlinmania.uuid.fmt.hyphenated

public val FIXTURE: List<Triple<Uuid, String, String>> =
    listOf(
        Triple(Uuid.NAMESPACE_DNS, "example.org", "04738bdf-b25a-3829-a801-b21a1d25095b"),
        Triple(Uuid.NAMESPACE_DNS, "rust-lang.org", "c6db027c-615c-3b4d-959e-1a917747ca5a"),
        Triple(Uuid.NAMESPACE_DNS, "42", "5aab6e0c-b7d3-379c-92e3-2bfbb5572511"),
        Triple(Uuid.NAMESPACE_DNS, "lorem ipsum", "4f8772e9-b59c-3cc9-91a9-5c823df27281"),
        Triple(Uuid.NAMESPACE_URL, "example.org", "39682ca1-9168-3da2-a1bb-f4dbcde99bf9"),
        Triple(Uuid.NAMESPACE_URL, "rust-lang.org", "7ed45aaf-e75b-3130-8e33-ee4d9253b19f"),
        Triple(Uuid.NAMESPACE_URL, "42", "08998a0c-fcf4-34a9-b444-f2bfc15731dc"),
        Triple(Uuid.NAMESPACE_URL, "lorem ipsum", "e55ad2e6-fb89-34e8-b012-c5dde3cd67f0"),
        Triple(Uuid.NAMESPACE_OID, "example.org", "f14eec63-2812-3110-ad06-1625e5a4a5b2"),
        Triple(Uuid.NAMESPACE_OID, "rust-lang.org", "6506a0ec-4d79-3e18-8c2b-f2b6b34f2b6d"),
        Triple(Uuid.NAMESPACE_OID, "42", "ce6925a5-2cd7-327b-ab1c-4b375ac044e4"),
        Triple(Uuid.NAMESPACE_OID, "lorem ipsum", "5dd8654f-76ba-3d47-bc2e-4d6d3a78cb09"),
        Triple(Uuid.NAMESPACE_X500, "example.org", "64606f3f-bd63-363e-b946-fca13611b6f7"),
        Triple(Uuid.NAMESPACE_X500, "rust-lang.org", "bcee7a9c-52f1-30c6-a3cc-8c72ba634990"),
        Triple(Uuid.NAMESPACE_X500, "42", "c1073fa2-d4a6-3104-b21d-7a6bdcf39a23"),
        Triple(Uuid.NAMESPACE_X500, "lorem ipsum", "02f09a3f-1624-3b1d-8409-44eff7708208"),
    )

public class V3InlineTests {
    @kotlin.test.Test
    public fun testNew() {
        for ((ns, name, _) in FIXTURE) {
            val uuid = Uuid.newV3(ns, name.encodeToByteArray().map { it.toUByte() })
            check(uuid.getVersion() == Version.Md5)
            check(uuid.getVariant() == Variant.Rfc4122)
        }
    }

    @kotlin.test.Test
    public fun testHyphenatedString() {
        for ((ns, name, expected) in FIXTURE) {
            val uuid = Uuid.newV3(ns, name.encodeToByteArray().map { it.toUByte() })
            check(uuid.hyphenated().toString() == expected)
        }
    }
}
