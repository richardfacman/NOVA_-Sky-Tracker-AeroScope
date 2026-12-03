import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}

/**
 * Formats a value or returns "Unavailable" if missing, null, or undefined.
 * Enforces Rule 4: Missing fields display as "Unavailable".
 */
export function formatOrUnavailable<T>(
  value: T | null | undefined,
  formatter?: (val: T) => string
): string {
  if (value === null || value === undefined || value === "") {
    return "Unavailable";
  }
  if (typeof value === "number" && isNaN(value)) {
    return "Unavailable";
  }
  if (formatter) {
    return formatter(value);
  }
  return String(value);
}
