import { Link } from "@tanstack/react-router";
import { ArrowRight, Lock } from "lucide-react";
import CodyAvatar from "@/components/cody/CodyAvatar";
import WorldBackdrop from "@/components/cody/WorldBackdrop";
import { characterById, TOTAL_CHARACTERS } from "@/content/characters";
import { RARITY_LIST } from "@/content/rarities";

export function NextLessonCard({ lesson, completedCount }) {
  if (!lesson) {
    return (
      <div className="glass flex flex-col justify-between rounded-3xl p-6">
        <div>
          <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-white/40">Adventure</p>
          <h3 className="mt-2 font-display text-xl font-bold text-white">Every world conquered</h3>
          <p className="mt-2 text-sm text-white/60">Revisit any chapter to sharpen your skills.</p>
        </div>
        <Link to="/adventure" className="mt-5 inline-flex items-center gap-2 text-sm font-bold text-[#93C5FD]">
          Open the map <ArrowRight className="h-4 w-4" />
        </Link>
      </div>
    );
  }

  return (
    <WorldBackdrop world={lesson.world} className="rounded-3xl border border-white/10">
      <div className="flex flex-col justify-between gap-4 p-6">
        <div className="flex items-start justify-between gap-3">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-white/50">
              Chapter {lesson.chapterNumber} · {lesson.chapterTitle}
            </p>
            <h3 className="mt-2 font-display text-[22px] font-bold leading-tight text-white">{lesson.title}</h3>
            <p className="mt-1.5 max-w-xs text-sm leading-relaxed text-white/60">{lesson.summary}</p>
          </div>
          <span className="rounded-full border border-white/15 bg-black/30 px-2.5 py-1 text-[10px] font-bold uppercase tracking-[0.14em] text-white/70">
            {completedCount}/15
          </span>
        </div>

        <div className="rounded-2xl border border-white/10 bg-black/40 p-3 font-mono text-[11.5px] leading-relaxed text-[#9DFBE8]">
          {lesson.code.split("\n").slice(0, 3).map((line, i) => (
            <div key={i} className="whitespace-pre">
              <span className="mr-2 select-none text-white/25">{i + 1}</span>
              {line}
            </div>
          ))}
        </div>

        <Link
          to="/lesson/$lessonId"
          params={{ lessonId: lesson.id }}
          className="inline-flex w-fit items-center gap-2 rounded-2xl bg-white px-4 py-2.5 text-[13px] font-bold text-[#160f38] transition hover:-translate-y-0.5"
        >
          Start lesson <ArrowRight className="h-4 w-4" />
        </Link>
      </div>
    </WorldBackdrop>
  );
}

export function CollectionCard({ ownedIds = [] }) {
  const owned = new Set(ownedIds);
  const pct = Math.round((owned.size / TOTAL_CHARACTERS) * 100);

  return (
    <div className="glass relative overflow-hidden rounded-3xl p-6">
      <div className="absolute -right-12 -top-12 h-40 w-40 rounded-full bg-[#FB923C]/20 blur-3xl" />
      <div className="relative flex items-start justify-between">
        <div>
          <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-white/40">Cody Collection</p>
          <h3 className="mt-2 font-display text-xl font-bold text-white">
            {owned.size}
            <span className="text-white/30"> / {TOTAL_CHARACTERS}</span>
          </h3>
          <p className="mt-1 text-sm text-white/55">{pct}% discovered — no duplicates, ever.</p>
        </div>
        <div className="flex -space-x-3">
          {ownedIds.slice(-3).map((id) => (
            <div key={id} className="h-11 w-11 overflow-hidden rounded-2xl border border-white/15 bg-black/40">
              <CodyAvatar character={characterById(id)} size={44} float={false} />
            </div>
          ))}
          {ownedIds.length === 0 && (
            <div className="grid h-11 w-11 place-items-center rounded-2xl border border-dashed border-white/20 text-white/30">
              <Lock className="h-4 w-4" />
            </div>
          )}
        </div>
      </div>

      <div className="relative mt-5 space-y-2">
        {RARITY_LIST.map((r) => {
          const count = ownedIds.filter((id) => characterById(id).rarity === r.key).length;
          const total = { common: 12, special: 10, rare: 9, epic: 8, legendary: 7, mythic: 4 }[r.key];
          return (
            <div key={r.key} className="flex items-center gap-2">
              <span className="w-[70px] text-[10px] font-bold uppercase tracking-[0.12em]" style={{ color: r.color }}>
                {r.label}
              </span>
              <div className="h-1.5 flex-1 overflow-hidden rounded-full bg-white/8">
                <div className="h-full rounded-full" style={{ width: `${(count / total) * 100}%`, background: r.color }} />
              </div>
              <span className="w-8 text-right text-[10px] font-semibold tabular-nums text-white/45">
                {count}/{total}
              </span>
            </div>
          );
        })}
      </div>

      <Link to="/collection" className="relative mt-5 inline-flex items-center gap-2 text-sm font-bold text-[#93C5FD]">
        Open album <ArrowRight className="h-4 w-4" />
      </Link>
    </div>
  );
}