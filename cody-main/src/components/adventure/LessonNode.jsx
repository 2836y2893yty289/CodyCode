import { Link } from "@tanstack/react-router";
import { Check, Lock, Star } from "lucide-react";

export default function LessonNode({ lesson, index, x, y, state, stars = 0, accent, Icon }) {
  const current = state === "current";
  const done = state === "done";
  const locked = state === "locked";
  const size = current ? 76 : 62;

  const circle = (
    <div className="relative grid place-items-center">
      {current && (
        <span
          className="node-pulse pointer-events-none absolute -inset-3 rounded-full"
          style={{ background: `radial-gradient(circle, ${accent}77, transparent 68%)` }}
        />
      )}

      <div
        className="relative grid place-items-center rounded-full transition-transform duration-200 group-hover:scale-[1.06]"
        style={{
          width: size,
          height: size,
          background: done
            ? `linear-gradient(160deg, ${accent}, ${accent}88)`
            : `linear-gradient(160deg, rgba(18,26,46,0.96), rgba(6,9,20,0.98))`,
          border: `2px solid ${done ? "rgba(255,255,255,0.55)" : current ? accent : "rgba(255,255,255,0.12)"}`,
          boxShadow: done
            ? `0 12px 26px -12px ${accent}cc, inset 0 1px 0 rgba(255,255,255,0.45)`
            : current
              ? `0 0 0 6px ${accent}1f, 0 18px 34px -14px ${accent}`
              : "inset 0 2px 8px rgba(0,0,0,0.65)",
        }}
      >
        <span
          className="font-mono text-[19px] font-bold leading-none"
          style={{ color: done ? "#04101f" : locked ? "rgba(255,255,255,0.3)" : "#ffffff" }}
        >
          {index + 1}
        </span>

        {Icon && (
          <span
            className="absolute -bottom-1.5 -right-1.5 grid h-6 w-6 place-items-center rounded-full border border-white/15 bg-[#080d1a]"
            style={{ boxShadow: `0 0 12px ${accent}44` }}
          >
            <Icon className="h-3 w-3" style={{ color: locked ? "rgba(255,255,255,0.35)" : accent }} />
          </span>
        )}

        {(done || locked) && (
          <span
            className="absolute -top-1.5 -right-1.5 grid h-5 w-5 place-items-center rounded-full border bg-[#080d1a]"
            style={{ borderColor: done ? accent : "rgba(255,255,255,0.15)" }}
          >
            {done ? (
              <Check className="h-3 w-3" style={{ color: accent }} strokeWidth={3} />
            ) : (
              <Lock className="h-2.5 w-2.5 text-white/40" />
            )}
          </span>
        )}
      </div>

      {done && stars > 0 && (
        <div className="absolute -bottom-4 left-1/2 flex -translate-x-1/2 gap-0.5">
          {[0, 1, 2].map((s) => (
            <Star
              key={s}
              className="h-2.5 w-2.5"
              style={{ color: stars > s ? "#FFC24B" : "rgba(255,255,255,0.18)" }}
              fill={stars > s ? "#FFC24B" : "none"}
              strokeWidth={2}
            />
          ))}
        </div>
      )}

      {current && (
        <div
          className="absolute -bottom-7 left-1/2 -translate-x-1/2 whitespace-nowrap rounded-full px-2.5 py-1 font-mono text-[9.5px] font-bold uppercase tracking-[0.14em]"
          style={{ background: `${accent}1f`, border: `1px solid ${accent}55`, color: accent }}
        >
          &gt; start_lesson
        </div>
      )}
    </div>
  );

  const wrapper = "group absolute z-10";
  const style = { left: `${x}%`, top: y, transform: "translate(-50%, -50%)" };

  if (locked) {
    return (
      <div className={`${wrapper} cursor-not-allowed opacity-70`} style={style} aria-label={`${lesson.title} — locked`}>
        {circle}
      </div>
    );
  }

  return (
    <Link
      to="/lesson/$lessonId"
      params={{ lessonId: lesson.id }}
      className={wrapper}
      style={style}
      aria-label={lesson.title}
    >
      {circle}
    </Link>
  );
}