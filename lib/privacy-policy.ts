import { SITE } from "./site";

export interface PolicySection {
  title: string;
  paragraphs: string[];
}

export interface PrivacyPolicy {
  updated: string;
  intro: string;
  sections: PolicySection[];
}

/**
 * The privacy policy, shared by the website and both apps. After changing it,
 * change `updated` too and run `npm run generate:privacy` for the apps.
 *
 * The iPhone app's copy leaves out Android and Google, because App Review can
 * reject an app that names other platforms (guideline 2.3.10).
 */
export function privacyPolicy(
  place: "website" | "iphone" | "android",
): PrivacyPolicy {
  const onSite = place === "website";
  const onIphone = place === "iphone";
  const devices = onIphone ? "iPhone and iPad" : "iPhone, iPad and Android";
  const website = onSite ? "this website" : "our website";
  const page = onSite ? "page" : "policy";
  return {
    updated: "December 26, 2026",
    intro: `${SITE.name} does not collect any personal information from children, parents or teachers. This policy covers the ${SITE.name} app for ${devices}, which was previously called Spell It!, and ${website}. Both are made by ${SITE.company}.`,
    sections: [
      {
        title: "The app",
        paragraphs: [
          "The app has no accounts, ads, in-app purchases, analytics or tracking. It has no internet features of its own, and it does not send us anything.",
          "It saves your word lists, chosen level and daily streak on your device, so that they are there next time. If you paste or upload a word list, the app reads it on your device and saves only the words, clues and sentences you add. Deleting the app deletes what it saved on that device.",
          onIphone
            ? "If you back up your device, for example to iCloud, the backup may include what the app saved. Apple keeps iCloud backups for you, and we cannot see any of your backups."
            : "If you back up your device, for example to iCloud or your Google account, the backup may include what the app saved. Apple or Google keeps that backup for you, and we cannot see it.",
          onIphone
            ? "Words are read aloud by your device’s own speech feature. We do not receive anything from it."
            : "Words are read aloud by your device’s own speech feature. On some Android devices, that feature may use the internet, depending on the speech service and voice chosen in your device’s settings. We do not receive anything from it.",
        ],
      },
      {
        title: onIphone ? "The App Store" : "The app stores",
        paragraphs: [
          onIphone
            ? "Apple handles your purchase under its own privacy policy. It gives us sales totals and general statistics, such as how many people viewed the app’s page. If you have agreed to share diagnostics with app developers, it may also send us crash reports. We do not use any of this to identify you."
            : "Apple and Google handle your purchase under their own privacy policies. They give us sales totals and general statistics, such as how many people viewed the app’s page. If you have agreed to share diagnostics with app developers, they may also send us crash reports. We do not use any of this to identify you.",
        ],
      },
      {
        title: onSite ? "This website" : "Our website",
        paragraphs: [
          `${onSite ? "This" : "Our"} website sets no cookies and has no analytics or ads. Our hosting provider, Amazon Web Services, may log standard details of each visit, such as the IP address, the time and the page requested. These are used to keep the site secure and working, and we do not use them to identify visitors.`,
          onIphone
            ? "One of the app store links there tells the store that you came from our website, so we can see how many installs the site leads to in total."
            : `The Google Play link ${onSite ? "" : "there "}tells Google that you came from ${onSite ? "this" : "our"} website, so we can see how many installs the site leads to in total.`,
        ],
      },
      {
        title: "Children",
        paragraphs: [
          "The app is made for children, and it is designed so that we never receive personal information from them. If you think a child has sent us personal information, for example by email, write to us and we will delete it.",
        ],
      },
      {
        title: "If you email us",
        paragraphs: [
          "We use your email address and message only to reply to you. We do not add you to a mailing list.",
        ],
      },
      {
        title: "Changes to this policy",
        paragraphs: [
          `If the app or website starts handling information differently, we will update this ${page} and its date before the change takes effect.`,
          ...(onSite
            ? []
            : [
                "You can always find the latest version at:",
                `${SITE.url.replace("https://", "")}/privacy`,
              ]),
        ],
      },
      {
        title: "Contact",
        // The apps put an address on its own line, so it is never broken up.
        paragraphs: onSite
          ? [`${SITE.company}, ${SITE.supportEmail}`]
          : [SITE.company, SITE.supportEmail],
      },
    ],
  };
}
