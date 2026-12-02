import { Link, useRouterState } from "@tanstack/react-router";
import { Coins, Flame, Heart, Home, Layers, Map, Sparkles, Target, Ticket, UserRound } from "lucide-react";
import { useGame } from "@/lib/GameContext";
import { formatNumber } from "@/lib/game";

const NAV = [
  { to: "/", label: "Home", icon: Home },
  { to: "/adventure", label: "Adventure", icon: Map },
  { to: "/quests", label: "Quests", icon: Target },
  { to: "/summon", label: "Summon", icon: Sparkles },
  { to: "/collection", label: "Collection", icon: Layers },
  { to: "/profile", label: "Cody", icon: UserRound },
];

function Chip({ icon: Icon, value, tone }) {
  return (
    <div className="flex items-center gap-1.5 rounded-full border border-white/10 bg-white/5 px-2.5 py-1.5 text-[12px] font-semibold text-white/90 backdrop-blur">
      <Icon className="h-3.5 w-3.5" style={{ color: tone }} />
      <span className="tabular-nums">{value}</span>
    </div>
  );
}

export default function AppShell({ children }) {
  const pathname = useRouterState({ select: (s) => s.location.pathname });
  const { profile } = useGame();
  const isActive = (to) => (to === "/" ? pathname === "/" : pathname.startsWith(to));

  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-40 border-b border-white/8 bg-[#080518]/80 backdrop-blur-xl">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-3 px-4">
          <Link to="/" className="flex items-center gap-2.5">
            <span className="relative grid h-9 w-9 place-items-center rounded-2xl bg-gradient-to-br from-[#3B82F6] to-[#67E8F9] shadow-[0_0_24px_-4px_rgba(59,130,246,0.9)]">
              <span className="font-display text-[15px] font-bold text-white">C</span>
            </span>
            <span className="font-display text-[17px] font-bold tracking-tight text-white">
              Cody<span className="text-white/35"> Quest</span>
            </span>
          </Link>

          <div className="flex items-center gap-1.5">
            <Chip icon={Coins} value={formatNumber(profile?.coins ?? 0)} tone="#FFC24B" />
            <Chip icon={Ticket} value={profile?.tickets ?? 0} tone="#7CE7FF" />
            <Chip icon={Heart} value={profile?.hearts ?? 0} tone="#FF6B8B" />
            <div className="hidden sm:flex">
              <Chip icon={Flame} value={`${profile?.streak ?? 0}d`} tone="#FF9A3C" />
            </div>
          </div>
        </div>
      </header>

      <div className="mx-auto flex max-w-6xl gap-6 px-4 pb-28 pt-5 lg:pb-12">
        <aside className="hidden w-56 shrink-0 lg:block">
          <nav className="sticky top-24 space-y-1.5">
            {NAV.map(({ to, label, icon: Icon }) => {
              const active = isActive(to);
              return (
                <Link
                  key={to}
                  to={to}
                  className={`flex items-center gap-3 rounded-2xl px-4 py-3 text-sm font-semibold transition ${
                    active
                      ? "bg-white/10 text-white shadow-[inset_0_1px_0_rgba(255,255,255,0.12)]"
                      : "text-white/55 hover:bg-white/5 hover:text-white/85"
                  }`}
                >
                  <Icon className="h-4.5 w-4.5" style={{ color: active ? "#93C5FD" : undefined }} />
                  {label}
                </Link>
              );
            })}
            <div className="mt-6 rounded-3xl border border-white/8 bg-white/[0.04] p-4">
              <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-white/40">Collection</p>
              <p className="mt-1 font-display text-2xl font-bold text-white">
                {profile?.owned_character_ids?.length ?? 0}
                <span className="text-white/30">/50</span>
              </p>
              <div className="mt-2 h-1.5 overflow-hidden rounded-full bg-white/10">
                <div
                  className="h-full rounded-full bg-gradient-to-r from-[#3B82F6] to-[#67E8F9]"
                  style={{ width: `${((profile?.owned_character_ids?.length ?? 0) / 50) * 100}%` }}
                />
              </div>
            </div>
          </nav>
        </aside>

        <main className="min-w-0 flex-1">{children}</main>
      </div>

      <nav className="safe-bottom fixed inset-x-0 bottom-0 z-40 border-t border-white/10 bg-[#080518]/92 px-2 pt-1.5 backdrop-blur-xl lg:hidden">
        <div className="mx-auto flex max-w-md items-center justify-between">
          {NAV.map(({ to, label, icon: Icon }) => {
            const active = isActive(to);
            return (
              <Link key={to} to={to} className="relative flex flex-1 flex-col items-center gap-1 py-1.5">
                {active && (
                  <span className="absolute -top-1.5 h-1 w-8 rounded-full bg-gradient-to-r from-[#3B82F6] to-[#67E8F9]" />
                )}
                <Icon
                  className="h-5 w-5 transition"
                  style={{ color: active ? "#93C5FD" : "rgba(255,255,255,0.42)" }}
                  strokeWidth={active ? 2.4 : 2}
                />
                <span className={`text-[10px] font-semibold ${active ? "text-white" : "text-white/40"}`}>{label}</span>
              </Link>
            );
          })}
        </div>
      </nav>
    </div>
  );
}