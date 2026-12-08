@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.cmp.Ord
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.cmp.cmp
import io.github.kotlinmania.rustlang.core.panic.unwindsafe.RefUnwindSafe
import kotlin.native.HiddenFromObjC

/**
 * The reserved variants of UUIDs.
 */
public enum class Variant :
    Ord<Variant>,
    RefUnwindSafe {
    /**
     * Reserved by the NCS for backward compatibility.
     */
    NCS,

    /**
     * As described in RFC 9562.
     */
    RFC4122,

    /**
     * Reserved by Microsoft for backward compatibility.
     */
    Microsoft,

    /**
     * Reserved for future expansion.
     */
    Future,

    ;

    override fun eq(other: Variant): Boolean = this == other

    override fun cmp(other: Variant): Ordering = ordinal.cmp(other.ordinal)

    override fun partialCmp(other: Variant): Ordering = cmp(other)

    override fun max(other: Variant): Variant = if (cmp(other) == Ordering.Greater) this else other

    override fun min(other: Variant): Variant = if (cmp(other) == Ordering.Greater) other else this

    override fun clamp(min: Variant, max: Variant): Variant {
        require(min <= max) { "min must be less than or equal to max" }
        return when {
            this < min -> min
            this > max -> max
            else -> this
        }
    }

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        out.append(name)
    }

    public fun debugString(): String = name
}
