import { useRef, useState } from "react";
import { Check, Flame, Sparkles } from "lucide-react";
import InfernoFlame from "@/components/streak/InfernoFlame";
import { flameTier, nextFlameTier } from "@/content/streak";
import { igniteStreak } from "@/lib/server-fns";
import { useGame } from "@/lib/GameContext";
import { playCorrect } from "@/lib/sound";

export default function IgnitionRitual() {
  const { profile, setProfile, canIgnite } = useGame();
  const [drag, setDrag] = useState(0);
  const [busy, setBusy] = useState(false);
  const [rewards, setRewards] = useState(null);
  const trackRef = useRef(null);
  const startX = useRef(0);
  const dragging = useRef(false);

  if (!profile) return null;

  const streak = profile.streak || 0;
  const tier = flameTier(streak);
  const next = nextFlameTier(streak);

  async function ignite() {
    if (busy || !canIgnite) return;
    setBusy(true);
    try {
      const res = await igniteStreak();
      setProfile(res.profile);
      setRewards(res.rewards);
      playCorrect();
      setTimeout(() => setRewards(null), 3200);
    } finally {
      setBusy(false);
      setDrag(0);
    }
  }

  function travel() {
    const w = trackRef.current?.clientWidth || 260;
    return Math.max(80, w - 56);
  }

  function onPointerDown(e) {
    if (!canIgnite || busy) return;
    dragging.current = true;
    startX.current = e.clientX;
    e.currentTarget.setPointerCapture?.(e.pointerId);
  }

  function onPointerMove(e) {
    if (!dragging.current) return;
    const pct = Math.max(0, Math.min(1, (e.clientX - startX.current) / travel()));
    setDrag(pct);
    if (pct >= 0.9) {
      dragging.current = false;
      ignite();
    }
  }

  function onPointerUp() {
    if (!dragging.current) return;
    dragging.current = false;
    if (drag > 0.55) ignite();
    else setDrag(0);
  }

  return (
    <section className="relative overflow-hidden rounded-[28px] border border-white/10 glass-deep">
      <div
        className="pointer-events-none absolute -left-10 -top-16 h-56 w-56 rounded-full blur-3xl"
        style={{ background: `radial-gradient(circle, ${tier.glow}, transparent 70%)` }}
      />
      <div className="relative flex flex-col gap-5 p-5 sm:flex-row sm:items-center sm:gap-7 sm:p-6">
        <div className="flex items-center gap-3">
          <InfernoFlame streak={streak} size={88} />
          <div>
            <p className="text-[10px] font-bold uppercase tracking-[0.22em] text-white/45">Inferno streak</p>
            <p className="font-display text-[32px] font-bold leading-none text-white">
              {streak}
              <span className="ml-1.5 text-[12px] font-semibold text-white/45">days</span>
            </p>
            <p className="mt-1 text-[12px] font-bold" style={{ color: tier.mid }}>
              {tier.label}
            </p>
          </div>
        </div>

        <div className="min-w-0 flex-1">
          {canIgnite ? (
            <>
              <p className="text-[13px] text-white/65">Swipe the core to ignite today's streak.</p>
              <div
                ref={trackRef}
                role="button"
                tabIndex={0}
                aria-label="Swipe to ignite today's streak"
                onPointerDown={onPointerDown}
                onPointerMove={onPointerMove}
                onPointerUp={onPointerUp}
                onPointerCancel={onPointerUp}
                onKeyDown={(e) => {
                  if (e.key === "Enter" || e.key === " ") ignite();
                }}
                className="relative mt-3 h-14 touch-none select-none overflow-hidden rounded-full border border-white/12 bg-black/45 outline-none focus-visible:ring-2 focus-visible:ring-[#67E8F9]/60"
              >
                <div
                  className="absolute inset-y-0 left-0 rounded-full opacity-60"
                  style={{ width: `${Math.max(12, drag * 100)}%`, background: `linear-gradient(90deg, ${tier.edge}, ${tier.mid})` }}
                />
                <span className="pointer-events-none absolute inset-0 grid place-items-center text-[10.5px] font-bold uppercase tracking-[0.22em] text-white/45">
                  {busy ? "igniting…" : "swipe to ignite"}
                </span>
                <div
                  className="absolute top-1.5 grid h-11 w-11 place-items-center rounded-full"
                  style={{
                    left: `calc(${(drag * 100).toFixed(1)}% - ${(drag * 50).toFixed(1)}px + 6px)`,
                    background: `linear-gradient(160deg, ${tier.core}, ${tier.mid})`,
                    boxShadow: `0 0 26px ${tier.glow}`,
                    transition: dragging.current ? "none" : "left 240ms ease",
                  }}
                >
                  <Flame className="h-5 w-5" style={{ color: tier.edge }} />
                </div>
              </div>
            </>
          ) : (
            <>
              <div className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 px-4 py-3">
                <Check className="h-4 w-4 text-[#5BF0C8]" />
                <p className="text-[12.5px] font-semibold text-white/70">Ignited today — the flame holds until tomorrow.</p>
              </div>
              {next && (
                <p className="mt-2 text-[11.5px] text-white/40">
                  {next.min - streak} more day{next.min - streak === 1 ? "" : "s"} to reach {next.label}
                </p>
              )}
            </>
          )}
        </div>
      </div>

      {rewards && (
        <div className="animate-pop absolute right-4 top-4 inline-flex items-center gap-1.5 rounded-2xl border border-[#67E8F9]/30 bg-[#0B1428]/95 px-3 py-2 text-[11.5px] font-bold text-[#A5F3FC]">
          <Sparkles className="h-3.5 w-3.5" /> +{rewards.tickets} ticket{rewards.tickets === 1 ? "" : "s"} · hearts refilled
        </div>
      )}
    </section>
  );
}