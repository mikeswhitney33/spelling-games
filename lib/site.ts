/**
 * Everything about the app that the website states and that may change.
 * To rename the app on the site, change `name` and `logo` here.
 */
export const SITE = {
  name: "Spellephant",
  /**
   * The name the stores still show, stated beside the badges so visitors know
   * they are in the right place. Set to null once the renamed app is live.
   */
  currentStoreName: "Spell It!" as string | null,
  /** The header logo: letters drawn as tiles, then plain text. */
  logo: { tiles: "SPELL", rest: "ephant" },
  title: "Spelling practice games for kids",
  description:
    "Turn this week's spelling words into short games. Twelve games for kindergarten through middle school, with no ads, accounts or subscription.",
  url: "https://spellephant.skdaddle.com",
  price: "2.99",
  company: "Skdaddle LLC",
  privacyUrl: "https://skdaddle.com/privacy",
  supportEmail: "contact@skdaddle.com",
} as const;

export const APP_STORE_ID = "6805722650";

export const STORE_LINKS = {
  appStore: `https://apps.apple.com/us/app/id${APP_STORE_ID}`,
  // The referrer shows up in Play Console as the source of an install.
  googlePlay:
    "https://play.google.com/store/apps/details?id=com.skdaddle.spellit&referrer=utm_source%3Dwebsite%26utm_medium%3Dlanding_page",
} as const;
