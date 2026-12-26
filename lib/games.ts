export type GameColor = "coral" | "sun" | "leaf" | "sky" | "grape";

export interface GameInfo {
  slug: string;
  title: string;
  summary: string;
  color: GameColor;
}

/** The games in the app, as the website lists them. */
export const GAMES: GameInfo[] = [
  {
    slug: "daily-bee",
    title: "Daily Bee",
    summary: "A new ten-word challenge each day, with a streak to keep going.",
    color: "sun",
  },
  {
    slug: "word-scramble",
    title: "Word Scramble",
    summary: "Tap mixed-up letter tiles back into order.",
    color: "coral",
  },
  {
    slug: "missing-letters",
    title: "Missing Letters",
    summary: "Pick the letters that fill the gaps.",
    color: "sun",
  },
  {
    slug: "listen-and-spell",
    title: "Listen & Spell",
    summary: "Hear a word, then type it.",
    color: "sky",
  },
  {
    slug: "spot-the-word",
    title: "Spot the Word",
    summary: "Find the one right spelling among three fakes.",
    color: "leaf",
  },
  {
    slug: "flash-spell",
    title: "Flash Spell",
    summary: "See a word for a moment, then spell it from memory.",
    color: "coral",
  },
  {
    slug: "fix-the-sentence",
    title: "Fix the Sentence",
    summary: "Find the misspelled word and type the fix.",
    color: "sky",
  },
  {
    slug: "ending-machine",
    title: "Ending Machine",
    summary: "Add endings like -ing and -ed, and learn which letters change.",
    color: "sun",
  },
  {
    slug: "mini-crossword",
    title: "Mini Crossword",
    summary: "Use the clues to fill a grid of five words.",
    color: "leaf",
  },
  {
    slug: "word-search",
    title: "Word Search",
    summary: "Find spelling words hidden in a grid of letters.",
    color: "grape",
  },
  {
    slug: "memory-match",
    title: "Memory Match",
    summary: "Flip cards to pair each word with its meaning.",
    color: "sky",
  },
  {
    slug: "balloon-pop",
    title: "Balloon Pop",
    summary: "Guess the letters before the balloons run out.",
    color: "grape",
  },
];

export const COLOR_STYLES: Record<GameColor, { soft: string }> = {
  coral: { soft: "bg-coral-soft" },
  sun: { soft: "bg-sun-soft" },
  leaf: { soft: "bg-leaf-soft" },
  sky: { soft: "bg-sky-soft" },
  grape: { soft: "bg-grape-soft" },
};
