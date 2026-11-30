export type ProviderId = "itunes" | "youtube-music" | "jiosaavn";

export type PlaybackAvailability = "full" | "preview" | "unavailable";

export interface Track {
  id: string;
  provider: ProviderId;
  providerTrackId: string;
  title: string;
  artists: string[];
  album?: string;
  artworkUrl?: string;
  durationMs?: number;
  explicit?: boolean;
  pageUrl?: string;
  audioUrl?: string;
  playbackAvailability: PlaybackAvailability;
  isrc?: string;
  releaseDate?: string;
  artistId?: number;
  collectionId?: number;
}

export interface SearchOptions {
  limit?: number;
  signal?: AbortSignal;
}

export interface ProviderSearchResult {
  provider: ProviderId;
  tracks: Track[];
  error?: string;
}

export interface MusicProvider {
  readonly id: ProviderId;
  search(query: string, options?: SearchOptions): Promise<Track[]>;
}
