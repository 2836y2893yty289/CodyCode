import { useId } from "react";
import { flameTier } from "@/content/streak";

/** A living flame whose colour and heat-warp intensity follow the streak tier. */
export default function InfernoFlame({ streak = 0, size = 96 }) {
  const tier = flameTier(streak);
  const uid = useId().replace(/[:]/g, "");

  return (
    <div className="relative grid place-items-center" style={{ width: size, height: size }}>
      <div
        className="pointer-events-none absolute inset-1 rounded-full blur-2xl"
        style={{ background: `radial-gradient(circle, ${tier.glow}, transparent 70%)` }}
      />
      <svg viewBox="0 0 100 120" width={size} height={size} className="inferno-flame relative">
        <defs>
          <filter id={`heat${uid}`} x="-30%" y="-30%" width="160%" height="160%">
            <feTurbulence type="fractalNoise" baseFrequency="0.02 0.05" numOctaves="2" seed="9" result="noise">
              <animate
                attributeName="baseFrequency"
                dur="7s"
                values="0.02 0.05;0.028 0.064;0.02 0.05"
                repeatCount="indefinite"
              />
            </feTurbulence>
            <feDisplacementMap in="SourceGraphic" in2="noise" scale={tier.distort} xChannelSelector="R" yChannelSelector="G" />
          </filter>
          <linearGradient id={`core${uid}`} x1="0.2" y1="1" x2="0.6" y2="0">
            <stop offset="0%" stopColor={tier.edge} />
            <stop offset="58%" stopColor={tier.mid} />
            <stop offset="100%" stopColor={tier.core} />
          </linearGradient>
        </defs>
        <g filter={`url(#heat${uid})`}>
          <path
            d="M50 6c10 18 6 26 14 34 9 9 16 16 16 32 0 20-14 34-30 34S20 92 20 72c0-12 5-18 11-24 7-7 12-12 12-24 0-6-2-12-3-18z"
            fill={`url(#core${uid})`}
            opacity="0.95"
          />
          <path
            className="inferno-flame-core"
            d="M50 40c5 9 3 14 8 19 4 4 8 8 8 16 0 11-7 19-16 19s-16-8-16-19c0-7 3-11 7-15 4-4 8-8 9-20z"
            fill={tier.core}
            opacity="0.85"
          />
        </g>
      </svg>
    </div>
  );
}