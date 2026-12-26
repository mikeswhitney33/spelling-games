import XCTest
@testable import SpellIt

final class ListImportTests: XCTestCase {
    private struct SkippedCase: Decodable {
        let text: String
        let reason: String
    }

    private struct Case: Decodable {
        let name: String
        let text: String
        let existing: [String]
        let entries: [WordEntry]
        let skipped: [SkippedCase]
        let droppedSentences: Int
    }

    private func parse(_ text: String, existing: Set<String> = []) -> ListImport.Result {
        ListImport.parse(text, existing: existing, blocked: Set(WordData.blockedWords))
    }

    /// The same cases run against the Kotlin importer in ListImportTest.kt.
    func testMatchesSharedCases() throws {
        let file = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent()
            .appendingPathComponent("../../testdata/list-import-cases.json")
        let cases = try JSONDecoder().decode([Case].self, from: Data(contentsOf: file))
        XCTAssertFalse(cases.isEmpty)
        for item in cases {
            let result = parse(item.text, existing: Set(item.existing))
            XCTAssertEqual(result.entries, item.entries, item.name)
            XCTAssertEqual(result.skipped.map(\.text), item.skipped.map(\.text), item.name)
            XCTAssertEqual(result.skipped.map(\.reason.rawValue), item.skipped.map(\.reason), item.name)
            XCTAssertEqual(result.droppedSentences, item.droppedSentences, item.name)
        }
    }

    func testStopsAtTheWordLimit() {
        let letters = "abcdefghijklmnopqrstuvwxyz"
        let words = letters.flatMap { a in letters.map { b in "zz\(a)\(b)" } }
        let result = parse(words.joined(separator: "\n"))
        XCTAssertEqual(result.entries.count, ListImport.maxWords)
        XCTAssertTrue(result.truncated)
    }

    func testDecodesCommonTextFiles() throws {
        XCTAssertEqual(ListImport.decode(Data("café".utf8)), "café")
        XCTAssertEqual(ListImport.decode(try XCTUnwrap("café".data(using: .windowsCP1252))), "café")
        XCTAssertEqual(ListImport.decode(try XCTUnwrap("cat".data(using: .utf16))), "cat")
        XCTAssertNil(ListImport.decode(Data([0x50, 0x4B, 3, 4, 0, 0])))
        XCTAssertNil(ListImport.decode(Data("%PDF-1.7".utf8)))
    }
}
