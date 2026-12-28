import SwiftUI

/// A small drawing of what you do in a game, shown on its home screen tile.
///
/// The Android app draws the same pictures from the same coordinates in
/// `GamePicture.kt`, so change both together.
struct GamePicture: View {
    var game: Game

    /// The drawings use a 130 x 76 area. The widest ones run up to 8 points
    /// past each side of it.
    private static let area = CGSize(width: 146, height: 76)

    var body: some View {
        Canvas { context, size in
            let scale = min(1, size.width / Self.area.width)
            context.translateBy(x: size.width / 2, y: size.height / 2)
            context.scaleBy(x: scale, y: scale)
            context.translateBy(x: -65, y: -38)
            PicturePen(context: context).draw(game)
        }
        .frame(maxWidth: Self.area.width)
        .frame(height: Self.area.height)
        .accessibilityHidden(true)
    }
}

private struct PicturePen {
    var context: GraphicsContext

    private static let quiet = Color(hex: 0x8793A8)

    func draw(_ game: Game) {
        switch game {
        case .dailyBee: bee()
        case .wordScramble: scramble()
        case .missingLetters: missingLetters()
        case .listenAndSpell: speaker()
        case .spotTheWord: spotTheWord()
        case .flashSpell: flash()
        case .fixTheSentence: sentence()
        case .endingMachine: ending()
        case .miniCrossword: crossword()
        case .wordSearch: wordSearch()
        case .memoryMatch: memoryCards()
        case .balloonPop: balloons()
        }
    }

    // MARK: Pictures

    private func bee() {
        line(dash: [0.1, 6]) {
            $0.move(to: CGPoint(x: 8, y: 58))
            $0.addCurve(to: CGPoint(x: 38, y: 58), control1: CGPoint(x: 18, y: 68), control2: CGPoint(x: 28, y: 52))
        }
        turned(-18, x: 62, y: 21).ellipse(x: 62, y: 21, rx: 11, ry: 15, fill: .white)
        turned(18, x: 80, y: 21).ellipse(x: 80, y: 21, rx: 11, ry: 15, fill: .white)
        ellipse(x: 70, y: 47, rx: 29, ry: 20, fill: .sun)
        line(width: 7, cap: .butt) {
            $0.move(to: CGPoint(x: 59, y: 29))
            $0.addLine(to: CGPoint(x: 59, y: 65))
            $0.move(to: CGPoint(x: 72, y: 27.5))
            $0.addLine(to: CGPoint(x: 72, y: 66.5))
        }
        context.fill(Path(ellipseIn: CGRect(x: 84.5, y: 40.5, width: 5, height: 5)), with: .color(.ink))
        line {
            // Smile, antenna, stinger.
            $0.move(to: CGPoint(x: 85, y: 52))
            $0.addCurve(to: CGPoint(x: 92, y: 51), control1: CGPoint(x: 88, y: 54), control2: CGPoint(x: 90, y: 53))
            $0.move(to: CGPoint(x: 92, y: 31))
            $0.addCurve(to: CGPoint(x: 102, y: 23), control1: CGPoint(x: 94, y: 25), control2: CGPoint(x: 98, y: 23))
            $0.move(to: CGPoint(x: 41, y: 47))
            $0.addLine(to: CGPoint(x: 34, y: 47))
        }
    }

    private func scramble() {
        turned(-9, x: 22, y: 40).tile("t", x: 22, y: 40, side: 36)
        turned(5, x: 65, y: 32).tile("a", x: 65, y: 32, side: 36, fill: Color(hex: 0xF6B9AE))
        turned(-3, x: 108, y: 39).tile("c", x: 108, y: 39, side: 36)
    }

    private func missingLetters() {
        tile("c", x: 24, y: 36.5, side: 36)
        let gap = Path(roundedRect: CGRect(x: 48.25, y: 19.75, width: 33.5, height: 33.5), cornerRadius: 9)
        context.stroke(gap, with: .color(Self.quiet), style: StrokeStyle(lineWidth: 2.5, dash: [6, 4]))
        tile("t", x: 106, y: 36.5, side: 36)
    }

    private func speaker() {
        var horn = Path()
        horn.addLines([
            CGPoint(x: 30, y: 28), CGPoint(x: 30, y: 48), CGPoint(x: 43, y: 48),
            CGPoint(x: 60, y: 62), CGPoint(x: 60, y: 14), CGPoint(x: 43, y: 28),
        ])
        horn.closeSubpath()
        outlined(horn, fill: .white)
        for radius in [14, 27, 39] as [CGFloat] {
            var wave = Path()
            wave.addArc(
                center: CGPoint(x: 61, y: 38), radius: radius,
                startAngle: .degrees(-44.5), endAngle: .degrees(44.5), clockwise: false
            )
            stroke(wave, color: Color(hex: 0x3F74B0), width: 3.5)
        }
    }

