import CodyAvatar from "@/components/cody/CodyAvatar";
import { rarityMeta } from "@/content/rarities";
import { Lock } from "lucide-react";

export default function VaultFigure({ character, owned, index = 0, onOpen }) {
  const meta = rarityMeta(character.rarity);
  const delay = `${(index % 7) * 0.35}s`;

  return (
    <button
      onClick={() => onOpen(character)}
      className="group flex w-[84px] shrink-0 flex-col items-center sm:w-[98px]"
    >
      <div className="relative grid h-[104px] w-full place-items-end justify-items-center sm:h-[122px]">
        {owned ? (
          <>
            <div
              className="pointer-events-none absolute bottom-1 h-12 w-16 rounded-full blur-xl"
              style={{ background: `radial-gradient(circle, ${meta.color}66, transparent 70%)` }}
            />
            <div className="vault-idle relative" style={{ animationDelay: delay, width: "86%", maxWidth: 92 }}>
              <CodyAvatar
                character={character}
                size="100%"
                mood="happy"
                aura={character.rarity === "mythic" || character.rarity === "legendary"}
              />
            </div>
          </>
        ) : (
          <div className="relative mb-2 grid h-[64px] w-[64px] place-items-center sm:h-[72px] sm:w-[72px]">
            <div
              className="absolute inset-0 rounded-full"
              style={{
                background: "radial-gradient(circle at 34% 28%, #232c42 0%, #0a0e18 52%, #02040a 100%)",
                boxShadow: "inset 0 0 22px rgba(0,0,0,0.95), 0 0 18px rgba(0,0,0,0.8)",
              }}
            />
            <div
              className="absolute inset-[-4px] rounded-full border opacity-40"
              style={{ borderColor: `${meta.color}33`, animation: "vaultRing 16s linear infinite" }}
            />
            <span
              className="vault-crack absolute inset-0 rounded-full"
              style={{
                background: `conic-gradient(from 0deg, transparent 0 70%, ${meta.color}00 74%, ${meta.color}cc 80%, ${meta.color}00 86% 100%)`,
                animationDelay: delay,
              }}
            />
            <Lock className="relative h-4 w-4 text-white/30" />
          </div>
        )}
      </div>

      <div
        className="relative h-[6px] w-full overflow-hidden rounded-[2px]"
        style={{
          background: "linear-gradient(180deg, rgba(214,228,255,0.4), rgba(96,116,168,0.22) 45%, rgba(2,5,12,0.85))",
          boxShadow: "inset 0 1px 0 rgba(255,255,255,0.45), 0 8px 16px -6px rgba(0,0,0,0.9)",
        }}
      >
        <span
          className="absolute inset-x-0 bottom-0 h-px"
          style={{ background: owned ? meta.color : "transparent", opacity: 0.65 }}
        />
      </div>

      <p className={`mt-1.5 w-full truncate text-center text-[11.5px] font-bold ${owned ? "text-white" : "text-white/30"}`}>
        {owned ? character.name : "???"}
      </p>
      <p
        className="text-[8.5px] font-bold uppercase tracking-[0.16em]"
        style={{ color: owned ? meta.color : "rgba(255,255,255,0.22)" }}
      >
        {owned ? meta.label : "Classified"}
      </p>
    </button>
  );
}