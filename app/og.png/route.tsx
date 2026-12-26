import { ImageResponse } from "next/og";

import { SITE } from "@/lib/site";

export const dynamic = "force-static";

const INK = "#30425c";
const TONES = ["#fde4e0", "#fdf0cc", "#daf5e3", "#dcedfa", "#ffffff"];

/** The picture shown when the site is shared. A route, so the file keeps its .png name. */
export function GET() {
  return new ImageResponse(
    <div
      style={{
        width: "100%",
        height: "100%",
        display: "flex",
        flexDirection: "column",
        alignItems: "center",
        justifyContent: "center",
        background: "#fdfaf0",
        color: INK,
      }}
    >
      <div style={{ display: "flex", alignItems: "center", gap: 18 }}>
        {[...SITE.logo.tiles].map((letter, i) => (
          <div
            key={i}
            style={{
              width: 128,
              height: 128,
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              fontSize: 76,
              background: TONES[i % TONES.length],
              border: `7px solid ${INK}`,
              borderRadius: 28,
              boxShadow: `0 10px 0 ${INK}`,
              transform: `rotate(${i % 2 === 1 ? -4 : 3}deg)`,
            }}
          >
            {letter}
          </div>
        ))}
        <div style={{ fontSize: 100, marginLeft: 12 }}>{SITE.logo.rest}</div>
      </div>
      <div style={{ fontSize: 50, marginTop: 72 }}>
        Turn this week’s spelling words into games
      </div>
    </div>,
    { width: 1200, height: 630 },
  );
}
