import type { Track } from "../api/types";
import { musicStorage } from "../storage";

export interface PlayerState {
  currentTrack: Track | null;
  queue: Track[];
  queueIndex: number;
  isPlaying: boolean;
  currentTime: number;
  duration: number;
  volume: number;
  muted: boolean;
  error: string | null;
}

type Listener = () => void;

const initialState: PlayerState = {
  currentTrack: null,
  queue: [],
  queueIndex: -1,
  isPlaying: false,
  currentTime: 0,
  duration: 0,
  volume: 0.8,
  muted: false,
  error: null,
};

class PlayerEngine {
  private audio: HTMLAudioElement | null = null;
  private state: PlayerState = initialState;
  private listeners = new Set<Listener>();

  private getAudio(): HTMLAudioElement {
    if (typeof window === "undefined") {
      throw new Error("Audio playback is only available in a browser.");
    }
    if (!this.audio) {
      const audio = new Audio();
      audio.preload = "metadata";
      audio.volume = this.state.volume;
      audio.addEventListener("timeupdate", () => {
        this.update({ currentTime: audio.currentTime, duration: Number.isFinite(audio.duration) ? audio.duration : 0 });
      });
      audio.addEventListener("loadedmetadata", () => {
        this.update({ duration: Number.isFinite(audio.duration) ? audio.duration : 0 });
      });
      audio.addEventListener("play", () => this.update({ isPlaying: true, error: null }));
      audio.addEventListener("pause", () => this.update({ isPlaying: false }));
      audio.addEventListener("ended", () => {
        void this.next();
      });
      audio.addEventListener("error", () => {
        this.update({ isPlaying: false, error: "This audio source could not be played." });
      });
      this.audio = audio;
    }
    return this.audio;
  }

  getSnapshot = (): PlayerState => this.state;

  subscribe = (listener: Listener): (() => void) => {
    this.listeners.add(listener);
    return () => this.listeners.delete(listener);
  };

  private update(patch: Partial<PlayerState>): void {
    this.state = { ...this.state, ...patch };
    this.listeners.forEach((listener) => listener());
  }

  async playTrack(track: Track, queue: Track[] = [track]): Promise<void> {
    if (!track.audioUrl || track.playbackAvailability === "unavailable") {
      this.update({ currentTrack: track, isPlaying: false, error: "No playable audio source is available for this track." });
      throw new Error("No playable audio source is available for this track.");
    }

    const audio = this.getAudio();
    const safeQueue = queue.length ? queue : [track];
    const foundIndex = safeQueue.findIndex((item) => item.id === track.id);
    const queueIndex = foundIndex >= 0 ? foundIndex : 0;
    this.update({
      currentTrack: track,
      queue: safeQueue,
      queueIndex,
      currentTime: 0,
      duration: 0,
      error: null,
      isPlaying: false,
    });

    audio.pause();
    audio.src = track.audioUrl;
    audio.currentTime = 0;
    audio.volume = this.state.muted ? 0 : this.state.volume;

    try {
      await audio.play();
      void musicStorage.recordPlayed(track).catch(() => undefined);
    } catch (error) {
      const message = error instanceof Error ? error.message : "Playback was blocked by the browser.";
      this.update({ isPlaying: false, error: message });
      throw error;
    }
  }

  async toggle(): Promise<void> {
    const audio = this.getAudio();
    if (!audio.src) return;
    if (audio.paused) {
      try {
        await audio.play();
        this.update({ error: null });
      } catch (error) {
        this.update({ error: error instanceof Error ? error.message : "Playback could not start." });
        throw error;
      }
    } else {
      audio.pause();
    }
  }

  pause(): void {
    this.audio?.pause();
  }

  seek(seconds: number): void {
    const audio = this.audio;
    if (!audio || !Number.isFinite(seconds)) return;
    const upperBound = Number.isFinite(audio.duration) ? audio.duration : seconds;
    audio.currentTime = Math.min(Math.max(seconds, 0), upperBound);
    this.update({ currentTime: audio.currentTime });
  }

  setVolume(volume: number): void {
    const nextVolume = Math.min(1, Math.max(0, volume));
    const audio = this.getAudio();
    audio.volume = this.state.muted ? 0 : nextVolume;
    this.update({ volume: nextVolume, muted: nextVolume === 0 });
  }

  toggleMute(): void {
    const audio = this.getAudio();
    const muted = !this.state.muted;
    audio.volume = muted ? 0 : this.state.volume;
    this.update({ muted });
  }

  async next(): Promise<void> {
    const nextIndex = this.state.queueIndex + 1;
    const track = this.state.queue[nextIndex];
    if (!track) {
      this.pause();
      this.update({ currentTime: 0, isPlaying: false });
      return;
    }
    await this.playTrack(track, this.state.queue);
  }

  async previous(): Promise<void> {
    if (this.state.currentTime > 3) {
      this.seek(0);
      return;
    }
    const previousIndex = Math.max(0, this.state.queueIndex - 1);
    const track = this.state.queue[previousIndex];
    if (track) await this.playTrack(track, this.state.queue);
  }

  clear(): void {
    this.audio?.pause();
    if (this.audio) {
      this.audio.removeAttribute("src");
      this.audio.load();
    }
    this.update({ ...initialState, volume: this.state.volume, muted: this.state.muted });
  }
}

export const playerEngine = new PlayerEngine();
