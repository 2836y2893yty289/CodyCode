import { useState } from "react";
import { createFileRoute, Link, useNavigate } from "@tanstack/react-router";
import confetti from "canvas-confetti";
import { ArrowLeft, Heart, Play } from "lucide-react";
import WorldBackdrop from "@/components/cody/WorldBackdrop";
import PageLoading from "@/components/game/PageLoading";
import CodeLab from "@/components/lesson/CodeLab";
import LessonComplete from "@/components/lesson/LessonComplete";
import QuizStage from "@/components/lesson/QuizStage";
import QuantumReservoir from "@/components/game/QuantumReservoir";
import { lessonById } from "@/content/lessons";
import { completeLesson, startLesson } from "@/lib/server-fns";
import { levelProgress } from "@/lib/game";
import { useGame } from "@/lib/GameContext";

export const Route = createFileRoute("/_authed/lesson/$lessonId")({
  head: () => ({ meta: [{ title: "Lesson — Cody" }] }),
  component: LessonPage,
});

function LessonPage() {
  const { lessonId } = Route.useParams();
  const lesson = lessonById(lessonId);
  const { profile, setProfile, isLoading } = useGame();
  const navigate = useNavigate();

  const [stage, setStage] = useState("intro");
  const [wrong, setWrong] = useState(0);
  const [starting, setStarting] = useState(false);
  const [noHearts, setNoHearts] = useState(false);
  const [errorMsg, setErrorMsg] = useState("");
  const [result, setResult] = useState(null);

  if (!lesson) {
    return (
      <div className="glass rounded-3xl p-8 text-center">
        <h1 className="font-display text-xl font-bold text-white">That lesson isn't on the map</h1>
        <Link to="/adventure" className="mt-4 inline-block rounded-xl bg-white px-4 py-2 text-sm font-bold text-[#0B1428]">
          Back to the trail
        </Link>
      </div>
    );
  }

  if (isLoading || !profile) return <PageLoading label="Opening the world" />;

  const progress = levelProgress(profile.xp || 0);

  async function begin() {
    if (starting) return;
    setStarting(true);
    setErrorMsg("");
    try {
      const res = await startLesson({ data: { lessonId } });
      setProfile(res.profile);
      if (!res.ok) {
        setNoHearts(true);
        return;
      }
      setStage("quiz");
    } catch (err) {
      setErrorMsg(err?.message || "Could not start this lesson right now.");
    } finally {
      setStarting(false);
    }
  }

  async function finish(codeAttempts) {
    const stars = Math.max(1, 3 - Math.min(2, wrong + codeAttempts));
    try {
      const res = await completeLesson({ data: { lessonId, stars } });
      setProfile(res.profile);
      setResult(res);
      setStage("complete");
      if (stars >= 2) {
        confetti({ particleCount: 90, spread: 80, origin: { y: 0.6 }, colors: ["#67E8F9", "#3B82F6", "#FB923C", "#FFFFFF"] });
      }
    } catch (err) {
      setErrorMsg(err?.message || "Could not save this lesson. Try again.");
    }
  }

  return (
    <WorldBackdrop world={lesson.world} className="min-h-[calc(100vh-8rem)] rounded-[32px] border border-white/10">
      <div className="p-5 sm:p-7">
        <div className="mb-4 flex items-center justify-between gap-3">
          <Link
            to="/adventure"
            className="inline-flex items-center gap-1.5 rounded-full border border-white/12 bg-black/30 px-3 py-1.5 text-[11.5px] font-semibold text-white/60 backdrop-blur transition hover:text-white"
          >
            <ArrowLeft className="h-3.5 w-3.5" /> Trail
          </Link>
          <div className="flex items-center gap-2 rounded-full border border-white/12 bg-black/30 px-3 py-1.5 backdrop-blur">
            <Heart className="h-3.5 w-3.5 text-[#FF6B8B]" fill="#FF6B8B" />
            <span className="text-[12px] font-bold text-white/80">{profile.hearts}</span>
          </div>
        </div>

        <p className="text-center text-[11px] font-semibold uppercase tracking-[0.24em] text-white/45">
          Chapter {lesson.chapterNumber} · {lesson.chapterTitle}
        </p>
        <h1 className="mt-1.5 text-center font-display text-[26px] font-bold text-white sm:text-[32px]">{lesson.title}</h1>

        <div className="mx-auto mt-5 w-full max-w-2xl">
          <QuantumReservoir
            pct={progress.pct}
            label={`Level ${progress.level} reservoir`}
            value={`${progress.into} / ${progress.need} XP`}
          />
        </div>

        <div className="mt-6">
          {stage === "intro" && (
            <div className="mx-auto w-full max-w-2xl">
              <div className="glass rounded-3xl p-6">
                <p className="text-[13.5px] leading-relaxed text-white/70">{lesson.concept}</p>
                <pre className="mt-4 overflow-x-auto rounded-2xl border border-white/8 bg-black/50 p-4 font-mono text-[12.5px] leading-relaxed text-[#9DFBE8]">
                  {lesson.code}
                </pre>
                <div className="mt-4 flex items-center justify-between rounded-2xl border border-white/8 bg-black/25 px-4 py-2.5">
                  <span className="font-mono text-[10px] uppercase tracking-[0.16em] text-white/35">Output</span>
                  <span className="font-mono text-[12px] text-white/70">{lesson.output.replace(/\n/g, " ⏎ ")}</span>
                </div>

                {noHearts ? (
                  <div className="mt-5 rounded-2xl border border-[#FF6B8B]/30 bg-[#FF6B8B]/10 px-4 py-3">
                    <p className="text-[13px] font-semibold text-[#FFD3DB]">
                      You're out of hearts. They refill every day — or refill one now for 40 coins.
                    </p>
                    <Link to="/profile" className="mt-2 inline-block text-[12.5px] font-bold text-white underline">
                      Open Cody's profile
                    </Link>
                  </div>
                ) : (
                  <button
                    onClick={begin}
                    disabled={starting}
                    className="mt-5 inline-flex w-full items-center justify-center gap-2 rounded-2xl bg-white px-4 py-3.5 text-[14px] font-bold text-[#0B1428] transition hover:-translate-y-0.5 disabled:opacity-60"
                  >
                    <Play className="h-4 w-4" /> {starting ? "Opening…" : "Start lesson · 1 heart"}
                  </button>
                )}

                {errorMsg && <p className="mt-3 text-[12.5px] font-medium text-[#FF8FA3]">{errorMsg}</p>}
              </div>
            </div>
          )}

          {stage === "quiz" && (
            <QuizStage
              questions={lesson.questions}
              onDone={(wrongCount) => {
                setWrong(wrongCount);
                setStage("code");
              }}
            />
          )}

          {stage === "code" && <CodeLab challenge={lesson.challenge} onDone={({ attempts }) => finish(attempts)} />}

          {stage === "complete" && (
            <LessonComplete
              lesson={lesson}
              stars={Math.max(1, 3 - Math.min(2, wrong))}
              result={result}
              characterId={profile.equipped_character_id}
              onContinue={() => navigate({ to: "/adventure" })}
            />
          )}
        </div>
      </div>
    </WorldBackdrop>
  );
}