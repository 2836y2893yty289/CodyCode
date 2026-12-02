import { useCallback, useRef, useState } from "react";

const VALID = /[A-Za-z0-9_()\[\]{}:,.+\-*/%=<>!"'#\s]/;

/**
 * Turns correct Python typing into energy: fast valid keystrokes chain a combo,
 * every few hits fires a beam + flash, every bigger chain sends Cody flipping.
 */
export default function useComboEngine() {
  const [combo, setCombo] = useState(0);
  const [energy, setEnergy] = useState(0);
  const [flash, setFlash] = useState(0);
  const [burst, setBurst] = useState(0);
  const [flip, setFlip] = useState(0);
  const [shake, setShake] = useState(false);
  const [beams, setBeams] = useState([]);
  const lastAt = useRef(0);
  const comboRef = useRef(0);

  const type = useCallback((next, prev) => {
    const now = Date.now();
    if (next.length <= prev.length) {
      comboRef.current = 0;
      setCombo(0);
      setEnergy((e) => Math.max(0, e - 3));
      return;
    }

    const added = next[prev.length] ?? next[next.length - 1] ?? "";
    if (!VALID.test(added)) {
      comboRef.current = 0;
      setCombo(0);
      setEnergy((e) => Math.max(0, e - 2));
      return;
    }

    const chain = now - lastAt.current < 1000 ? comboRef.current + 1 : 1;
    lastAt.current = now;
    comboRef.current = chain;

    setCombo(chain);
    setEnergy((e) => Math.min(100, e + 2 + Math.min(5, Math.floor(chain / 4))));

    if (chain % 5 === 0) {
      setFlash((f) => f + 1);
      setBeams((list) => [...list.slice(-3), { id: `${now}-${chain}`, y: 14 + ((chain * 13) % 66) }]);
    }
    if (chain % 12 === 0) setFlip((f) => f + 1);
  }, []);

  const celebrate = useCallback(() => {
    setBurst((b) => b + 1);
    setFlash((f) => f + 1);
    setFlip((f) => f + 1);
    setEnergy(100);
    setShake(true);
    setTimeout(() => setShake(false), 480);
  }, []);

  return { combo, energy, flash, burst, flip, shake, beams, type, celebrate };
}