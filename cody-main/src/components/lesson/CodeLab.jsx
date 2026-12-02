import { useState } from "react";
import { Lightbulb, Play, CheckCircle2 } from "lucide-react";
import CodyAvatar from "@/components/cody/CodyAvatar";
import CodeEditor from "@/components/lesson/CodeEditor";
import { characterById } from "@/content/characters";
import { checkPython, runPython } from "@/lib/python";
import { playCorrect, playWrong } from "@/lib/sound";
import { useGame } from "@/lib/GameContext";
import useComboEngine from "@/hooks/useComboEngine";

export default function CodeLab({ challenge, onDone }) {
  const { profile } = useGame();
  const hero = characterById(profile?.equipped_character_id || "cody");
  const engine = useComboEngine();

  const [code, setCode] = useState(challenge.starter);
  const [output, setOutput] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState(null);
  const [attempts, setAttempts] = useState(0);
  const [hint, setHint] = useState(false);
  const [passed, setPassed] = useState(false);

  function run() {
    const res = runPython(code);
    setOutput(res.output);
    setError(res.error || "");
    setMessage(null);
  }

  function check() {
    const res = checkPython(code, challenge.expected);
    setOutput(res.output);
    setError(res.error || "");
    if (res.passed) {
      setPassed(true);
      playCorrect();
      engine.celebrate();
      setMessage({ ok: true, text: "That's it — the program does exactly what was asked." });
    } else {
      setAttempts((a) => a + 1);
      playWrong();
      setMessage({
        ok: false,
        text: res.error
          ? "Python hit an error — read the message, fix the line, and run again."
          : "The code runs, but the output isn't quite right yet. Compare it with the goal.",
      });
    }
  }

  function onKeyDown(e) {
    if (e.key === "Tab") {
      e.preventDefault();
      const el = e.target;
      const start = el.selectionStart;
      const next = `${code.slice(0, start)}    ${code.slice(el.selectionEnd)}`;
      setCode(next);
      requestAnimationFrame(() => {
        el.selectionStart = el.selectionEnd = start + 4;
      });
    }
  }

  return (
    <div className={`mx-auto w-full max-w-2xl space-y-4 ${engine.shake ? "arcade-shake" : ""}`}>
      <div className="glass rounded-3xl p-5 sm:p-6">
        <div className="flex items-start justify-between gap-3">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#67E8F9]">Code lab</p>
            <h2 className="mt-1.5 font-display text-[19px] font-bold leading-snug text-white">{challenge.task}</h2>
          </div>
          <div className="flex flex-col items-center gap-1.5">
            <div key={engine.flip} className={engine.flip ? "cody-flip" : ""}>
              <CodyAvatar character={hero} size={52} mood={engine.combo > 8 ? "excited" : "happy"} />
            </div>
            <span className="rounded-full border border-white/10 bg-white/5 px-2 py-0.5 text-[9px] font-bold uppercase tracking-[0.12em] text-white/45">
              Python 3
            </span>
          </div>
        </div>

        <CodeEditor
          code={code}
          onChange={(e) => {
            engine.type(e.target.value, code);
            setCode(e.target.value);
          }}
          onKeyDown={onKeyDown}
          onReset={() => {
            setCode(challenge.starter);
            setOutput("");
            setError("");
            setMessage(null);
            setPassed(false);
          }}
          energy={engine.energy}
          combo={engine.combo}
          flash={engine.flash}
          beams={engine.beams}
          burst={engine.burst}
        />

        <div className="mt-3 flex flex-wrap gap-2">
          <button
            onClick={run}
            className="inline-flex items-center gap-2 rounded-xl border border-white/12 bg-white/6 px-4 py-2.5 text-[13px] font-bold text-white transition hover:bg-white/12"
          >
            <Play className="h-3.5 w-3.5" /> Run code
          </button>
          <button
            onClick={check}
            disabled={passed}
            className={`inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-[13px] font-bold transition ${
              passed
                ? "bg-[#5BF0C8]/20 text-[#5BF0C8]"
                : "bg-gradient-to-r from-[#3B82F6] to-[#67E8F9] text-[#04101F] hover:-translate-y-0.5"
            }`}
          >
            <CheckCircle2 className="h-3.5 w-3.5" /> {passed ? "Solved" : "Check solution"}
          </button>
          <button
            onClick={() => setHint((h) => !h)}
            className="inline-flex items-center gap-2 rounded-xl border border-white/10 px-3.5 py-2.5 text-[13px] font-semibold text-white/55 transition hover:text-white"
          >
            <Lightbulb className="h-3.5 w-3.5" /> Hint
          </button>
        </div>

        {hint && (
          <p className="mt-3 rounded-2xl border border-[#FB923C]/25 bg-[#FB923C]/8 px-4 py-2.5 text-[12.5px] text-[#FFD2A8]">
            {challenge.hint}
          </p>
        )}

        <div className="relative mt-4 overflow-hidden rounded-2xl border border-white/10 bg-black/55">
          <div
            className="pointer-events-none absolute inset-0 opacity-[0.09]"
            style={{ backgroundImage: "repeating-linear-gradient(0deg, rgba(255,255,255,0.6) 0 1px, transparent 1px 3px)" }}
          />
          <div className="relative flex items-center justify-between border-b border-white/8 px-3 py-2">
            <span className="font-mono text-[10px] uppercase tracking-[0.16em] text-white/35">Output</span>
            <span className="font-mono text-[10px] text-white/25">expected: {challenge.expected.replace(/\n/g, " ⏎ ")}</span>
          </div>
          <pre className="relative min-h-[64px] whitespace-pre-wrap p-3.5 font-mono text-[12.5px] leading-relaxed text-white/80">
            {error ? <span className="text-[#FF8FA3]">{error}</span> : output || <span className="text-white/25">Run your code to see the output.</span>}
          </pre>
        </div>

        {message && (
          <div
            className={`mt-3 rounded-2xl border px-4 py-3 text-[13px] leading-relaxed ${
              message.ok ? "border-[#5BF0C8]/30 bg-[#5BF0C8]/8 text-[#B9FFE9]" : "border-[#FF6B8B]/25 bg-[#FF6B8B]/8 text-[#FFD3DB]"
            }`}
          >
            {message.text}
          </div>
        )}

        {passed && (
          <button
            onClick={() => onDone({ attempts })}
            className="mt-4 inline-flex w-full items-center justify-center gap-2 rounded-2xl bg-white px-4 py-3 text-[14px] font-bold text-[#0B1428] transition hover:-translate-y-0.5"
          >
            Finish lesson
          </button>
        )}
      </div>

      <p className="text-center text-[11.5px] text-white/30">
        This sandbox runs a safe Python subset — print, variables, conditions, loops, lists and functions.
      </p>
    </div>
  );
}