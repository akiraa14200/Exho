import { itunesProvider } from "./providers/itunes";
import type { MusicProvider, ProviderSearchResult, SearchOptions, Track } from "./types";

const providers: MusicProvider[] = [itunesProvider];

export const musicApi = {
  async search(query: string, options: SearchOptions = {}): Promise<ProviderSearchResult[]> {
    const cleanedQuery = query.trim();
    if (!cleanedQuery) return [];

    return Promise.all(
      providers.map(async (provider): Promise<ProviderSearchResult> => {
        try {
          return {
            provider: provider.id,
            tracks: await provider.search(cleanedQuery, options),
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
    return results.flatMap((result) => result.tracks);
  },

  getProviders(): string[] {
    return providers.map((provider) => provider.id);
  },
};
