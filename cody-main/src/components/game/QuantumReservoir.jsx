import { useEffect, useState } from "react";

const clamp = (v, a, b) => Math.max(a, Math.min(b, v));

/** The liquid tilts with the device so the reservoir feels physical. */
function useTilt() {
  const [tilt, setTilt] = useState(0);
  useEffect(() => {
    const onOrient = (e) => setTilt(clamp((e.gamma || 0) * 0.35, -12, 12));
    window.addEventListener("deviceorientation", onOrient);
    return () => window.removeEventListener("deviceorientation", onOrient);
  }, []);
  return tilt;
}

const TONES = {
  cyan: { a: "#3B82F6", b: "#67E8F9", c: "#5BF0C8", glow: "rgba(103,232,249,0.5)" },
  inferno: { a: "#FB923C", b: "#F472B6", c: "#A855F7", glow: "rgba(244,114,182,0.55)" },
};

export default function QuantumReservoir({ pct = 0, label = "Reservoir", value = "", tone = "cyan", className = "" }) {
  const tilt = useTilt();
  const fill = clamp(pct, 0, 100);
  const palette = TONES[tone] || TONES.cyan;

  return (
    <div className={className}>
      <div className="flex items-end justify-between gap-3">
        <span className="text-[10px] font-bold uppercase tracking-[0.2em] text-white/45">{label}</span>
        <span className="font-mono text-[11px] font-semibold text-white/70">{value}</span>
      </div>

      <div className="relative mt-2 h-4 overflow-hidden rounded-full border border-white/12 bg-black/45 shadow-[inset_0_2px_6px_rgba(0,0,0,0.5)]">
        <div
          className="absolute inset-y-0 left-0 rounded-full transition-[width] duration-700 ease-out"
          style={{
            width: `${fill}%`,
            background: `linear-gradient(90deg, ${palette.a}, ${palette.b} 60%, ${palette.c})`,
            boxShadow: `0 0 18px ${palette.glow}`,
          }}
        >
          <div
            className="absolute inset-0 opacity-60"
            style={{
              backgroundImage:
                "linear-gradient(100deg, transparent 0 8px, rgba(255,255,255,0.55) 8px 11px, transparent 11px 22px)",
              backgroundSize: "22px 100%",
              animation: "liquidFlow 1.6s linear infinite",
              transform: `rotate(${tilt * 0.35}deg) scaleY(1.25)`,
            }}
          />
          {[0, 1, 2, 3].map((i) => (
            <span
              key={i}
              className="absolute rounded-full bg-white/70"
              style={{
                width: 3,
                height: 3,
                left: `${12 + i * 22}%`,
                bottom: 2,
                animation: `bubbleRise ${1.5 + i * 0.35}s ease-in-out infinite`,
                animationDelay: `${i * 0.32}s`,
              }}
            />
          ))}
        </div>
        <div className="pointer-events-none absolute inset-0 rounded-full ring-1 ring-inset ring-white/10" />
      </div>
    </div>
  );
}