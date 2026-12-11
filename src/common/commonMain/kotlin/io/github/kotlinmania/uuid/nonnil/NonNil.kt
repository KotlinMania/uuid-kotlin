// port-lint: source non_nil.rs
package io.github.kotlinmania.uuid.nonnil

import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.fmt.Formatter
import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU128
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.fromU128
import io.github.kotlinmania.uuid.error.Error
import io.github.kotlinmania.uuid.error.ErrorKind
import io.github.kotlinmania.uuid.fmt.fmt

// A wrapper type for nil UUIDs that provides a more memory-efficient
// `Option<NonNilUuid>` representation.

/**
 * A UUID that is guaranteed not to be the [nil UUID](https://www.ietf.org/rfc/rfc9562.html#name-nil-uuid).
 *
 * This is useful for representing optional UUIDs more efficiently, as `Option<NonNilUuid>`
 * takes up the same space as `Uuid`.
 *
 * Note that `Uuid`s created by the following methods are guaranteed to be non-nil:
 *
 * - [Uuid.newV1]
 * - [Uuid.nowV1]
 * - [Uuid.newV3]
 * - [Uuid.newV4]
 * - [Uuid.newV5]
 * - [Uuid.newV6]
 * - [Uuid.nowV6]
 * - [Uuid.newV7]
 * - [Uuid.nowV7]
 * - [Uuid.newV8]
 *
 * # ABI
 *
 * The `NonNilUuid` type does not yet have a stable ABI. Its representation or alignment
 * may change. It is currently only guaranteed that `NonNilUuid` and `Option<NonNilUuid>`
 * are the same size as `Uuid`.
 */
public open class NonNilUuid(
    public var value: NonZeroU128,
) {
    public var field0: NonZeroU128
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): NonNilUuid = NonNilUuid(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other is Uuid) return this.eq(other)
        if (other !is NonNilUuid) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    public open fun fmt(f: Formatter): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = Uuid.from(this).fmt(f)

    public open fun fmtDisplay(f: Formatter): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = Uuid.from(this).fmt(f)

    public open fun eq(other: Uuid): Boolean = this.get() == other

    public open fun partialCmp(other: Uuid): Ordering? = this.get().partialCmp(other)

    /**
     * Get the underlying [Uuid] value.
     */
    public open fun get(): Uuid = Uuid.fromU128(this.value.get())

    public open operator fun compareTo(other: Uuid): Int =
        when (this.partialCmp(other)) {
            Ordering.Less -> -1
            Ordering.Greater -> 1
            else -> 0
        }

    public companion object {
        /**
         * Creates a non-nil UUID if the value is non-nil.
         */
        public fun new(uuid: Uuid): NonNilUuid? =
            when (val matchVal = NonZeroU128.new(uuid.asU128())) {
                null -> null
                else -> {
                    val nonNil = matchVal
                    NonNilUuid(nonNil)
                }
            }

        /**
         * Creates a non-nil without checking whether the value is non-nil. This results in undefined behavior if the value is nil.
         *
         * # Safety
         *
         * The value must not be nil.
         */
        public fun newUnchecked(uuid: Uuid): NonNilUuid = NonNilUuid(NonZeroU128.newUnchecked(uuid.asU128()))

        /**
         * Attempts to convert a [Uuid] into a [NonNilUuid].
         *
         * # Examples
         * ```kotlin
         * val uuid = Uuid.fromU128(U128(0x123456789abcdefuL, 0x123456789abcdefuL))
         * val nonNil = NonNilUuid.tryFrom(uuid).unwrap()
         * ```
         */
        public fun tryFrom(uuid: Uuid): Result<NonNilUuid, Error> = NonZeroU128.new(uuid.asU128()).map({ NonNilUuid(it) }).okOr(Error(ErrorKind.Nil))
    }
}

public fun Uuid.eq(other: NonNilUuid): Boolean = this == other.get()

public fun Uuid.partialCmpPartialOrd(other: NonNilUuid): Ordering? = this.partialCmp(other.get())

/**
 * Converts a [NonNilUuid] back into a [Uuid].
 *
 * # Examples
 * ```kotlin
 * val uuid = Uuid.fromU128(U128(0x123456789abcdefuL, 0x123456789abcdefuL))
 * val nonNil = NonNilUuid.tryFrom(uuid).unwrap()
 * val uuidAgain = Uuid.from(nonNil)
 * check(uuid == uuidAgain)
 * ```
 */
public fun fromUuid(nonNil: NonNilUuid): Uuid = Uuid.fromU128(nonNil.value.get())
