import { Link } from "@tanstack/react-router";
import { ChevronRight, Flame, Sparkles, Zap } from "lucide-react";
import CodyAvatar from "@/components/cody/CodyAvatar";
import { characterById } from "@/content/characters";
import { levelProgress } from "@/lib/game";

function LevelRing({ level, pct, size = 96 }) {
  const r = (size - 12) / 2;
  const c = 2 * Math.PI * r;
  return (
    <div className="relative grid place-items-center" style={{ width: size, height: size }}>
      <svg width={size} height={size} className="-rotate-90">
        <circle cx={size / 2} cy={size / 2} r={r} stroke="rgba(255,255,255,0.12)" strokeWidth="6" fill="none" />
        <circle
          cx={size / 2}
          cy={size / 2}
          r={r}
          stroke="url(#ringGrad)"
          strokeWidth="6"
          strokeLinecap="round"
          fill="none"
          strokeDasharray={c}
          strokeDashoffset={c - (c * pct) / 100}
          style={{ transition: "stroke-dashoffset 900ms cubic-bezier(.2,.8,.2,1)" }}
        />
        <defs>
          <linearGradient id="ringGrad" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stopColor="#3B82F6" />
            <stop offset="60%" stopColor="#67E8F9" />
            <stop offset="100%" stopColor="#FB923C" />
          </linearGradient>
        </defs>
      </svg>
      <div className="absolute text-center">
        <p className="font-display text-[10px] font-semibold uppercase tracking-[0.2em] text-white/45">Level</p>
        <p className="font-display text-2xl font-bold leading-none text-white">{level}</p>
      </div>
    </div>
  );
}

export default function HomeHero({ profile, nextLesson }) {
  const progress = levelProgress(profile?.xp || 0);
  const hero = characterById(profile?.equipped_character_id || "cody");

  return (
    <section className="relative overflow-hidden rounded-[32px] border border-white/10 card-glow">
      <div className="absolute inset-0 bg-[radial-gradient(120%_120%_at_82%_8%,rgba(59,130,246,0.5),transparent_58%),radial-gradient(90%_90%_at_10%_100%,rgba(251,146,60,0.32),transparent_60%)]" />
      <div className="absolute -right-10 -top-16 h-64 w-64 rounded-full bg-[#67E8F9]/20 blur-3xl" />

      <div className="relative flex flex-col gap-6 p-6 sm:p-8 md:flex-row md:items-center md:justify-between">
        <div className="min-w-0">
          <div className="inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/10 px-3 py-1 text-[11px] font-semibold uppercase tracking-[0.18em] text-white/75">
            <Flame className="h-3.5 w-3.5 text-[#FF9A3C]" />
            {profile?.streak || 0}-day streak
          </div>

          <h1 className="mt-4 font-display text-[30px] font-bold leading-[1.08] text-white sm:text-[40px]">
            Welcome back,<br className="sm:hidden" /> <span className="text-shimmer">{profile?.display_name || "Explorer"}</span>
          </h1>
          <p className="mt-2 max-w-md text-[15px] leading-relaxed text-white/65">
            {nextLesson
              ? `Next up: ${nextLesson.title} in ${nextLesson.chapterTitle}. One lesson, real Python.`
              : "Your adventure is complete — every lesson mastered. Time to collect them all."}
          </p>

          <div className="mt-6 flex flex-wrap items-center gap-3">
            <Link
              to={nextLesson ? "/lesson/$lessonId" : "/adventure"}
              params={nextLesson ? { lessonId: nextLesson.id } : undefined}
              className="group inline-flex items-center gap-2 rounded-2xl bg-white px-5 py-3 text-sm font-bold text-[#160f38] shadow-[0_14px_34px_-12px_rgba(255,255,255,0.7)] transition hover:-translate-y-0.5"
            >
              <Zap className="h-4 w-4" />
              {nextLesson ? "Continue quest" : "Open adventure"}
              <ChevronRight className="h-4 w-4 transition group-hover:translate-x-0.5" />
            </Link>
            <Link
              to="/summon"
              className="inline-flex items-center gap-2 rounded-2xl border border-white/18 bg-white/8 px-5 py-3 text-sm font-bold text-white backdrop-blur transition hover:bg-white/14"
            >
              <Sparkles className="h-4 w-4 text-[#A5F3FC]" />
              Summon · {profile?.tickets ?? 0} tickets
            </Link>
          </div>

          <div className="mt-6 flex items-center gap-4">
            <div className="h-2 w-full max-w-[240px] overflow-hidden rounded-full bg-black/35">
              <div
                className="h-full rounded-full bg-gradient-to-r from-[#3B82F6] via-[#67E8F9] to-[#FB923C] transition-[width] duration-700"
                style={{ width: `${progress.pct}%` }}
              />
            </div>
            <span className="whitespace-nowrap text-[11px] font-semibold uppercase tracking-[0.14em] text-white/50">
              {progress.into} / {progress.need} XP
            </span>
          </div>
        </div>

        <div className="relative flex items-center justify-center gap-4 md:flex-col">
          <div className="absolute inset-0 rounded-full bg-[#3B82F6]/25 blur-3xl" />
          <CodyAvatar character={hero} mood="happy" size={168} aura float />
          <div className="relative">
            <LevelRing level={progress.level} pct={progress.pct} />
          </div>
        </div>
      </div>
    </section>
  );
}