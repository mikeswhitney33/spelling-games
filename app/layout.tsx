import type { Metadata } from "next";
import { Fredoka, Nunito } from "next/font/google";
import Link from "next/link";

import { APP_STORE_ID, SITE } from "@/lib/site";
import "./globals.css";

const fredoka = Fredoka({
  variable: "--font-fredoka",
  subsets: ["latin"],
  weight: ["500", "600"],
});

const nunito = Nunito({
  variable: "--font-nunito",
  subsets: ["latin"],
  weight: ["400", "600", "700"],
});

export const metadata: Metadata = {
  metadataBase: new URL(SITE.url),
  title: `${SITE.name} | ${SITE.title}`,
  description: SITE.description,
  alternates: { canonical: "/" },
  openGraph: {
    type: "website",
    url: "/",
    siteName: SITE.name,
    title: `${SITE.name} | ${SITE.title}`,
    description: SITE.description,
    images: [
      {
        url: "/og.png",
        width: 1200,
        height: 630,
        alt: `${SITE.name} ${SITE.title}`,
      },
    ],
  },
  twitter: { card: "summary_large_image", images: ["/og.png"] },
  // Shows Safari's own App Store banner on iPhone and iPad.
  itunes: { appId: APP_STORE_ID },
};

const LOGO_TONES = [
  "bg-coral-soft",
  "bg-sun-soft",
  "bg-leaf-soft",
  "bg-sky-soft",
  "bg-card",
];

const FOOTER_LINK =
  "font-semibold underline underline-offset-4 hover:text-foreground";

function Logo() {
  return (
    <>
      <span className="inline-flex items-end gap-1" aria-hidden="true">
        {[...SITE.logo.tiles].map((letter, i) => (
          <span
            key={i}
            className={`tile h-7 w-7 text-sm sm:h-8 sm:w-8 sm:text-base ${LOGO_TONES[i % LOGO_TONES.length]} ${i % 2 === 1 ? "-rotate-3" : "rotate-2"}`}
          >
            {letter}
          </span>
        ))}
      </span>
      <span
        className="font-heading text-xl font-semibold tracking-wide"
        aria-hidden="true"
      >
        {SITE.logo.rest}
      </span>
      <span className="sr-only">{SITE.name} home</span>
    </>
  );
}

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="en"
      className={`${fredoka.variable} ${nunito.variable} h-full scroll-smooth antialiased motion-reduce:scroll-auto`}
    >
      <body className="flex min-h-full flex-col">
        <header className="border-b-[3px] border-ink/10">
          <div className="mx-auto flex w-full max-w-5xl items-center justify-between gap-4 px-4 py-3 sm:px-6">
            <Link
              href="/"
              className="flex items-center gap-1.5 rounded-lg focus-visible:outline-2 focus-visible:outline-offset-4"
            >
              <Logo />
            </Link>
            <Link
              href="/#get"
              className="font-heading max-[374px]:hidden rounded-full bg-primary px-4 py-2 text-sm font-medium whitespace-nowrap text-primary-foreground transition-colors hover:bg-primary/85 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-ink"
            >
              Get the app
            </Link>
          </div>
        </header>
        <main className="flex-1">{children}</main>
        <footer className="border-t-[3px] border-ink/10 py-8 text-sm text-muted-foreground">
          <div className="mx-auto flex max-w-5xl flex-col gap-4 px-4 sm:px-6">
            <div className="flex flex-wrap gap-x-6 gap-y-2">
              <a href={SITE.privacyUrl} className={FOOTER_LINK}>
                Privacy policy
              </a>
              <a href={`mailto:${SITE.supportEmail}`} className={FOOTER_LINK}>
                {SITE.supportEmail}
              </a>
            </div>
            <p>
              © {new Date().getFullYear()} {SITE.company}. Apple, the Apple
              Logo, iPhone and iPad are trademarks of Apple Inc., registered in
              the U.S. and other countries. App Store is a service mark of Apple
              Inc. Google Play and the Google Play logo are trademarks of Google
              LLC.
            </p>
          </div>
        </footer>
      </body>
    </html>
  );
}
