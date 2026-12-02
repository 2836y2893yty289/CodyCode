import LessonNode from "@/components/adventure/LessonNode";

const STEP = 118;
const PATTERN = [50, 74, 30, 68, 28, 66, 34];
const GLYPHS = ["{ }", "def", "[ ]", "()", "print()", "==", "#", ":", "for", "if"];

function curve(nodes) {
  if (nodes.length === 0) return "";
  let d = `M ${nodes[0].x} ${nodes[0].y}`;
  for (let i = 1; i < nodes.length; i += 1) {
    const a = nodes[i - 1];
    const b = nodes[i];
    const mid = (a.y + b.y) / 2;
    d += ` C ${a.x} ${mid}, ${b.x} ${mid}, ${b.x} ${b.y}`;
  }
  return d;
}

export default function AdventurePath({ lessons, completed, nextId, stars, accent, Icon, seed = 0 }) {
  const mirror = seed % 2 === 1;
  const nodes = lessons.map((lesson, i) => ({
    lesson,
    x: mirror ? 100 - PATTERN[i % PATTERN.length] : PATTERN[i % PATTERN.length],
    y: 52 + i * STEP,
  }));
  const height = (lessons.length - 1) * STEP + 96;

  const nextIndex = nodes.findIndex((n) => n.lesson.id === nextId);
  const allDone = lessons.every((l) => completed.includes(l.id));
  const traveledEnd = nextIndex >= 0 ? nextIndex : allDone ? nodes.length - 1 : -1;
  const traveled = traveledEnd >= 0 ? curve(nodes.slice(0, traveledEnd + 1)) : "";

  const stateOf = (lesson) => {
    if (completed.includes(lesson.id)) return "done";
    if (lesson.id === nextId) return "current";
    return "locked";
  };

  return (
    <div className="relative mx-auto w-full max-w-md" style={{ height }}>
      {GLYPHS.slice(seed % 5, (seed % 5) + 4).map((glyph, i) => (
        <span
          key={glyph}
          className="adventure-glyph pointer-events-none absolute select-none font-mono text-[13px] text-white/25"
          style={{
            left: `${[8, 84, 14, 78][i]}%`,
            top: 30 + i * (height / 4.4),
            animationDelay: `${i * 0.9}s`,
          }}
        >
          {glyph}
        </span>
      ))}

      <svg
        className="pointer-events-none absolute inset-0 h-full w-full"
        viewBox={`0 0 100 ${height}`}
        preserveAspectRatio="none"
        fill="none"
        aria-hidden="true"
      >
        <path
          d={curve(nodes)}
          stroke="rgba(255,255,255,0.14)"
          strokeWidth="5"
          strokeLinecap="round"
          vectorEffect="non-scaling-stroke"
        />
        <path
          d={traveled}
          stroke={accent}
          strokeWidth="5"
          strokeLinecap="round"
          vectorEffect="non-scaling-stroke"
          opacity="0.85"
          style={{ filter: `drop-shadow(0 0 6px ${accent})` }}
        />
      </svg>

      {nodes.map((node, i) => (
        <LessonNode
          key={node.lesson.id}
          lesson={node.lesson}
          index={i}
          x={node.x}
          y={node.y}
          state={stateOf(node.lesson)}
          stars={stars[node.lesson.id] || 0}
          accent={accent}
          Icon={Icon}
        />
      ))}
    </div>
  );
}