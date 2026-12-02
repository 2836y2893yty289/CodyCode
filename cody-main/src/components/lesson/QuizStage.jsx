import { useState } from "react";
import { Check, X } from "lucide-react";
import { playCorrect, playWrong } from "@/lib/sound";

export default function QuizStage({ questions, onDone }) {
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState(null);
  const [wrong, setWrong] = useState(0);
  const q = questions[index];
  const answered = selected !== null;
  const correct = answered && selected === q.answer;

  function choose(i) {
    if (answered) return;
    setSelected(i);
    if (i === q.answer) {
      playCorrect();
    } else {
      playWrong();
      setWrong((w) => w + 1);
    }
  }

  function advance() {
    if (index + 1 < questions.length) {
      setIndex(index + 1);
      setSelected(null);
      return;
    }
    onDone(wrong);
  }

  return (
    <div className="mx-auto w-full max-w-2xl space-y-4">
      <div className="flex items-center gap-2">
        {questions.map((_, i) => (
          <div
            key={i}
            className="h-1.5 flex-1 overflow-hidden rounded-full bg-white/10"
            style={{ background: i < index ? "#5BF0C8" : i === index ? "rgba(103,232,249,0.5)" : undefined }}
          />
        ))}
      </div>

      <div className="glass rounded-3xl p-6">
        <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-white/40">
          Check {index + 1} of {questions.length}
        </p>
        <h2 className="mt-2 font-display text-[21px] font-bold leading-snug text-white">{q.prompt}</h2>

        {q.code && (
          <pre className="mt-3 overflow-x-auto rounded-2xl border border-white/8 bg-black/50 p-3.5 font-mono text-[12.5px] leading-relaxed text-[#9DFBE8]">
            {q.code}
          </pre>
        )}

        <div className="mt-4 space-y-2.5">
          {q.options.map((option, i) => {
            const isAnswer = answered && i === q.answer;
            const isWrongPick = answered && i === selected && i !== q.answer;
            return (
              <button
                key={option}
                onClick={() => choose(i)}
                disabled={answered}
                className={`flex w-full items-center justify-between gap-3 rounded-2xl border px-4 py-3 text-left text-[14px] font-semibold transition ${
                  isAnswer
                    ? "border-[#5BF0C8]/60 bg-[#5BF0C8]/12 text-white"
                    : isWrongPick
                    ? "border-[#FF6B8B]/50 bg-[#FF6B8B]/10 text-white/80"
                    : "border-white/10 bg-white/[0.03] text-white/75 hover:border-white/25 hover:bg-white/[0.07]"
                }`}
              >
                <span className="flex items-center gap-3">
                  <span className="grid h-6 w-6 place-items-center rounded-lg bg-white/8 text-[11px] font-bold text-white/50">
                    {String.fromCharCode(65 + i)}
                  </span>
                  <span className="font-mono text-[13px]">{option}</span>
                </span>
                {isAnswer && <Check className="h-4 w-4 text-[#5BF0C8]" />}
                {isWrongPick && <X className="h-4 w-4 text-[#FF6B8B]" />}
              </button>
            );
          })}
        </div>

        {answered && (
          <div
            className={`mt-4 rounded-2xl border px-4 py-3 ${
              correct ? "border-[#5BF0C8]/30 bg-[#5BF0C8]/8" : "border-[#FB923C]/30 bg-[#FB923C]/8"
            }`}
          >
            <p className="text-[12px] font-bold uppercase tracking-[0.14em]" style={{ color: correct ? "#5BF0C8" : "#FB923C" }}>
              {correct ? "Correct" : "Almost"}
            </p>
            <p className="mt-1 text-[13.5px] leading-relaxed text-white/70">{q.explain}</p>
            <button
              onClick={advance}
              className="mt-3 inline-flex items-center gap-2 rounded-xl bg-white px-4 py-2 text-[13px] font-bold text-[#0B1428] transition hover:-translate-y-0.5"
            >
              {index + 1 < questions.length ? "Next check" : "To the code lab"}
            </button>
          </div>
        )}
      </div>
    </div>
  );
}