import Foundation

/// Turns pasted or uploaded text into word-list entries. Mirrors
/// android/.../engine/ListImport.kt; both are tested against
/// testdata/list-import-cases.json, so change them together.
enum ListImport {
    static let maxChars = 100_000
    static let maxWords = 500

    enum SkipReason: String {
        case notAWord
        case notAllowed
        case duplicate
    }

    struct Skipped: Hashable {
        let text: String
        let reason: SkipReason
    }

    struct Result {
        var entries: [WordEntry] = []
        var skipped: [Skipped] = []
        /// Sentences left out because they don't use their word exactly once.
        var droppedSentences = 0
        /// True when the text held more than `maxWords` usable words.
        var truncated = false
    }

    static func parse(_ text: String, existing: Set<String>, blocked: Set<String>) -> Result {
        let lines = normalize(text)
        var collector = Collector(existing: existing, blocked: blocked)

        if let first = lines.first, let header = readHeader(first) {
            for line in lines.dropFirst() { header.read(line, into: &collector) }
            return collector.result
        }

        let rows = lines.map(readLine)
        // "cat dog fish" only means three words when nothing in the text is
        // laid out more clearly; otherwise it's a title or an instruction.
        let onlyPhrases = !rows.contains { row in
            switch row {
            case .entry: true
            case .words(let cells): cells.contains(where: isWord)
            case .phrase: false
            }
        }
        for row in rows {
            switch row {
            case .entry(let word, let hint, let sentence):
                collector.add(word, hint: hint, sentence: sentence)
            case .words(let cells):
                for cell in cells { collector.add(cell) }
            case .phrase(let text, let splittable):
                if onlyPhrases && splittable {
                    for part in text.split(separator: " ") { collector.add(String(part)) }
                } else {
                    collector.skip(text, .notAWord)
                }
            }
        }
        return collector.result
    }

    /// Decodes a text file, or returns nil when it isn't text.
    static func decode(_ data: Data) -> String? {
        let text: String?
        if data.starts(with: [0xFF, 0xFE]) || data.starts(with: [0xFE, 0xFF]) {
            text = String(data: data, encoding: .utf16)
        } else {
            // Older Excel versions save CSVs in the Windows code page.
            text = String(data: data, encoding: .utf8) ?? String(data: data, encoding: .windowsCP1252)
        }
        guard let text, !text.hasPrefix("%PDF") else { return nil }
        let isBinary = text.unicodeScalars.contains { $0.value < 32 && !(9...13).contains($0.value) }
        return isBinary ? nil : text
    }

    // MARK: Reading lines

    private enum Row {
        case entry(word: String, hint: String?, sentence: String?)
        case words([String])
        case phrase(String, splittable: Bool)
    }

    private static func normalize(_ text: String) -> [String] {
        text
            .replacing("\r\n", with: "\n")
            .replacingOccurrences(of: "[\\r\\x0B\\x0C\\u2028\\u2029]", with: "\n", options: .regularExpression)
            .replacingOccurrences(of: "[\\uFEFF\\u200B\\u00AD]", with: "", options: .regularExpression)
            .replacingOccurrences(of: "\u{00A0}", with: " ")
            .components(separatedBy: "\n")
            .flatMap(splitNumbered)
            .filter { $0.contains { $0.isLetter || $0.isNumber } }
    }

    /// "1. cat 2. dog 3. sun" on one line is really three lines.
    private static func splitNumbered(_ line: String) -> [String] {
        guard !line.contains("\t"), matches(line, "^\\s*[0-9]{1,3}[.)]") else { return [line] }
        return line
            .replacingOccurrences(
                of: "\\s+(?=[0-9]{1,3}[.)]\\s*[A-Za-z])",
                with: "\n",
                options: .regularExpression,
            )
            .components(separatedBy: "\n")
    }

