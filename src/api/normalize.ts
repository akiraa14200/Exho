import type { PlaybackAvailability, ProviderId, Track } from "./types";

export interface RawTrackInput {
  id: string | number;
  provider: ProviderId;
  title?: string | null;
  artists?: string[] | string | null;
  album?: string | null;
  artworkUrl?: string | null;
  durationMs?: number | null;
  explicit?: boolean | null;
  pageUrl?: string | null;
  audioUrl?: string | null;
  playbackAvailability?: PlaybackAvailability;
  isrc?: string | null;
  releaseDate?: string | null;
}

export function normalizeTrack(input: RawTrackInput): Track {
  const artists = Array.isArray(input.artists)
    ? input.artists
    : typeof input.artists === "string"
      ? input.artists.split(/,| feat\\.? /i)
      : [];

  return {
    id: `${input.provider}:${String(input.id)}`,
    provider: input.provider,
    providerTrackId: String(input.id),
    title: input.title?.trim() || "Unknown track",
    artists: artists.map((artist) => artist.trim()).filter(Boolean),
    ...(input.album ? { album: input.album.trim() } : {}),
    ...(input.artworkUrl ? { artworkUrl: input.artworkUrl } : {}),
    ...(typeof input.durationMs === "number" && input.durationMs > 0
      ? { durationMs: input.durationMs }
      : {}),
    ...(typeof input.explicit === "boolean" ? { explicit: input.explicit } : {}),
    ...(input.pageUrl ? { pageUrl: input.pageUrl } : {}),
    ...(input.audioUrl ? { audioUrl: input.audioUrl } : {}),
    playbackAvailability: input.playbackAvailability ?? (input.audioUrl ? "full" : "unavailable"),
    ...(input.isrc ? { isrc: input.isrc } : {}),
    ...(input.releaseDate ? { releaseDate: input.releaseDate } : {}),
  };
}
