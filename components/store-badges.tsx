import { SITE, STORE_LINKS } from "@/lib/site";
import { cn } from "@/lib/utils";

const FOCUS =
  "rounded-lg focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-ink";

/**
 * The official badges, unmodified. Apple asks for its badge first, and both
 * companies ask for a gap of at least a quarter of the badge height.
 */
export function StoreBadges({
  className,
  rowClassName,
}: {
  className?: string;
  rowClassName?: string;
}) {
  return (
    <div className={className}>
      <div className={cn("flex flex-wrap items-center gap-4", rowClassName)}>
        <a href={STORE_LINKS.appStore} className={FOCUS}>
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src="/badges/app-store.svg"
            alt={`Download ${SITE.name} on the App Store`}
            width={156}
            height={52}
            className="h-[52px] w-auto"
          />
        </a>
        <a href={STORE_LINKS.googlePlay} className={FOCUS}>
          {/* Google's file has blank space around the badge. The negative margin
            hides it, so that both badges are the same height. */}
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src="/badges/google-play.png"
            alt={`Get ${SITE.name} on Google Play`}
            width={200}
            height={77}
            className="-m-[12.7px] h-[77.4px] w-auto max-w-none"
          />
        </a>
      </div>
      {SITE.currentStoreName && (
        <p className="mt-4 text-sm text-muted-foreground">
          Listed in the stores as {SITE.currentStoreName} until the new name
          goes live.
        </p>
      )}
    </div>
  );
}