    private func spotTheWord() {
        box(x: 22, y: 3, width: 86, height: 19, radius: 7, line: Self.quiet, lineWidth: 2)
        text("frend", x: 65, y: 12.5, size: 13, opacity: 0.75)
        box(x: 22, y: 55, width: 86, height: 19, radius: 7, line: Self.quiet, lineWidth: 2)
        text("freind", x: 65, y: 64.5, size: 13, opacity: 0.75)
        box(x: 14, y: 27, width: 102, height: 23, radius: 8)
        text("friend", x: 58, y: 38.5, size: 16)
        line(color: Color(hex: 0x24855A), width: 3.5) {
            $0.move(to: CGPoint(x: 92, y: 38))
            $0.addLine(to: CGPoint(x: 96, y: 42))
            $0.addLine(to: CGPoint(x: 104, y: 34))
        }
    }

    private func flash() {
        for (index, step) in [("s", 1.0), ("t", 0.7), ("a", 0.4), ("r", 0.16)].enumerated() {
            var faded = context
            faded.opacity = step.1
            // One layer per tile, so the shadow doesn't show through its face.
            faded.drawLayer { layer in
                PicturePen(context: layer).tile(step.0, x: 9.5 + CGFloat(index) * 37, y: 36.5, side: 32)
            }
        }
    }

    private func sentence() {
        text("I", x: 25, y: 36.5, size: 19)
        text("liek", x: 55, y: 36.5, size: 19)
        text("pie", x: 94, y: 36.5, size: 19)
        line(color: Color(hex: 0xC4432F), width: 3) {
            $0.move(to: CGPoint(x: 37, y: 53))
            for (index, bend) in ([-5, 5, -5, 5] as [CGFloat]).enumerated() {
                let x = 37 + CGFloat(index) * 9
                $0.addCurve(
                    to: CGPoint(x: x + 9, y: 53),
                    control1: CGPoint(x: x + 3, y: 53 + bend), control2: CGPoint(x: x + 6, y: 53 + bend)
                )
            }
        }
    }

    private func ending() {
        block("jump", x: 30, width: 64, fill: .white)
        text("+", x: 74, y: 36.5, size: 20)
        block("ing", x: 109, width: 46, fill: .sun)
    }

    private func crossword() {
        let cells: [(letter: String, x: CGFloat, y: CGFloat)] = [
            ("b", 21, 27), ("e", 65, 27), ("", 87, 27), ("h", 43, 5), ("n", 43, 49), ("e", 43, 27),
        ]
        for cell in cells {
            let shared = cell.x == 43 && cell.y == 27
            box(x: cell.x, y: cell.y, width: 22, height: 22, radius: 3, fill: shared ? Color(hex: 0xA9DDC1) : .white)
            text(cell.letter, x: cell.x + 11, y: cell.y + 11, size: 15)
        }
    }

    private func wordSearch() {
        box(x: 23, y: 28, width: 55, height: 21, radius: 10.5, fill: Color(hex: 0xD3B9E8))
        for (row, letters) in ["mosru", "catbe", "pligu"].enumerated() {
            for (column, letter) in letters.enumerated() {
                let found = row == 1 && column < 3
                text(
                    String(letter), x: 33 + CGFloat(column) * 18, y: 16 + CGFloat(row) * 22.5,
                    size: 15, opacity: found ? 1 : 0.62
                )
            }
        }
    }

    private func memoryCards() {
        let faceDown = turned(-6, x: 41, y: 36)
        faceDown.box(x: 23, y: 9, width: 37, height: 54, radius: 7, fill: .sky)
        faceDown.text("?", x: 41.5, y: 36, size: 24, color: .white)
        let faceUp = turned(6, x: 89, y: 38)
        faceUp.box(x: 69, y: 11, width: 40, height: 54, radius: 7)
        faceUp.text("cat", x: 89, y: 38, size: 16)
    }

    private func balloons() {
        balloon(x: 28, y: 8, fill: .coral)
        balloon(x: 61, y: 4, fill: .sun)
        // The third one just popped.
        line {
            $0.move(to: CGPoint(x: 100, y: 44))
            $0.addLine(to: CGPoint(x: 100, y: 64))
            $0.move(to: CGPoint(x: 100, y: 17))
            $0.addLine(to: CGPoint(x: 100, y: 10))
            $0.move(to: CGPoint(x: 90, y: 21))
            $0.addLine(to: CGPoint(x: 85, y: 16))
            $0.move(to: CGPoint(x: 110, y: 21))
            $0.addLine(to: CGPoint(x: 115, y: 16))
            $0.move(to: CGPoint(x: 88, y: 32))
            $0.addLine(to: CGPoint(x: 81, y: 32))
            $0.move(to: CGPoint(x: 112, y: 32))
            $0.addLine(to: CGPoint(x: 119, y: 32))
        }
    }

