import { CHARACTERS } from "@/content/characters";
import { PITY, RARITY_LIST } from "@/content/rarities";

const TOTAL_BY_RARITY = CHARACTERS.reduce((acc, c) => {
  acc[c.rarity] = (acc[c.rarity] || 0) + 1;
  return acc;
}, {});

export default function OddsPanel({ profile }) {
  const owned = new Set(profile?.owned_character_ids || []);
  const epicLeft = Math.max(0, PITY.epic - (profile?.pulls_since_epic || 0));
  const legendLeft = Math.max(0, PITY.legendary - (profile?.pulls_since_legendary || 0));

  return (
    <div className="glass rounded-3xl p-6">
      <div className="flex items-baseline justify-between">
        <h3 className="font-display text-lg font-bold text-white">Real odds</h3>
        <span className="text-[11px] font-semibold uppercase tracking-[0.16em] text-white/35">Transparent</span>
      </div>

      <div className="mt-4 space-y-2.5">
        {RARITY_LIST.map((r) => {
          const ownedCount = CHARACTERS.filter((c) => c.rarity === r.key && owned.has(c.id)).length;
          return (
            <div key={r.key} className="flex items-center gap-3">
              <span className="w-[86px] text-[11px] font-bold uppercase tracking-[0.1em]" style={{ color: r.color }}>
                {r.label}
              </span>
              <div className="h-1.5 flex-1 overflow-hidden rounded-full bg-white/8">
                <div
                  className="h-full rounded-full"
                  style={{ width: `${Math.min(100, (r.odds / 50) * 100)}%`, background: r.color, opacity: 0.85 }}
                />
              </div>
              <span className="w-12 text-right text-[11px] font-semibold tabular-nums text-white/70">{r.odds}%</span>
              <span className="w-11 text-right text-[11px] tabular-nums text-white/35">
                {ownedCount}/{TOTAL_BY_RARITY[r.key]}
              </span>
            </div>
          );
        })}
      </div>

      <div className="mt-5 space-y-3 border-t border-white/8 pt-4">
        <div>
          <div className="flex items-center justify-between text-[11.5px] font-semibold text-white/60">
            <span>Epic or better guarantee</span>
            <span className="tabular-nums text-white/40">{epicLeft} pulls</span>
          </div>
          <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-white/8">
            <div
              className="h-full rounded-full bg-[#C86BFF]"
              style={{ width: `${((PITY.epic - epicLeft) / PITY.epic) * 100}%` }}
            />
          </div>
        </div>
        <div>
          <div className="flex items-center justify-between text-[11.5px] font-semibold text-white/60">
            <span>Legendary or better guarantee</span>
            <span className="tabular-nums text-white/40">{legendLeft} pulls</span>
          </div>
          <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-white/8">
            <div
              className="h-full rounded-full bg-[#FFB33E]"
              style={{ width: `${((PITY.legendary - legendLeft) / PITY.legendary) * 100}%` }}
            />
          </div>
        </div>
      </div>

      <p className="mt-4 text-[11.5px] leading-relaxed text-white/40">
        Odds are per pull and applied on the server. If a tier is fully collected, the pull lands on the nearest tier you
        are still missing — a duplicate is never awarded.
      </p>
    </div>
  );
}