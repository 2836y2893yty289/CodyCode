import { useEffect, useRef, useState } from "react";
import { AnimatePresence, motion } from "framer-motion";
import confetti from "canvas-confetti";
import { ChevronRight, FastForward } from "lucide-react";
import CodyAvatar from "@/components/cody/CodyAvatar";
import RarityBadge from "@/components/game/RarityBadge";
import { rarityMeta } from "@/content/rarities";
import { playReveal } from "@/lib/sound";

/**
 * The character reveal: an escalating sequence whose length, light, particles and
 * sound all scale with the rarity that was pulled.
 */
export default function RevealSequence({ character, rarity, canSkip = false, onDone, onSkipFirst }) {
  const meta = rarityMeta(rarity);
  const cfg = meta.reveal;
  const [phase, setPhase] = useState("charge");
  const [colored, setColored] = useState(false);
  const [finished, setFinished] = useState(false);
  const timers = useRef([]);

  useEffect(() => {
    const revealAt = cfg.charge + cfg.burst;
    timers.current = [
      setTimeout(() => setPhase("burst"), cfg.charge),
      setTimeout(() => setPhase("reveal"), revealAt),
      setTimeout(() => setColored(true), revealAt + 320),
      setTimeout(() => setFinished(true), revealAt + cfg.hold + 320),
    ];
    return () => timers.current.forEach(clearTimeout);
  }, [cfg]);

  useEffect(() => {
    if (phase !== "reveal") return;
    playReveal(cfg.sound);
    if (rarity === "legendary" || rarity === "mythic") {
      confetti({
        particleCount: rarity === "mythic" ? 180 : 120,
        spread: rarity === "mythic" ? 110 : 85,
        startVelocity: 46,
        origin: { y: 0.58 },
        colors: rarity === "mythic"
          ? ["#FF4FA3", "#FFD75E", "#67E8F9", "#A78BFA", "#FFFFFF"]
          : ["#FFB33E", "#FFE8A3", "#FB923C", "#FFFFFF"],
      });
    }
  }, [phase, rarity, cfg.sound]);

  const skip = () => {
    timers.current.forEach(clearTimeout);
    setPhase("reveal");
    setColored(true);
    setFinished(true);
    onSkipFirst?.();
  };

  const sparks = Array.from({ length: cfg.particles }, (_, i) => {
    const angle = (i / cfg.particles) * Math.PI * 2;
    const distance = 120 + ((i * 37) % 160);
    return {
      dx: Math.cos(angle) * distance,
      dy: Math.sin(angle) * distance,
      delay: (i % 8) * 0.045,
      size: 2 + (i % 4),
    };
  });

  return (
    <div
      className="fixed inset-0 z-[70] flex flex-col items-center justify-center overflow-hidden"
      style={{
        backgroundColor: "#04060F",
        backgroundImage: `radial-gradient(circle at 50% 52%, ${meta.color}38 0%, rgba(5,6,15,0.97) 46%, #02030a 100%)`,
      }}
    >
      {/* ambient rings */}
      <div className="pointer-events-none absolute inset-0 grid place-items-center">
        {[0, 1, 2].map((i) => (
          <div
            key={i}
            className="reveal-ring absolute rounded-full border"
            style={{
              width: 280 + i * 90,
              height: 280 + i * 90,
              borderColor: `${meta.color}55`,
              animationDelay: `${i * 0.18}s`,
            }}
          />
        ))}
      </div>

      {(rarity === "legendary" || rarity === "mythic") && (
        <>
          <div
            className="reveal-rays pointer-events-none absolute h-[900px] w-[900px] opacity-25"
            style={{
              background: `conic-gradient(from 0deg, transparent 0deg, ${meta.color} 6deg, transparent 12deg, transparent 30deg, ${meta.color} 36deg, transparent 42deg)`,
              maskImage: "radial-gradient(circle, black 30%, transparent 70%)",
              WebkitMaskImage: "radial-gradient(circle, black 30%, transparent 70%)",
            }}
          />
          <div
            className="reveal-rays-reverse pointer-events-none absolute h-[700px] w-[700px] opacity-20"
            style={{
              background: `conic-gradient(from 90deg, transparent 0deg, #ffffff 4deg, transparent 9deg, transparent 40deg, ${meta.color} 45deg, transparent 52deg)`,
              maskImage: "radial-gradient(circle, black 24%, transparent 68%)",
              WebkitMaskImage: "radial-gradient(circle, black 24%, transparent 68%)",
            }}
          />
        </>
      )}

      {/* burst flash + sparks */}
      {phase === "burst" && <div className="reveal-flash pointer-events-none absolute inset-0 bg-white" />}
      {phase !== "charge" && (
        <div className="pointer-events-none absolute left-1/2 top-1/2">
          {sparks.map((s, i) => (
            <span
              key={i}
              className="reveal-spark absolute rounded-full"
              style={{
                width: s.size,
                height: s.size,
                background: meta.color,
                boxShadow: `0 0 10px ${meta.color}`,
                animationDelay: `${s.delay}s`,
                "--dx": `${s.dx}px`,
                "--dy": `${s.dy}px`,
              }}
            />
          ))}
        </div>
      )}

      {/* the character */}
      <motion.div
        initial={{ scale: phase === "charge" ? 0.7 : 1.06, opacity: 0 }}
        animate={{ scale: 1, opacity: 1 }}
        transition={{ type: "spring", stiffness: 120, damping: 16 }}
        className={`relative z-10 ${phase === "burst" && cfg.shake > 0.4 ? "animate-shake" : ""}`}
      >
        <div
          className="reveal-breath absolute inset-0 -z-10 rounded-full blur-3xl"
          style={{ background: `radial-gradient(circle, ${meta.color}88, transparent 68%)` }}
        />
        <div
          style={{
            filter: colored
              ? `drop-shadow(0 0 40px ${meta.color}aa)`
              : `brightness(0) drop-shadow(0 0 26px ${meta.color})`,
            transition: "filter 600ms ease-out",
          }}
        >
          <CodyAvatar character={character} mood={colored ? "excited" : "surprised"} size={220} aura={colored} />
        </div>
      </motion.div>

      {/* name plate */}
      <AnimatePresence>
        {colored && (
          <motion.div
            initial={{ opacity: 0, y: 24 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.12, duration: 0.5 }}
            className="relative z-10 mt-4 px-6 text-center"
          >
            <p className="text-[11px] font-semibold uppercase tracking-[0.34em] text-white/45">New discovery</p>
            <h2 className="mt-1 font-display text-[30px] font-bold leading-tight text-white sm:text-[38px]">
              {character.name}
            </h2>
            <div className="mt-2 flex items-center justify-center gap-2">
              <RarityBadge rarity={rarity} size="lg" />
              <span className="rounded-full border border-white/15 bg-white/5 px-3 py-1 text-[11px] font-semibold text-white/70">
                {character.trait}
              </span>
            </div>
            <p className="mx-auto mt-3 max-w-xs text-[13.5px] leading-relaxed text-white/60">“{character.line}”</p>

            <div className="mt-4 flex items-center justify-center gap-2">
              <div className="h-9 w-9">
                <CodyAvatar character={character} size={36} mood="excited" float={false} />
              </div>
              <p className="rounded-2xl border border-white/10 bg-white/5 px-3 py-1.5 text-[12px] text-white/75">
                {rarity === "mythic"
                  ? "No way. NO WAY. That actually happened!"
                  : rarity === "legendary"
                  ? "A Legendary! I knew today was special."
                  : rarity === "epic"
                  ? "That one's going straight into the album!"
                  : "Another friend for the collection!"}
              </p>
            </div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* controls */}
      <div className="absolute inset-x-0 bottom-0 z-20 flex flex-col items-center gap-3 p-6">
        {finished ? (
          <button
            onClick={onDone}
            className="inline-flex items-center gap-2 rounded-2xl bg-white px-6 py-3 text-sm font-bold text-[#0B1428] shadow-[0_16px_40px_-14px_rgba(255,255,255,0.8)] transition hover:-translate-y-0.5"
          >
            Add to collection <ChevronRight className="h-4 w-4" />
          </button>
        ) : (
          canSkip && (
            <button
              onClick={skip}
              className="inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/5 px-4 py-2 text-[12px] font-semibold text-white/60 backdrop-blur transition hover:text-white"
            >
              <FastForward className="h-3.5 w-3.5" /> Skip animation
            </button>
          )
        )}
      </div>
    </div>
  );
}