    // MARK: Parts

    private func balloon(x: CGFloat, y: CGFloat, fill: Color) {
        line {
            $0.move(to: CGPoint(x: x, y: y + 36))
            $0.addLine(to: CGPoint(x: x, y: y + 56))
        }
        var skin = Path()
        skin.move(to: CGPoint(x: x, y: y))
        skin.addCurve(to: CGPoint(x: x + 15, y: y + 16), control1: CGPoint(x: x + 9, y: y), control2: CGPoint(x: x + 15, y: y + 7))
        skin.addCurve(to: CGPoint(x: x, y: y + 36), control1: CGPoint(x: x + 15, y: y + 26), control2: CGPoint(x: x + 7, y: y + 36))
        skin.addCurve(to: CGPoint(x: x - 15, y: y + 16), control1: CGPoint(x: x - 7, y: y + 36), control2: CGPoint(x: x - 15, y: y + 26))
        skin.addCurve(to: CGPoint(x: x, y: y), control1: CGPoint(x: x - 15, y: y + 7), control2: CGPoint(x: x - 9, y: y))
        skin.closeSubpath()
        outlined(skin, fill: fill)
        line(color: .white) {
            $0.move(to: CGPoint(x: x - 7, y: y + 15))
            $0.addCurve(to: CGPoint(x: x - 2, y: y + 8), control1: CGPoint(x: x - 7, y: y + 11), control2: CGPoint(x: x - 5, y: y + 9))
        }
    }

    /// A letter tile with the app's hard shadow, centered on a point.
    private func tile(_ letter: String, x: CGFloat, y: CGFloat, side: CGFloat, fill: Color = .white) {
        raisedBox(x: x - side / 2, y: y - side / 2, width: side, height: side, fill: fill)
        text(letter, x: x, y: y, size: (side * 0.53).rounded())
    }

    /// A wide tile that holds part of a word.
    private func block(_ word: String, x: CGFloat, width: CGFloat, fill: Color) {
        raisedBox(x: x - width / 2, y: 19.5, width: width, height: 34, fill: fill)
        text(word, x: x, y: 36.5, size: 18)
    }

    private func raisedBox(x: CGFloat, y: CGFloat, width: CGFloat, height: CGFloat, fill: Color) {
        let shadow = CGRect(x: x, y: y + 3, width: width, height: height)
        context.fill(Path(roundedRect: shadow, cornerRadius: 9), with: .color(.ink))
        box(x: x + 1.25, y: y + 1.25, width: width - 2.5, height: height - 2.5, radius: 8, fill: fill)
    }

    private func box(
        x: CGFloat, y: CGFloat, width: CGFloat, height: CGFloat, radius: CGFloat,
        fill: Color = .white, line: Color = .ink, lineWidth: CGFloat = 2.5
    ) {
        let rect = CGRect(x: x, y: y, width: width, height: height)
        outlined(Path(roundedRect: rect, cornerRadius: radius), fill: fill, line: line, lineWidth: lineWidth)
    }

    private func ellipse(x: CGFloat, y: CGFloat, rx: CGFloat, ry: CGFloat, fill: Color) {
        outlined(Path(ellipseIn: CGRect(x: x - rx, y: y - ry, width: rx * 2, height: ry * 2)), fill: fill)
    }

    private func outlined(_ path: Path, fill: Color, line: Color = .ink, lineWidth: CGFloat = 2.5) {
        context.fill(path, with: .color(fill))
        stroke(path, color: line, width: lineWidth)
    }

    private func line(
        color: Color = .ink, width: CGFloat = 2.5, cap: CGLineCap = .round, dash: [CGFloat] = [],
        _ build: (inout Path) -> Void
    ) {
        stroke(Path(build), color: color, width: width, cap: cap, dash: dash)
    }

    private func stroke(_ path: Path, color: Color, width: CGFloat, cap: CGLineCap = .round, dash: [CGFloat] = []) {
        let style = StrokeStyle(lineWidth: width, lineCap: cap, lineJoin: .round, dash: dash)
        context.stroke(path, with: .color(color), style: style)
    }

    private func text(_ string: String, x: CGFloat, y: CGFloat, size: CGFloat, color: Color = .ink, opacity: Double = 1) {
        let label = Text(string).font(.heading(size, weight: .bold)).foregroundStyle(color.opacity(opacity))
        context.draw(label, at: CGPoint(x: x, y: y))
    }

    /// The same pen, turned clockwise around a point.
    private func turned(_ degrees: Double, x: CGFloat, y: CGFloat) -> PicturePen {
        var turned = context
        turned.translateBy(x: x, y: y)
        turned.rotate(by: .degrees(degrees))
        turned.translateBy(x: -x, y: -y)
        return PicturePen(context: turned)
    }
}
