import { useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { Coins, Flame, Heart, LogOut, Sparkles, Star, Volume2, VolumeX } from "lucide-react";
import CodyAvatar from "@/components/cody/CodyAvatar";
import PageLoading from "@/components/game/PageLoading";
import RarityBadge from "@/components/game/RarityBadge";
import { characterById, TOTAL_CHARACTERS } from "@/content/characters";
import { TOTAL_LESSONS } from "@/content/lessons";
import { buyHeart, updatePlayerSettings } from "@/lib/server-fns";
import { useGame } from "@/lib/GameContext";
import { useAuth } from "@/lib/AuthContext";
import { levelProgress } from "@/lib/game";

export const Route = createFileRoute("/_authed/profile")({
  head: () => ({ meta: [{ title: "Cody — Profile" }] }),
  component: ProfilePage,
});

function Stat({ icon: Icon, label, value, tone }) {
  return (
    <div className="glass rounded-2xl p-4">
      <Icon className="h-4 w-4" style={{ color: tone }} />
      <p className="mt-2 font-display text-[19px] font-bold text-white">{value}</p>
      <p className="text-[10.5px] font-semibold uppercase tracking-[0.14em] text-white/35">{label}</p>
    </div>
  );
}

function ProfilePage() {
  const { profile, setProfile, isLoading } = useGame();
  const { user, logout } = useAuth();
  const [name, setName] = useState("");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");

  if (isLoading || !profile) return <PageLoading label="Waking Cody" />;

  const hero = characterById(profile.equipped_character_id || "cody");
  const progress = levelProgress(profile.xp || 0);
  const stars = Object.values(profile.lesson_stars || {}).reduce((a, b) => a + b, 0);

  async function saveName() {
    const value = name.trim();
    if (!value) return;
    setBusy(true);
    try {
      const updated = await updatePlayerSettings({ data: { displayName: value } });
      setProfile(updated);
      setName("");
      setMessage("Name saved.");
    } catch (err) {
      setMessage(err?.message || "Could not save the name.");
    } finally {
      setBusy(false);
    }
  }

  async function toggleSound() {
    const updated = await updatePlayerSettings({ data: { soundOn: !profile.sound_on } });
    setProfile(updated);
  }

  async function refillHeart() {
    setBusy(true);
    setMessage("");
    try {
      const updated = await buyHeart();
      setProfile(updated);
    } catch (err) {
      setMessage(err?.message || "Could not buy a heart.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="space-y-5">
      <section className="relative overflow-hidden rounded-[32px] border border-white/10 bg-[#080D1E] p-6 sm:p-8">
        <div className="absolute inset-0 bg-[radial-gradient(80%_80%_at_20%_0%,rgba(59,130,246,0.35),transparent_60%),radial-gradient(70%_70%_at_100%_100%,rgba(251,146,60,0.22),transparent_65%)]" />
        <div className="relative flex flex-col items-center gap-5 sm:flex-row sm:items-end">
          <CodyAvatar character={hero} size={150} mood="proud" aura />
          <div className="text-center sm:text-left">
            <RarityBadge rarity={hero.rarity} />
            <h1 className="mt-2 font-display text-[26px] font-bold text-white">{profile.display_name}</h1>
            <p className="text-[13px] text-white/50">
              Equipped: {hero.name} · {hero.trait}
            </p>
            <div className="mt-3 flex items-center gap-3">
              <div className="h-2 w-40 overflow-hidden rounded-full bg-black/40">
                <div
                  className="h-full rounded-full bg-gradient-to-r from-[#3B82F6] to-[#67E8F9]"
                  style={{ width: `${progress.pct}%` }}
                />
              </div>
              <span className="text-[11px] font-semibold uppercase tracking-[0.14em] text-white/45">
                Level {progress.level} · {progress.into}/{progress.need} XP
              </span>
            </div>
          </div>
        </div>
      </section>

      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6">
        <Stat icon={Coins} label="Coins" value={profile.coins} tone="#FFC24B" />
        <Stat icon={Sparkles} label="Tickets" value={profile.tickets} tone="#67E8F9" />
        <Stat icon={Heart} label="Hearts" value={`${profile.hearts}/5`} tone="#FF6B8B" />
        <Stat icon={Flame} label="Streak" value={`${profile.streak}d`} tone="#FB923C" />
        <Stat icon={Star} label="Stars" value={stars} tone="#FFD75E" />
        <Stat icon={Sparkles} label="Collection" value={`${profile.owned_character_ids.length}/${TOTAL_CHARACTERS}`} tone="#A78BFA" />
      </div>

      <div className="grid gap-5 md:grid-cols-2">
        <div className="glass rounded-3xl p-6">
          <h2 className="font-display text-lg font-bold text-white">Hearts</h2>
          <p className="mt-1 text-[13px] leading-relaxed text-white/55">
            Each lesson costs one heart. Hearts refill to five every new day, or you can buy one now.
          </p>
          <div className="mt-4 flex items-center gap-2">
            {Array.from({ length: 5 }, (_, i) => (
              <Heart
                key={i}
                className="h-6 w-6"
                style={{ color: i < profile.hearts ? "#FF6B8B" : "rgba(255,255,255,0.15)" }}
                fill={i < profile.hearts ? "#FF6B8B" : "none"}
              />
            ))}
          </div>
          <button
            onClick={refillHeart}
            disabled={busy || profile.hearts >= 5}
            className="mt-4 inline-flex items-center gap-2 rounded-xl bg-white/8 px-4 py-2.5 text-[13px] font-bold text-white transition hover:bg-white/14 disabled:opacity-40"
          >
            <Coins className="h-3.5 w-3.5 text-[#FFC24B]" /> Refill a heart · 40
          </button>
        </div>

        <div className="glass rounded-3xl p-6">
          <h2 className="font-display text-lg font-bold text-white">Settings</h2>

          <div className="mt-4">
            <label className="text-[11px] font-semibold uppercase tracking-[0.14em] text-white/40">Display name</label>
            <div className="mt-1.5 flex gap-2">
              <input
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder={profile.display_name}
                maxLength={24}
                className="min-w-0 flex-1 rounded-xl border border-white/12 bg-black/30 px-3 py-2.5 text-[13px] text-white outline-none placeholder:text-white/25 focus:border-[#67E8F9]/60"
              />
              <button
                onClick={saveName}
                disabled={busy || !name.trim()}
                className="rounded-xl bg-white px-3.5 py-2.5 text-[12.5px] font-bold text-[#0B1428] disabled:opacity-40"
              >
                Save
              </button>
            </div>
          </div>

          <button
            onClick={toggleSound}
            className="mt-4 flex w-full items-center justify-between rounded-xl border border-white/10 bg-white/[0.03] px-3.5 py-3 text-[13px] font-semibold text-white/75 transition hover:bg-white/[0.07]"
          >
            <span className="flex items-center gap-2">
              {profile.sound_on ? <Volume2 className="h-4 w-4 text-[#67E8F9]" /> : <VolumeX className="h-4 w-4 text-white/40" />}
              Sound effects
            </span>
            <span className={`rounded-full px-2 py-0.5 text-[11px] font-bold ${profile.sound_on ? "bg-[#5BF0C8]/15 text-[#5BF0C8]" : "bg-white/10 text-white/40"}`}>
              {profile.sound_on ? "On" : "Off"}
            </span>
          </button>

          <div className="mt-4 border-t border-white/8 pt-4">
            <p className="text-[11.5px] text-white/35">Signed in as {user?.email}</p>
            <button
              onClick={() => logout()}
              className="mt-2 inline-flex items-center gap-2 rounded-xl border border-white/10 px-3.5 py-2 text-[12.5px] font-semibold text-white/55 transition hover:text-white"
            >
              <LogOut className="h-3.5 w-3.5" /> Sign out
            </button>
          </div>

          {message && <p className="mt-3 text-[12px] font-medium text-[#67E8F9]">{message}</p>}
        </div>
      </div>

      <div className="glass rounded-3xl p-6">
        <h2 className="font-display text-lg font-bold text-white">Progress</h2>
        <p className="mt-1 text-[13px] text-white/55">
          {profile.completed_lessons.length} of {TOTAL_LESSONS} lessons · {profile.total_pulls} summons ·{" "}
          {profile.owned_character_ids.length} characters discovered
        </p>
        <div className="mt-3 h-2 overflow-hidden rounded-full bg-white/8">
          <div
            className="h-full rounded-full bg-gradient-to-r from-[#3B82F6] via-[#67E8F9] to-[#FB923C]"
            style={{ width: `${(profile.completed_lessons.length / TOTAL_LESSONS) * 100}%` }}
          />
        </div>
      </div>
    </div>
  );
}