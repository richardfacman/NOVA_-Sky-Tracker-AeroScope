import { render, screen } from "@testing-library/react";
import { describe, it, expect } from "vitest";
import { DataSourceBadge } from "./DataSourceBadge";
import { FreshnessLabel } from "./FreshnessLabel";
import { EmptyState } from "./EmptyState";
import { ErrorState } from "./ErrorState";

describe("DataSourceBadge Component", () => {
  it("renders LIVE badge correctly", () => {
    render(<DataSourceBadge type="LIVE" />);
    expect(screen.getByText("LIVE")).toBeInTheDocument();
  });

  it("renders DEMO DATA badge correctly", () => {
    render(<DataSourceBadge type="DEMO" />);
    expect(screen.getByText("DEMO DATA")).toBeInTheDocument();
  });

  it("renders STALE badge correctly", () => {
    render(<DataSourceBadge type="STALE" />);
    expect(screen.getByText("STALE")).toBeInTheDocument();
  });
});

describe("FreshnessLabel Component", () => {
  it("displays elapsed seconds correctly", () => {
    const tenSecondsAgo = Date.now() - 10000;
    render(<FreshnessLabel timestamp={tenSecondsAgo} autoUpdate={false} />);
    expect(screen.getByText(/Updated 10s ago/i)).toBeInTheDocument();
  });

  it("displays Unavailable when timestamp is missing", () => {
    render(<FreshnessLabel timestamp={null} />);
    expect(screen.getByText(/Updated Unavailable/i)).toBeInTheDocument();
  });
});

describe("EmptyState Component", () => {
  it("renders title and description", () => {
    render(
      <EmptyState
        title="No Flights Found"
        description="Try adjusting your airspace search filters."
      />
    );
    expect(screen.getByText("No Flights Found")).toBeInTheDocument();
    expect(screen.getByText("Try adjusting your airspace search filters.")).toBeInTheDocument();
  });
});

describe("ErrorState Component", () => {
  it("renders error message and retry button when onRetry is passed", () => {
    render(
      <ErrorState
        message="Failed to connect to ADS-B network"
        onRetry={() => {}}
      />
    );
    expect(screen.getByText("Failed to connect to ADS-B network")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: /retry/i })).toBeInTheDocument();
  });
});
