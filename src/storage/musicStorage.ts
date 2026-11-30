import type { Track } from "../api/types";
import { withStore, withStores } from "./database";
import { STORE_NAMES } from "./schema";
import type { HistoryEntry, Playlist, SettingRecord } from "./schema";

const now = () => Date.now();

export const musicStorage = {
  async saveTrack(track: Track): Promise<void> {
    await withStore(STORE_NAMES.tracks, "readwrite", (store) => store.put(track));
  },

  async getTrack(id: string): Promise<Track | undefined> {
    return withStore<Track | undefined>(STORE_NAMES.tracks, "readonly", (store) => store.get(id));
  },

  async getTracks(ids: string[]): Promise<Track[]> {
    const tracks = await Promise.all(ids.map((id) => this.getTrack(id)));
    return tracks.filter((track): track is Track => Boolean(track));
  },

  async getLikedTracks(): Promise<Track[]> {
    return withStore<Track[]>(STORE_NAMES.liked, "readonly", (store) => store.getAll());
  },

  async isLiked(trackId: string): Promise<boolean> {
    const track = await withStore<Track | undefined>(STORE_NAMES.liked, "readonly", (store) => store.get(trackId));
    return Boolean(track);
  },

  async setLiked(track: Track, liked: boolean): Promise<void> {
    await withStores([STORE_NAMES.liked, STORE_NAMES.tracks], "readwrite", (stores) => {
      stores[STORE_NAMES.tracks].put(track);
      return liked
        ? stores[STORE_NAMES.liked].put(track)
        : stores[STORE_NAMES.liked].delete(track.id);
    });
  },

  async getPlaylists(): Promise<Playlist[]> {
    return withStore<Playlist[]>(STORE_NAMES.playlists, "readonly", (store) => store.getAll());
  },

  async createPlaylist(name: string): Promise<Playlist> {
    const cleanName = name.trim();
    if (!cleanName) throw new Error("Playlist name cannot be empty.");

    const timestamp = now();
    const playlist: Playlist = {
      id: `playlist-${globalThis.crypto?.randomUUID?.() ?? timestamp.toString(36)}`,
      name: cleanName,
      trackIds: [],
      createdAt: timestamp,
      updatedAt: timestamp,
    };
    await withStore(STORE_NAMES.playlists, "readwrite", (store) => store.add(playlist));
    return playlist;
  },

  async addToPlaylist(playlistId: string, track: Track): Promise<void> {
    const playlist = await withStore<Playlist | undefined>(STORE_NAMES.playlists, "readonly", (store) => store.get(playlistId));
    if (!playlist) throw new Error("Playlist not found.");

    await withStores([STORE_NAMES.playlists, STORE_NAMES.tracks], "readwrite", (stores) => {
      stores[STORE_NAMES.tracks].put(track);
      return stores[STORE_NAMES.playlists].put({
        ...playlist,
        trackIds: playlist.trackIds.includes(track.id) ? playlist.trackIds : [...playlist.trackIds, track.id],
        updatedAt: now(),
      });
    });
  },

  async removeFromPlaylist(playlistId: string, trackId: string): Promise<void> {
    const playlist = await withStore<Playlist | undefined>(STORE_NAMES.playlists, "readonly", (store) => store.get(playlistId));
    if (!playlist) return;
    await withStore(STORE_NAMES.playlists, "readwrite", (store) =>
      store.put({ ...playlist, trackIds: playlist.trackIds.filter((id) => id !== trackId), updatedAt: now() }),
    );
  },

  async deletePlaylist(playlistId: string): Promise<void> {
    await withStore(STORE_NAMES.playlists, "readwrite", (store) => store.delete(playlistId));
  },

  async recordPlayed(track: Track): Promise<void> {
    await withStores([STORE_NAMES.history, STORE_NAMES.tracks], "readwrite", (stores) => {
      stores[STORE_NAMES.tracks].put(track);
      return stores[STORE_NAMES.history].put({ trackId: track.id, playedAt: now() } satisfies HistoryEntry);
    });
  },

  async getRecentlyPlayed(limit = 30): Promise<Track[]> {
    const entries = await withStore<HistoryEntry[]>(STORE_NAMES.history, "readonly", (store) => store.getAll());
    const recent = entries.sort((a, b) => b.playedAt - a.playedAt).slice(0, Math.max(0, limit));
    return this.getTracks(recent.map((entry) => entry.trackId));
  },

  async setSetting<T>(key: string, value: T): Promise<void> {
    await withStore(STORE_NAMES.settings, "readwrite", (store) =>
      store.put({ key, value } satisfies SettingRecord<T>),
    );
  },

  async getSetting<T>(key: string): Promise<T | undefined> {
    const record = await withStore<SettingRecord<T> | undefined>(STORE_NAMES.settings, "readonly", (store) => store.get(key));
    return record?.value;
  },
};
