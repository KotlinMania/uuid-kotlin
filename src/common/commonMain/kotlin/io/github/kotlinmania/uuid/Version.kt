@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.cmp.Ord
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.cmp.cmp
import io.github.kotlinmania.rustlang.core.panic.unwindsafe.RefUnwindSafe
import kotlin.native.HiddenFromObjC

/**
 * The version of the UUID, denoting the generating algorithm.
 */
public enum class Version(
    public val number: Int,
) : Ord<Version>,
    RefUnwindSafe {
    /**
     * The nil, all-zero UUID.
     */
    Nil(0),

    /**
     * Version 1: timestamp and node ID.
     */
    Mac(1),

    /**
     * Version 2: DCE Security.
     */
    Dce(2),

    /**
     * Version 3: MD5 hash.
     */
    Md5(3),

    /**
     * Version 4: random.
     */
    Random(4),

    /**
     * Version 5: SHA-1 hash.
     */
    Sha1(5),

    /**
     * Version 6: sortable timestamp and node ID.
     */
    SortMac(6),

    /**
     * Version 7: timestamp and random.
     */
    SortRand(7),

    /**
     * Version 8: custom.
     */
    Custom(8),

    /**
     * The max, all-ones UUID.
     */
    Max(0xff),

    ;

    override fun eq(other: Version): Boolean = this == other

    override fun cmp(other: Version): Ordering = ordinal.cmp(other.ordinal)

    override fun partialCmp(other: Version): Ordering = cmp(other)

    override fun max(other: Version): Version = if (cmp(other) == Ordering.Greater) this else other

    override fun min(other: Version): Version = if (cmp(other) == Ordering.Greater) other else this

    override fun clamp(min: Version, max: Version): Version {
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
