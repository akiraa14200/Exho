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
  artistId?: number | null;
  collectionId?: number | null;
}

function safeHttpUrl(value?: string | null): string | undefined {
  if (!value) return undefined;
  try {
    const url = new URL(value);
    return url.protocol === "https:" || url.protocol === "http:" ? url.toString() : undefined;
  } catch {
    return undefined;
  }
}

export function normalizeTrack(input: RawTrackInput): Track {
  const artistList = Array.isArray(input.artists)
    ? input.artists
    : typeof input.artists === "string"
      ? input.artists.split(/,|\\s+feat\\.?\\s+/i)
      : [];
  const audioUrl = safeHttpUrl(input.audioUrl);
  const artworkUrl = safeHttpUrl(input.artworkUrl);
  const pageUrl = safeHttpUrl(input.pageUrl);

  return {
    id: `${input.provider}:${String(input.id)}`,
    provider: input.provider,
    providerTrackId: String(input.id),
    title: input.title?.trim() || "Unknown track",
    artists: artistList.map((artist) => artist.trim()).filter(Boolean),
    ...(input.album?.trim() ? { album: input.album.trim() } : {}),
    ...(artworkUrl ? { artworkUrl } : {}),
    ...(typeof input.durationMs === "number" && Number.isFinite(input.durationMs) && input.durationMs > 0
      ? { durationMs: input.durationMs }
      : {}),
    ...(typeof input.explicit === "boolean" ? { explicit: input.explicit } : {}),
    ...(pageUrl ? { pageUrl } : {}),
    ...(audioUrl ? { audioUrl } : {}),
    playbackAvailability: audioUrl ? (input.playbackAvailability ?? "full") : "unavailable",
    ...(input.isrc?.trim() ? { isrc: input.isrc.trim() } : {}),
    ...(input.releaseDate?.trim() ? { releaseDate: input.releaseDate.trim() } : {}),
    ...(typeof input.artistId === "number" && Number.isSafeInteger(input.artistId) ? { artistId: input.artistId } : {}),
    ...(typeof input.collectionId === "number" && Number.isSafeInteger(input.collectionId) ? { collectionId: input.collectionId } : {}),
  };
}
