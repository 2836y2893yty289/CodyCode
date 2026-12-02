import { queryOptions, useQuery } from "@tanstack/react-query";
import { createContext, useContext, useMemo } from "react";
import { LOCAL_USER } from "@/lib/local-server";

// Local mode: there is no sign-in yet. The player is always "this device".
export const authQuery = queryOptions({
  queryKey: ["auth", "me"],
  queryFn: async () => ({ user: LOCAL_USER, error: null }),
  staleTime: Infinity,
  retry: false,
});

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const { data, isPending } = useQuery(authQuery);
  const value = useMemo(
    () => ({
      user: data?.user ?? null,
      isAuthenticated: !!data?.user,
      isLoadingAuth: isPending,
      authError: null,
      refresh: async () => ({ user: LOCAL_USER, error: null }),
      logout: () => window.location.assign("/"),
      navigateToLogin: () => {},
    }),
    [data, isPending],
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within <AuthProvider>");
  return ctx;
}
