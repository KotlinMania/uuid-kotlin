// port-lint: source v3.rs
package io.github.kotlinmania.uuid.v3

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.Builder
import io.github.kotlinmania.uuid.hash

/**
 * Creates a UUID using a name from a namespace, based on the MD5
 * hash.
 *
 * A number of namespaces are available as constants in this crate:
 *
 * * [NamespaceDns]
 * * [NamespaceOid]
 * * [NamespaceUrl]
 * * [NamespaceX500]
 *
 * Note that usage of this method requires the `v3` feature of this crate
 * to be enabled.
 *
 * # Examples
 *
 * Generating a MD5 DNS UUID for `rust - lang.org`:
 *
 * ```kotlin
 * val uuid = Uuid.newV3(Uuid.NAMESPACE_DNS, "rust-lang.org".encodeToByteArray())
 * check(Version.Md5 == uuid.getVersion())
 * ```
 *
 * # References
 *
 * * [UUID Version 3 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.3)
 * * [Name-Based UUID Generation in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-6.5)
 *
 * [NamespaceDns]: #associatedconstant.NAMESPACE_DNS
 * [NamespaceOid]: #associatedconstant.NAMESPACE_OID
 * [NamespaceUrl]: #associatedconstant.NAMESPACE_URL
 * [NamespaceX500]: #associatedconstant.NAMESPACE_X500
 */
public fun Uuid.Companion.newV3(namespace: Uuid, name: List<UByte>): Uuid = Builder.fromMd5Bytes(hash(namespace.asBytes(), name)).intoUuid()
