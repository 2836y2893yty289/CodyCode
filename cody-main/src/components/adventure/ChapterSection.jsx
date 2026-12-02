import { Check, Code2, Flame, Leaf, Lock, Rocket, Snowflake, Zap } from "lucide-react";
import AdventurePath from "@/components/adventure/AdventurePath";
import WorldBackdrop from "@/components/cody/WorldBackdrop";

const WORLDS = {
  electric: { accent: "#67E8F9", Icon: Zap },
  fire: { accent: "#FB923C", Icon: Flame },
  ice: { accent: "#7DD3FC", Icon: Snowflake },
  nature: { accent: "#6FE39A", Icon: Leaf },
  space: { accent: "#C084FC", Icon: Rocket },
};

export default function ChapterSection({ chapter, unlocked, nextId, stars, completed, isLast }) {
  const theme = WORLDS[chapter.world] || { accent: "#67E8F9", Icon: Code2 };
  const { accent, Icon } = theme;
  const worldLabel = `world_${String(chapter.number).padStart(2, "0")}`;

  return (
    <WorldBackdrop world={chapter.world} className="overflow-hidden rounded-[28px] border border-white/10">
      <div className="p-5 sm:p-7">
        <div className="flex items-start justify-between gap-4">
          <div className="min-w-0">
            <p className="font-mono text-[10px] uppercase tracking-[0.2em]" style={{ color: `${accent}cc` }}>
              {worldLabel} · {chapter.complete ? "cleared" : unlocked ? "active" : "locked"}
            </p>
            <h2 className="mt-1.5 font-display text-[23px] font-bold leading-tight text-white sm:text-[27px]">
              {chapter.title}
            </h2>
            <p className="mt-1 text-[13px] text-white/55">{chapter.tagline}</p>
          </div>

          <div className="shrink-0 text-right">
            {unlocked ? (
              <p className="font-mono text-[15px] font-bold text-white">
                {chapter.finished}
                <span className="text-white/35">/{chapter.total}</span>
              </p>
            ) : (
              <span className="grid h-9 w-9 place-items-center rounded-full border border-white/12 bg-black/40">
                <Lock className="h-4 w-4 text-white/40" />
              </span>
            )}
          </div>
        </div>

        <div className="mt-3 flex gap-1.5">
          {chapter.lessons.map((lesson, i) => (
            <span
              key={lesson.id}
              className="h-1.5 flex-1 rounded-full transition-colors"
              style={{
                background: i < chapter.finished ? accent : "rgba(255,255,255,0.12)",
                boxShadow: i < chapter.finished ? `0 0 10px ${accent}66` : "none",
              }}
            />
          ))}
        </div>

        <div className={`mt-5 ${unlocked ? "" : "opacity-60 saturate-50"}`}>
          <AdventurePath
            lessons={chapter.lessons}
            completed={completed}
            nextId={nextId}
            stars={stars}
            accent={accent}
            Icon={Icon}
            seed={chapter.number}
          />
        </div>

        {chapter.complete && (
          <div
            className="mt-3 flex items-center justify-center gap-2 rounded-2xl border px-3 py-2.5 font-mono text-[10px] uppercase tracking-[0.16em]"
            style={{ borderColor: `${accent}44`, background: `${accent}12`, color: accent }}
          >
            <Check className="h-3.5 w-3.5" strokeWidth={3} />
            {isLast ? "python_mastery achieved" : "world_cleared · next world unlocked"}
          </div>
        )}
      </div>
    </WorldBackdrop>
  );
}