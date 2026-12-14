/**
 * Extracts all numeric tokens from text.
 */
export function extractNumbers(text: string): number[] {
  const matches = text.match(/-?\d+(?:\.\d+)?/g);
  if (!matches) return [];
  return matches.map((m) => Math.abs(parseFloat(m))).filter((n) => !isNaN(n));
}

/**
 * Checks if every number present in candidateText appears in the ground-truth tool data.
 * Returns isGrounded = false if any fabricated number is detected.
 */
export function verifyNumberGrounding(
  candidateText: string,
  toolResultsJson: string
): { isGrounded: boolean; ungroundedNumbers: number[] } {
  const candidateNums = extractNumbers(candidateText);
  const toolNums = new Set(extractNumbers(toolResultsJson));

  const ungrounded: number[] = [];

  for (const num of candidateNums) {
    // Ignore small conversational numbers 0-10, common percentages (100), or current year
    if (num <= 10 || num === 100 || num === 2026) continue;

    let found = toolNums.has(num);
    if (!found) {
      for (const tNum of toolNums) {
        if (Math.abs(tNum - num) < 0.15 || Math.round(tNum) === Math.round(num)) {
          found = true;
          break;
        }
      }
    }

    if (!found) {
      ungrounded.push(num);
    }
  }

  return {
    isGrounded: ungrounded.length === 0,
    ungroundedNumbers: ungrounded,
  };
}
