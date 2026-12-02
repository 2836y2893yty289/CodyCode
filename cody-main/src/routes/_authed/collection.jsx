import { useMemo, useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { Layers } from "lucide-react";
import CharacterDialog from "@/components/collection/CharacterDialog";
import VaultShelf from "@/components/collection/VaultShelf";
import PageLoading from "@/components/game/PageLoading";
import { CHARACTERS } from "@/content/characters";
import { RARITY_LIST, RARITY_ORDER } from "@/content/rarities";
import { useGame } from "@/lib/GameContext";

export const Route = createFileRoute("/_authed/collection")({
  head: () => ({ meta: [{ title: "Collection — Cody" }] }),
  component: CollectionPage,
});

function CollectionPage() {
  const { profile, isLoading } = useGame();
  const [filter, setFilter] = useState("all");
  const [selected, setSelected] = useState(null);

  const owned = useMemo(() => new Set(profile?.owned_character_ids || []), [profile?.owned_character_ids]);

  const shelves = useMemo(() => {
    const keys = filter === "all" ? RARITY_ORDER : [filter];
    return keys
      .map((key) => ({ key, characters: CHARACTERS.filter((c) => c.rarity === key) }))
      .filter((shelf) => shelf.characters.length > 0);
  }, [filter]);

  if (isLoading || !profile) return <PageLoading label="Opening your album" />;

  const discovered = owned.size;

  return (
    <div className="space-y-5">
      <header>
        <div className="inline-flex items-center gap-2 rounded-full border border-white/12 bg-white/5 px-3 py-1 text-[11px] font-semibold uppercase tracking-[0.18em] text-white/55">
          <Layers className="h-3.5 w-3.5 text-[#67E8F9]" /> Album
        </div>
        <h1 className="mt-3 font-display text-[28px] font-bold text-white sm:text-[34px]">
          Cody Collection
        </h1>
        <p className="mt-1.5 text-[14.5px] text-white/55">
          <span className="font-bold text-white">{discovered}</span> of {CHARACTERS.length} discovered ·{" "}
          {Math.round((discovered / CHARACTERS.length) * 100)}% complete
        </p>
      </header>

      <div className="no-scrollbar -mx-1 flex gap-2 overflow-x-auto px-1 pb-1">
        <button
          onClick={() => setFilter("all")}
          className={`whitespace-nowrap rounded-full border px-3.5 py-1.5 text-[12px] font-bold transition ${
            filter === "all" ? "border-white/25 bg-white/15 text-white" : "border-white/10 bg-white/[0.03] text-white/50"
          }`}
        >
          All 50
        </button>
        {RARITY_LIST.map((r) => (
          <button
            key={r.key}
            onClick={() => setFilter(r.key)}
            className={`whitespace-nowrap rounded-full border px-3.5 py-1.5 text-[12px] font-bold transition ${
              filter === r.key ? "text-white" : "text-white/50"
            }`}
            style={{
              borderColor: filter === r.key ? r.edge : "rgba(255,255,255,0.1)",
              background: filter === r.key ? `${r.color}22` : "rgba(255,255,255,0.03)",
              color: filter === r.key ? r.color : undefined,
            }}
          >
            {r.label}
          </button>
        ))}
      </div>

      <div className="space-y-4">
        {shelves.map((shelf) => (
          <VaultShelf
            key={shelf.key}
            rarityKey={shelf.key}
            characters={shelf.characters}
            owned={owned}
            onOpen={setSelected}
          />
        ))}
      </div>

      <CharacterDialog
        character={selected}
        owned={selected ? owned.has(selected.id) : false}
        onClose={() => setSelected(null)}
      />
    </div>
  );
}