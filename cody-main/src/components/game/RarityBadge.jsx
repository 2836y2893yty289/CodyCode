import { rarityMeta } from "@/content/rarities";
import { Star } from "lucide-react";

export default function RarityBadge({ rarity = "common", size = "sm", showStars = true, className = "" }) {
  const meta = rarityMeta(rarity);
  const pad = size === "lg" ? "px-3.5 py-1.5 text-[12px]" : size === "md" ? "px-3 py-1 text-[11px]" : "px-2.5 py-0.5 text-[10px]";
  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full font-bold uppercase tracking-[0.16em] ${pad} ${className}`}
      style={{
        color: meta.color,
        background: `color-mix(in srgb, ${meta.color} 16%, transparent)`,
        border: `1px solid ${meta.edge}`,
        boxShadow: `0 0 22px -6px ${meta.color}80`,
      }}
    >
      {showStars && (
        <span className="flex items-center gap-[1px]">
          {Array.from({ length: meta.stars }, (_, i) => (
            <Star key={i} className="h-2.5 w-2.5" fill="currentColor" strokeWidth={0} />
          ))}
        </span>
      )}
      {meta.label}
    </span>
  );
}