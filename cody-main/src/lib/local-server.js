// Local-only stand-in for the old Base44 backend.
// Same call shapes as before (createServerFn, requireUser, PlayerProfile entity),
// but everything runs in the browser and the data lives in this device's localStorage.
// Later this single file can be swapped for a real server (e.g. Supabase) without touching the game logic.
const KEY = "cody.profile.v1";

export const LOCAL_USER = { id: "local-player", full_name: "Explorer", email: "this device" };

const read = () => {
  try {
    return JSON.parse(localStorage.getItem(KEY) || "null");
  } catch {
    return null;
  }
};
const write = (profile) => {
  try {
    localStorage.setItem(KEY, JSON.stringify(profile));
  } catch {
    /* storage unavailable: keep playing, progress just won't persist */
  }
  return profile;
};

const PlayerProfile = {
  async filter() {
    const p = read();
    return p ? [p] : [];
  },
  async create(data) {
    return write({ id: "local-profile", created_by_id: LOCAL_USER.id, ...data });
  },
  async update(_id, patch) {
    return write({ ...read(), ...patch });
  },
};
const localDb = { entities: { PlayerProfile } };

export const requireUser = {};

export function createServerFn() {
  let schema;
  const builder = {
    middleware: () => builder,
    validator(s) {
      schema = s;
      return builder;
    },
    inputValidator(s) {
      schema = s;
      return builder;
    },
    handler: (fn) => async (arg = {}) => {
      const data = schema ? (schema.parse ? schema.parse(arg.data) : schema(arg.data)) : arg.data;
      return fn({ data, context: { user: LOCAL_USER, getBase44: () => localDb } });
    },
  };
  return builder;
}
