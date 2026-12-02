import { createFileRoute, Link } from "@tanstack/react-router";
import { Sparkles } from "lucide-react";
import CodyAvatar from "@/components/cody/CodyAvatar";
import RarityBadge from "@/components/game/RarityBadge";
import HomeHero from "@/components/home/HomeHero";
import { CollectionCard, NextLessonCard } from "@/components/home/HomeCards";
import IgnitionRitual from "@/components/streak/IgnitionRitual";
import { characterById } from "@/content/characters";
import { nextLessonFor } from "@/content/lessons";
import { useGame } from "@/lib/GameContext";

export const Route = createFileRoute("/_authed/")({
  head: () => ({ meta: [{ title: "Cody — Code Quest" }] }),
  component: HomePage,
});

function HomePage() {
  const { profile } = useGame();
  const completed = profile?.completed_lessons || [];
  const next = nextLessonFor(completed);
  const owned = profile?.owned_character_ids || [];
  const latest = owned.slice(-4).reverse();

  return (
    <div className="space-y-5">
      <HomeHero profile={profile} nextLesson={next} />

      <IgnitionRitual />

      <div className="grid gap-5 md:grid-cols-2">
        <NextLessonCard lesson={next} completedCount={completed.length} />
        <CollectionCard ownedIds={owned} />
      </div>

      <section className="glass rounded-3xl p-6">
        <div className="flex items-center justify-between">
          <h2 className="font-display text-lg font-bold text-white">Recent discoveries</h2>
          <Link to="/collection" className="text-[12px] font-semibold text-white/50 transition hover:text-white">
            View album
          </Link>
        </div>

        <div className="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-4">
          {latest.map((id) => {
            const c = characterById(id);
            return (
              <Link
                key={id}
                to="/collection"
                className="group relative overflow-hidden rounded-2xl border border-white/10 bg-white/[0.04] p-3 text-center transition hover:border-white/25"
              >
                <div
                  className="pointer-events-none absolute inset-x-0 -top-10 h-24 opacity-60 blur-2xl transition group-hover:opacity-100"
                  style={{ background: `radial-gradient(circle, ${c.glow}55, transparent 70%)` }}
                />
                <div className="relative mx-auto w-full max-w-[92px]">
                  <CodyAvatar character={c} size="100%" mood="happy" />
                </div>
                <p className="relative mt-1 truncate text-[12px] font-bold text-white">{c.name}</p>
                <p className="relative text-[10px] font-semibold uppercase tracking-[0.12em]" style={{ color: c.glow }}>
                  {c.trait}
                </p>
              </Link>
            );
          })}
          {latest.length === 0 && (
            <div className="col-span-full rounded-2xl border border-dashed border-white/15 p-6 text-center">
              <Sparkles className="mx-auto h-5 w-5 text-white/30" />
              <p className="mt-2 text-sm text-white/50">No characters yet — your first summon is waiting.</p>
            </div>
          )}
        </div>
      </section>

      <section className="relative overflow-hidden rounded-3xl border border-white/10 bg-gradient-to-br from-[#1a1140] to-[#0b0722] p-6">
        <div className="absolute -bottom-16 right-0 h-52 w-52 rounded-full bg-[#5BF0C8]/15 blur-3xl" />
        <div className="relative flex items-start gap-4">
          <CodyAvatar character={characterById(profile?.equipped_character_id || "cody")} size={72} mood="excited" />
          <div>
            <div className="flex items-center gap-2">
              <p className="font-display text-sm font-bold text-white">Cody</p>
              <RarityBadge rarity={characterById(profile?.equipped_character_id || "cody").rarity} showStars={false} />
            </div>
            <p className="mt-1 text-[15px] leading-relaxed text-white/75">
              “{next ? next.concept : "You finished the whole quest. Try a legendary summon — the odds are real."}”
            </p>
          </div>
        </div>
      </section>
    </div>
  );
}