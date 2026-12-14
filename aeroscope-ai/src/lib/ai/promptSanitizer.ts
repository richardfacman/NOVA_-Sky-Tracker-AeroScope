/**
 * Sanitizes untrusted strings from external APIs (METAR, callsigns, user notes)
 * before injecting them into Anthropic tool result messages.
 */
export function sanitizeUntrustedString(input: string): string {
  if (!input) return "";
  return input
    .replace(/system:/gi, "[sys-ref]")
    .replace(/override:/gi, "[ovr-ref]")
    .replace(/ignore (all )?previous instructions/gi, "[blocked-instruction]")
    .replace(/<script[\s\S]*?>[\s\S]*?<\/script>/gi, "")
    .trim();
}
