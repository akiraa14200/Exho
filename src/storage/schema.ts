import type { Track } from "../api/types";

export const DATABASE_NAME = "exho-local";
export const DATABASE_VERSION = 1;

export const STORE_NAMES = {
  tracks: "tracks",
  playlists: "playlists",
  liked: "liked",
  history: "history",
  settings: "settings",
} as const;

export interface Playlist {
  id: string;
  name: string;
  trackIds: string[];
  createdAt: number;
  updatedAt: number;
}

export interface HistoryEntry {
  trackId: string;
  playedAt: number;
}

export interface SettingRecord<T = unknown> {
  key: string;
  value: T;
}

export type StoredTrack = Track;
