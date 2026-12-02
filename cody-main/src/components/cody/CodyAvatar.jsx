import { useId } from "react";

const MOUTHS = {
  happy: "M84 104 Q100 115 116 104",
  excited: "M86 101 Q100 95 114 101 Q117 117 100 117 Q83 117 86 101 Z",
  proud: "M84 103 Q100 118 116 101",
  thinking: "M88 108 Q100 101 114 106",
  surprised: "M94 101 Q100 97 106 101 Q108 116 100 116 Q92 116 94 101 Z",
  encouraging: "M85 106 Q100 113 115 104",
};

function Accessory({ kind, glow }) {
  switch (kind) {
    case "crown":
      return (
        <g>
          <path d="M68 42 L76 16 L100 30 L124 16 L132 42 Z" fill="#FFD75E" stroke="#B57A00" strokeWidth="2.5" strokeLinejoin="round" />
          <circle cx="100" cy="28" r="4" fill="#FF4FA3" />
        </g>
      );
    case "halo":
      return (
        <g className="cody-breath">
          <ellipse cx="100" cy="16" rx="30" ry="7.5" fill="none" stroke={glow} strokeWidth="3.2" opacity="0.95" />
        </g>
      );
    case "horns":
      return (
        <g>
          <path d="M62 50 C54 30 66 16 78 24 C71 33 73 43 77 51 Z" fill="#FF7A8A" stroke="#7C1F3A" strokeWidth="1.6" />
          <path d="M138 50 C146 30 134 16 122 24 C129 33 127 43 123 51 Z" fill="#FF7A8A" stroke="#7C1F3A" strokeWidth="1.6" />
        </g>
      );
    case "headphones":
      return (
        <g>
          <path d="M44 90 C38 46 74 28 100 28 C126 28 162 46 156 90" fill="none" stroke="#2A2E55" strokeWidth="10" strokeLinecap="round" />
          <rect x="32" y="78" width="22" height="40" rx="11" fill="#3A3F73" stroke="#191C38" strokeWidth="2" />
          <rect x="146" y="78" width="22" height="40" rx="11" fill="#3A3F73" stroke="#191C38" strokeWidth="2" />
        </g>
      );
    case "visor":
      return (
        <g>
          <rect x="52" y="70" width="96" height="15" rx="7.5" fill={glow} opacity="0.22" />
          <rect x="52" y="70" width="96" height="3" rx="1.5" fill={glow} opacity="0.9" />
        </g>
      );
    case "hood":
      return (
        <g>
          <path d="M38 98 C32 44 64 20 100 20 C136 20 168 44 162 98 C150 70 128 57 100 57 C72 57 50 70 38 98 Z" fill="#1C1A3B" opacity="0.9" />
          <path d="M38 98 C50 70 72 57 100 57 C128 57 150 70 162 98" fill="none" stroke={glow} strokeWidth="2" opacity="0.45" />
        </g>
      );
    case "wings":
      return (
        <g opacity="0.92">
          <path d="M46 94 C8 78 4 44 30 38 C24 58 44 66 54 80 Z" fill={glow} opacity="0.6" />
          <path d="M154 94 C192 78 196 44 170 38 C176 58 156 66 146 80 Z" fill={glow} opacity="0.6" />
        </g>
      );
    case "orbit":
      return (
        <g className="cody-orbit">
          <ellipse cx="100" cy="100" rx="84" ry="34" fill="none" stroke={glow} strokeWidth="1.8" opacity="0.45" />
          <circle cx="184" cy="100" r="5" fill={glow} />
          <circle cx="16" cy="100" r="3.5" fill={glow} opacity="0.8" />
        </g>
      );
    case "scarf":
      return (
        <g>
          <path d="M64 136 C84 150 116 150 136 136 L140 152 C116 166 84 166 60 152 Z" fill="#FF5F8F" stroke="#9B1F4B" strokeWidth="2" />
          <path d="M128 152 L142 176 L130 180 L120 158 Z" fill="#FF7BA5" />
        </g>
      );
    case "sprout":
      return (
        <g>
          <path d="M100 44 C100 30 93 21 82 17 C82 32 89 40 100 44 Z" fill="#6FE39A" />
          <path d="M100 44 C100 32 107 23 118 20 C116 33 109 40 100 44 Z" fill="#43C97A" />
        </g>
      );
    default:
      return null;
  }
}

