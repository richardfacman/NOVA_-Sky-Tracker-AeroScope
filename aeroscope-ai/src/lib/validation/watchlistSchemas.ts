import { z } from "zod";

export const CreateWatchlistSchema = z.object({
  name: z.string().min(1).max(255),
  description: z.string().max(1000).optional(),
  isDefault: z.boolean().default(false),
});

export const AddWatchlistItemSchema = z.object({
  targetType: z.enum(["AIRCRAFT", "AIRLINE", "AIRPORT", "SQUAWK"]),
  targetValue: z.string().min(1).max(100),
  notes: z.string().max(500).optional(),
});

export const CreateAlertRuleSchema = z.object({
  title: z.string().min(1).max(255),
  alertType: z.enum(["FLIGHT_STATUS_CHANGE", "SCHEDULE_UPDATE", "WEATHER_CHANGE", "SQUAWK_EMERGENCY"]),
  conditionJson: z.record(z.unknown()),
  isEnabled: z.boolean().default(true),
});
