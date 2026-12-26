import { cn } from "@/lib/utils";

export function Screenshot({
  name,
  alt,
  className,
  eager = false,
}: {
  /** File name in public/screenshots, without its extension. */
  name: string;
  alt: string;
  className?: string;
  eager?: boolean;
}) {
  return (
    // eslint-disable-next-line @next/next/no-img-element
    <img
      src={`/screenshots/${name}.webp`}
      alt={alt}
      width={640}
      height={1391}
      loading={eager ? "eager" : "lazy"}
      className={cn(
        "h-auto rounded-[1.75rem] border-[3px] border-ink bg-card shadow-[0_6px_0_var(--ink)]",
        className,
      )}
    />
  );
}
