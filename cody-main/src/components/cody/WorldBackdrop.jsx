/**
 * A lesson world: a living backdrop made of light, colour and drifting particles.
 * Pure CSS so it stays smooth on low-end phones and needs no assets.
 */
export const WORLDS = {
  electric: {
    name: "Electric World",
    auraA: "rgba(124,92,255,0.55)",
    auraB: "rgba(64,196,255,0.42)",
    base: "#0a0724",
    particle: "#9FE8FF",
    shape: "spark",
    count: 22,
    bolt: true,
  },
  fire: {
    name: "Fire World",
    auraA: "rgba(255,94,58,0.55)",
    auraB: "rgba(255,64,120,0.4)",
    base: "#1a0610",
    particle: "#FFB27A",
    shape: "ember",
    count: 26,
  },
  ice: {
    name: "Ice World",
    auraA: "rgba(90,200,255,0.5)",
    auraB: "rgba(180,255,255,0.35)",
    base: "#04101f",
    particle: "#D6F7FF",
    shape: "snow",
    count: 30,
  },
  nature: {
    name: "Nature World",
    auraA: "rgba(80,220,140,0.45)",
    auraB: "rgba(220,255,140,0.28)",
    base: "#05150f",
    particle: "#9BFFB8",
    shape: "leaf",
    count: 22,
  },
  space: {
    name: "Space World",
    auraA: "rgba(150,90,255,0.5)",
    auraB: "rgba(255,110,220,0.32)",
    base: "#05030f",
    particle: "#FFFFFF",
    shape: "star",
    count: 34,
  },
  void: {
    name: "Cody's Lab",
    auraA: "rgba(124,92,255,0.45)",
    auraB: "rgba(255,79,163,0.28)",
    base: "#080518",
    particle: "#C9B8FF",
    shape: "star",
    count: 18,
  },
};

function Particles({ theme }) {
  const items = Array.from({ length: theme.count }, (_, i) => i);
  return (
    <div className="pointer-events-none absolute inset-0 overflow-hidden" aria-hidden="true">
      {items.map((i) => {
        const left = (i * 37) % 100;
        const size = 2 + ((i * 13) % 7);
        const delay = (i * 0.73) % 9;
        const duration = 9 + ((i * 3) % 9);
        const base = {
          left: `${left}%`,
          width: size,
          height: size,
          background: theme.particle,
          animationDelay: `-${delay}s`,
          animationDuration: `${duration}s`,
        };
        if (theme.shape === "ember") {
          return <span key={i} className="absolute bottom-0 rounded-full" style={{ ...base, animationName: "emberRise", animationIterationCount: "infinite", animationTimingFunction: "linear", filter: "blur(0.4px)" }} />;
        }
        if (theme.shape === "snow") {
          return <span key={i} className="absolute top-0 rounded-full" style={{ ...base, width: size + 1, height: size + 1, animationName: "snowFall", animationIterationCount: "infinite", animationTimingFunction: "linear" }} />;
        }
        if (theme.shape === "leaf") {
          return <span key={i} className="absolute top-0" style={{ ...base, width: size + 4, height: size + 2, borderRadius: "60% 20% 60% 20%", animationName: "leafDrift", animationIterationCount: "infinite", animationTimingFunction: "linear" }} />;
        }
        if (theme.shape === "spark") {
          return <span key={i} className="absolute rounded-full" style={{ ...base, top: `${(i * 29) % 100}%`, animationName: "starTwinkle", animationIterationCount: "infinite", animationTimingFunction: "ease-in-out" }} />;
        }
        return <span key={i} className="absolute rounded-full" style={{ ...base, top: `${(i * 23) % 100}%`, animationName: "starTwinkle", animationIterationCount: "infinite", animationTimingFunction: "ease-in-out" }} />;
      })}
    </div>
  );
}

export default function WorldBackdrop({ world = "void", children, className = "", showName = false }) {
  const theme = WORLDS[world] || WORLDS.void;
  return (
    <div
      className={`relative isolate overflow-hidden ${className}`}
      style={{ background: `radial-gradient(120% 90% at 50% 0%, ${theme.base} 0%, #05030f 78%)` }}
    >
      <div
        className="world-aura pointer-events-none absolute -left-24 top-[-10%] h-[420px] w-[420px] rounded-full blur-3xl"
        style={{ background: `radial-gradient(circle, ${theme.auraA}, transparent 68%)` }}
      />
      <div
        className="world-aura pointer-events-none absolute -right-28 bottom-[-20%] h-[460px] w-[460px] rounded-full blur-3xl"
        style={{ background: `radial-gradient(circle, ${theme.auraB}, transparent 70%)`, animationDelay: "-6s" }}
      />
      <Particles theme={theme} />
      {theme.bolt && (
        <div
          className="pointer-events-none absolute inset-0 opacity-40"
          style={{
            background: "linear-gradient(104deg, transparent 42%, rgba(190,230,255,0.55) 47%, transparent 49%)",
            animation: "boltFlash 7s ease-in-out infinite",
          }}
        />
      )}
      <div className="relative z-10">
        {showName && (
          <div className="mb-3 inline-flex items-center gap-2 rounded-full border border-white/12 bg-white/6 px-3 py-1 text-[11px] font-semibold uppercase tracking-[0.18em] text-white/70">
            {theme.name}
          </div>
        )}
        {children}
      </div>
    </div>
  );
}