// port-lint: source non_nil.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.clone.Clone
import io.github.kotlinmania.rustlang.core.cmp.Ord
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU128
import io.github.kotlinmania.rustlang.core.num.nonzero.tryFromNonZeroU128
import io.github.kotlinmania.rustlang.core.panic.unwindsafe.RefUnwindSafe
import io.github.kotlinmania.serde.SerdeError
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.de.Expected
import io.github.kotlinmania.serdecore.de.Unexpected
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * A UUID that is guaranteed not to be the [nil UUID](https://www.ietf.org/rfc/rfc9562.html#name-nil-uuid).
 *
 * This is useful for representing optional UUIDs more efficiently, as a nullable
 * [NonNilUuid] in Kotlin still carries the "no UUID" case without the wrapper
 * needing to encode it.
 *
 * Note that [Uuid]s created by the following methods are guaranteed to be non-nil:
 *
 * - `Uuid.newV1`
 * - `Uuid.nowV1`
 * - `Uuid.newV3`
 * - `Uuid.newV4`
 * - `Uuid.newV5`
 * - `Uuid.newV6`
 * - `Uuid.nowV6`
 * - `Uuid.newV7`
 * - `Uuid.nowV7`
 * - `Uuid.newV8`
 *
 * ## ABI
 *
 * The [NonNilUuid] type does not yet have a stable in-memory layout. Its
 * representation or alignment may change. It is currently only guaranteed
 * that [NonNilUuid] and a nullable [NonNilUuid] occupy the storage shape
 * Kotlin chooses for boxed reference types backed by a single [Uuid].
 */
public class NonNilUuid private constructor(
    private val inner: Uuid,
) : Comparable<NonNilUuid>,
    Clone<NonNilUuid>,
    Ord<NonNilUuid>,
    RefUnwindSafe,
    Serialize {
    override fun clone(): NonNilUuid = NonNilUuid(inner.clone())

    /**
     * Get the underlying [Uuid] value.
     */
    public fun get(): Uuid = inner

    /**
     * Converts this [NonNilUuid] into a [NonZeroU128].
     */
    @HiddenFromObjC
    public fun asNonZeroU128(): NonZeroU128 = NonZeroU128(inner.asU128Value())

    override fun compareTo(other: NonNilUuid): Int = inner.compareTo(other.inner)

    override fun eq(other: NonNilUuid): Boolean = inner.eq(other.inner)

    override fun cmp(other: NonNilUuid): Ordering = inner.cmp(other.inner)

    override fun partialCmp(other: NonNilUuid): Ordering = cmp(other)

    override fun max(other: NonNilUuid): NonNilUuid =
        if (cmp(other) == Ordering.Greater) this else other

    override fun min(other: NonNilUuid): NonNilUuid =
        if (cmp(other) == Ordering.Greater) other else this

    override fun clamp(min: NonNilUuid, max: NonNilUuid): NonNilUuid {
        require(min <= max) { "min must be less than or equal to max" }
        return when {
            this < min -> min
            this > max -> max
            else -> this
        }
    }

    override fun equals(other: Any?): Boolean = other is NonNilUuid && inner == other.inner

    override fun hashCode(): Int = inner.hashCode()

    override fun toString(): String = inner.toString()

    /**
     * Formats the wrapped UUID using its `Debug` shape.
     */
    public fun debug(): String = inner.toString()

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        inner.fmtDebug(out)
    }

    /**
     * Formats the wrapped UUID using its display shape.
     */
    public fun fmt(): String = inner.toString()

    /**
     * Compares this non-nil UUID with a plain [Uuid].
     */
    public fun equalsUuid(other: Uuid): Boolean = inner == other

    /**
     * Compares equality with another [Uuid].
     */
    public fun eq(other: Uuid): Boolean = inner == other

    /**
     * Compares this non-nil UUID with a plain [Uuid] using lexicographic byte order.
     */
    public fun compareToUuid(other: Uuid): Int = inner.compareTo(other)

    /**
     * Compares ordering with another [Uuid].
     */
    public fun partialCmp(other: Uuid): Int = inner.compareTo(other)

    /**
     * Compares ordering with another [Uuid], returning an [Ordering].
     */
    @HiddenFromObjC
    public fun partialCmpOrdering(other: Uuid): Ordering = inner.cmp(other)

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        inner.serialize(serializer)

    public companion object : Deserialize<NonNilUuid> {
        /**
         * Creates a non-nil UUID if the value is non-nil.
         */
        public fun new(uuid: Uuid): NonNilUuid? =
            when (val res = tryFromNonZeroU128(uuid.asU128Value())) {
                is RustResult.Ok -> NonNilUuid(Uuid.fromU128(res.okValue().get()))
                is RustResult.Err -> null
            }

        /**
         * Creates a non-nil without checking whether the value is non-nil.
         * Callers must ensure the value is not nil; if it is, the resulting
         * wrapper will silently wrap the nil UUID and downstream code that
         * relies on the non-nil invariant will misbehave.
         */
        public fun newUnchecked(uuid: Uuid): NonNilUuid = NonNilUuid(uuid)

        /**
         * Converts a [NonNilUuid] back into a [Uuid].
         */
        public fun fromNonNil(nonNil: NonNilUuid): Uuid = nonNil.inner

        /**
         * Converts a [NonZeroU128] into a [NonNilUuid].
         */
        @HiddenFromObjC
        public fun fromNonZeroU128(value: NonZeroU128): NonNilUuid =
            NonNilUuid(Uuid.fromU128(value.get()))

        /**
         * Attempts to convert a [Uuid] into a [NonNilUuid].
         */
        @HiddenFromObjC
        public fun from(uuid: Uuid): Result<NonNilUuid> = tryFrom(uuid)

        /**
         * Attempts to convert a [Uuid] into a [NonNilUuid]. Returns a
         * `Result` whose error is [Error] when the input UUID is nil.
         */
        @HiddenFromObjC
        public fun tryFrom(uuid: Uuid): Result<NonNilUuid> =
            tryFromRust(uuid).toKotlinResult()

        /**
         * Attempts to convert a [Uuid] into a [NonNilUuid] using Rust [RustResult].
         */
        @HiddenFromObjC
        public fun tryFromRust(uuid: Uuid): RustResult<NonNilUuid, Error> =
            when (val res = tryFromNonZeroU128(uuid.asU128Value())) {
                is RustResult.Ok -> RustResult.Ok(NonNilUuid(Uuid.fromU128(res.okValue().get())))
                is RustResult.Err -> RustResult.Err(Error(ErrorKind.Nil))
            }

        override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<NonNilUuid> {
            val res = Uuid.deserialize(deserializer)
            val uuid = res.getOrNull() ?: return SerdeResult.failure(res.exceptionOrNull()!!)
            return NonNilUuid.tryFrom(uuid).fold(
                onSuccess = { SerdeResult.success(it) },
                onFailure = {
                    SerdeResult.failure(
                        SerdeError.invalidValue(
                            Unexpected.Other("nil UUID"),
                            Expected { "a non-nil UUID" },
                        ),
                    )
                },
            )
        }
    }
}

/**
 * Compares a plain [Uuid] against a [NonNilUuid].
 */
public fun Uuid.compareTo(other: NonNilUuid): Int = this.compareTo(other.get())

/**
 * Compares ordering of a plain [Uuid] against a [NonNilUuid].
 */
@HiddenFromObjC
public fun Uuid.partialCmpOrdering(other: NonNilUuid): Ordering = this.cmp(other.get())

/**
 * Equality between a plain [Uuid] and a [NonNilUuid].
 */
public fun Uuid.equalsNonNil(other: NonNilUuid): Boolean = this == other.get()

/**
 * Equality between a plain [Uuid] and a [NonNilUuid].
 */
public fun Uuid.eq(other: NonNilUuid): Boolean = this == other.get()
