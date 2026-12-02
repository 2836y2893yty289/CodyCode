import VaultFigure from "@/components/collection/VaultFigure";
import { rarityMeta } from "@/content/rarities";
import useDeviceTilt from "@/hooks/useDeviceTilt";

export default function VaultShelf({ rarityKey, characters, owned, onOpen }) {
  const meta = rarityMeta(rarityKey);
  const tilt = useDeviceTilt(5);
  const ownedCount = characters.filter((c) => owned.has(c.id)).length;

  return (
    <section className="relative overflow-hidden rounded-[26px] border border-white/10 bg-[linear-gradient(180deg,rgba(255,255,255,0.06),rgba(4,7,16,0.55))] p-4 sm:p-5">
      <div
        className="pointer-events-none absolute -left-10 top-0 h-40 w-40 rounded-full opacity-40 blur-3xl"
        style={{ background: `radial-gradient(circle, ${meta.color}55, transparent 70%)` }}
      />

      <div className="relative flex items-center justify-between">
        <div className="flex items-center gap-2">
          <span className="h-2.5 w-2.5 rounded-full" style={{ background: meta.color, boxShadow: `0 0 12px ${meta.color}` }} />
          <h2 className="font-display text-[15px] font-bold text-white">{meta.label} vault</h2>
        </div>
        <span className="font-mono text-[11px] text-white/45">
          {ownedCount}/{characters.length}
        </span>
      </div>

      <div className="relative mt-3" style={{ perspective: "1000px" }}>
        <div className="no-scrollbar overflow-x-auto pb-1">
          <div
            className="flex gap-1"
            style={{
              transform: `rotateX(${tilt.y}deg) rotateY(${tilt.x}deg)`,
              transformStyle: "preserve-3d",
              transition: "transform 220ms ease-out",
            }}
          >
            {characters.map((character, index) => (
              <VaultFigure
                key={character.id}
                character={character}
                owned={owned.has(character.id)}
                index={index}
                onOpen={onOpen}
              />
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}