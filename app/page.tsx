import {
  Brain,
  Cog,
  Compass,
  Eye,
  Flame,
  LayoutGrid,
  PartyPopper,
  Pencil,
  Puzzle,
  Search,
  Shuffle,
  Volume2,
} from "lucide-react";
import type { ComponentType, ReactNode } from "react";

import { Screenshot } from "@/components/screenshot";
import { StoreBadges } from "@/components/store-badges";
import { BUILT_IN_BANKS } from "@/lib/banks";
import { COLOR_STYLES, GAMES } from "@/lib/games";
import { SITE, STORE_LINKS } from "@/lib/site";
import { cn } from "@/lib/utils";
import { GRADE_BANDS } from "@/lib/words";

const GAME_ICONS: Record<string, ComponentType<{ className?: string }>> = {
  "word-scramble": Shuffle,
  "missing-letters": Puzzle,
  "listen-and-spell": Volume2,
  "spot-the-word": Search,
  "balloon-pop": PartyPopper,
  "flash-spell": Eye,
  "fix-the-sentence": Pencil,
  "ending-machine": Cog,
  "mini-crossword": LayoutGrid,
  "word-search": Compass,
  "memory-match": Brain,
  "daily-bee": Flame,
};

const WORD_COUNT = BUILT_IN_BANKS.reduce(
  (total, bank) => total + bank.entries.length,
  0,
);

const PROMISES = [
  {
    title: "No ads",
    text: "Nothing to tap by accident, and nobody selling to your child.",
  },
  {
    title: "No accounts",
    text: "Open the app and play. There is nothing to sign up for.",
  },
  {
    title: "No data collected",
    text: "Word lists and streaks are saved on your device, not sent to us.",
  },
  {
    title: "No Wi-Fi needed",
    text: "Every game works offline, so it works in the car.",
  },
];

const STEPS = [
  {
    title: "Add the words from school",
    text: "Type in this week's list once. If you like, add a clue or a sentence to a word.",
  },
  {
    title: "Let your child pick a game",
    text: "They can unscramble a word, hear it and type it, or find it in a word search. The words stay the same while the game changes.",
  },
  {
    title: "Go over the tricky ones",
    text: "A missed word gets a second try, then the right spelling. Each round ends with a list of words to practice.",
  },
];

const FAQS = [
  {
    question: "What ages is it for?",
    answer:
      "Kindergarten through middle school. There are four levels, from words like cat and sun up to words like rhythm and mischievous, and you can change level at any time.",
  },
  {
    question: "Can I use my child's own spelling list?",
    answer:
      "Yes. You can make as many lists as you like. A plain list of words works in seven of the twelve games. Adding clues opens Mini Crossword and Memory Match, and adding sentences opens Fix the Sentence. Daily Bee and Ending Machine use their own words.",
  },
  {
    question: "Does it read the words aloud?",
    answer:
      "Yes. Listen & Spell says each word using your device's built-in voice, and your child types what they hear.",
  },
  {
    question: "What does it cost?",
    answer: `$${SITE.price} in the US, paid once. There is no subscription and there are no in-app purchases. Prices in other countries are shown in the store.`,
  },
  {
    question: "Which devices does it work on?",
    answer:
      "iPhone and iPad with iOS or iPadOS 17 or later, and Android phones and tablets with Android 8 or later.",
  },
];

const JSON_LD = {
  "@context": "https://schema.org",
  "@type": "MobileApplication",
  name: SITE.name,
  ...(SITE.currentStoreName && { alternateName: SITE.currentStoreName }),
  description: SITE.description,
  url: SITE.url,
  applicationCategory: "EducationalApplication",
  operatingSystem: "iOS 17.0 or later, Android 8.0 or later",
  installUrl: [STORE_LINKS.appStore, STORE_LINKS.googlePlay],
  offers: { "@type": "Offer", price: SITE.price, priceCurrency: "USD" },
  publisher: { "@type": "Organization", name: SITE.company },
};

function SectionHeading({ children }: { children: ReactNode }) {
  return (
    <h2 className="font-heading text-3xl font-semibold text-balance sm:text-4xl">
      {children}
    </h2>
  );
}

