import type { Metadata } from "next";

import { privacyPolicy } from "@/lib/privacy-policy";
import { SITE } from "@/lib/site";

const TITLE = `Privacy policy | ${SITE.name}`;
const DESCRIPTION = `What ${SITE.name} saves on your device, and why ${SITE.company} never receives it.`;

export const metadata: Metadata = {
  title: TITLE,
  description: DESCRIPTION,
  alternates: { canonical: "/privacy/" },
  openGraph: {
    type: "website",
    url: "/privacy/",
    siteName: SITE.name,
    title: TITLE,
    description: DESCRIPTION,
    images: ["/og.png"],
  },
};

/** Turns the support address into a link wherever a paragraph mentions it. */
function withEmailLink(text: string) {
  return text.split(SITE.supportEmail).flatMap((part, i) =>
    i === 0
      ? [part]
      : [
          <a
            key={i}
            href={`mailto:${SITE.supportEmail}`}
            className="font-semibold underline underline-offset-4"
          >
            {SITE.supportEmail}
          </a>,
          part,
        ],
  );
}

export default function PrivacyPage() {
  const policy = privacyPolicy("website");
  return (
    <article className="mx-auto max-w-2xl px-4 py-12 sm:px-6 sm:py-16">
      <h1 className="font-heading text-4xl font-semibold text-balance sm:text-5xl">
        Privacy policy
      </h1>
      <p className="mt-4 text-muted-foreground">
        Last updated {policy.updated}
      </p>
      <p className="mt-8 text-lg">{policy.intro}</p>
      {policy.sections.map((section) => (
        <section key={section.title} className="mt-10">
          <h2 className="font-heading text-2xl font-semibold">
            {section.title}
          </h2>
          <div className="mt-3 space-y-4">
            {section.paragraphs.map((paragraph) => (
              <p key={paragraph}>{withEmailLink(paragraph)}</p>
            ))}
          </div>
        </section>
      ))}
    </article>
  );
}
