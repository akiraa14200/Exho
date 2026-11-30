import { useSyncExternalStore } from "react";
import { playerEngine } from "./playerEngine";

export function usePlayer() {
  return useSyncExternalStore(
    playerEngine.subscribe,
    playerEngine.getSnapshot,
    playerEngine.getSnapshot,
  );
}

export { playerEngine };
export type { PlayerState } from "./playerEngine";
