import type { Metadata } from "next";
import type { ReactNode } from "react";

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

const LINK = "font-semibold underline underline-offset-4";

function Section({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className="mt-10">
      <h2 className="font-heading text-2xl font-semibold">{title}</h2>
      <div className="mt-3 space-y-4">{children}</div>
    </section>
  );
}

export default function PrivacyPage() {
  return (
    <article className="mx-auto max-w-2xl px-4 py-12 sm:px-6 sm:py-16">
      <h1 className="font-heading text-4xl font-semibold text-balance sm:text-5xl">
        Privacy policy
      </h1>
      <p className="mt-4 text-muted-foreground">
        Last updated December 26, 2026
      </p>
      <p className="mt-8 text-lg">
        {SITE.name} does not collect any personal information from children,
        parents or teachers. This policy covers the {SITE.name} app for iPhone,
        iPad and Android, which was previously called Spell It!, and this
        website. Both are made by {SITE.company}.
      </p>

      <Section title="The app">
        <p>
          The app has no accounts, ads, in-app purchases, analytics or tracking.
          It has no internet features of its own, and it does not send us
          anything.
        </p>
        <p>
          It saves your word lists, chosen level and daily streak on your
          device, so that they are there next time. If you paste or upload a
          word list, the app reads it on your device and saves only the words,
          clues and sentences you add. Deleting the app deletes what it saved on
          that device.
        </p>
        <p>
          If you back up your device, for example to iCloud or your Google
          account, the backup may include what the app saved. Apple or Google
          keeps that backup for you, and we cannot see it.
        </p>
        <p>
          Words are read aloud by your device&rsquo;s own speech feature. On
          some Android devices, that feature may use the internet, depending on
          the speech service and voice chosen in your device&rsquo;s settings.
          We do not receive anything from it.
        </p>
      </Section>

      <Section title="The app stores">
        <p>
          Apple and Google handle your purchase under their own privacy
          policies. They give us sales totals and general statistics, such as
          how many people viewed the app&rsquo;s page. If you have agreed to
          share diagnostics with app developers, they may also send us crash
          reports. We do not use any of this to identify you.
        </p>
      </Section>

      <Section title="This website">
        <p>
          This website sets no cookies and has no analytics or ads. Our hosting
          provider, Amazon Web Services, may log standard details of each visit,
          such as the IP address, the time and the page requested. These are
          used to keep the site secure and working, and we do not use them to
          identify visitors.
        </p>
        <p>
          The Google Play link tells Google that you came from this website, so
          we can see how many installs the site leads to in total.
        </p>
      </Section>

      <Section title="Children">
        <p>
          The app is made for children, and it is designed so that we never
          receive personal information from them. If you think a child has sent
          us personal information, for example by email, write to us and we will
          delete it.
        </p>
      </Section>

      <Section title="If you email us">
        <p>
          We use your email address and message only to reply to you. We do not
          add you to a mailing list.
        </p>
      </Section>

      <Section title="Changes to this policy">
        <p>
          If the app or website starts handling information differently, we will
          update this page and its date before the change takes effect.
        </p>
      </Section>

      <Section title="Contact">
        <p>
          {SITE.company},{" "}
          <a href={`mailto:${SITE.supportEmail}`} className={LINK}>
            {SITE.supportEmail}
          </a>
        </p>
      </Section>
    </article>
  );
}
