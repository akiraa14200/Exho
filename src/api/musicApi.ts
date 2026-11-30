import { itunesProvider } from "./providers/itunes";
import type { MusicProvider, ProviderSearchResult, SearchOptions, Track } from "./types";

const providers: MusicProvider[] = [itunesProvider];

function deduplicateTracks(tracks: Track[]): Track[] {
  const seen = new Set<string>();
  return tracks.filter((track) => {
    const key = track.isrc?.toLowerCase() || `${track.title.toLowerCase()}|${track.artists.join(",").toLowerCase()}`;
    if (seen.has(key)) return false;
    seen.add(key);
    return true;
  });
}

export const musicApi = {
  async search(query: string, options: SearchOptions = {}): Promise<ProviderSearchResult[]> {
    const cleanedQuery = query.trim();
    if (!cleanedQuery) return [];

    return Promise.all(
      providers.map(async (provider): Promise<ProviderSearchResult> => {
        try {
          const tracks = await provider.search(cleanedQuery, options);
          return {
            provider: provider.id,
            tracks: deduplicateTracks(tracks),
          };
        } catch (error) {
          return {
            provider: provider.id,
            tracks: [],
            error: error instanceof Error ? error.message : "Unknown provider error",
          };
        }
      }),
    );
  },

  async searchTracks(query: string, options: SearchOptions = {}): Promise<Track[]> {
    const results = await this.search(query, options);
    return deduplicateTracks(results.flatMap((result) => result.tracks));
  },

  async lookupArtist(artistId: number, options: SearchOptions = {}): Promise<Track[]> {
    return deduplicateTracks(await itunesProvider.lookupArtist(artistId, options));
  },

  async lookupAlbum(collectionId: number, options: SearchOptions = {}): Promise<Track[]> {
    return deduplicateTracks(await itunesProvider.lookupAlbum(collectionId, options));
  },

  getProviders(): string[] {
    return providers.map((provider) => provider.id);
  },
};
