import { motion } from "framer-motion";
import { Star, Coins, Zap, Ticket } from "lucide-react";
import CodyAvatar from "@/components/cody/CodyAvatar";
import { characterById } from "@/content/characters";

export default function LessonComplete({ lesson, stars, result, characterId, onContinue }) {
  const rewards = result?.rewards || { xp: 0, coins: 0, tickets: 0 };
  const hero = characterById(characterId || "cody");

  return (
    <div className="mx-auto w-full max-w-lg">
      <motion.div
        initial={{ opacity: 0, y: 24 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ type: "spring", stiffness: 120, damping: 16 }}
        className="relative overflow-hidden rounded-[32px] border border-white/12 bg-[#080D1E]/90 p-7 text-center backdrop-blur-xl"
      >
        <div className="absolute inset-x-0 -top-24 h-56 bg-[radial-gradient(circle,rgba(91,240,200,0.35),transparent_70%)]" />

        <div className="relative mx-auto flex justify-center">
          <CodyAvatar character={hero} size={150} mood="proud" aura />
        </div>

        <p className="relative mt-2 text-[11px] font-semibold uppercase tracking-[0.24em] text-[#5BF0C8]">
          Lesson complete
        </p>
        <h1 className="relative mt-1.5 font-display text-[26px] font-bold text-white">{lesson.title}</h1>

        <div className="relative mt-3 flex justify-center gap-1.5">
          {[0, 1, 2].map((i) => (
            <Star
              key={i}
              className="h-7 w-7"
              style={{ color: stars > i ? "#FFC24B" : "rgba(255,255,255,0.16)" }}
              fill={stars > i ? "#FFC24B" : "none"}
              strokeWidth={1.5}
            />
          ))}
        </div>

        <div className="relative mt-5 grid grid-cols-3 gap-2">
          {[
            { icon: Zap, label: "XP", value: `+${rewards.xp}`, color: "#67E8F9" },
            { icon: Coins, label: "Coins", value: `+${rewards.coins}`, color: "#FFC24B" },
            { icon: Ticket, label: "Tickets", value: `+${rewards.tickets}`, color: "#FB923C" },
          ].map(({ icon: Icon, label, value, color }) => (
            <div key={label} className="rounded-2xl border border-white/10 bg-white/[0.04] px-2 py-3">
              <Icon className="mx-auto h-4 w-4" style={{ color }} />
              <p className="mt-1.5 font-display text-[15px] font-bold text-white">{value}</p>
              <p className="text-[10px] font-semibold uppercase tracking-[0.12em] text-white/35">{label}</p>
            </div>
          ))}
        </div>

        {rewards.levelUp && (
          <div className="relative mt-4 rounded-2xl border border-[#67E8F9]/30 bg-[#67E8F9]/10 px-4 py-3">
            <p className="text-[12.5px] font-bold text-[#A5F3FC]">
              Level up! {rewards.levelUp.from} → {rewards.levelUp.to}
            </p>
            <p className="mt-0.5 text-[11.5px] text-white/55">+{rewards.levelUp.coins} bonus coins</p>
          </div>
        )}

        {result?.chapterCompleted && (
          <div className="relative mt-4 rounded-2xl border border-[#FFC24B]/30 bg-[#FFC24B]/10 px-4 py-3">
            <p className="text-[12.5px] font-bold text-[#FFE1A6]">
              Chapter complete — {result.chapterCompleted}
            </p>
            <p className="mt-0.5 text-[11.5px] text-white/55">Bonus tickets are already in your balance.</p>
          </div>
        )}

        <button
          onClick={onContinue}
          className="relative mt-6 inline-flex w-full items-center justify-center gap-2 rounded-2xl bg-white px-4 py-3.5 text-[14px] font-bold text-[#0B1428] transition hover:-translate-y-0.5"
        >
          Back to the trail
        </button>
      </motion.div>
    </div>
  );
}