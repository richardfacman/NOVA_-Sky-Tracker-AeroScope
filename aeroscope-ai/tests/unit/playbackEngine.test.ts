import { describe, it, expect, beforeEach } from "vitest";
import { PlaybackEngine } from "@/lib/playbackEngine";
import { PlaybackWaypoint } from "@/providers/flights/HistoricalProvider";

describe("Flight Playback State Machine Unit Tests", () => {
  let engine: PlaybackEngine;
  const mockWaypoints: PlaybackWaypoint[] = Array.from({ length: 10 }, (_, i) => ({
    timestamp: 1740000000000 + i * 60000,
    lat: 40.0 + i * 0.1,
    lon: -74.0 + i * 0.1,
    altitudeFt: 1000 + i * 1000,
    groundSpeedKt: 200 + i * 20,
    headingDeg: 90,
    verticalRateFpm: 500,
  }));

  beforeEach(() => {
    engine = new PlaybackEngine(mockWaypoints);
  });

  it("1. Initialization: Starts paused at index 0 with default 1x speed", () => {
    const state = engine.getState();
    expect(state.isPlaying).toBe(false);
    expect(state.currentIndex).toBe(0);
    expect(state.speedMultiplier).toBe(1);
    expect(state.totalWaypoints).toBe(10);
    expect(engine.getCurrentWaypoint()?.altitudeFt).toBe(1000);
  });

  it("2. Play / Pause / Toggle: Correctly transitions playback state", () => {
    engine.play();
    expect(engine.getState().isPlaying).toBe(true);

    engine.pause();
    expect(engine.getState().isPlaying).toBe(false);

    engine.togglePlay();
    expect(engine.getState().isPlaying).toBe(true);
  });

  it("3. Seek & Progress: Seeks accurately by index or 0..1 ratio", () => {
    engine.seek(5);
    expect(engine.getState().currentIndex).toBe(5);
    expect(engine.getCurrentWaypoint()?.altitudeFt).toBe(6000);

    engine.seek(0.8); // 80% progress of 9 intervals = index 7
    expect(engine.getState().currentIndex).toBe(7);
  });

  it("4. Speed Control & Ticking: Steps forward by speed multiplier on tick", () => {
    engine.setSpeed(5);
    expect(engine.getState().speedMultiplier).toBe(5);

    engine.play();
    engine.tick(); // advances 5 steps
    expect(engine.getState().currentIndex).toBe(5);
  });

  it("5. Rewind & End Boundary: Stops playing at end boundary and resets on rewind", () => {
    engine.seek(8);
    engine.play();
    engine.tick(); // Advances to index 9 (last waypoint)

    expect(engine.getState().currentIndex).toBe(9);
    expect(engine.getState().isPlaying).toBe(false);

    engine.rewind();
    expect(engine.getState().currentIndex).toBe(0);
    expect(engine.getState().isPlaying).toBe(false);
  });
});
