import { useMemo, useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { motion } from "framer-motion";
import { Check, Coins, Gift, Target, Ticket } from "lucide-react";
import { toast } from "sonner";
import PageLoading from "@/components/game/PageLoading";
import { DAILY_QUESTS, WEEKLY_QUESTS, freshQuests } from "@/content/quests";
import { useGame } from "@/lib/GameContext";
import { claimQuest } from "@/lib/server-fns";

export const Route = createFileRoute("/_authed/quests")({
  head: () => ({ meta: [{ title: "Quests — Cody" }] }),
  component: QuestsPage,
});

function rewardLabel(r) {
  return [r.coins && `${r.coins} coins`, r.tickets && `${r.tickets} ticket`].filter(Boolean).join(" + ");
}

function QuestCard({ quest, value, claimed, busy, onClaim }) {
  const done = value >= quest.goal;
  const pct = Math.min(100, (Math.min(value, quest.goal) / quest.goal) * 100);
  const Icon = quest.reward.tickets ? Ticket : Coins;
  return (
    <motion.div
      layout
      className={`glass flex items-center gap-4 rounded-3xl p-4 transition ${done && !claimed ? "ring-1 ring-[#FFC24B]/60" : ""}`}
    >
      <div className="grid h-11 w-11 shrink-0 place-items-center rounded-2xl bg-white/8">
        {claimed ? <Check className="h-5 w-5 text-[#5BF0C8]" /> : <Icon className="h-5 w-5 text-[#FFC24B]" />}
      </div>
      <div className="min-w-0 flex-1">
        <p className="text-[14px] font-bold text-white">{quest.title}</p>
        <div className="mt-2 h-1.5 overflow-hidden rounded-full bg-white/10">
          <div
            className="h-full rounded-full bg-gradient-to-r from-[#3B82F6] to-[#67E8F9] transition-[width] duration-700"
            style={{ width: `${pct}%` }}
          />
        </div>
        <p className="mt-1.5 text-[11px] font-semibold text-white/45">
          {Math.min(value, quest.goal)} / {quest.goal} · reward {rewardLabel(quest.reward)}
        </p>
      </div>
      <button
        disabled={!done || claimed || busy}
        onClick={() => onClaim(quest.id)}
        className={`shrink-0 rounded-2xl px-4 py-2.5 text-[12.5px] font-bold transition ${
          claimed
            ? "bg-white/8 text-white/35"
            : done
              ? "bg-[#FFC24B] text-[#2a1a00] hover:brightness-110 active:scale-95"
              : "bg-white/8 text-white/35"
        }`}
      >
        {claimed ? "Claimed" : done ? "Claim" : "In progress"}
      </button>
    </motion.div>
  );
}

function QuestsPage() {
  const { profile, setProfile, isLoading } = useGame();
  const [busy, setBusy] = useState(null);
  const q = useMemo(() => freshQuests(profile?.quests), [profile?.quests]);

  if (isLoading || !profile) return <PageLoading label="Loading quests" />;

  async function claim(questId) {
    setBusy(questId);
    try {
      const res = await claimQuest({ data: { questId } });
      setProfile(res.profile);
      toast.success(`Reward claimed: ${rewardLabel(res.reward)}`);
    } catch (err) {
      toast.error(err?.message || "Could not claim this reward");
    } finally {
      setBusy(null);
    }
  }

  const section = (title, sub, quests, bucket) => (
    <section className="space-y-3">
      <div>
        <h2 className="font-display text-lg font-bold text-white">{title}</h2>
        <p className="text-[12px] text-white/45">{sub}</p>
      </div>
      {quests.map((quest) => (
        <QuestCard
          key={quest.id}
          quest={quest}
          value={bucket[quest.stat] || 0}
          claimed={bucket.claimed.includes(quest.id)}
          busy={busy === quest.id}
          onClaim={claim}
        />
      ))}
    </section>
  );

  return (
    <div className="space-y-8">
      <header className="flex items-center gap-3">
        <div className="grid h-12 w-12 place-items-center rounded-2xl bg-white/8">
          <Target className="h-6 w-6 text-[#93C5FD]" />
        </div>
        <div>
          <h1 className="font-display text-2xl font-bold text-white">Quests</h1>
          <p className="text-[13px] text-white/50">Learn, earn, collect. Missing a day never costs you anything.</p>
        </div>
      </header>
      {section("Today", "Resets every day", DAILY_QUESTS, q.d)}
      {section("This week", "Resets every Monday", WEEKLY_QUESTS, q.w)}
      <p className="flex items-center gap-2 text-[12px] text-white/35">
        <Gift className="h-4 w-4" /> More quests and events are coming.
      </p>
    </div>
  );
}
