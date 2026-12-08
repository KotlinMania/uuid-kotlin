// port-lint: source fmt.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.uuid.fmt

import io.github.kotlinmania.rustlang.core.String
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.alignUpBytes
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.mem.transmute
import io.github.kotlinmania.rustlang.core.mem.transmuteWithLayouts
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.str.fromUtf8UncheckedMut
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.Variant
import io.github.kotlinmania.uuid.error.Error
import io.github.kotlinmania.uuid.parser.parseBraced
import io.github.kotlinmania.uuid.parser.parseHyphenated
import io.github.kotlinmania.uuid.parser.parseSimple
import io.github.kotlinmania.uuid.parser.parseUrn

// Adapters for alternative string formats.

public fun Uuid.fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { this.fmt(f); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

public fun fromString(uuid: Uuid): io.github.kotlinmania.rustlang.core.string.String = uuid.toString()

public fun Variant.fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
    when (this) {
        Variant.Ncs -> run { f.append("NCS"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
        Variant.Rfc4122 -> run { f.append("RFC4122"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
        Variant.Microsoft -> run { f.append("Microsoft"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
        Variant.Future -> run { f.append("Future"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }
    }

/**
 * Format a [Uuid] as a hyphenated string, like
 * `67e55044 - 10b1 - 426f - 9247 - bb680e5fe0c8`.
 */
public open class Hyphenated internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout(),
) : AsRef<Uuid> {
    public var field0: Uuid
        get() = value
        set(v) {
            value = v
        }

    public var value: Uuid
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) { fieldLayout.writeNative(fieldStorage.rawAddress, value) }

    internal constructor(value: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Hyphenated> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Hyphenated(ptr, layout) }, { it.value })

    public open fun clone(): Hyphenated = Hyphenated(value, fieldLayout)

    /**
     * Writes the [Uuid] as a lower-case hyphenated string to
     * `buffer`, and returns the subslice of the buffer that contains the
     * encoded UUID.
     *
     * This is slightly more efficient than using the formatting
     * infrastructure as it avoids virtual calls, and may avoid
     * double buffering.
     *
     * [Uuid]: ../struct.Uuid.html
     *
     * # Panics
     *
     * Panics if the buffer is not large enough: it must have length at least
     * [Length]. [Uuid.encodeBuffer] can be used to get a
     * sufficiently-large temporary buffer.
     *
     * [Length]: #associatedconstant.LENGTH
     * [Uuid.encodeBuffer]: ../struct.Uuid.html#method.encodeBuffer
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     * import uuid.Error
     * import uuid.Uuid
     *
     * fun main(): Result<Unit, Error> {
     *     val uuid = when (val tryResult = Uuid.parseStr("936DA01f9abd4d9d80c702af85c822a8")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
     *     // the encoded portion is returned
     *     check(uuid.hyphenated().encodeLower(Uuid.encodeBuffer()) == "936da01f-9abd-4d9d-80c7-02af85c822a8")
     *     // the buffer is mutated directly, and trailing contents remains
     *     var buf = UByteArray(40) { 33u.toUByte() }
     *     uuid.hyphenated().encodeLower(buf)
     *     check(((buf as Any?) as List<Any?>) == (("936da01f-9abd-4d9d-80c7-02af85c822a8!!!!".encodeToByteArray() as Any?) as List<Any?>))
     *     return Result.Ok<Unit, Error>(Unit)
     * }
     * return Result.Ok<Unit, Error>(Unit)
     * ```
     * * /
     */
    public open fun encodeLower(buffer: MutableList<UByte>): String = encodeHyphenated(this.value.asBytes(), buffer, false)

    /**
     * Writes the [Uuid] as an upper-case hyphenated string to
     * `buffer`, and returns the subslice of the buffer that contains the
     * encoded UUID.
     *
     * This is slightly more efficient than using the formatting
     * infrastructure as it avoids virtual calls, and may avoid
     * double buffering.
     *
     * [Uuid]: ../struct.Uuid.html
     *
     * # Panics
     *
     * Panics if the buffer is not large enough: it must have length at least
     * [Length]. [Uuid.encodeBuffer] can be used to get a
     * sufficiently-large temporary buffer.
     *
     * [Length]: #associatedconstant.LENGTH
     * [Uuid.encodeBuffer]: ../struct.Uuid.html#method.encodeBuffer
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     * import uuid.Error
     * import uuid.Uuid
     *
     * fun main(): Result<Unit, Error> {
     *     val uuid = when (val tryResult = Uuid.parseStr("936da01f9abd4d9d80c702af85c822a8")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
     *     // the encoded portion is returned
     *     check(uuid.hyphenated().encodeUpper(Uuid.encodeBuffer()) == "936DA01F-9ABD-4D9D-80C7-02AF85C822A8")
     *     // the buffer is mutated directly, and trailing contents remains
     *     var buf = UByteArray(40) { 33u.toUByte() }
     *     uuid.hyphenated().encodeUpper(buf)
     *     check(((buf as Any?) as List<Any?>) == (("936DA01F-9ABD-4D9D-80C7-02AF85C822A8!!!!".encodeToByteArray() as Any?) as List<Any?>))
     *     return Result.Ok<Unit, Error>(Unit)
     * }
     * return Result.Ok<Unit, Error>(Unit)
     * ```
     * * /
     */
    public open fun encodeUpper(buffer: MutableList<UByte>): String = encodeHyphenated(this.value.asBytes(), buffer, true)

    /**
     * Get a reference to the underlying [Uuid].
     *
     * # Examples
     *
     * ```kotlin
     * import uuid.Uuid
     *
     * val hyphenated = Uuid.nil().hyphenated()
     * check(hyphenated.asUuid() == Uuid.nil())
     * ```
     */
    public open fun asUuid(): Uuid = this.value

    /**
     * Consumes the [Hyphenated], returning the underlying [Uuid].
     *
     * # Examples
     *
     * ```kotlin
     * import uuid.Uuid
     *
     * val hyphenated = Uuid.nil().hyphenated()
     * check(hyphenated.intoUuid() == Uuid.nil())
     * ```
     */
    public open fun intoUuid(): Uuid = this.value

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { this.fmt(f); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public open fun fmtLowerHex(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { f.append(this.encodeLower(MutableList(Hyphenated.LENGTH) { 0u.toUByte() })); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public open fun fmtUpperHex(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { f.append(this.encodeUpper(MutableList(Hyphenated.LENGTH) { 0u.toUByte() })); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public override fun asRef(): Uuid = this.value

    public open fun borrow(): Uuid = this.value

    public companion object {
        public operator fun invoke(value: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Hyphenated = Hyphenated(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Hyphenated = Hyphenated(fieldStorage, fieldLayout)

        public fun default(): Hyphenated = Hyphenated(Uuid.default())

        /**
         * The length of a hyphenated [Uuid] string.
         *
         * [Uuid]: ../struct.Uuid.html
         */
        public val LENGTH: Int = 36

        /**
         * Creates a [Hyphenated] from a [Uuid].
         *
         * [Uuid]: ../struct.Uuid.html
         * [Hyphenated]: struct.Hyphenated.html
         */
        public fun fromUuid(uuid: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Hyphenated = Hyphenated(uuid, fieldLayout = fieldLayout)

        public fun fromStr(s: String, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Result<Hyphenated, Error> = parseHyphenated(s.encodeToByteArray().map { it.toUByte() }).map({ b -> Hyphenated(Uuid(b), fieldLayout = fieldLayout) }).mapErr({ invalid -> invalid.intoErr() })

        public fun from(f: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Hyphenated = Hyphenated(f, fieldLayout = fieldLayout)
    }
}

/**
 * Format a [Uuid] as a simple string, like
 * `67e5504410b1426f9247bb680e5fe0c8`.
 */
public open class Simple internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout(),
) : AsRef<Uuid> {
    public var field0: Uuid
        get() = value
        set(v) {
            value = v
        }

    public var value: Uuid
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) { fieldLayout.writeNative(fieldStorage.rawAddress, value) }

    internal constructor(value: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Simple> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Simple(ptr, layout) }, { it.value })

    public open fun clone(): Simple = Simple(value, fieldLayout)

    /**
     * Writes the [Uuid] as a lower-case simple string to `buffer`,
     * and returns the subslice of the buffer that contains the encoded UUID.
     *
     * This is slightly more efficient than using the formatting
     * infrastructure as it avoids virtual calls, and may avoid
     * double buffering.
     *
     * [Uuid]: ../struct.Uuid.html
     *
     * # Panics
     *
     * Panics if the buffer is not large enough: it must have length at least
     * [Length]. [Uuid.encodeBuffer] can be used to get a
     * sufficiently-large temporary buffer.
     *
     * [Length]: #associatedconstant.LENGTH
     * [Uuid.encodeBuffer]: ../struct.Uuid.html#method.encodeBuffer
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     * import uuid.Error
     * import uuid.Uuid
     *
     * fun main(): Result<Unit, Error> {
     *     val uuid = when (val tryResult = Uuid.parseStr("936DA01f9abd4d9d80c702af85c822a8")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
     *     // the encoded portion is returned
     *     check(uuid.simple().encodeLower(Uuid.encodeBuffer()) == "936da01f9abd4d9d80c702af85c822a8")
     *     // the buffer is mutated directly, and trailing contents remains
     *     var buf = UByteArray(36) { 33u.toUByte() }
     *     check(uuid.simple().encodeLower(buf) == "936da01f9abd4d9d80c702af85c822a8")
     *     check(((buf as Any?) as List<Any?>) == (("936da01f9abd4d9d80c702af85c822a8!!!!".encodeToByteArray() as Any?) as List<Any?>))
     *     return Result.Ok<Unit, Error>(Unit)
     * }
     * return Result.Ok<Unit, Error>(Unit)
     * ```
     * * /
     */
    public open fun encodeLower(buffer: MutableList<UByte>): String = encodeSimple(this.value.asBytes(), buffer, false)

    /**
     * Writes the [Uuid] as an upper-case simple string to `buffer`,
     * and returns the subslice of the buffer that contains the encoded UUID.
     *
     * [Uuid]: ../struct.Uuid.html
     *
     * # Panics
     *
     * Panics if the buffer is not large enough: it must have length at least
     * [Length]. [Uuid.encodeBuffer] can be used to get a
     * sufficiently-large temporary buffer.
     *
     * [Length]: #associatedconstant.LENGTH
     * [Uuid.encodeBuffer]: ../struct.Uuid.html#method.encodeBuffer
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     * import uuid.Error
     * import uuid.Uuid
     *
     * fun main(): Result<Unit, Error> {
     *     val uuid = when (val tryResult = Uuid.parseStr("936da01f9abd4d9d80c702af85c822a8")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
     *     // the encoded portion is returned
     *     check(uuid.simple().encodeUpper(Uuid.encodeBuffer()) == "936DA01F9ABD4D9D80C702AF85C822A8")
     *     // the buffer is mutated directly, and trailing contents remains
     *     var buf = UByteArray(36) { 33u.toUByte() }
     *     check(uuid.simple().encodeUpper(buf) == "936DA01F9ABD4D9D80C702AF85C822A8")
     *     check(((buf as Any?) as List<Any?>) == (("936DA01F9ABD4D9D80C702AF85C822A8!!!!".encodeToByteArray() as Any?) as List<Any?>))
     *     return Result.Ok<Unit, Error>(Unit)
     * }
     * return Result.Ok<Unit, Error>(Unit)
     * ```
     * * /
     */
    public open fun encodeUpper(buffer: MutableList<UByte>): String = encodeSimple(this.value.asBytes(), buffer, true)

    /**
     * Get a reference to the underlying [Uuid].
     *
     * # Examples
     *
     * ```kotlin
     * import uuid.Uuid
     *
     * val simple = Uuid.nil().simple()
     * check(simple.asUuid() == Uuid.nil())
     * ```
     */
    public open fun asUuid(): Uuid = this.value

    /**
     * Consumes the [Simple], returning the underlying [Uuid].
     *
     * # Examples
     *
     * ```kotlin
     * import uuid.Uuid
     *
     * val simple = Uuid.nil().simple()
     * check(simple.intoUuid() == Uuid.nil())
     * ```
     */
    public open fun intoUuid(): Uuid = this.value

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { this.fmt(f); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public open fun fmtLowerHex(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { f.append(this.encodeLower(MutableList(Simple.LENGTH) { 0u.toUByte() })); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public open fun fmtUpperHex(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { f.append(this.encodeUpper(MutableList(Simple.LENGTH) { 0u.toUByte() })); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public override fun asRef(): Uuid = this.value

    public open fun borrow(): Uuid = this.value

    public companion object {
        public operator fun invoke(value: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Simple = Simple(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Simple = Simple(fieldStorage, fieldLayout)

        public fun default(): Simple = Simple(Uuid.default())

        /**
         * The length of a simple [Uuid] string.
         *
         * [Uuid]: ../struct.Uuid.html
         */
        public val LENGTH: Int = 32

        /**
         * Creates a [Simple] from a [Uuid].
         *
         * [Uuid]: ../struct.Uuid.html
         * [Simple]: struct.Simple.html
         */
        public fun fromUuid(uuid: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Simple = Simple(uuid, fieldLayout = fieldLayout)

        public fun fromStr(s: String, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Result<Simple, Error> = parseSimple(s.encodeToByteArray().map { it.toUByte() }).map({ b -> Simple(Uuid(b), fieldLayout = fieldLayout) }).mapErr({ invalid -> invalid.intoErr() })

        public fun from(f: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Simple = Simple(f, fieldLayout = fieldLayout)
    }
}

/**
 * Format a [Uuid] as a URN string, like
 * `urn: uuid: 67e55044 - 10b1 - 426f - 9247 - bb680e5fe0c8`.
 */
public open class Urn internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout(),
) : AsRef<Uuid> {
    public var field0: Uuid
        get() = value
        set(v) {
            value = v
        }

    public var value: Uuid
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) { fieldLayout.writeNative(fieldStorage.rawAddress, value) }

    internal constructor(value: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Urn> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Urn(ptr, layout) }, { it.value })

    public open fun clone(): Urn = Urn(value, fieldLayout)

    /**
     * Writes the [Uuid] as a lower-case URN string to
     * `buffer`, and returns the subslice of the buffer that contains the
     * encoded UUID.
     *
     * This is slightly more efficient than using the formatting
     * infrastructure as it avoids virtual calls, and may avoid
     * double buffering.
     *
     * [Uuid]: ../struct.Uuid.html
     *
     * # Panics
     *
     * Panics if the buffer is not large enough: it must have length at least
     * [Length]. [Uuid.encodeBuffer] can be used to get a
     * sufficiently-large temporary buffer.
     *
     * [Length]: #associatedconstant.LENGTH
     * [Uuid.encodeBuffer]: ../struct.Uuid.html#method.encodeBuffer
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     * import uuid.Error
     * import uuid.Uuid
     *
     * fun main(): Result<Unit, Error> {
     *     val uuid = when (val tryResult = Uuid.parseStr("936DA01f9abd4d9d80c702af85c822a8")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
     *     // the encoded portion is returned
     *     check(uuid.urn().encodeLower(Uuid.encodeBuffer()) == "urn:uuid:936da01f-9abd-4d9d-80c7-02af85c822a8")
     *     // the buffer is mutated directly, and trailing contents remains
     *     var buf = UByteArray(49) { 33u.toUByte() }
     *     uuid.urn().encodeLower(buf)
     *     check(uuid.urn().encodeLower(buf) == "urn:uuid:936da01f-9abd-4d9d-80c7-02af85c822a8")
     *     check(((buf as Any?) as List<Any?>) == (("urn:uuid:936da01f-9abd-4d9d-80c7-02af85c822a8!!!!".encodeToByteArray() as Any?) as List<Any?>))
     *     return Result.Ok<Unit, Error>(Unit)
     * }
     * return Result.Ok<Unit, Error>(Unit)
     * ```
     * * /
     */
    public open fun encodeLower(buffer: MutableList<UByte>): String = encodeUrn(this.value.asBytes(), buffer, false)

    /**
     * Writes the [Uuid] as an upper-case URN string to
     * `buffer`, and returns the subslice of the buffer that contains the
     * encoded UUID.
     *
     * This is slightly more efficient than using the formatting
     * infrastructure as it avoids virtual calls, and may avoid
     * double buffering.
     *
     * [Uuid]: ../struct.Uuid.html
     *
     * # Panics
     *
     * Panics if the buffer is not large enough: it must have length at least
     * [Length]. [Uuid.encodeBuffer] can be used to get a
     * sufficiently-large temporary buffer.
     *
     * [Length]: #associatedconstant.LENGTH
     * [Uuid.encodeBuffer]: ../struct.Uuid.html#method.encodeBuffer
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     * import uuid.Error
     * import uuid.Uuid
     *
     * fun main(): Result<Unit, Error> {
     *     val uuid = when (val tryResult = Uuid.parseStr("936da01f9abd4d9d80c702af85c822a8")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
     *     // the encoded portion is returned
     *     check(uuid.urn().encodeUpper(Uuid.encodeBuffer()) == "urn:uuid:936DA01F-9ABD-4D9D-80C7-02AF85C822A8")
     *     // the buffer is mutated directly, and trailing contents remains
     *     var buf = UByteArray(49) { 33u.toUByte() }
     *     check(uuid.urn().encodeUpper(buf) == "urn:uuid:936DA01F-9ABD-4D9D-80C7-02AF85C822A8")
     *     check(((buf as Any?) as List<Any?>) == (("urn:uuid:936DA01F-9ABD-4D9D-80C7-02AF85C822A8!!!!".encodeToByteArray() as Any?) as List<Any?>))
     *     return Result.Ok<Unit, Error>(Unit)
     * }
     * return Result.Ok<Unit, Error>(Unit)
     * ```
     * * /
     */
    public open fun encodeUpper(buffer: MutableList<UByte>): String = encodeUrn(this.value.asBytes(), buffer, true)

    /**
     * Get a reference to the underlying [Uuid].
     *
     * # Examples
     *
     * ```kotlin
     * import uuid.Uuid
     *
     * val urn = Uuid.nil().urn()
     * check(urn.asUuid() == Uuid.nil())
     * ```
     */
    public open fun asUuid(): Uuid = this.value

    /**
     * Consumes the [Urn], returning the underlying [Uuid].
     *
     * # Examples
     *
     * ```kotlin
     * import uuid.Uuid
     *
     * val urn = Uuid.nil().urn()
     * check(urn.intoUuid() == Uuid.nil())
     * ```
     */
    public open fun intoUuid(): Uuid = this.value

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { this.fmt(f); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public open fun fmtLowerHex(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { f.append(this.encodeLower(MutableList(Urn.LENGTH) { 0u.toUByte() })); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public open fun fmtUpperHex(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { f.append(this.encodeUpper(MutableList(Urn.LENGTH) { 0u.toUByte() })); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public override fun asRef(): Uuid = this.value

    public open fun borrow(): Uuid = this.value

    public companion object {
        public operator fun invoke(value: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Urn = Urn(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Urn = Urn(fieldStorage, fieldLayout)

        public fun default(): Urn = Urn(Uuid.default())

        /**
         * The length of a URN [Uuid] string.
         *
         * [Uuid]: ../struct.Uuid.html
         */
        public val LENGTH: Int = 45

        /**
         * Creates a [Urn] from a [Uuid].
         *
         * [Uuid]: ../struct.Uuid.html
         * [Urn]: struct.Urn.html
         */
        public fun fromUuid(uuid: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Urn = Urn(uuid, fieldLayout = fieldLayout)

        public fun fromStr(s: String, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Result<Urn, Error> = parseUrn(s.encodeToByteArray().map { it.toUByte() }).map({ b -> Urn(Uuid(b), fieldLayout = fieldLayout) }).mapErr({ invalid -> invalid.intoErr() })

        public fun from(f: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Urn = Urn(f, fieldLayout = fieldLayout)
    }
}

/**
 * Format a [Uuid] as a braced hyphenated string, like
 * `( 67e55044 - 10b1 - 426f - 9247 - bb680e5fe0c8 )`.
 */
public open class Braced internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout(),
) : AsRef<Uuid> {
    public var field0: Uuid
        get() = value
        set(v) {
            value = v
        }

    public var value: Uuid
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) { fieldLayout.writeNative(fieldStorage.rawAddress, value) }

    internal constructor(value: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Braced> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Braced(ptr, layout) }, { it.value })

    public open fun clone(): Braced = Braced(value, fieldLayout)

    /**
     * Writes the [Uuid] as a lower-case hyphenated string surrounded by
     * braces to `buffer`, and returns the subslice of the buffer that contains
     * the encoded UUID.
     *
     * This is slightly more efficient than using the formatting
     * infrastructure as it avoids virtual calls, and may avoid
     * double buffering.
     *
     * [Uuid]: ../struct.Uuid.html
     *
     * # Panics
     *
     * Panics if the buffer is not large enough: it must have length at least
     * [Length]. [Uuid.encodeBuffer] can be used to get a
     * sufficiently-large temporary buffer.
     *
     * [Length]: #associatedconstant.LENGTH
     * [Uuid.encodeBuffer]: ../struct.Uuid.html#method.encodeBuffer
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     * import uuid.Error
     * import uuid.Uuid
     *
     * fun main(): Result<Unit, Error> {
     *     val uuid = when (val tryResult = Uuid.parseStr("936DA01f9abd4d9d80c702af85c822a8")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
     *     // the encoded portion is returned
     *     check(uuid.braced().encodeLower(Uuid.encodeBuffer()) == "{936da01f-9abd-4d9d-80c7-02af85c822a8}")
     *     // the buffer is mutated directly, and trailing contents remains
     *     var buf = UByteArray(40) { 33u.toUByte() }
     *     uuid.braced().encodeLower(buf)
     *     check(((buf as Any?) as List<Any?>) == (("{936da01f-9abd-4d9d-80c7-02af85c822a8}!!".encodeToByteArray() as Any?) as List<Any?>))
     *     return Result.Ok<Unit, Error>(Unit)
     * }
     * return Result.Ok<Unit, Error>(Unit)
     * ```
     * * /
     */
    public open fun encodeLower(buffer: MutableList<UByte>): String = encodeBraced(this.value.asBytes(), buffer, false)

    /**
     * Writes the [Uuid] as an upper-case hyphenated string surrounded by
     * braces to `buffer`, and returns the subslice of the buffer that contains
     * the encoded UUID.
     *
     * This is slightly more efficient than using the formatting
     * infrastructure as it avoids virtual calls, and may avoid
     * double buffering.
     *
     * [Uuid]: ../struct.Uuid.html
     *
     * # Panics
     *
     * Panics if the buffer is not large enough: it must have length at least
     * [Length]. [Uuid.encodeBuffer] can be used to get a
     * sufficiently-large temporary buffer.
     *
     * [Length]: #associatedconstant.LENGTH
     * [Uuid.encodeBuffer]: ../struct.Uuid.html#method.encodeBuffer
     *
     * # Examples
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     * import uuid.Error
     * import uuid.Uuid
     *
     * fun main(): Result<Unit, Error> {
     *     val uuid = when (val tryResult = Uuid.parseStr("936da01f9abd4d9d80c702af85c822a8")) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
     *     // the encoded portion is returned
     *     check(uuid.braced().encodeUpper(Uuid.encodeBuffer()) == "{936DA01F-9ABD-4D9D-80C7-02AF85C822A8}")
     *     // the buffer is mutated directly, and trailing contents remains
     *     var buf = UByteArray(40) { 33u.toUByte() }
     *     uuid.braced().encodeUpper(buf)
     *     check(((buf as Any?) as List<Any?>) == (("{936DA01F-9ABD-4D9D-80C7-02AF85C822A8}!!".encodeToByteArray() as Any?) as List<Any?>))
     *     return Result.Ok<Unit, Error>(Unit)
     * }
     * return Result.Ok<Unit, Error>(Unit)
     * ```
     * * /
     */
    public open fun encodeUpper(buffer: MutableList<UByte>): String = encodeBraced(this.value.asBytes(), buffer, true)

    /**
     * Get a reference to the underlying [Uuid].
     *
     * # Examples
     *
     * ```kotlin
     * import uuid.Uuid
     *
     * val braced = Uuid.nil().braced()
     * check(braced.asUuid() == Uuid.nil())
     * ```
     */
    public open fun asUuid(): Uuid = this.value

    /**
     * Consumes the [Braced], returning the underlying [Uuid].
     *
     * # Examples
     *
     * ```kotlin
     * import uuid.Uuid
     *
     * val braced = Uuid.nil().braced()
     * check(braced.intoUuid() == Uuid.nil())
     * ```
     */
    public open fun intoUuid(): Uuid = this.value

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { this.fmt(f); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public open fun fmtLowerHex(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { f.append(this.encodeLower(MutableList(Braced.LENGTH) { 0u.toUByte() })); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public open fun fmtUpperHex(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { f.append(this.encodeUpper(MutableList(Braced.LENGTH) { 0u.toUByte() })); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    public override fun asRef(): Uuid = this.value

    public open fun borrow(): Uuid = this.value

    public companion object {
        public operator fun invoke(value: Uuid, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Braced = Braced(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<Uuid> = UnresolvedTypeLayout()): Braced = Braced(fieldStorage, fieldLayout)

        public fun default(): Braced = Braced(Uuid.default())

        /**
         * The length of a braced [Uuid] string.
         *
         * [Uuid]: ../struct.Uuid.html
         */
        public val LENGTH: Int = 38

        /**
         * Creates a [Braced] from a [Uuid].
         *
         * [Uuid]: ../struct.Uuid.html
         * [Braced]: struct.Braced.html
         */
        public fun fromUuid(uuid: Uuid): Braced = Braced(uuid)

        public fun fromStr(s: String): Result<Braced, Error> = parseBraced(s.encodeToByteArray().map { it.toUByte() }).map({ b -> Braced(Uuid(b)) }).mapErr({ invalid -> invalid.intoErr() })

        public fun from(f: Uuid): Braced = Braced(f)
    }
}

/**
 * Get a [Hyphenated] formatter.
 */
public fun Uuid.hyphenated(): Hyphenated = Hyphenated(this, fieldLayout = UnresolvedTypeLayout<Uuid>())

/**
 * Get a borrowed [Hyphenated] formatter.
 */
public fun Uuid.asHyphenated(): Hyphenated = transmute(this)

/**
 * Get a [Simple] formatter.
 */
public fun Uuid.simple(): Simple = Simple(this, fieldLayout = UnresolvedTypeLayout<Uuid>())

/**
 * Get a borrowed [Simple] formatter.
 */
public fun Uuid.asSimple(): Simple = transmute(this)

/**
 * Get a [Urn] formatter.
 */
public fun Uuid.urn(): Urn = Urn(this, fieldLayout = UnresolvedTypeLayout<Uuid>())

/**
 * Get a borrowed [Urn] formatter.
 */
public fun Uuid.asUrn(): Urn = transmute(this)

/**
 * Get a [Braced] formatter.
 */
public fun Uuid.braced(): Braced = Braced(this)

/**
 * Get a borrowed [Braced] formatter.
 */
public fun Uuid.asBraced(): Braced = transmute(this)

public val UPPER: UByteArray = ubyteArrayOf(48u.toUByte(), 49u.toUByte(), 50u.toUByte(), 51u.toUByte(), 52u.toUByte(), 53u.toUByte(), 54u.toUByte(), 55u.toUByte(), 56u.toUByte(), 57u.toUByte(), 65u.toUByte(), 66u.toUByte(), 67u.toUByte(), 68u.toUByte(), 69u.toUByte(), 70u.toUByte())

public val LOWER: UByteArray = ubyteArrayOf(48u.toUByte(), 49u.toUByte(), 50u.toUByte(), 51u.toUByte(), 52u.toUByte(), 53u.toUByte(), 54u.toUByte(), 55u.toUByte(), 56u.toUByte(), 57u.toUByte(), 97u.toUByte(), 98u.toUByte(), 99u.toUByte(), 100u.toUByte(), 101u.toUByte(), 102u.toUByte())

internal fun formatSimple(src: UByteArray, upper: Boolean): UByteArray {
    val lut =
        if (upper) {
            UPPER
        } else {
            LOWER
        }
    val dst = MutableList(32) { 0 }
    var i = 0
    while (i < 16) {
        val x = src[i]
        dst[i * 2] = lut[((x.toUInt() shr 4).toUByte()).toInt()]
        dst[i * 2 + 1] = lut[(x and 0x0fu.toUByte()).toInt()]
        i += 1
    }
    return dst
}

internal fun formatHyphenated(src: UByteArray, upper: Boolean): UByteArray {
    val lut =
        if (upper) {
            UPPER
        } else {
            LOWER
        }
    val groups = listOf(Pair(0, 8), Pair(9, 13), Pair(14, 18), Pair(19, 23), Pair(24, 36))
    val dst = MutableList(36) { 0 }
    var groupIdx = 0
    var i = 0
    while (groupIdx < 5) {
        val (start, end) = groups[groupIdx]
        var j = start
        while (j < end) {
            val x = src[i]
            i += 1
            dst[j] = lut[((x.toUInt() shr 4).toUByte()).toInt()]
            dst[j + 1] = lut[(x and 0x0fu.toUByte()).toInt()]
            j += 2
        }
        if (groupIdx < 4) {
            dst[end] = 45u.toUByte()
        }
        groupIdx += 1
    }
    return dst
}

internal fun encodeSimple(src: UByteArray, buffer: MutableList<UByte>, upper: Boolean): String {
    val buf = buffer.subList(0, Simple.LENGTH)
    var buf1: UByteArray = buf.toUByteArray()
    buf1 = formatSimple(src, upper)
    // SAFETY: The encoded buffer is ASCII encoded
    return fromUtf8UncheckedMut(buf1.toMutableList())
}

internal fun encodeHyphenated(src: UByteArray, buffer: MutableList<UByte>, upper: Boolean): String {
    val buf = buffer.subList(0, Hyphenated.LENGTH)
    var buf1: UByteArray = buf.toUByteArray()
    buf1 = formatHyphenated(src, upper)
    // SAFETY: The encoded buffer is ASCII encoded
    return fromUtf8UncheckedMut(buf1.toMutableList())
}

internal fun encodeBraced(src: UByteArray, buffer: MutableList<UByte>, upper: Boolean): String {
    open class Braced(
        public var openCurly: UByte,
        public var hyphenated: UByteArray,
        public var closeCurly: UByte,
    )
    fun localTypeLayoutL257C11(): TypeLayout<Braced> =
        object : TypeLayout<Braced> {
            override val alignBytes: Long = 1L
            private val off2: Long = alignUpBytes((1L + ((Hyphenated.LENGTH).toLong() * (PrimitiveLayouts.U8).strideBytes)), 1L)
            override val sizeBytes: Long = alignUpBytes((off2 + 1L), 1L)
            override fun readNative(addr: Long): Braced =
                Braced(
                    (PrimitiveLayouts.U8).readNative(addr),
                    (PrimitiveArrayLayouts.uByteArray(Hyphenated.LENGTH)).readNative(addr + 1L),
                    (PrimitiveLayouts.U8).readNative(addr + off2),
                )
            override fun writeNative(addr: Long, value: Braced) {
                (PrimitiveLayouts.U8).writeNative(addr, value.openCurly)
                (PrimitiveArrayLayouts.uByteArray(Hyphenated.LENGTH)).writeNative(addr + 1L, value.hyphenated)
                (PrimitiveLayouts.U8).writeNative(addr + off2, value.closeCurly)
            }
            override fun readBytes(buf: ByteArray, offset: Int): Braced =
                Braced(
                    (PrimitiveLayouts.U8).readBytes(buf, offset),
                    (PrimitiveArrayLayouts.uByteArray(Hyphenated.LENGTH)).readBytes(buf, offset + 1),
                    (PrimitiveLayouts.U8).readBytes(buf, offset + off2.toInt()),
                )
            override fun writeBytes(buf: ByteArray, offset: Int, value: Braced) {
                (PrimitiveLayouts.U8).writeBytes(buf, offset, value.openCurly)
                (PrimitiveArrayLayouts.uByteArray(Hyphenated.LENGTH)).writeBytes(buf, offset + 1, value.hyphenated)
                (PrimitiveLayouts.U8).writeBytes(buf, offset + off2.toInt(), value.closeCurly)
            }
        }
    val buf = buffer.subList(0, Hyphenated.LENGTH + 2)
    var buf1: UByteArray = buf.toUByteArray()
    val braced = Braced(openCurly = 123u.toUByte(), hyphenated = formatHyphenated(src, upper), closeCurly = 125u.toUByte())
    buf1 = transmuteWithLayouts<Braced, UByteArray>(braced, localTypeLayoutL257C11(), UnresolvedTypeLayout<UByteArray>())
    // SAFETY: The encoded buffer is ASCII encoded
    return fromUtf8UncheckedMut(buf1.toMutableList())
}

internal fun encodeUrn(src: UByteArray, buffer: MutableList<UByte>, upper: Boolean): String {
    val buf = buffer.subList(0, Urn.LENGTH)
    run { val dstTmp0 = buf; val srcTmp0 = ("urn:uuid:".encodeToByteArray()); for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0] }
    val dst = buf.subList(9, (9 + Hyphenated.LENGTH))
    var dst1: UByteArray = dst.toUByteArray()
    dst1 = formatHyphenated(src, upper)
    // SAFETY: The encoded buffer is ASCII encoded
    return fromUtf8UncheckedMut(buf)
}

public fun fromUuid(f: Hyphenated): Uuid = f.intoUuid()

public fun fromUuid(f: Simple): Uuid = f.intoUuid()

public fun fromUuid(f: Urn): Uuid = f.intoUuid()

public fun fromUuid(f: Braced): Uuid = f.intoUuid()
