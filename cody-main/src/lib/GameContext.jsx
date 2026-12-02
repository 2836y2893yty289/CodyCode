import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { getPlayerProfile } from "@/lib/server-fns";
import { questDayKey } from "@/lib/game";
import { setSoundEnabled } from "@/lib/sound";

const GameContext = createContext(null);

export function GameProvider({ children }) {
  const [profile, setProfile] = useState(null);
  const [isLoading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const refresh = useCallback(async () => {
    try {
      const next = await getPlayerProfile();
      setProfile(next);
      setError(null);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  useEffect(() => {
    setSoundEnabled(profile?.sound_on ?? true);
  }, [profile?.sound_on]);

  const value = useMemo(
    () => ({
      profile,
      setProfile,
      isLoading,
      error,
      refresh,
      canIgnite: !!profile && profile.last_active_date !== questDayKey(),
      owned: new Set(profile?.owned_character_ids || []),
    }),
    [profile, isLoading, error, refresh]
  );

  return <GameContext.Provider value={value}>{children}</GameContext.Provider>;
}

export function useGame() {
  const ctx = useContext(GameContext);
  if (!ctx) throw new Error("useGame must be used inside GameProvider");
  return ctx;
}