// port-lint: source fmt.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.uuid

import io.github.kotlinmania.rustlang.core.borrow.Borrow
import io.github.kotlinmania.rustlang.core.clone.Clone
import io.github.kotlinmania.rustlang.core.cmp.Ord
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.default.Default
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.panic.unwindsafe.RefUnwindSafe
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer
import io.github.kotlinmania.uuid.external.UuidReadableVisitor
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Format a [Uuid] as a hyphenated string, like
 * `67e55044-10b1-426f-9247-bb680e5fe0c8`.
 */
public class Hyphenated internal constructor(
    private val uuid: Uuid,
) : Comparable<Hyphenated>,
    Clone<Hyphenated>,
    AsRef<Uuid>,
    Borrow<Uuid>,
    Ord<Hyphenated>,
    RefUnwindSafe,
    Serialize {
    override fun clone(): Hyphenated = Hyphenated(uuid.clone())

    public fun encodeLower(buffer: ByteArray): String = encodeHyphenated(uuid.rawBytes(), buffer, upper = false)

    public fun encodeUpper(buffer: ByteArray): String = encodeHyphenated(uuid.rawBytes(), buffer, upper = true)

    public fun asUuid(): Uuid = uuid

    override fun asRef(): Uuid = uuid

    override fun borrow(): Uuid = uuid

    public fun intoUuid(): Uuid = uuid

    public fun fmt(): String = toString()

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        DebugTuple(out, "Hyphenated")
            .fieldWith { uuid.fmtDebug(it) }
            .finish()
    }

    public fun debugString(): String = buildString { fmtDebug(this) }

    override fun compareTo(other: Hyphenated): Int = uuid.compareTo(other.uuid)

    override fun eq(other: Hyphenated): Boolean = uuid.eq(other.uuid)

    override fun cmp(other: Hyphenated): Ordering = uuid.cmp(other.uuid)

    override fun partialCmp(other: Hyphenated): Ordering = cmp(other)

    override fun max(other: Hyphenated): Hyphenated =
        if (cmp(other) == Ordering.Greater) this else other

    override fun min(other: Hyphenated): Hyphenated =
        if (cmp(other) == Ordering.Greater) other else this

    override fun clamp(min: Hyphenated, max: Hyphenated): Hyphenated {
        require(min <= max) { "min must be less than or equal to max" }
        return when {
            this < min -> min
            this > max -> max
            else -> this
        }
    }

    override fun equals(other: Any?): Boolean = other is Hyphenated && uuid == other.uuid

    override fun hashCode(): Int = uuid.hashCode()

    override fun toString(): String = encodeLower(ByteArray(LENGTH))

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        serializer.serializeStr(encodeLower(ByteArray(LENGTH)))

    public companion object :
        Deserialize<Hyphenated>,
        Default<Hyphenated> {
        /**
         * The length of a hyphenated UUID string.
         */
        public const val LENGTH: Int = 36

        override fun default(): Hyphenated = Hyphenated(Uuid.nil())

        /**
         * Creates a [Hyphenated] formatter from a [Uuid].
         */
        public fun fromUuid(uuid: Uuid): Hyphenated = Hyphenated(uuid)

        /**
         * Creates a [Hyphenated] formatter from a [Uuid].
         */
        public fun from(uuid: Uuid): Hyphenated = Hyphenated(uuid)

        /**
         * Parses a hyphenated UUID formatter from a string, returning null on invalid input.
         */
        public fun parseOrNull(input: String): Hyphenated? = parse(input).getOrNull()

        /**
         * Parses a hyphenated UUID formatter from a string.
         */
        @HiddenFromObjC
        public fun fromStr(input: String): Result<Hyphenated> = parse(input)

        /**
         * Parses a hyphenated UUID formatter from a string, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun fromStrRust(input: String): RustResult<Hyphenated, Error> = parseRust(input)

        /**
         * Parses a hyphenated UUID formatter.
         */
        @HiddenFromObjC
        public fun parse(input: String): Result<Hyphenated> =
            parseRust(input).toKotlinResult()

        /**
         * Parses a hyphenated UUID formatter, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun parseRust(input: String): RustResult<Hyphenated, Error> =
            parseHyphenatedRust(input.encodeToByteArray())
                .map { Hyphenated(Uuid.fromBytes(it)) }
                .mapErr(InvalidUuid::intoErr)

        override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Hyphenated> =
            deserializer.deserializeStr(
                UuidReadableVisitor(
                    expectingMessage = "a UUID string in the hyphenated format",
                    fromStr = { str -> fromStr(str) },
                    fromSlice = { slice -> Uuid.fromSlice(slice).map { Hyphenated(it) } },
                    fromBytes = { bytes -> Result.success(Hyphenated(Uuid.fromBytes(bytes))) },
                ),
            )
    }
}

/**
 * Format a [Uuid] as a simple string, like
 * `67e5504410b1426f9247bb680e5fe0c8`.
 */
public class Simple internal constructor(
    private val uuid: Uuid,
) : Comparable<Simple>,
    Clone<Simple>,
    AsRef<Uuid>,
    Borrow<Uuid>,
    Ord<Simple>,
    RefUnwindSafe,
    Serialize {
    override fun clone(): Simple = Simple(uuid.clone())

    public fun encodeLower(buffer: ByteArray): String = encodeSimple(uuid.rawBytes(), buffer, upper = false)

    public fun encodeUpper(buffer: ByteArray): String = encodeSimple(uuid.rawBytes(), buffer, upper = true)

    public fun asUuid(): Uuid = uuid

    override fun asRef(): Uuid = uuid

    override fun borrow(): Uuid = uuid

    public fun intoUuid(): Uuid = uuid

    public fun fmt(): String = toString()

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        DebugTuple(out, "Simple")
            .fieldWith { uuid.fmtDebug(it) }
            .finish()
    }

    public fun debugString(): String = buildString { fmtDebug(this) }

    override fun compareTo(other: Simple): Int = uuid.compareTo(other.uuid)

    override fun eq(other: Simple): Boolean = uuid.eq(other.uuid)

    override fun cmp(other: Simple): Ordering = uuid.cmp(other.uuid)

    override fun partialCmp(other: Simple): Ordering = cmp(other)

    override fun max(other: Simple): Simple =
        if (cmp(other) == Ordering.Greater) this else other

    override fun min(other: Simple): Simple =
        if (cmp(other) == Ordering.Greater) other else this

    override fun clamp(min: Simple, max: Simple): Simple {
        require(min <= max) { "min must be less than or equal to max" }
        return when {
            this < min -> min
            this > max -> max
            else -> this
        }
    }

    override fun equals(other: Any?): Boolean = other is Simple && uuid == other.uuid

    override fun hashCode(): Int = uuid.hashCode()

    override fun toString(): String = encodeLower(ByteArray(LENGTH))

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        serializer.serializeStr(encodeLower(ByteArray(LENGTH)))

    public companion object :
        Deserialize<Simple>,
        Default<Simple> {
        /**
         * The length of a simple UUID string.
         */
        public const val LENGTH: Int = 32

        override fun default(): Simple = Simple(Uuid.nil())

        /**
         * Creates a [Simple] formatter from a [Uuid].
         */
        public fun fromUuid(uuid: Uuid): Simple = Simple(uuid)

        /**
         * Creates a [Simple] formatter from a [Uuid].
         */
        public fun from(uuid: Uuid): Simple = Simple(uuid)

        /**
         * Parses a simple UUID formatter from a string, returning null on invalid input.
         */
        public fun parseOrNull(input: String): Simple? = parse(input).getOrNull()

        /**
         * Parses a simple UUID formatter from a string.
         */
        @HiddenFromObjC
        public fun fromStr(input: String): Result<Simple> = parse(input)

        /**
         * Parses a simple UUID formatter from a string, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun fromStrRust(input: String): RustResult<Simple, Error> = parseRust(input)

        /**
         * Parses a simple UUID formatter.
         */
        @HiddenFromObjC
        public fun parse(input: String): Result<Simple> =
            parseRust(input).toKotlinResult()

        /**
         * Parses a simple UUID formatter, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun parseRust(input: String): RustResult<Simple, Error> =
            parseSimpleRust(input.encodeToByteArray())
                .map { Simple(Uuid.fromBytes(it)) }
                .mapErr(InvalidUuid::intoErr)

        override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Simple> =
            deserializer.deserializeStr(
                UuidReadableVisitor(
                    expectingMessage = "a UUID string in the simple format",
                    fromStr = { str -> fromStr(str) },
                    fromSlice = { slice -> Uuid.fromSlice(slice).map { Simple(it) } },
                    fromBytes = { bytes -> Result.success(Simple(Uuid.fromBytes(bytes))) },
                ),
            )
    }
}

/**
 * Format a [Uuid] as a URN string, like
 * `urn:uuid:67e55044-10b1-426f-9247-bb680e5fe0c8`.
 */
public class Urn internal constructor(
    private val uuid: Uuid,
) : Comparable<Urn>,
    Clone<Urn>,
    AsRef<Uuid>,
    Borrow<Uuid>,
    Ord<Urn>,
    RefUnwindSafe,
    Serialize {
    override fun clone(): Urn = Urn(uuid.clone())

    public fun encodeLower(buffer: ByteArray): String = encodeUrn(uuid.rawBytes(), buffer, upper = false)

    public fun encodeUpper(buffer: ByteArray): String = encodeUrn(uuid.rawBytes(), buffer, upper = true)

    public fun asUuid(): Uuid = uuid

    override fun asRef(): Uuid = uuid

    override fun borrow(): Uuid = uuid

    public fun intoUuid(): Uuid = uuid

    public fun fmt(): String = toString()

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        DebugTuple(out, "Urn")
            .fieldWith { uuid.fmtDebug(it) }
            .finish()
    }

    public fun debugString(): String = buildString { fmtDebug(this) }

    override fun compareTo(other: Urn): Int = uuid.compareTo(other.uuid)

    override fun eq(other: Urn): Boolean = uuid.eq(other.uuid)

    override fun cmp(other: Urn): Ordering = uuid.cmp(other.uuid)

    override fun partialCmp(other: Urn): Ordering = cmp(other)

    override fun max(other: Urn): Urn =
        if (cmp(other) == Ordering.Greater) this else other

    override fun min(other: Urn): Urn =
        if (cmp(other) == Ordering.Greater) other else this

    override fun clamp(min: Urn, max: Urn): Urn {
        require(min <= max) { "min must be less than or equal to max" }
        return when {
            this < min -> min
            this > max -> max
            else -> this
        }
    }

    override fun equals(other: Any?): Boolean = other is Urn && uuid == other.uuid

    override fun hashCode(): Int = uuid.hashCode()

    override fun toString(): String = encodeLower(ByteArray(LENGTH))

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        serializer.serializeStr(encodeLower(ByteArray(LENGTH)))

    public companion object :
        Deserialize<Urn>,
        Default<Urn> {
        /**
         * The length of a URN UUID string.
         */
        public const val LENGTH: Int = 45

        override fun default(): Urn = Urn(Uuid.nil())

        /**
         * Creates a [Urn] formatter from a [Uuid].
         */
        public fun fromUuid(uuid: Uuid): Urn = Urn(uuid)

        /**
         * Creates a [Urn] formatter from a [Uuid].
         */
        public fun from(uuid: Uuid): Urn = Urn(uuid)

        /**
         * Parses a URN UUID formatter from a string, returning null on invalid input.
         */
        public fun parseOrNull(input: String): Urn? = parse(input).getOrNull()

        /**
         * Parses a URN UUID formatter from a string.
         */
        @HiddenFromObjC
        public fun fromStr(input: String): Result<Urn> = parse(input)

        /**
         * Parses a URN UUID formatter from a string, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun fromStrRust(input: String): RustResult<Urn, Error> = parseRust(input)

        /**
         * Parses a URN UUID formatter.
         */
        @HiddenFromObjC
        public fun parse(input: String): Result<Urn> =
            parseRust(input).toKotlinResult()

        /**
         * Parses a URN UUID formatter, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun parseRust(input: String): RustResult<Urn, Error> =
            parseUrnRust(input.encodeToByteArray())
                .map { Urn(Uuid.fromBytes(it)) }
                .mapErr(InvalidUuid::intoErr)

        override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Urn> =
            deserializer.deserializeStr(
                UuidReadableVisitor(
                    expectingMessage = "a UUID string in the URN format",
                    fromStr = { str -> fromStr(str) },
                    fromSlice = { slice -> Uuid.fromSlice(slice).map { Urn(it) } },
                    fromBytes = { bytes -> Result.success(Urn(Uuid.fromBytes(bytes))) },
                ),
            )
    }
}

/**
 * Format a [Uuid] as a braced hyphenated string, like
 * `{67e55044-10b1-426f-9247-bb680e5fe0c8}`.
 */
public class Braced internal constructor(
    private val uuid: Uuid,
) : Comparable<Braced>,
    Clone<Braced>,
    AsRef<Uuid>,
    Borrow<Uuid>,
    Ord<Braced>,
    RefUnwindSafe,
    Serialize {
    override fun clone(): Braced = Braced(uuid.clone())

    public fun encodeLower(buffer: ByteArray): String = encodeBraced(uuid.rawBytes(), buffer, upper = false)

    public fun encodeUpper(buffer: ByteArray): String = encodeBraced(uuid.rawBytes(), buffer, upper = true)

    public fun asUuid(): Uuid = uuid

    override fun asRef(): Uuid = uuid

    override fun borrow(): Uuid = uuid

    public fun intoUuid(): Uuid = uuid

    public fun fmt(): String = toString()

    @HiddenFromObjC
    public fun fmtDebug(out: StringBuilder) {
        DebugTuple(out, "Braced")
            .fieldWith { uuid.fmtDebug(it) }
            .finish()
    }

    public fun debugString(): String = buildString { fmtDebug(this) }

    override fun compareTo(other: Braced): Int = uuid.compareTo(other.uuid)

    override fun eq(other: Braced): Boolean = uuid.eq(other.uuid)

    override fun cmp(other: Braced): Ordering = uuid.cmp(other.uuid)

    override fun partialCmp(other: Braced): Ordering = cmp(other)

    override fun max(other: Braced): Braced =
        if (cmp(other) == Ordering.Greater) this else other

    override fun min(other: Braced): Braced =
        if (cmp(other) == Ordering.Greater) other else this

    override fun clamp(min: Braced, max: Braced): Braced {
        require(min <= max) { "min must be less than or equal to max" }
        return when {
            this < min -> min
            this > max -> max
            else -> this
        }
    }

    override fun equals(other: Any?): Boolean = other is Braced && uuid == other.uuid

    override fun hashCode(): Int = uuid.hashCode()

    override fun toString(): String = encodeLower(ByteArray(LENGTH))

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        serializer.serializeStr(encodeLower(ByteArray(LENGTH)))

    public companion object :
        Deserialize<Braced>,
        Default<Braced> {
        /**
         * The length of a braced UUID string.
         */
        public const val LENGTH: Int = 38

        override fun default(): Braced = Braced(Uuid.nil())

        /**
         * Creates a [Braced] formatter from a [Uuid].
         */
        public fun fromUuid(uuid: Uuid): Braced = Braced(uuid)

        /**
         * Creates a [Braced] formatter from a [Uuid].
         */
        public fun from(uuid: Uuid): Braced = Braced(uuid)

        /**
         * Parses a braced UUID formatter from a string, returning null on invalid input.
         */
        public fun parseOrNull(input: String): Braced? = parse(input).getOrNull()

        /**
         * Parses a braced UUID formatter from a string.
         */
        @HiddenFromObjC
        public fun fromStr(input: String): Result<Braced> = parse(input)

        /**
         * Parses a braced UUID formatter from a string, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun fromStrRust(input: String): RustResult<Braced, Error> = parseRust(input)

        /**
         * Parses a braced UUID formatter.
         */
        @HiddenFromObjC
        public fun parse(input: String): Result<Braced> =
            parseRust(input).toKotlinResult()

        /**
         * Parses a braced UUID formatter, returning a Rust [RustResult].
         */
        @HiddenFromObjC
        public fun parseRust(input: String): RustResult<Braced, Error> =
            parseBracedRust(input.encodeToByteArray())
                .map { Braced(Uuid.fromBytes(it)) }
                .mapErr(InvalidUuid::intoErr)

        override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Braced> =
            deserializer.deserializeStr(
                UuidReadableVisitor(
                    expectingMessage = "a UUID string in the braced format",
                    fromStr = { str -> fromStr(str) },
                    fromSlice = { slice -> Uuid.fromSlice(slice).map { Braced(it) } },
                    fromBytes = { bytes -> Result.success(Braced(Uuid.fromBytes(bytes))) },
                ),
            )
    }
}

/**
 * Gets a [Hyphenated] formatter.
 */
public fun Uuid.hyphenated(): Hyphenated = Hyphenated(this)

/**
 * Gets a borrowed [Hyphenated] formatter.
 */
public fun Uuid.asHyphenated(): Hyphenated = Hyphenated(this)

/**
 * Gets a [Simple] formatter.
 */
public fun Uuid.simple(): Simple = Simple(this)

/**
 * Gets a borrowed [Simple] formatter.
 */
public fun Uuid.asSimple(): Simple = Simple(this)

/**
 * Gets a [Urn] formatter.
 */
public fun Uuid.urn(): Urn = Urn(this)

/**
 * Gets a borrowed [Urn] formatter.
 */
public fun Uuid.asUrn(): Urn = Urn(this)

/**
 * Gets a [Braced] formatter.
 */
public fun Uuid.braced(): Braced = Braced(this)

/**
 * Gets a borrowed [Braced] formatter.
 */
public fun Uuid.asBraced(): Braced = Braced(this)

private val UPPER: CharArray = "0123456789ABCDEF".toCharArray()
private val LOWER: CharArray = "0123456789abcdef".toCharArray()

private fun encodeSimple(
    src: ByteArray,
    buffer: ByteArray,
    upper: Boolean,
): String {
    require(buffer.size >= Simple.LENGTH) { "buffer must have length at least ${Simple.LENGTH}" }
    val chars = if (upper) UPPER else LOWER
    var out = 0
    for (byte in src) {
        val value = byte.toInt() and 0xff
        buffer[out] = chars[value ushr 4].code.toByte()
        buffer[out + 1] = chars[value and 0x0f].code.toByte()
        out += 2
    }
    return buffer.decodeToString(0, Simple.LENGTH)
}

private fun encodeHyphenated(
    src: ByteArray,
    buffer: ByteArray,
    upper: Boolean,
): String {
    require(buffer.size >= Hyphenated.LENGTH) { "buffer must have length at least ${Hyphenated.LENGTH}" }
    val chars = if (upper) UPPER else LOWER
    val groups = intArrayOf(4, 2, 2, 2, 6)
    var input = 0
    var out = 0
    for (groupIndex in groups.indices) {
        repeat(groups[groupIndex]) {
            val value = src[input].toInt() and 0xff
            buffer[out] = chars[value ushr 4].code.toByte()
            buffer[out + 1] = chars[value and 0x0f].code.toByte()
            input += 1
            out += 2
        }
        if (groupIndex < groups.lastIndex) {
            buffer[out] = '-'.code.toByte()
            out += 1
        }
    }
    return buffer.decodeToString(0, Hyphenated.LENGTH)
}

private fun encodeBraced(
    src: ByteArray,
    buffer: ByteArray,
    upper: Boolean,
): String {
    require(buffer.size >= Braced.LENGTH) { "buffer must have length at least ${Braced.LENGTH}" }
    buffer[0] = '{'.code.toByte()
    val inner = ByteArray(Hyphenated.LENGTH)
    encodeHyphenated(src, inner, upper)
    inner.copyInto(buffer, destinationOffset = 1)
    buffer[Braced.LENGTH - 1] = '}'.code.toByte()
    return buffer.decodeToString(0, Braced.LENGTH)
}

private fun encodeUrn(
    src: ByteArray,
    buffer: ByteArray,
    upper: Boolean,
): String {
    require(buffer.size >= Urn.LENGTH) { "buffer must have length at least ${Urn.LENGTH}" }
    val prefix = "urn:uuid:".encodeToByteArray()
    prefix.copyInto(buffer)
    val inner = ByteArray(Hyphenated.LENGTH)
    encodeHyphenated(src, inner, upper)
    inner.copyInto(buffer, destinationOffset = prefix.size)
    return buffer.decodeToString(0, Urn.LENGTH)
}

/**
 * Creates a [Uuid] from a [Hyphenated] formatter.
 */
public fun Uuid.Companion.from(hyphenated: Hyphenated): Uuid = hyphenated.intoUuid()

/**
 * Creates a [Uuid] from a [Simple] formatter.
 */
public fun Uuid.Companion.from(simple: Simple): Uuid = simple.intoUuid()

/**
 * Creates a [Uuid] from a [Urn] formatter.
 */
public fun Uuid.Companion.from(urn: Urn): Uuid = urn.intoUuid()

/**
 * Creates a [Uuid] from a [Braced] formatter.
 */
public fun Uuid.Companion.from(braced: Braced): Uuid = braced.intoUuid()

internal fun formatSimple(src: ByteArray, buffer: ByteArray, upper: Boolean = false): String =
    encodeSimple(src, buffer, upper)

internal fun formatHyphenated(src: ByteArray, buffer: ByteArray, upper: Boolean = false): String =
    encodeHyphenated(src, buffer, upper)

internal fun formatUrn(src: ByteArray, buffer: ByteArray, upper: Boolean = false): String =
    encodeUrn(src, buffer, upper)

internal fun formatBraced(src: ByteArray, buffer: ByteArray, upper: Boolean = false): String =
    encodeBraced(src, buffer, upper)

public typealias Err = Error