/**
 * The Cody character renderer. One shape, fifty identities: palette, accessory and
 * rarity aura come from the character record; the mood drives the expression.
 */
export default function CodyAvatar({
  character,
  mood = "happy",
  size = 160,
  aura = false,
  float = true,
  className = "",
}) {
  const uid = useId().replace(/[:]/g, "");
  const c = character || {};
  const a = c.a || "#58e6d0";
  const b = c.b || "#1fa8c9";
  const glow = c.glow || "#9dffe9";

  return (
    <div
      className={`relative shrink-0 ${className}`}
      style={{ width: size, height: size, filter: `drop-shadow(0 18px 34px ${glow}44)` }}
    >
      {aura && (
        <div
          className="cody-aura pointer-events-none absolute inset-0 rounded-full"
          style={{
            background: `radial-gradient(circle at 50% 55%, ${glow}66 0%, ${glow}22 42%, transparent 68%)`,
            transform: "scale(1.35)",
          }}
        />
      )}
      <svg viewBox="0 0 200 200" width="100%" height="100%" role="img" aria-label={c.name || "Cody"}>
        <defs>
          <linearGradient id={`${uid}-body`} x1="0.1" y1="0" x2="0.9" y2="1">
            <stop offset="0%" stopColor={a} />
            <stop offset="100%" stopColor={b} />
          </linearGradient>
          <linearGradient id={`${uid}-visor`} x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#16203D" />
            <stop offset="100%" stopColor="#070B1C" />
          </linearGradient>
          <radialGradient id={`${uid}-shine`}>
            <stop offset="0%" stopColor="#ffffff" stopOpacity="0.5" />
            <stop offset="100%" stopColor="#ffffff" stopOpacity="0" />
          </radialGradient>
        </defs>

        <ellipse cx="100" cy="186" rx="42" ry="8" fill="#0a0620" opacity="0.45" />

        <g className={float ? "cody-float" : ""}>
          <Accessory kind={c.accessory} glow={glow} />

          {/* ears */}
          <path d="M48 76 C30 68 30 44 46 42 C60 42 64 60 60 74 Z" fill={`url(#${uid}-body)`} opacity="0.95" />
          <path d="M152 76 C170 68 170 44 154 42 C140 42 136 60 140 74 Z" fill={`url(#${uid}-body)`} opacity="0.95" />

          {/* head */}
          <rect x="42" y="40" width="116" height="106" rx="50" fill={`url(#${uid}-body)`} stroke="rgba(255,255,255,0.32)" strokeWidth="2" />
          <ellipse cx="82" cy="58" rx="26" ry="10" fill={`url(#${uid}-shine)`} />

          {/* visor + face */}
          <rect x="58" y="62" width="84" height="60" rx="28" fill={`url(#${uid}-visor)`} />
          <g className="cody-eyes">
            <ellipse cx="82" cy="89" rx="8" ry="10.5" fill={glow} />
            <ellipse cx="118" cy="89" rx="8" ry="10.5" fill={glow} />
            <circle cx="84.5" cy="85.5" r="2.6" fill="#ffffff" />
            <circle cx="120.5" cy="85.5" r="2.6" fill="#ffffff" />
          </g>
          <path d={MOUTHS[mood] || MOUTHS.happy} stroke={glow} strokeWidth="3.2" fill="none" strokeLinecap="round" />
          <ellipse cx="66" cy="104" rx="7" ry="4" fill="#ff7ab8" opacity="0.32" />
          <ellipse cx="134" cy="104" rx="7" ry="4" fill="#ff7ab8" opacity="0.32" />

          {/* body */}
          <rect x="76" y="140" width="48" height="32" rx="16" fill={`url(#${uid}-body)`} stroke="rgba(255,255,255,0.22)" strokeWidth="1.6" />
          <circle cx="100" cy="156" r="7" fill={glow} className="cody-breath" />
          <circle cx="60" cy="150" r="9.5" fill={`url(#${uid}-body)`} stroke="rgba(255,255,255,0.2)" strokeWidth="1.4" />
          <circle cx="140" cy="150" r="9.5" fill={`url(#${uid}-body)`} stroke="rgba(255,255,255,0.2)" strokeWidth="1.4" />

          {/* antenna */}
          <path d="M100 40 L100 24" stroke={glow} strokeWidth="3" strokeLinecap="round" opacity="0.85" />
          <circle cx="100" cy="18" r="7" fill={glow} className="cody-antenna" />
        </g>
      </svg>
    </div>
  );
}