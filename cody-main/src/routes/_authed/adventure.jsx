import { createFileRoute } from "@tanstack/react-router";
import ChapterSection from "@/components/adventure/ChapterSection";
import PageLoading from "@/components/game/PageLoading";
import { chapterProgress, nextLessonFor, TOTAL_LESSONS } from "@/content/lessons";
import { useGame } from "@/lib/GameContext";

export const Route = createFileRoute("/_authed/adventure")({
  head: () => ({ meta: [{ title: "Adventure — Cody" }] }),
  component: AdventurePage,
});

function AdventurePage() {
  const { profile, isLoading } = useGame();
  if (isLoading || !profile) return <PageLoading label="Rolling out the map" />;

  const completed = profile.completed_lessons || [];
  const chapters = chapterProgress(completed);
  const next = nextLessonFor(completed);
  const stars = profile.lesson_stars || {};
  const totalStars = Object.values(stars).reduce((a, b) => a + b, 0);
  const pct = Math.round((completed.length / TOTAL_LESSONS) * 100);

  return (
    <div className="space-y-6">
      <header>
        <div className="inline-flex items-center gap-2 rounded-full border border-white/12 bg-white/5 px-3 py-1 font-mono text-[10px] uppercase tracking-[0.2em] text-[#67E8F9]">
          &gt; adventure_mode
        </div>
        <h1 className="mt-3 font-display text-[28px] font-bold text-white sm:text-[34px]">The Python Trail</h1>
        <p className="mt-1.5 text-[14.5px] text-white/55">
          {completed.length} of {TOTAL_LESSONS} lessons · {totalStars} stars earned
        </p>
        <div className="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-white/10">
          <div
            className="h-full rounded-full transition-all duration-700"
            style={{ width: `${pct}%`, background: "linear-gradient(90deg,#3B82F6,#67E8F9)" }}
          />
        </div>
      </header>

      <div className="space-y-6">
        {chapters.map((chapter, i) => (
          <ChapterSection
            key={chapter.id}
            chapter={chapter}
            unlocked={chapter.finished > 0 || next?.chapterId === chapter.id}
            nextId={next?.id}
            stars={stars}
            completed={completed}
            isLast={i === chapters.length - 1}
          />
        ))}
      </div>
    </div>
  );
}