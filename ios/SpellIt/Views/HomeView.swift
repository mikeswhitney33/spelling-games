import SwiftUI

struct HomeView: View {
    private static let heroTiles: [(letter: String, color: Color, tilt: Double)] = [
        ("S", .coralSoft, -6), ("P", .sunSoft, 3), ("E", .leafSoft, -2),
        ("L", .skySoft, 6), ("L", .white, -3), ("I", .sunSoft, 2),
        ("N", .coralSoft, -3), ("G", .leafSoft, 6),
    ]

    @State private var path: [Game] = HomeView.launchGame()
    @State private var showSettings = false

    /// Debug hook: `-game wordScramble` launches straight into that game.
    private static func launchGame() -> [Game] {
        let args = ProcessInfo.processInfo.arguments
        guard let flag = args.firstIndex(of: "-game"), args.indices.contains(flag + 1),
              let game = Game(rawValue: args[flag + 1])
        else { return [] }
        return [game]
    }

    var body: some View {
        NavigationStack(path: $path) {
            ScrollView {
                VStack(spacing: 24) {
                    hero
                    gamesGrid
                    levels
                }
                .padding(16)
            }
            .background(Color.paper)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        showSettings = true
                    } label: {
                        Label("Word lists", systemImage: "gearshape.fill")
                            .foregroundStyle(Color.ink)
                    }
                }
            }
            .sheet(isPresented: $showSettings) {
                SettingsView()
            }
            .navigationDestination(for: Game.self) { game in
                destination(for: game)
            }
        }
        .tint(Color.ink)
    }

    private var hero: some View {
        VStack(spacing: 14) {
            // Always one row: the tiles get smaller on narrow phones.
            ViewThatFits(in: .horizontal) {
                heroRow(size: .sm)
                heroRow(size: TileSize(side: 37))
                heroRow(size: TileSize(side: 31))
            }
            .accessibilityHidden(true)
            Text("Practice that feels like recess.")
                .font(.heading(28, weight: .semibold))
                .foregroundStyle(Color.ink)
                .multilineTextAlignment(.center)
            Text("Twelve quick games, four levels — from first words like cat to champion stumpers like mischievous.")
                .font(.system(size: 15))
                .foregroundStyle(Color.mutedInk)
                .multilineTextAlignment(.center)
        }
        .padding(.top, 12)
    }

    private func heroRow(size: TileSize) -> some View {
        HStack(spacing: 5) {
            ForEach(Array(Self.heroTiles.enumerated()), id: \.offset) { _, tile in
                TileView(letter: tile.letter, size: size, fill: tile.color)
                    .rotationEffect(.degrees(tile.tilt))
            }
        }
    }

    private var gamesGrid: some View {
        LazyVGrid(columns: [GridItem(.flexible(), spacing: 14), GridItem(.flexible(), spacing: 14)], spacing: 18) {
            ForEach(Game.allCases) { game in
                NavigationLink(value: game) {
                    GameTile(game: game)
                }
                .buttonStyle(PressStyle())
            }
        }
    }

    private var levels: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("A level for every speller")
                .font(.heading(20, weight: .semibold))
                .foregroundStyle(Color.ink)
            Text("Change your level any time from inside a game — your pick is remembered.")
                .font(.system(size: 13))
                .foregroundStyle(Color.mutedInk)
            ForEach(GradeBand.allCases) { band in
                HStack(spacing: 12) {
                    Text(band.short)
                        .font(.heading(14, weight: .semibold))
                        .frame(width: 48, height: 34)
                        .background(
                            RoundedRectangle(cornerRadius: 10).fill(Color.sunSoft)
                        )
                        .overlay(RoundedRectangle(cornerRadius: 10).strokeBorder(Color.ink, lineWidth: 2.5))
                        .foregroundStyle(Color.ink)
                    VStack(alignment: .leading, spacing: 1) {
                        Text(band.label)
                            .font(.heading(15, weight: .semibold))
                            .foregroundStyle(Color.ink)
                        Text(band.blurb)
                            .font(.system(size: 12))
                            .foregroundStyle(Color.mutedInk)
                    }
                }
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 16).fill(Color.secondaryBg))
    }

    @ViewBuilder
    private func destination(for game: Game) -> some View {
        switch game {
        case .dailyBee: DailyBeeView()
        case .wordScramble: WordScrambleView()
        case .missingLetters: MissingLettersView()
        case .listenAndSpell: ListenSpellView()
        case .spotTheWord: SpotWordView()
        case .flashSpell: FlashSpellView()
        case .fixTheSentence: FixSentenceView()
        case .endingMachine: EndingMachineView()
        case .miniCrossword: MiniCrosswordView()
        case .wordSearch: WordSearchView()
        case .memoryMatch: MemoryMatchView()
        case .balloonPop: BalloonPopView()
        }
    }
}

/// A game on the home screen: a picture of how it plays, its name, one line.
private struct GameTile: View {
    var game: Game

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: 18)
        VStack(spacing: 0) {
            GamePicture(game: game)
                .padding(.horizontal, 8)
                .frame(maxWidth: .infinity)
                .frame(height: 96)
                .background(game.accentSoft)
            Rectangle().fill(Color.ink).frame(height: 2.5)
            VStack(alignment: .leading, spacing: 2) {
                Text(game.title)
                    .font(.heading(17, weight: .bold))
                    .foregroundStyle(Color.ink)
                Text(game.tagline)
                    .font(.heading(13, weight: .medium))
                    .foregroundStyle(Color.captionInk)
            }
            .lineLimit(1)
            .minimumScaleFactor(0.8)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 12)
            .padding(.top, 9)
            .padding(.bottom, 12)
        }
        .background(Color.white)
        // Kept inside the outline, so no white shows between it and the shadow.
        .clipShape(shape.inset(by: 1))
        .overlay(shape.strokeBorder(Color.ink, lineWidth: 2.5))
        .background(shape.fill(Color.ink).offset(y: 4))
        .contentShape(shape)
    }
}

#Preview {
    HomeView()
}
