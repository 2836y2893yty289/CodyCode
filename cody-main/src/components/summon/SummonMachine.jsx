import { Ticket } from "lucide-react";
import CodyAvatar from "@/components/cody/CodyAvatar";
import { characterById } from "@/content/characters";

export default function SummonMachine({ tickets = 0, busy = false, onPull }) {
  const disabled = busy || tickets < 1;

  return (
    <div className="relative overflow-hidden rounded-[32px] border border-white/10 bg-[#080D1E] p-6 sm:p-8">
      <div className="absolute inset-0 bg-[radial-gradient(90%_80%_at_50%_0%,rgba(59,130,246,0.32),transparent_60%),radial-gradient(70%_70%_at_50%_100%,rgba(251,146,60,0.18),transparent_65%)]" />
      <div className="relative flex flex-col items-center">
        <div className="relative grid h-[260px] w-[260px] place-items-center">
          {/* portal rings */}
          <div className="absolute inset-0 rounded-full border border-[#67E8F9]/25" />
          <div
            className="absolute inset-4 rounded-full border border-dashed border-[#67E8F9]/35"
            style={{ animation: "rotateSlow 26s linear infinite" }}
          />
          <div
            className="absolute inset-10 rounded-full border border-[#3B82F6]/45"
            style={{ animation: "rotateReverse 18s linear infinite" }}
          />
          <div className="absolute inset-0 rounded-full bg-[#3B82F6]/20 blur-3xl" />
          <div
            className="absolute inset-0 rounded-full opacity-70"
            style={{
              background: "conic-gradient(from 0deg, transparent 0deg, rgba(103,232,249,0.55) 18deg, transparent 40deg, transparent 200deg, rgba(251,146,60,0.45) 220deg, transparent 250deg)",
              maskImage: "radial-gradient(circle, transparent 52%, black 56%, black 66%, transparent 72%)",
              WebkitMaskImage: "radial-gradient(circle, transparent 52%, black 56%, black 66%, transparent 72%)",
              animation: "rotateSlow 14s linear infinite",
            }}
          />
          <div className={busy ? "animate-shake" : ""}>
            <CodyAvatar character={characterById("cosmic")} size={140} mood={busy ? "surprised" : "excited"} aura />
          </div>
        </div>

        <h2 className="mt-2 font-display text-2xl font-bold text-white">The Cody Gate</h2>
        <p className="mt-1 max-w-xs text-center text-[13px] leading-relaxed text-white/55">
          One ticket opens the gate. Every pull is a character you do not own yet — never a duplicate.
        </p>

        <button
          onClick={onPull}
          disabled={disabled}
          className={`mt-5 inline-flex items-center gap-2 rounded-2xl px-6 py-3.5 text-sm font-bold transition ${
            disabled
              ? "cursor-not-allowed bg-white/10 text-white/40"
              : "bg-gradient-to-r from-[#3B82F6] to-[#67E8F9] text-[#04101F] shadow-[0_18px_44px_-16px_rgba(103,232,249,0.85)] hover:-translate-y-0.5"
          }`}
        >
          <Ticket className="h-4 w-4" />
          {busy ? "Opening the gate…" : `Summon character · ${tickets} left`}
        </button>

        {tickets < 1 && !busy && (
          <p className="mt-3 text-[12px] font-medium text-[#FB923C]">No tickets — complete a lesson or come back tomorrow.</p>
        )}
      </div>
    </div>
  );
}