    private static func readLine(_ raw: String) -> Row {
        let line = stripMarker(raw)
        if line.contains("\t") {
            return readCells(line.components(separatedBy: "\t").map(unquote))
        }

        let comma = line.firstIndex { $0 == "," || $0 == ";" }
        if let separator = line.range(of: "\\s[-–—=]\\s|\\s?:\\s", options: .regularExpression),
           comma.map({ separator.lowerBound < $0 }) ?? true {
            let left = cleanWord(String(line[..<separator.lowerBound]))
            let right = unquote(String(line[separator.upperBound...]))
            let isLabel = listLabels.contains(left.lowercased()) || !isWord(left)
            // "Name: ______" and "Date: 12/26"
            if !right.contains(where: \.isLetter) { return .phrase(line, splittable: false) }
            if isLabel {
                // "Spelling words: cat, dog, sun"
                return right.contains { $0 == "," || $0 == ";" }
                    ? readLine(right)
                    : .phrase(line, splittable: true)
            }
            return describe(left, [right])
        }

        if let comma { return readCells(splitCells(line, by: line[comma])) }
        let columns = line
            .replacingOccurrences(of: " {2,}", with: "\t", options: .regularExpression)
            .components(separatedBy: "\t")
        if columns.count > 1 { return readCells(columns) }
        return line.contains(" ") ? .phrase(line, splittable: true) : .words([cleanWord(line)])
    }

    private static func readCells(_ raw: [String]) -> Row {
        let cells = raw.map(trim).filter { $0.contains(where: \.isLetter) }
        guard let firstCell = cells.first else { return .words([]) }
        let first = cleanWord(stripMarker(firstCell))
        let rest = Array(cells.dropFirst())
        // A clue or sentence reads as several words; a neighbouring list word
        // doesn't. "dog, ice cream, cat" stays a list.
        let describesFirst = rest.contains { wordCount($0) >= 3 }
            || (rest.count == 1 && wordCount(rest[0]) == 2)
        if isWord(first) && describesFirst { return describe(first, rest) }
        return .words(cells.map { cleanWord(stripMarker($0)) })
    }

    /// Works out which of a word's extra cells is its sentence.
    private static func describe(_ word: String, _ rest: [String]) -> Row {
        let sentence = rest.lastIndex {
            wordCount($0) >= 3 && sentenceUsesWordOnce(word: word, sentence: $0)
        }
        let hint = rest.indices.filter { $0 != sentence }.map { rest[$0] }.joined(separator: ", ")
        return .entry(word: word, hint: hint, sentence: sentence.map { rest[$0] })
    }

    /// Splits a CSV line, honouring quoted cells and doubled quotes.
    private static func splitCells(_ line: String, by delimiter: Character) -> [String] {
        let chars = Array(line)
        var cells: [String] = []
        var cell = ""
        var quoted = false
        var i = 0
        while i < chars.count {
            let c = chars[i]
            if quoted && c == "\"" {
                if i + 1 < chars.count, chars[i + 1] == "\"" {
                    cell.append(c)
                    i += 1
                } else {
                    quoted = false
                }
            } else if !quoted && c == "\"" && trim(cell).isEmpty && chars[(i + 1)...].contains("\"") {
                cell = ""
                quoted = true
            } else if !quoted && c == delimiter {
                cells.append(trim(cell))
                cell = ""
            } else {
                cell.append(c)
            }
            i += 1
        }
        cells.append(trim(cell))
        return cells
    }

    // MARK: Spreadsheets with a header row

    private struct Header {
        let delimiter: Character
        let word: Int
        let hint: Int?
        let sentence: Int?

        func read(_ line: String, into collector: inout Collector) {
            let cells = splitCells(line, by: delimiter)
            func cell(_ index: Int?) -> String? {
                index.flatMap { cells.indices.contains($0) ? cells[$0] : nil }
            }
            guard let text = cell(word), !text.isEmpty else { return }
            collector.add(cleanWord(stripMarker(text)), hint: cell(hint), sentence: cell(sentence))
        }
    }

    private static func readHeader(_ line: String) -> Header? {
        guard let delimiter = line.first(where: { $0 == "\t" || $0 == "," || $0 == ";" }) else { return nil }
        let names = splitCells(line, by: delimiter).map { $0.lowercased() }
        func column(_ options: Set<String>) -> Int? { names.firstIndex { options.contains($0) } }
        guard let word = column(wordColumns) else { return nil }
        let hint = column(hintColumns)
        let sentence = column(sentenceColumns)
        if hint == nil && sentence == nil && column(numberColumns) == nil { return nil }
        return Header(delimiter: delimiter, word: word, hint: hint, sentence: sentence)
    }

