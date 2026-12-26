# Spellephant

(Formerly Spell It!, which the stores still show.)

Twelve spelling games for kids, from kindergarten through middle school, as native apps for [iPhone and iPad](https://apps.apple.com/us/app/id6805722650) and [Android](https://play.google.com/store/apps/details?id=com.skdaddle.spellit). This repository holds both apps, the word lists they share, and the landing page at [spellephant.skdaddle.com](https://spellephant.skdaddle.com).

## Games

| Game | What it practices |
| --- | --- |
| **Daily Bee** | A fresh 10-word challenge each day mixing the other games, with a streak counter |
| **Word Scramble** | Letter order — unscramble mixed-up tiles to rebuild the word |
| **Missing Letters** | Tricky letters — fill the gaps from a letter bank |
| **Listen & Spell** | Sounding out — hear a word (speech synthesis) and type it |
| **Spot the Word** | Proofreading — pick the one real spelling out of four |
| **Flash Spell** | Whole-word memory — the word flashes, hides, and you type it (look-cover-write-check) |
| **Fix the Sentence** | Proofreading in context — find the misspelled word in a sentence and type the fix |
| **Ending Machine** | Spelling rules — add -ing/-es/-ed endings and learn when letters double, drop, or change |
| **Mini Crossword** | Clue solving — five words interlocked in a generated grid |
| **Word Search** | Word shapes — spot words hidden across, down, and diagonally |
| **Memory Match** | Word meanings — flip cards to pair each word with its clue |
| **Balloon Pop** | Letter patterns — guess letters before all six balloons pop (hangman, minus the hanging) |

Every game has four levels (Grades K–1, 2–3, 4–5, 6+) with word lists mixing early sight words and the words kids most often misspell. Rounds are 10 words with stars, streaks, a second try on misses, and a "words to practice" recap.

## Website

A one-page static site built with Next.js and Tailwind CSS.

```bash
npm install
npm run dev      # preview
npm run build    # write the site to out/
```

The app's name, price, store links and support address on the site all come from [lib/site.ts](lib/site.ts). Change them there.

### Privacy policy

The website and both apps show the policy in [lib/privacy-policy.ts](lib/privacy-policy.ts). After changing it, run `npm run generate:privacy` and commit the files it writes for the apps. The iPhone app's copy leaves out Android and Google, because Apple can reject apps that name other platforms.

### Deploy

The site is hosted on AWS Amplify in `us-east-2`. Merging does not publish it. To publish:

```bash
aws sso login --profile skdaddle
scripts/deploy-site.sh
```

The Amplify app is named `spellit`. Its missing-page rule sends `/<*>` to `/404.html` with status `404-200`. With `404`, Amplify redirects and answers 200, so missing pages look real to search engines.

## iOS app

A fully native SwiftUI version of all twelve games lives in [ios/](ios/) — same word lists, same crayon-and-tile design, plus real on-device text-to-speech. Word data is generated from the TypeScript source of truth with `npm run generate:swift`, so the apps can't drift. See [docs/APP_STORE.md](docs/APP_STORE.md) for building, signing, and App Store submission (including Kids Category notes).

## Word lists & custom banks

Games draw from **word banks**, selectable in every game and managed under Word lists in the app:

- **Built-in**: the four grade bands (60 words each, all with hints + sentences) plus Sight Words, Commonly Misspelled, and Animals & Nature collections — 340 words total, in [lib/words.ts](lib/words.ts) and [lib/prefilled-banks.ts](lib/prefilled-banks.ts)
- **Custom**: parents build their own lists (word required; hint and sentence optional) or duplicate a built-in bank as a starting point. Stored on the device — no accounts
- **Paste or upload**: paste a list or pick a `.txt`, `.csv` or `.tsv` file. One word per line, commas, numbered lists and spreadsheet columns all work, hints and sentences included. The Swift and Kotlin importers share their test cases in [testdata/list-import-cases.json](testdata/list-import-cases.json)
- Games adapt: hints unlock Mini Crossword and Memory Match, sentences unlock Fix the Sentence; lists that are too sparse get a friendly pointer to Settings instead of a broken round
- The Daily Bee and Ending Machine keep the grade-band picker (the daily challenge is a shared global list; the ending machine is rule-based)

After editing built-in lists, regenerate the misspelling safety guard:

```bash
npm run generate:guard
```
