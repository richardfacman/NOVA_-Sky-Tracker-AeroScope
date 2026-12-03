"use client";

import { useEffect } from "react";
import { ErrorState } from "@/components/shared/ErrorState";

export default function Error({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  useEffect(() => {
    console.error("Application error:", error);
  }, [error]);

  return (
    <div className="min-h-[60vh] flex items-center justify-center p-6">
      <ErrorState
        title="Application Exception"
        message={error.message || "An unexpected error occurred while rendering this page."}
        onRetry={() => reset()}
      />
    </div>
  );
}
