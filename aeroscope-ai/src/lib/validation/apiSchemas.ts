import { z } from "zod";

const numberParam = (minVal: number, maxVal: number) =>
  z.preprocess(
    (val) => (val === null || val === "" || val === undefined || isNaN(Number(val)) ? undefined : Number(val)),
    z.number({ required_error: "Parameter is required." }).min(minVal).max(maxVal)
  );

export const BoundsQuerySchema = z
  .object({
    north: numberParam(-90, 90),
    south: numberParam(-90, 90),
    east: numberParam(-180, 180),
    west: numberParam(-180, 180),
  })
  .refine((data) => data.north >= data.south, {
    message: "North latitude must be greater than or equal to South latitude.",
    path: ["north"],
  })
  .refine(
    (data) => {
      const latSpan = data.north - data.south;
      const lonSpan = Math.abs(data.east - data.west);
      return latSpan * lonSpan <= 10000;
    },
    {
      message: "Bounding box query exceeds maximum allowed area limit (10,000 sq degrees).",
      path: ["bounds"],
    }
  );

export const BboxStringSchema = z.string().refine((val) => {
  const parts = val.split(",").map(Number);
  if (parts.length !== 4) return false;
  const [minLon, minLat, maxLon, maxLat] = parts;
  return (
    !isNaN(minLon) && minLon >= -180 && minLon <= 180 &&
    !isNaN(minLat) && minLat >= -90 && minLat <= 90 &&
    !isNaN(maxLon) && maxLon >= -180 && maxLon <= 180 &&
    !isNaN(maxLat) && maxLat >= -90 && maxLat <= 90 &&
    maxLat >= minLat
  );
}, {
  message: "Invalid bbox format. Expected 'minLon,minLat,maxLon,maxLat' with valid coordinates.",
});

export const SearchQuerySchema = z.object({
  q: z.string().max(100).default(""),
});

export const FlightIdParamSchema = z.object({
  id: z.string().min(1).max(100),
});

export interface ApiResponseEnvelope<T> {
  data: T;
  mode: "live" | "demo";
  source: "LIVE" | "DEMO" | "STALE";
  fetchedAt: number;
  sourceTimestamp: number;
  stale: boolean;
}

export interface ApiErrorEnvelope {
  error: {
    code: string;
    message: string;
    actionableSteps?: string[];
  };
}
