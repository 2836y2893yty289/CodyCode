import { useEffect, useState } from "react";

/** Gyroscope tilt (degrees) so shelves recalibrate their depth as the phone moves. */
export default function useDeviceTilt(max = 5) {
  const [tilt, setTilt] = useState({ x: 0, y: 0 });

  useEffect(() => {
    const onOrient = (e) => {
      const x = Math.max(-max, Math.min(max, ((e.gamma || 0) / 90) * max));
      const y = Math.max(-max, Math.min(max, (((e.beta || 0) - 45) / 90) * max));
      setTilt({ x, y });
    };
    window.addEventListener("deviceorientation", onOrient);
    return () => window.removeEventListener("deviceorientation", onOrient);
  }, [max]);

  return tilt;
}