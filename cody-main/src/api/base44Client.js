// Local mode: the Base44 SDK was removed. This no-op stub only keeps the old, unused
// sign-in / sign-up pages compiling. Delete it together with src/components/auth/* when real accounts arrive.
const noop = async () => ({});
export const base44 = { auth: new Proxy({}, { get: () => noop }) };
export const db = base44;
export default base44;
