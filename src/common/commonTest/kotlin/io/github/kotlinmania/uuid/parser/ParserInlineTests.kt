// port-lint: tests parser.rs
package io.github.kotlinmania.uuid.parser

import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.builder.fromBytes
import io.github.kotlinmania.uuid.builder.nil
import io.github.kotlinmania.uuid.error.Error
import io.github.kotlinmania.uuid.fmt.braced
import io.github.kotlinmania.uuid.fmt.hyphenated
import io.github.kotlinmania.uuid.fmt.simple
import io.github.kotlinmania.uuid.fmt.urn
import io.github.kotlinmania.uuid.new

// [Uuid] parsing constructs and utilities.
//
// [Uuid]: ../struct.Uuid.html

public class ParserInlineTests {
    @kotlin.test.Test
    public fun testParseUuidV4Valid() {
        val fromHyphenated = Uuid.parseStr("67e55044-10b1-426f-9247-bb680e5fe0c8").unwrap()
        val fromSimple = Uuid.parseStr("67e5504410b1426f9247bb680e5fe0c8").unwrap()
        val fromUrn = Uuid.parseStr("urn:uuid:67e55044-10b1-426f-9247-bb680e5fe0c8").unwrap()
        val fromGuid = Uuid.parseStr("{67e55044-10b1-426f-9247-bb680e5fe0c8}").unwrap()
        check(fromHyphenated == fromSimple)
        check(fromHyphenated == fromUrn)
        check(fromHyphenated == fromGuid)
        check(Uuid.parseStr("00000000000000000000000000000000").isOk())
        check(Uuid.parseStr("67e55044-10b1-426f-9247-bb680e5fe0c8").isOk())
        check(Uuid.parseStr("F9168C5E-CEB2-4faa-B6BF-329BF39FA1E4").isOk())
        check(Uuid.parseStr("67e5504410b1426f9247bb680e5fe0c8").isOk())
        check(Uuid.parseStr("01020304-1112-2122-3132-414243444546").isOk())
        check(Uuid.parseStr("urn:uuid:67e55044-10b1-426f-9247-bb680e5fe0c8").isOk())
        check(Uuid.parseStr("{6d93bade-bd9f-4e13-8914-9474e1e3567b}").isOk())
        // Nil
        val nil = Uuid.nil()
        check(Uuid.parseStr("00000000000000000000000000000000").unwrap() == nil)
        check(Uuid.parseStr("00000000-0000-0000-0000-000000000000").unwrap() == nil)
    }