export default function Home() {
  return (
    <>
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{
          __html: JSON.stringify(JSON_LD).replace(/</g, "\\u003c"),
        }}
      />

      <section className="overflow-hidden border-b-[3px] border-ink/10">
        <div className="mx-auto grid max-w-5xl items-center gap-12 px-4 py-12 sm:px-6 md:grid-cols-[1.1fr_1fr] md:py-16">
          <div>
            <h1 className="font-heading text-4xl font-semibold text-balance sm:text-5xl">
              Turn this week&rsquo;s spelling words into games
            </h1>
            <p className="mt-5 max-w-md text-lg text-muted-foreground">
              Add the list from school, or start with {WORD_COUNT} built-in
              words. {SITE.name} has {GAMES.length} short games for kindergarten
              through middle school.
            </p>
            <StoreBadges className="mt-8" />
            <p className="mt-5 font-semibold">
              ${SITE.price} once. No subscription, no ads.
            </p>
          </div>
          <div className="flex items-start justify-center gap-4 sm:gap-6">
            <Screenshot
              name="word-scramble"
              alt="Word Scramble, where letter tiles are tapped into order to spell a word"
              className="w-[46%] max-w-60"
              eager
            />
            <Screenshot
              name="listen-and-spell"
              alt="Listen & Spell, where a word is read aloud and typed in"
              className="mt-10 w-[46%] max-w-60"
              eager
            />
          </div>
        </div>
      </section>

      <section className="bg-secondary/60">
        <ul className="mx-auto grid max-w-5xl gap-x-8 gap-y-6 px-4 py-10 sm:grid-cols-2 sm:px-6 lg:grid-cols-4">
          {PROMISES.map((promise) => (
            <li key={promise.title}>
              <h2 className="font-heading text-xl font-semibold">
                {promise.title}
              </h2>
              <p className="mt-1 text-muted-foreground">{promise.text}</p>
            </li>
          ))}
        </ul>
      </section>

      <section className="mx-auto grid max-w-5xl items-center gap-12 px-4 py-16 sm:px-6 md:grid-cols-[1fr_1.4fr]">
        <Screenshot
          name="word-list"
          alt="A custom word list in the app, with the words from this week's school list"
          className="mx-auto w-3/5 max-w-64 max-md:order-last"
        />
        <div>
          <SectionHeading>From school list to spelling test</SectionHeading>
          <ol className="mt-8 space-y-7">
            {STEPS.map((step, i) => (
              <li key={step.title} className="flex gap-4">
                <span
                  className={cn(
                    "tile h-11 w-11 shrink-0 text-xl",
                    ["bg-coral-soft", "bg-sun-soft", "bg-leaf-soft"][i],
                  )}
                  aria-hidden="true"
                >
                  {i + 1}
                </span>
                <div>
                  <h3 className="font-heading text-xl font-semibold">
                    {step.title}
                  </h3>
                  <p className="mt-1 text-muted-foreground">{step.text}</p>
                </div>
              </li>
            ))}
          </ol>
        </div>
      </section>

      <section className="border-y-[3px] border-ink/10 bg-card">
        <div className="mx-auto max-w-5xl px-4 py-16 sm:px-6">
          <SectionHeading>{GAMES.length} games in one app</SectionHeading>
          <ul className="mt-8 grid gap-x-8 gap-y-7 sm:grid-cols-2 lg:grid-cols-3">
            {GAMES.map((game) => {
              const Icon = GAME_ICONS[game.slug];
              return (
                <li key={game.slug} className="flex gap-4">
                  <span
                    className={cn(
                      "tile h-11 w-11 shrink-0",
                      COLOR_STYLES[game.color].soft,
                    )}
                    aria-hidden="true"
                  >
                    <Icon className="h-5 w-5" />
                  </span>
                  <div>
                    <h3 className="font-heading text-lg font-semibold">
                      {game.title}
                    </h3>
                    <p className="mt-0.5 text-muted-foreground">
                      {game.summary}
                    </p>
                  </div>
                </li>
              );
            })}
          </ul>
        </div>
      </section>

      <section className="mx-auto max-w-5xl px-4 py-16 sm:px-6">
        <SectionHeading>Four levels to grow through</SectionHeading>
        <ul className="mt-8 grid gap-x-8 gap-y-6 sm:grid-cols-2 lg:grid-cols-4">
          {GRADE_BANDS.map((band, i) => (
            <li key={band.id}>
              <h3 className="font-heading text-xl font-semibold">
                <span
                  className={cn(
                    "rounded-md px-2 py-0.5",
                    [
                      "bg-coral-soft",
                      "bg-sun-soft",
                      "bg-leaf-soft",
                      "bg-sky-soft",
                    ][i],
                  )}
                >
                  {band.label}
                </span>
              </h3>
              <p className="mt-3 text-muted-foreground">{band.blurb}</p>
            </li>
          ))}
        </ul>
      </section>

      <section className="border-t-[3px] border-ink/10 bg-card">
        <div className="mx-auto grid max-w-5xl gap-8 px-4 py-16 sm:px-6 md:grid-cols-[1fr_1.6fr]">
          <SectionHeading>Questions parents ask</SectionHeading>
          <div className="divide-y-2 divide-ink/10 border-y-2 border-ink/10">
            {FAQS.map((faq) => (
              <details key={faq.question} className="group">
                <summary className="font-heading flex cursor-pointer list-none items-center justify-between gap-4 rounded-md py-4 text-lg font-medium focus-visible:outline-2 focus-visible:outline-ink [&::-webkit-details-marker]:hidden">
                  {faq.question}
                  <span
                    className="text-2xl leading-none transition-transform group-open:rotate-45 motion-reduce:transition-none"
                    aria-hidden="true"
                  >
                    +
                  </span>
                </summary>
                <p className="pb-5 text-muted-foreground">{faq.answer}</p>
              </details>
            ))}
          </div>
        </div>
      </section>

      <section id="get" className="ruled-paper border-t-[3px] border-ink/10">
        <div className="mx-auto flex max-w-5xl flex-col items-center px-4 py-16 text-center sm:px-6 sm:py-20">
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src="/app-icon.webp"
            alt=""
            width={112}
            height={112}
            loading="lazy"
            className="mb-7 rounded-3xl border-[3px] border-ink shadow-[0_5px_0_var(--ink)]"
          />
          <SectionHeading>Ready before the next spelling test</SectionHeading>
          <p className="mt-4 text-lg">
            ${SITE.price} once for all {GAMES.length} games.
          </p>
          <StoreBadges className="mt-8" rowClassName="justify-center" />
        </div>
      </section>
    </>
  );
}
