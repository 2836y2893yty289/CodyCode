import CodyAvatar from "@/components/cody/CodyAvatar";
import { characterById } from "@/content/characters";

export default function PageLoading({ label = "Loading your quest" }) {
  return (
    <div className="flex min-h-[60vh] flex-col items-center justify-center gap-4">
      <div className="relative">
        <div className="absolute inset-0 rounded-full bg-[#3B82F6]/30 blur-2xl" />
        <CodyAvatar character={characterById("cody")} size={110} mood="thinking" />
      </div>
      <p className="text-sm font-semibold tracking-wide text-white/45">{label}…</p>
    </div>
  );
}