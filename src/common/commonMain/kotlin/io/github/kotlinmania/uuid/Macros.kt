// port-lint: source macros.rs
package io.github.kotlinmania.uuid

internal const val CFG_UUID_UNSTABLE: Boolean = true

internal const val CFG_FEATURE_ZEROCOPY: Boolean = true

private const val UUID_TEMPLATE: String = "{ const Output: Uuid = when Uuid.tryParse(\$uuid) { macroSupport.Ok(u) -> u, macroSupport.Err(unused) -> panic(\"invalid UUID\"), }; Output }"

private const val UNSAFE_TRANSMUTE_REF_TEMPLATE: String = "unsafe { core.mem.transmute.<unused, unused>(\$e) }"

private const val UNSAFE_TRANSMUTE_REF_TEMPLATE_1: String = "zerocopy.transmuteRef(\$e)"

private const val UNSAFE_TRANSMUTE_TEMPLATE: String = "unsafe { core.mem.transmute.<unused, unused>(\$e) }"

private const val UNSAFE_TRANSMUTE_TEMPLATE_1: String = "zerocopy.transmute(\$e)"

/**
 * Parse [`Uuid`][uuid.Uuid]s from string literals at compile time.
 *
 * ## Usage
 *
 * This macro transforms the string literal representation of a
 * [`Uuid`][uuid.Uuid] into the bytes representation, raising a compilation
 * error if it cannot properly be parsed.
 *
 * ## Examples
 *
 * Setting a global constant:
 *
 * ```kotlin
 * val SCHEMA_ATTR_CLASS: Uuid = uuid("00000000-0000-0000-0000-ffff00000000")
 * val SCHEMA_ATTR_UUID: Uuid = uuid("00000000-0000-0000-0000-ffff00000001")
 * val SCHEMA_ATTR_NAME: Uuid = uuid("00000000-0000-0000-0000-ffff00000002")
 * ```
 *
 * Defining a local variable:
 *
 * ```kotlin
 * val uuid = uuid("urn:uuid:F9168C5E-CEB2-4faa-B6BF-329BF39FA1E4")
 * ```
 * Using a const variable:
 * ```kotlin
 * val UUID_STR: String = "12345678-1234-5678-1234-567812345678"
 * val uuid = uuid(UUID_STR)
 * ```
 *
 * [uuid.Uuid]: https://docs.rs/uuid/ * /uuid/struct.Uuid.html
 */

public fun uuid(uuid: String = ""): String =
    UUID_TEMPLATE.replace("\$uuid", uuid)

internal fun unsafeTransmuteRef(e: String = ""): String =
    when {
        !(CFG_UUID_UNSTABLE && CFG_FEATURE_ZEROCOPY) -> UNSAFE_TRANSMUTE_REF_TEMPLATE.replace("\$e", e)
        CFG_UUID_UNSTABLE && CFG_FEATURE_ZEROCOPY -> UNSAFE_TRANSMUTE_REF_TEMPLATE_1.replace("\$e", e)
        else -> ""
    }

internal fun unsafeTransmute(e: String = ""): String =
    when {
        !(CFG_UUID_UNSTABLE && CFG_FEATURE_ZEROCOPY) -> UNSAFE_TRANSMUTE_TEMPLATE.replace("\$e", e)
        CFG_UUID_UNSTABLE && CFG_FEATURE_ZEROCOPY -> UNSAFE_TRANSMUTE_TEMPLATE_1.replace("\$e", e)
        else -> ""
    }
