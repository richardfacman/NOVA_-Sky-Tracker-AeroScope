export type UserRole = "user" | "admin";
export type UserPlan = "explorer" | "plus" | "researcher" | "professional";

export type FeatureKey =
  | "live_telemetry"
  | "export_geojson"
  | "custom_alerts"
  | "historical_playback"
  | "ai_copilot_unlimited"
  | "admin_portal";

export const PLAN_FEATURES: Record<UserPlan, FeatureKey[]> = {
  explorer: ["live_telemetry"],
  plus: ["live_telemetry", "export_geojson", "custom_alerts"],
  researcher: ["live_telemetry", "export_geojson", "custom_alerts", "historical_playback"],
  professional: [
    "live_telemetry",
    "export_geojson",
    "custom_alerts",
    "historical_playback",
    "ai_copilot_unlimited",
  ],
};

export function hasEntitlement(plan: UserPlan, role: UserRole, feature: FeatureKey): boolean {
  if (feature === "admin_portal") {
    return role === "admin";
  }
  const allowedFeatures = PLAN_FEATURES[plan] || PLAN_FEATURES.explorer;
  return allowedFeatures.includes(feature);
}