    @kotlin.test.Test
    public fun testParseUuidV4Invalid() {
        // Invalid
        check((Uuid.parseStr("")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseSimpleLength(len = 0)))))
        check((Uuid.parseStr("!")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseChar(character = '!', index = 1)))))
        check((Uuid.parseStr("F9168C5E-CEB2-4faa-B6BF-329BF39FA1E45")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupLength(group = 4, len = 13, index = 25)))))
        check((Uuid.parseStr("F9168C5E-CEB2-4faa-BBF-329BF39FA1E4")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupLength(group = 3, len = 3, index = 20)))))
        check((Uuid.parseStr("F9168C5E-CEB2-4faa-BGBF-329BF39FA1E4")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseChar(character = 'G', index = 21)))))
        check((Uuid.parseStr("F9168C5E-CEB2F4faaFB6BFF329BF39FA1E4")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupCount(count = 2)))))
        check((Uuid.parseStr("F9168C5E-CEB2-4faaFB6BFF329BF39FA1E4")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupCount(count = 3)))))
        check((Uuid.parseStr("F9168C5E-CEB2-4faa-B6BFF329BF39FA1E4")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupCount(count = 4)))))
        check((Uuid.parseStr("F9168C5E-CEB2-4faa")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupCount(count = 3)))))
        check((Uuid.parseStr("F9168C5E-CEB2-4faaXB6BFF329BF39FA1E4")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseChar(character = 'X', index = 19)))))
        check((Uuid.parseStr("{F9168C5E-CEB2-4faa9B6BFF329BF39FA1E41")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseChar(character = '{', index = 1)))))
        check((Uuid.parseStr("{F9168C5E-CEB2-4faa9B6BFF329BF39FA1E41}")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupCount(count = 3)))))
        check((Uuid.parseStr("F9168C5E-CEB-24fa-eB6BFF32-BF39FA1E4")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupLength(group = 1, len = 3, index = 10)))))
        // // (group, found, expecting)
        // //
        check((Uuid.parseStr("01020304-1112-2122-3132-41424344")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupLength(group = 4, len = 8, index = 25)))))
        check((Uuid.parseStr("67e5504410b1426f9247bb680e5fe0c")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseSimpleLength(len = 31)))))
        check((Uuid.parseStr("67e5504410b1426f9247bb680e5fe0c88")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseSimpleLength(len = 33)))))
        check((Uuid.parseStr("67e5504410b1426f9247bb680e5fe0cg8")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseChar(character = 'g', index = 32)))))
        check((Uuid.parseStr("67e5504410b1426%9247bb680e5fe0c8")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseChar(character = '%', index = 16)))))
        check((Uuid.parseStr("231231212212423424324323477343246663")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseSimpleLength(len = 36)))))
        check((Uuid.parseStr("{00000000000000000000000000000000}")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupCount(count = 1)))))
        check((Uuid.parseStr("67e5504410b1426f9247bb680e5fe0c")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseSimpleLength(len = 31)))))
        check((Uuid.parseStr("67e550X410b1426f9247bb680e5fe0cd")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseChar(character = 'X', index = 7)))))
        check((Uuid.parseStr("67e550-4105b1426f9247bb680e5fe0c")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupCount(count = 2)))))
        check((Uuid.parseStr("F9168C5E-CEB2-4faa-B6BF1-02BF39FA1E4")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseGroupLength(group = 3, len = 5, index = 20)))))
        check((Uuid.parseStr("򼼼")).rustEquals(Result.Err<Uuid, Error>(Error(ErrorKind.ParseChar(character = 0xbcf3c, index = 1)))))
    }

    @kotlin.test.Test
    public fun testRoundtripDefault() {
        val uuidOrig = new()
        val origStr = uuidOrig.toString()
        val uuidOut = Uuid.parseStr(origStr.asStr()).unwrap()
        check(uuidOrig == uuidOut)
    }

    @kotlin.test.Test
    public fun testRoundtripHyphenated() {
        val uuidOrig = new()
        val origStr = uuidOrig.hyphenated().toString()
        val uuidOut = Uuid.parseStr(origStr.asStr()).unwrap()
        check(uuidOrig == uuidOut)
    }

    @kotlin.test.Test
    public fun testRoundtripSimple() {
        val uuidOrig = new()
        val origStr = uuidOrig.simple().toString()
        val uuidOut = Uuid.parseStr(origStr.asStr()).unwrap()
        check(uuidOrig == uuidOut)
    }

    @kotlin.test.Test
    public fun testRoundtripUrn() {
        val uuidOrig = new()
        val origStr = uuidOrig.urn().toString()
        val uuidOut = Uuid.parseStr(origStr.asStr()).unwrap()
        check(uuidOrig == uuidOut)
    }

    @kotlin.test.Test
    public fun testRoundtripBraced() {
        val uuidOrig = new()
        val origStr = uuidOrig.braced().toString()
        val uuidOut = Uuid.parseStr(origStr.asStr()).unwrap()
        check(uuidOrig == uuidOut)
    }

    @kotlin.test.Test
    public fun testRoundtripParseUrn() {
        val uuidOrig = new()
        val origStr = uuidOrig.urn().toString()
        val uuidOut = Uuid.fromBytes(parseUrn(origStr.encodeToByteArray().map { it.toUByte() }).unwrap())
        check(uuidOrig == uuidOut)
    }

    @kotlin.test.Test
    public fun testRoundtripParseBraced() {
        val uuidOrig = new()
        val origStr = uuidOrig.braced().toString()
        val uuidOut = Uuid.fromBytes(parseBraced(origStr.encodeToByteArray().map { it.toUByte() }).unwrap())
        check(uuidOrig == uuidOut)
    }

    @kotlin.test.Test
    public fun testTryParseAsciiNonUtf8() {
        check(Uuid.tryParseAscii("67e55044-10b1-426f-9247-bb680e5\u0000e0c8".encodeToByteArray().map { it.toUByte() }).isErr())
    }
}
