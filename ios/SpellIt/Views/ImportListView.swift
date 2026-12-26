import SwiftUI
import UniformTypeIdentifiers

/// Paste or upload words, see what will be added, then save. With a bank the
/// words join that list; without one they start a new list.
struct ImportListView: View {
    private static let defaultName = "My new list"

    let bank: WordBank?
    var onImported: (String) -> Void = { _ in }

    @Environment(\.dismiss) private var dismiss
    @State private var name = ImportListView.defaultName
    @State private var text = ""
    @State private var result = ListImport.Result()
    @State private var error: String?
    @State private var choosingFile = false
    @FocusState private var editing: Bool

    var body: some View {
        NavigationStack {
            List {
                if bank == nil {
                    Section("List name") {
                        TextField("List name", text: $name)
                            .font(.heading(16, weight: .semibold))
                    }
                }

                Section {
                    HStack(spacing: 12) {
                        // The system paste button never triggers a permission prompt.
                        PasteButton(payloadType: String.self) { strings in
                            append(strings.joined(separator: "\n"))
                        }
                        .buttonBorderShape(.capsule)
                        Button {
                            choosingFile = true
                        } label: {
                            Label("Choose a file", systemImage: "folder")
                                .font(.heading(15, weight: .medium))
                        }
                        .buttonStyle(.bordered)
                        .buttonBorderShape(.capsule)
                    }
                    wordsEditor
                    if let error {
                        Text(error)
                            .font(.heading(13, weight: .medium))
                            .foregroundStyle(Color.coral)
                    }
                } header: {
                    Text("Words")
                } footer: {
                    Text("Put each word on its own line, or use commas. To add a hint or a sentence, write: friend, someone you like, My friend is nice. Files can be .txt, .csv or .tsv.")
                }

                if !notes.isEmpty {
                    Section {
                        ForEach(notes, id: \.self) { note in
                            Text(note)
                                .font(.system(size: 13))
                                .foregroundStyle(Color.mutedInk)
                        }
                    }
                }

                if !result.entries.isEmpty {
                    Section("Ready to add (\(result.entries.count))") {
                        ForEach(result.entries) { entry in
                            previewRow(entry)
                        }
                    }
                }
            }
            .navigationTitle(bank.map { "Add to \($0.displayName)" } ?? "Paste or upload a list")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Add", action: save)
                        .accessibilityLabel(addLabel)
                        .disabled(result.entries.isEmpty)
                }
                ToolbarItemGroup(placement: .keyboard) {
                    Spacer()
                    Button("Done") { editing = false }
                }
            }
            .onChange(of: text) {
                if text.count > ListImport.maxChars { text = String(text.prefix(ListImport.maxChars)) }
                error = nil
                result = ListImport.parse(
                    text,
                    existing: Set((bank?.entries ?? []).map { $0.word.lowercased() }),
                    blocked: Set(WordData.blockedWords),
                )
            }
            .fileImporter(
                isPresented: $choosingFile,
                allowedContentTypes: [.plainText, .commaSeparatedText, .tabSeparatedText],
            ) { picked in
                switch picked {
                case .success(let url): Task { await load(url) }
                case .failure: error = Self.unreadable
                }
            }
        }
        .tint(Color.ink)
        .interactiveDismissDisabled(!text.isEmpty)
    }

    private var addLabel: String {
        switch result.entries.count {
        case 0: "Add"
        case 1: "Add 1 word"
        default: "Add \(result.entries.count) words"
        }
    }

    private var wordsEditor: some View {
        TextEditor(text: $text)
            .focused($editing)
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
            .font(.system(size: 16))
            .frame(minHeight: 140, maxHeight: 260)
            .accessibilityLabel("Words")
            .overlay(alignment: .topLeading) {
                if text.isEmpty {
                    Text("friend\nbecause\nschool")
                        .font(.system(size: 16))
                        .foregroundStyle(Color.mutedInk.opacity(0.7))
                        .padding(.horizontal, 5)
                        .padding(.vertical, 8)
                        .allowsHitTesting(false)
                        .accessibilityHidden(true)
                }
            }
    }

    private func previewRow(_ entry: WordEntry) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(entry.word)
                .font(.heading(15, weight: .semibold))
            if let hint = entry.hint {
                Text(hint)
                    .font(.system(size: 12))
                    .foregroundStyle(Color.mutedInk)
            }
            if let sentence = entry.sentence {
                Text(sentence)
                    .font(.system(size: 12))
                    .italic()
                    .foregroundStyle(Color.mutedInk)
            }
        }
    }

    /// Says what was left out and why, so nothing disappears silently.
    private var notes: [String] {
        var notes: [String] = []
        func note(_ reason: ListImport.SkipReason, _ lead: String) {
            let texts = result.skipped.filter { $0.reason == reason }.map { "“\($0.text.prefix(40))”" }
            if texts.isEmpty { return }
            let more = texts.count > 5 ? " and \(texts.count - 5) more" : ""
            notes.append("\(lead) \(texts.prefix(5).joined(separator: ", "))\(more)")
        }
        note(.notAWord, "Left out (words are 2–20 letters, no spaces or symbols):")
        note(.notAllowed, "Left out (let's pick different words):")
        note(.duplicate, "Already in the list:")
        if result.droppedSentences > 0 {
            notes.append("Sentences left out because they don't use their word exactly once: \(result.droppedSentences)")
        }
        if result.truncated {
            notes.append("Only the first \(ListImport.maxWords) words will be added.")
        }
        return notes
    }

    private func append(_ added: String) {
        guard added.contains(where: { !$0.isWhitespace }) else {
            error = "There's no text to paste yet. Copy a list first."
            return
        }
        let current = text.trimmingCharacters(in: .whitespacesAndNewlines)
        let joined = current.isEmpty ? added : current + "\n" + added
        if joined.count > ListImport.maxChars {
            error = "That's too much text for one list. Try a shorter one."
        } else {
            text = joined
            error = nil
        }
    }

    private func save() {
        if let bank {
            BankStore.shared.addWords(result.entries, to: bank.id)
        } else {
            let trimmed = name.trimmingCharacters(in: .whitespaces)
            let created = BankStore.shared.createBank(
                name: trimmed.isEmpty ? Self.defaultName : trimmed,
                entries: result.entries,
            )
            onImported(created.id)
        }
        dismiss()
    }

    // MARK: Files

    private static let unreadable = "That file couldn't be read. Try a .txt or .csv file, or paste the words."

    private enum FileError: Error {
        case tooBig
        case notText
    }

    private func load(_ url: URL) async {
        do {
            append(try await Self.read(url))
            if error == nil, name == Self.defaultName {
                name = url.deletingPathExtension().lastPathComponent
            }
        } catch FileError.tooBig {
            error = "That file is too big for one list. Try a shorter one."
        } catch {
            self.error = Self.unreadable
        }
    }

    /// Reads off the main thread; a cloud file may still be downloading.
    private static func read(_ url: URL) async throws -> String {
        try await Task.detached {
            let scoped = url.startAccessingSecurityScopedResource()
            defer { if scoped { url.stopAccessingSecurityScopedResource() } }
            // Bytes outnumber characters, so leave room for UTF-16 files.
            let limit = ListImport.maxChars * 2 + 2
            let handle = try FileHandle(forReadingFrom: url)
            defer { try? handle.close() }
            let data = try handle.read(upToCount: limit + 1) ?? Data()
            if data.count > limit { throw FileError.tooBig }
            guard let text = ListImport.decode(data) else { throw FileError.notText }
            return text
        }.value
    }
}
