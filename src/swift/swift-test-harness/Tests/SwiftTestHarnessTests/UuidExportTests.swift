import ExportedKotlinPackages
import Testing
import Uuid

private func makeByteArray(_ values: [UInt8]) -> ExportedKotlinPackages.kotlin.ByteArray {
    let array = ExportedKotlinPackages.kotlin.ByteArray(size: Int32(values.count))
    for (idx, value) in values.enumerated() {
        array[Int32(idx)] = Int8(bitPattern: value)
    }
    return array
}

private func makeUtf8Bytes(_ text: String) -> ExportedKotlinPackages.kotlin.ByteArray {
    makeByteArray(Array(text.utf8))
}

@Suite("Uuid Swift Export Suite")
struct UuidExportTests {
    @Test("Nil and Max constants, variants, and versions")
    func nilAndMaxConstants() {
        let nilUuid = Uuid.Companion.shared.NIL
        #expect(nilUuid.isNil())
        #expect(!nilUuid.isMax())
        #expect(nilUuid.toString() == "00000000-0000-0000-0000-000000000000")
        #expect(nilUuid.getVersion() == .Nil)
        #expect(nilUuid.getVariant() == .NCS)

        let maxUuid = Uuid.Companion.shared.MAX
        #expect(maxUuid.isMax())
        #expect(!maxUuid.isNil())
        #expect(maxUuid.toString() == "ffffffff-ffff-ffff-ffff-ffffffffffff")
        #expect(maxUuid.getVersion() == .Max)
        #expect(maxUuid.getVariant() == .Future)
    }

    @Test("Canonical parseStr and nullable tryParseOrNull across formats")
    func parsingFormatsAndRejections() {
        let canonical = "67e55044-10b1-426f-9247-bb680e5fe0c8"
        let parsed = Uuid.Companion.shared.parseStr(input: canonical)
        #expect(parsed.toString() == canonical)

        let fromSimple = Uuid.Companion.shared.tryParseOrNull(input: "67e5504410b1426f9247bb680e5fe0c8")
        let fromBraced = Uuid.Companion.shared.tryParseOrNull(input: "{67e55044-10b1-426f-9247-bb680e5fe0c8}")
        let fromUrn = Uuid.Companion.shared.tryParseOrNull(input: "urn:uuid:67e55044-10b1-426f-9247-bb680e5fe0c8")
        #expect(fromSimple == parsed)
        #expect(fromBraced == parsed)
        #expect(fromUrn == parsed)

        let invalid = Uuid.Companion.shared.tryParseOrNull(input: "not-a-valid-uuid")
        #expect(invalid == nil)
    }

    @Test("Hyphenated, Simple, Urn, and Braced formatting adapters")
    func formattingAdapters() {
        let parsed = Uuid.Companion.shared.parseStr(input: "67e55044-10b1-426f-9247-bb680e5fe0c8")
        let buf = Uuid.Companion.shared.encodeBuffer()

        #expect(hyphenated(parsed).encodeUpper(buffer: buf) == "67E55044-10B1-426F-9247-BB680E5FE0C8")
        #expect(simple(parsed).encodeLower(buffer: buf) == "67e5504410b1426f9247bb680e5fe0c8")
        #expect(urn(parsed).encodeLower(buffer: buf) == "urn:uuid:67e55044-10b1-426f-9247-bb680e5fe0c8")
        #expect(braced(parsed).encodeUpper(buffer: buf) == "{67E55044-10B1-426F-9247-BB680E5FE0C8}")

        #expect(Hyphenated.Companion.shared.parseOrNull(input: "67e55044-10b1-426f-9247-bb680e5fe0c8")?.asUuid() == parsed)
        #expect(Simple.Companion.shared.parseOrNull(input: "67e5504410b1426f9247bb680e5fe0c8")?.asUuid() == parsed)
        #expect(Urn.Companion.shared.parseOrNull(input: "urn:uuid:67e55044-10b1-426f-9247-bb680e5fe0c8")?.asUuid() == parsed)
        #expect(Braced.Companion.shared.parseOrNull(input: "{67e55044-10b1-426f-9247-bb680e5fe0c8}")?.asUuid() == parsed)
    }

    @Test("Version 1 and Version 6 Gregorian timestamp and node ID generation")
    func v1AndV6Generation() {
        let node = makeByteArray([1, 2, 3, 4, 5, 6])
        let context = Context(count: 0)
        let ts = Timestamp.Companion.shared.fromUnixWithContext(
            context: context,
            seconds: 1_496_854_535,
            subsecNanos: 812_946_000
        )

        let v1 = newV1(Uuid.Companion.shared, ts: ts, nodeId: node)
        #expect(v1.getVersion() == .Mac)
        #expect(v1.getVariant() == .RFC4122)
        #expect(v1.toString() == "20616934-4ba2-11e7-8000-010203040506")
        #expect(v1.getTimestamp()?.gregorian().counter == 0)

        let v6Context = Context(count: 0)
        let v6Ts = Timestamp.Companion.shared.fromUnixWithContext(
            context: v6Context,
            seconds: 1_496_854_535,
            subsecNanos: 812_946_000
        )
        let v6 = newV6(Uuid.Companion.shared, ts: v6Ts, nodeId: node)
        #expect(v6.getVersion() == .SortMac)
        #expect(v6.getVariant() == .RFC4122)
        #expect(v6.toString() == "1e74ba22-0616-6934-8000-010203040506")
    }

