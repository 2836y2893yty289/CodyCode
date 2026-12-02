/** Beams, flashes and energy spheres that electrify the code container. */
export default function EnergyFX({ beams = [], flash = 0, burst = 0 }) {
  return (
    <div className="pointer-events-none absolute inset-0 overflow-hidden" aria-hidden="true">
      {flash > 0 && (
        <div
          key={`flash-${flash}`}
          className="reveal-flash absolute inset-0"
          style={{
            background:
              "linear-gradient(90deg, rgba(103,232,249,0) 0%, rgba(103,232,249,0.42) 45%, rgba(59,130,246,0.3) 70%, rgba(103,232,249,0) 100%)",
          }}
        />
      )}

      {beams.map((beam) => (
        <span
          key={beam.id}
          className="arcade-beam absolute left-0 w-[62%]"
          style={{
            top: `${beam.y}%`,
            height: 2,
            background: "linear-gradient(90deg, transparent, #8BEDFF, #3B82F6, transparent)",
            boxShadow: "0 0 14px #67E8F9",
          }}
        />
      ))}

      {burst > 0 &&
        Array.from({ length: 9 }).map((_, i) => (
          <span
            key={`${burst}-${i}`}
            className="absolute bottom-2 rounded-full"
            style={{
              left: `${14 + i * 9}%`,
              width: 7,
              height: 7,
              background: i % 2 ? "#67E8F9" : "#FDE68A",
              boxShadow: "0 0 14px #67E8F9",
              "--dx": `${(i - 4) * 16}px`,
              "--dy": `${-120 - (i % 3) * 42}px`,
              animation: "arcadeSphere 900ms cubic-bezier(.2,.7,.3,1) forwards",
            }}
          />
        ))}
    </div>
  );
}