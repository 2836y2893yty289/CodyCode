import CodyAvatar from "@/components/cody/CodyAvatar";
import { rarityMeta } from "@/content/rarities";
import { Lock } from "lucide-react";

export default function CharacterCard({ character, owned, onOpen }) {
  const meta = rarityMeta(character.rarity);
  return (
    <button
      onClick={() => onOpen(character)}
      className="group relative aspect-[3/4] overflow-hidden rounded-3xl border p-3 text-center transition duration-300 hover:-translate-y-1"
      style={{
        borderColor: owned ? meta.edge : "rgba(255,255,255,0.08)",
        background: owned
          ? `linear-gradient(170deg, ${meta.color}22, rgba(9,14,30,0.9) 62%)`
          : "rgba(255,255,255,0.03)",
        boxShadow: owned && (character.rarity === "legendary" || character.rarity === "mythic")
          ? `0 18px 50px -28px ${meta.color}, inset 0 1px 0 rgba(255,255,255,0.1)`
          : "inset 0 1px 0 rgba(255,255,255,0.06)",
      }}
    >
      <div
        className="pointer-events-none absolute inset-x-0 -top-8 h-28 opacity-70 blur-2xl transition group-hover:opacity-100"
        style={{ background: owned ? `radial-gradient(circle, ${meta.color}66, transparent 70%)` : "none" }}
      />
      <div className="relative flex h-full flex-col items-center justify-between">
        <div className="relative mt-2 w-full max-w-[104px]">
          <div style={{ filter: owned ? "none" : "brightness(0) opacity(0.45)" }}>
            <CodyAvatar character={character} size="100%" mood={owned ? "happy" : "idle"} float={owned} />
          </div>
          {!owned && (
            <div className="absolute inset-0 grid place-items-center">
              <span className="grid h-9 w-9 place-items-center rounded-full border border-white/15 bg-black/50 text-white/50">
                <Lock className="h-4 w-4" />
              </span>
            </div>
          )}
        </div>

        <div className="w-full">
          <p className={`truncate text-[12.5px] font-bold ${owned ? "text-white" : "text-white/35"}`}>
            {owned ? character.name : "???"}
          </p>
          <p
            className="mt-0.5 text-[9.5px] font-bold uppercase tracking-[0.14em]"
            style={{ color: owned ? meta.color : "rgba(255,255,255,0.2)" }}
          >
            {owned ? meta.label : "Undiscovered"}
          </p>
        </div>
      </div>
    </button>
  );
}