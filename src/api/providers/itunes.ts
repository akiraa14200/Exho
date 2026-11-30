import { normalizeTrack } from "../normalize";
import type { MusicProvider, SearchOptions, Track } from "../types";

interface ITunesTrack {
  trackId?: number;
  trackName?: string;
  artistName?: string;
  collectionName?: string;
  artworkUrl100?: string;
  trackTimeMillis?: number;
  trackViewUrl?: string;
  previewUrl?: string;
  trackExplicitness?: string;
  releaseDate?: string;
  isrc?: string;
}

interface ITunesResponse {
  resultCount?: number;
  results?: ITunesTrack[];
}

export const itunesProvider: MusicProvider = {
  id: "itunes",

  async search(query: string, options: SearchOptions = {}): Promise<Track[]> {
    const cleanedQuery = query.trim();
    if (!cleanedQuery) return [];

    const params = new URLSearchParams({
      term: cleanedQuery,
      entity: "song",
      limit: String(Math.min(Math.max(options.limit ?? 20, 1), 50)),
    });

    const response = await fetch(`https://itunes.apple.com/search?${params.toString()}`, {
      signal: options.signal,
      headers: { Accept: "application/json" },
    });

    if (!response.ok) {
      throw new Error(`iTunes search failed (${response.status})`);
    }

    const payload = (await response.json()) as ITunesResponse;
    return (payload.results ?? [])
      .filter((item): item is ITunesTrack & { trackId: number } => typeof item.trackId === "number")
      .map((item) =>
        normalizeTrack({
          id: item.trackId,
          provider: "itunes",
          title: item.trackName,
          artists: item.artistName,
          album: item.collectionName,
          artworkUrl: item.artworkUrl100?.replace("100x100", "600x600"),
          durationMs: item.trackTimeMillis,
          pageUrl: item.trackViewUrl,
          audioUrl: item.previewUrl,
          playbackAvailability: item.previewUrl ? "preview" : "unavailable",
          explicit: item.trackExplicitness === "explicit",
          releaseDate: item.releaseDate,
          isrc: item.isrc,
        }),
      );
  },
};
