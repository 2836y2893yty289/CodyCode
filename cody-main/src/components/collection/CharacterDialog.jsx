import { useState } from "react";
import { Dialog, DialogContent, DialogTitle } from "@/components/ui/dialog";
import CodyAvatar from "@/components/cody/CodyAvatar";
import RarityBadge from "@/components/game/RarityBadge";
import { rarityMeta } from "@/content/rarities";
import { equipCharacter } from "@/lib/server-fns";
import { useGame } from "@/lib/GameContext";
import { Check, Sparkles } from "lucide-react";

export default function CharacterDialog({ character, owned, onClose }) {
  const { profile, setProfile } = useGame();
  const [busy, setBusy] = useState(false);
  const meta = rarityMeta(character?.rarity);
  const equipped = profile?.equipped_character_id === character?.id;

  async function equip() {
    if (busy) return;
    setBusy(true);
    try {
      const updated = await equipCharacter({ data: { characterId: character.id } });
      setProfile(updated);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Dialog open={!!character} onOpenChange={(open) => !open && onClose()}>
      <DialogContent className="max-w-sm overflow-hidden border-white/10 bg-[#080D1E] p-0 text-white">
        <DialogTitle className="sr-only">{character?.name}</DialogTitle>
        {character && (
          <div>
            <div
              className="relative flex h-52 items-end justify-center overflow-hidden"
              style={{ background: `radial-gradient(circle at 50% 30%, ${meta.color}44, #070B18 72%)` }}
            >
              <div className="absolute inset-0 opacity-60" style={{ background: `radial-gradient(circle at 50% 60%, ${meta.color}55, transparent 60%)` }} />
              <div style={{ filter: owned ? "none" : "brightness(0) opacity(0.5)" }}>
                <CodyAvatar character={character} size={190} mood={owned ? "proud" : "idle"} aura={owned} />
              </div>
            </div>

            <div className="p-5">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <h3 className="font-display text-xl font-bold">{owned ? character.name : "Undiscovered"}</h3>
                  <p className="text-[12px] font-semibold text-white/45">{owned ? character.trait : "Summon to reveal"}</p>
                </div>
                <RarityBadge rarity={character.rarity} />
              </div>

              <p className="mt-3 text-[13.5px] leading-relaxed text-white/60">
                {owned ? `“${character.line}”` : "This character is still hiding in the gate. Keep summoning to meet them."}
              </p>

              {owned ? (
                <button
                  onClick={equip}
                  disabled={busy || equipped}
                  className={`mt-5 inline-flex w-full items-center justify-center gap-2 rounded-2xl px-4 py-3 text-sm font-bold transition ${
                    equipped
                      ? "bg-white/10 text-white/50"
                      : "bg-gradient-to-r from-[#3B82F6] to-[#67E8F9] text-[#04101F] hover:-translate-y-0.5"
                  }`}
                >
                  {equipped ? <Check className="h-4 w-4" /> : <Sparkles className="h-4 w-4" />}
                  {equipped ? "Currently equipped" : "Equip as your Cody"}
                </button>
              ) : (
                <p className="mt-5 rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-center text-[12px] text-white/40">
                  Locked · {meta.label} tier
                </p>
              )}
            </div>
          </div>
        )}
      </DialogContent>
    </Dialog>
  );
}