    private static let wordColumns: Set = ["word", "words", "spelling", "spelling word", "spelling words"]
    private static let hintColumns: Set = ["hint", "hints", "clue", "clues", "definition", "definitions", "meaning"]
    private static let sentenceColumns: Set = ["sentence", "sentences", "example", "example sentence"]
    private static let numberColumns: Set = ["#", "no", "no.", "number"]
    private static let listLabels: Set = ["word", "words", "list", "spelling"]

    // MARK: Text helpers

    private static func matches(_ text: String, _ pattern: String) -> Bool {
        text.range(of: pattern, options: .regularExpression) != nil
    }

    private static func trim(_ text: String) -> String {
        text.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    /// Drops a leading bullet or number: "- cat", "1. cat", "(2) cat", "3 cat".
    private static func stripMarker(_ text: String) -> String {
        trim(text)
            .replacingOccurrences(of: "^[-*•◦▪‣·–—☐□✓✔>]+\\s*", with: "", options: .regularExpression)
            .replacingOccurrences(
                of: "^(\\([0-9]{1,3}\\)|[0-9]{1,3}[.):]|[0-9]{1,3}(?=\\s))\\s*",
                with: "",
                options: .regularExpression,
            )
    }

    private static func unquote(_ text: String) -> String {
        let trimmed = trim(text)
        guard trimmed.count >= 2, trimmed.hasPrefix("\""), trimmed.hasSuffix("\"") else { return trimmed }
        return trimmed.dropFirst().dropLast().replacingOccurrences(of: "\"\"", with: "\"")
    }

    private static func cleanWord(_ text: String) -> String {
        let isEdge: (Character) -> Bool = { !$0.isLetter && !$0.isNumber }
        let start = text.drop(while: isEdge)
        return String(start.reversed().drop(while: isEdge).reversed())
    }

    static func isWord(_ text: String) -> Bool {
        matches(text, "^[A-Za-z]{2,20}$")
    }

    private static func wordCount(_ text: String) -> Int {
        text.split(separator: " ").filter { $0.contains(where: \.isLetter) }.count
    }

    private struct Collector {
        let existing: Set<String>
        let blocked: Set<String>
        private(set) var result = Result()
        private var added: Set<String> = []
        private var skipped: Set<Skipped> = []

        init(existing: Set<String>, blocked: Set<String>) {
            self.existing = existing
            self.blocked = blocked
        }

        mutating func skip(_ text: String, _ reason: SkipReason) {
            let item = Skipped(text: text, reason: reason)
            if !text.isEmpty, skipped.insert(item).inserted { result.skipped.append(item) }
        }

        mutating func add(_ raw: String, hint: String? = nil, sentence: String? = nil) {
            let text = cleanWord(raw)
            let word = text.lowercased()
            if !isWord(text) {
                skip(text, .notAWord)
            } else if blocked.contains(word) {
                skip(word, .notAllowed)
            } else if existing.contains(word) || added.contains(word) {
                skip(word, .duplicate)
            } else if result.entries.count >= maxWords {
                result.truncated = true
            } else {
                var usable = tidy(sentence)
                if let candidate = usable, !sentenceUsesWordOnce(word: word, sentence: candidate) {
                    result.droppedSentences += 1
                    usable = nil
                }
                added.insert(word)
                result.entries.append(WordEntry(word: word, hint: tidy(hint), sentence: usable))
            }
        }

        private func tidy(_ text: String?) -> String? {
            guard let text, text.contains(where: \.isLetter) else { return nil }
            return trim(text).replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
        }
    }
}

/// Tokenizes exactly like Fix the Sentence, so "well-known" never counts
/// as "well".
func sentenceUsesWordOnce(word: String, sentence: String) -> Bool {
    let isWordChar: (Character) -> Bool = { $0.isLetter || $0 == "'" }
    let cores = sentence.split(separator: " ").map { raw -> String in
        let text = String(raw)
        let prefix = String(text.prefix { !isWordChar($0) })
        let suffix = String(text.reversed().prefix { !isWordChar($0) }.reversed())
        return String(text.dropFirst(prefix.count).dropLast(suffix.count))
    }
    return cores.filter { $0.lowercased() == word.lowercased() }.count == 1
}