    @Test("Version 3 MD5 and Version 5 SHA-1 namespace deterministic vectors")
    func v3AndV5Namespaces() {
        let dns = Uuid.Companion.shared.NAMESPACE_DNS
        let name = makeUtf8Bytes("rust-lang.org")

        let v3 = newV3(Uuid.Companion.shared, namespace: dns, name: name)
        #expect(v3.getVersion() == .Md5)
        #expect(v3.getVariant() == .RFC4122)
        #expect(v3.toString() == "76617c60-250a-3057-a98f-d683e9c38328")

        let v5 = newV5(Uuid.Companion.shared, namespace: dns, name: name)
        #expect(v5.getVersion() == .Sha1)
        #expect(v5.getVariant() == .RFC4122)
        #expect(v5.toString() == "c66bbb60-d62e-5f17-a399-3a0bd237c503")
    }

    @Test("Version 4 random and Version 7 monotonic sortable UUIDs")
    func v4AndV7SortableGeneration() {
        let v4 = newV4(Uuid.Companion.shared)
        #expect(v4.getVersion() == .Random)
        #expect(v4.getVariant() == .RFC4122)
        #expect(!v4.isNil())

        let contextV7 = ContextV7()
        let ts1 = Timestamp.Companion.shared.fromUnixWithContextV7(
            context: contextV7,
            seconds: 1_497_624_119,
            subsecNanos: 1_234
        )
        let ts2 = Timestamp.Companion.shared.fromUnixWithContextV7(
            context: contextV7,
            seconds: 1_497_624_119,
            subsecNanos: 1_234
        )
        let v7First = newV7(Uuid.Companion.shared, ts: ts1)
        let v7Second = newV7(Uuid.Companion.shared, ts: ts2)
        #expect(v7First.getVersion() == .SortRand)
        #expect(v7Second.getVersion() == .SortRand)
        #expect(v7First < v7Second)
        #expect(v7First.getTimestamp()?.unix().seconds == 1_497_624_119)

        let liveV7 = nowV7(Uuid.Companion.shared)
        #expect(liveV7.getVersion() == .SortRand)
    }

    @Test("Version 8 custom bytes and Builder roundtrips")
    func v8AndBuilderRoundtrips() {
        let customBytes = makeByteArray([0x0f, 0x0e, 0x0d, 0x0c, 0x0b, 0x0a, 0x09, 0x08, 0x07, 0x06, 0x05, 0x04, 0x03, 0x02, 0x01, 0x00])
        let v8 = newV8(Uuid.Companion.shared, buf: customBytes)
        #expect(v8.getVersion() == .Custom)
        #expect(v8.getVariant() == .RFC4122)
        #expect(v8.toString() == "0f0e0d0c-0b0a-8908-8706-050403020100")

        let built = Builder.Companion.shared
            .fromU64Pair(high: 0xa1a2a3a4b1b2c1c2, low: 0xd1d2d3d4d5d6d7d8)
            .withVariant(v: .RFC4122)
            .withVersion(v: .Custom)
            .intoUuid()
        #expect(built.getVersion() == .Custom)
        #expect(built.getVariant() == .RFC4122)

        #expect(Builder.Companion.shared.fromSliceOrNull(b: makeByteArray([1, 2, 3])) == nil)
    }

    @Test("UuidFields and UuidU64Pair big-endian and little-endian words")
    func fieldsAndWordRepresentations() {
        let uuid = Uuid.Companion.shared.fromU128(high: 0xa1a2a3a4b1b2c1c2, low: 0xd1d2d3d4d5d6d7d8)
        let words = uuid.u128Words()
        #expect(words.high == 0xa1a2a3a4b1b2c1c2)
        #expect(words.low == 0xd1d2d3d4d5d6d7d8)

        let leWords = uuid.u128LeWords()
        let fromLe = Uuid.Companion.shared.fromU128Le(high: leWords.high, low: leWords.low)
        #expect(fromLe == uuid)

        let fields = uuid.asFields()
        #expect(fields.d1 == 0xa1a2a3a4)
        #expect(fields.d2 == 0xb1b2)
        #expect(fields.d3 == 0xc1c2)
        #expect(Uuid.Companion.shared.fromFields(d1: fields.d1, d2: fields.d2, d3: fields.d3, d4: fields.d4) == uuid)
    }

    @Test("NonNilUuid nil rejection and ordering")
    func nonNilUuidBehavior() {
        #expect(NonNilUuid.Companion.shared.new(uuid: Uuid.Companion.shared.NIL) == nil)

        let low = Uuid.Companion.shared.parseStr(input: "01020304-0506-0708-090a-0b0c0d0e0f10")
        let high = Uuid.Companion.shared.parseStr(input: "11020304-0506-0708-090a-0b0c0d0e0f10")
        let nonNilLow = NonNilUuid.Companion.shared.new(uuid: low)!
        let nonNilHigh = NonNilUuid.Companion.shared.new(uuid: high)!

        #expect(nonNilLow.get() == low)
        #expect(nonNilLow < nonNilHigh)
        #expect(nonNilLow.equalsUuid(other: low))
        #expect(equalsNonNil(low, other: nonNilLow))
        #expect(compareTo(low, other: nonNilHigh) < 0)
    }
}
