import { useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { Sparkles } from "lucide-react";
import PageLoading from "@/components/game/PageLoading";
import OddsPanel from "@/components/summon/OddsPanel";
import RevealSequence from "@/components/summon/RevealSequence";
import SummonMachine from "@/components/summon/SummonMachine";
import { markRaritySeen, summonCharacter } from "@/lib/server-fns";
import { useGame } from "@/lib/GameContext";

export const Route = createFileRoute("/_authed/summon")({
  head: () => ({ meta: [{ title: "Summon — Cody" }] }),
  component: SummonPage,
});

function SummonPage() {
  const { profile, setProfile, isLoading } = useGame();
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState(null);
  const [notice, setNotice] = useState("");

  const seen = profile?.seen_rarities || [];

  async function pull() {
    if (busy || (profile?.tickets ?? 0) < 1) return;
    setBusy(true);
    setNotice("");
    try {
      const res = await summonCharacter();
      setProfile(res.profile);
      if (res.vaultComplete) {
        setNotice("Every character is already in your album — the gate refunded you with 150 coins.");
      } else {
        setResult(res);
      }
    } catch (err) {
      setNotice(err?.message || "The gate is busy. Try again in a moment.");
    } finally {
      setBusy(false);
    }
  }

  async function finishReveal() {
    const rarity = result?.tier;
    setResult(null);
    if (rarity && !seen.includes(rarity)) {
      const updated = await markRaritySeen({ data: { rarity } });
      setProfile(updated);
    }
  }

  if (isLoading || !profile) return <PageLoading label="Waking the gate" />;

  return (
    <div className="space-y-5">
      <header>
        <div className="inline-flex items-center gap-2 rounded-full border border-white/12 bg-white/5 px-3 py-1 text-[11px] font-semibold uppercase tracking-[0.18em] text-white/55">
          <Sparkles className="h-3.5 w-3.5 text-[#67E8F9]" /> Cody Collection
        </div>
        <h1 className="mt-3 font-display text-[28px] font-bold text-white sm:text-[34px]">Summon a character</h1>
        <p className="mt-1.5 max-w-xl text-[14.5px] leading-relaxed text-white/55">
          {profile.owned_character_ids.length} of 50 discovered. Six rarity tiers, real published odds, and a guarantee
          that protects a long streak of bad luck.
        </p>
      </header>

      {notice && (
        <div className="rounded-2xl border border-[#FB923C]/30 bg-[#FB923C]/10 px-4 py-3 text-[13px] font-medium text-[#FFD2A8]">
          {notice}
        </div>
      )}

      <div className="grid gap-5 lg:grid-cols-[1.15fr_1fr]">
        <SummonMachine tickets={profile.tickets} busy={busy} onPull={pull} />
        <OddsPanel profile={profile} />
      </div>

      {result && (
        <RevealSequence
          character={result.character}
          rarity={result.tier}
          canSkip={seen.includes(result.tier)}
          onDone={finishReveal}
          onSkipFirst={() => {}}
        />
      )}
    </div>
  );
}