// port-lint: source v5.rs
package io.github.kotlinmania.uuid.v5

import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.Builder
import io.github.kotlinmania.uuid.hash

/**
 * Creates a UUID using a name from a namespace, based on the SHA-1 hash.
 *
 * A number of namespaces are available as constants in this crate:
 *
 * * [NamespaceDns]
 * * [NamespaceOid]
 * * [NamespaceUrl]
 * * [NamespaceX500]
 *
 * Note that usage of this method requires the `v5` feature of this crate
 * to be enabled.
 *
 * # Examples
 *
 * Generating a SHA1 DNS UUID for `rust - lang.org`:
 *
 * ```kotlin
 * val uuid = Uuid.newV5(Uuid.NAMESPACE_DNS, "rust-lang.org".encodeToByteArray())
 * check(Version.Sha1 == uuid.getVersion())
 * ```
 *
 * # References
 *
 * * [UUID Version 5 in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-5.5)
 * * [Name-Based UUID Generation in RFC 9562](https://www.ietf.org/rfc/rfc9562.html#section-6.5)
 *
 * [NamespaceDns]: struct.Uuid.html#associatedconstant.NAMESPACE_DNS
 * [NamespaceOid]: struct.Uuid.html#associatedconstant.NAMESPACE_OID
 * [NamespaceUrl]: struct.Uuid.html#associatedconstant.NAMESPACE_URL
 * [NamespaceX500]: struct.Uuid.html#associatedconstant.NAMESPACE_X500
 */
public fun Uuid.Companion.newV5(namespace: Uuid, name: List<UByte>): Uuid = Builder.fromSha1Bytes(hash(namespace.asBytes(), name)).intoUuid()
