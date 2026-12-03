import { PlaybackWaypoint } from "@/providers/flights/HistoricalProvider";

export interface PlaybackState {
  isPlaying: boolean;
  currentIndex: number;
  speedMultiplier: number;
  currentTime: number;
  totalWaypoints: number;
}

export class PlaybackEngine {
  private waypoints: PlaybackWaypoint[] = [];
  private isPlaying = false;
  private currentIndex = 0;
  private speedMultiplier = 1;

  constructor(waypoints: PlaybackWaypoint[] = []) {
    this.setWaypoints(waypoints);
  }

  public setWaypoints(waypoints: PlaybackWaypoint[]): void {
    this.waypoints = waypoints;
    this.currentIndex = 0;
    this.isPlaying = false;
  }

  public play(): void {
    if (this.waypoints.length === 0) return;
    if (this.currentIndex >= this.waypoints.length - 1) {
      this.currentIndex = 0; // Restart from start if at end
    }
    this.isPlaying = true;
  }

  public pause(): void {
    this.isPlaying = false;
  }

  public togglePlay(): void {
    if (this.isPlaying) {
      this.pause();
    } else {
      this.play();
    }
  }

  public rewind(): void {
    this.currentIndex = 0;
    this.isPlaying = false;
  }

  public setSpeed(multiplier: number): void {
    if ([1, 2, 5, 10, 30].includes(multiplier)) {
      this.speedMultiplier = multiplier;
    }
  }

  public seek(indexOrProgress: number): void {
    if (this.waypoints.length === 0) return;

    if (indexOrProgress >= 0 && indexOrProgress < 1) {
      // Treat as progress 0..1
      this.currentIndex = Math.floor(indexOrProgress * (this.waypoints.length - 1));
    } else {
      // Treat as direct index
      this.currentIndex = Math.min(
        Math.max(0, Math.floor(indexOrProgress)),
        this.waypoints.length - 1
      );
    }
  }

  public tick(): void {
    if (!this.isPlaying || this.waypoints.length === 0) return;

    const step = Math.max(1, Math.round(this.speedMultiplier));
    this.currentIndex += step;

    if (this.currentIndex >= this.waypoints.length - 1) {
      this.currentIndex = this.waypoints.length - 1;
      this.isPlaying = false; // End reached
    }
  }

  public getCurrentWaypoint(): PlaybackWaypoint | null {
    if (this.waypoints.length === 0) return null;
    return this.waypoints[this.currentIndex] || null;
  }

  public getState(): PlaybackState {
    const currentWp = this.getCurrentWaypoint();
    return {
      isPlaying: this.isPlaying,
      currentIndex: this.currentIndex,
      speedMultiplier: this.speedMultiplier,
      currentTime: currentWp ? currentWp.timestamp : 0,
      totalWaypoints: this.waypoints.length,
    };
  }

  public getWaypoints(): PlaybackWaypoint[] {
    return this.waypoints;
  }
}
