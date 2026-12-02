import { RotateCcw, Zap } from "lucide-react";
import EnergyFX from "@/components/lesson/EnergyFX";

export default function CodeEditor({ code, onChange, onKeyDown, onReset, energy, combo, flash, beams, burst }) {
  const heat = Math.min(1, energy / 100);

  return (
    <div
      className="mt-4 overflow-hidden rounded-2xl border transition-all duration-300"
      style={{
        borderColor: `rgba(103,232,249,${0.12 + heat * 0.55})`,
        background: "#05080f",
        boxShadow: heat > 0.3 ? `0 0 40px -14px rgba(103,232,249,${0.35 + heat * 0.45})` : "none",
      }}
    >
      <div className="flex items-center justify-between border-b border-white/8 px-3 py-2">
        <span className="font-mono text-[11px] text-white/35">main.py</span>
        <div className="flex items-center gap-3">
          {combo > 3 && (
            <span className="inline-flex items-center gap-1 font-mono text-[10px] font-bold uppercase tracking-[0.14em] text-[#67E8F9]">
              <Zap className="h-3 w-3" /> combo ×{combo}
            </span>
          )}
          <button
            onClick={onReset}
            className="inline-flex items-center gap-1 text-[11px] font-semibold text-white/40 transition hover:text-white"
          >
            <RotateCcw className="h-3 w-3" /> Reset
          </button>
        </div>
      </div>

      <div className="relative">
        <EnergyFX beams={beams} flash={flash} burst={burst} />
        <textarea
          value={code}
          onChange={onChange}
          onKeyDown={onKeyDown}
          spellCheck={false}
          rows={7}
          className="relative w-full resize-y bg-transparent p-3.5 font-mono text-[13px] leading-relaxed text-[#C8F7FF] caret-[#67E8F9] outline-none placeholder:text-white/20"
          placeholder="# Write your Python here"
        />
      </div>
    </div>
  );
}