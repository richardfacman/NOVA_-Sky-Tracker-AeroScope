"use client";

import React, { useState, useEffect, useRef } from "react";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Search, X, Plane, Loader2 } from "lucide-react";
import { AircraftPosition } from "@/types";

export interface FilterState {
  searchQuery: string;
  airline: string;
  minAltitude: string;
  maxAltitude: string;
  minSpeed: string;
  maxSpeed: string;
  status: string;
}

interface FlightFiltersProps {
  filters: FilterState;
  onFilterChange: (filters: Partial<FilterState>) => void;
  onResetFilters: () => void;
  availableAirlines: string[];
  onSelectSearchResult?: (aircraft: AircraftPosition) => void;
}

export function FlightFilters({
  filters,
  onFilterChange,
  onResetFilters,
  availableAirlines,
  onSelectSearchResult,
}: FlightFiltersProps) {
  const [searchResults, setSearchResults] = useState<AircraftPosition[]>([]);
  const [searching, setSearching] = useState(false);
  const [dropdownOpen, setDropdownOpen] = useState(false);
  const searchContainerRef = useRef<HTMLDivElement>(null);

  const hasActiveFilters =
    filters.searchQuery ||
    filters.airline !== "ALL" ||
    filters.minAltitude ||
    filters.maxAltitude ||
    filters.minSpeed ||
    filters.maxSpeed ||
    filters.status !== "ALL";

  // Debounced search query fetch to /api/flights/search
  useEffect(() => {
    const q = filters.searchQuery.trim();
    if (q.length < 2) {
      setSearchResults([]);
      setDropdownOpen(false);
      return;
    }

    setSearching(true);
    const timer = setTimeout(async () => {
      try {
        const res = await fetch(`/api/flights/search?q=${encodeURIComponent(q)}`);
        const json = await res.json();
        if (res.ok && Array.isArray(json.data)) {
          setSearchResults(json.data);
          setDropdownOpen(json.data.length > 0);
        }
      } catch {
        setSearchResults([]);
      } finally {
        setSearching(false);
      }
    }, 300);

    return () => clearTimeout(timer);
  }, [filters.searchQuery]);

  // Click outside to close search dropdown
  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (searchContainerRef.current && !searchContainerRef.current.contains(e.target as Node)) {
        setDropdownOpen(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const handleSelectResult = (aircraft: AircraftPosition) => {
    setDropdownOpen(false);
    if (onSelectSearchResult) {
      onSelectSearchResult(aircraft);
    }
  };

  return (
    <div className="p-3 bg-slate-900/90 backdrop-blur-md border border-slate-800 rounded-xl space-y-3 shadow-lg">
      <div className="flex flex-wrap items-center gap-3">
        {/* Debounced Search Input with Results Dropdown */}
        <div ref={searchContainerRef} className="relative flex-1 min-w-[220px]">
          <Search className="absolute left-2.5 top-2.5 w-4 h-4 text-slate-500" />
          <Input
            value={filters.searchQuery}
            onChange={(e) => onFilterChange({ searchQuery: e.target.value })}
            placeholder="Search flight, callsign, tail, airline, airport..."
            className="pl-9 pr-8 h-9 bg-slate-950 border-slate-800 text-xs"
          />
          {searching && (
            <Loader2 className="absolute right-2.5 top-2.5 w-4 h-4 text-cyan-400 animate-spin" />
          )}

          {/* Search Dropdown */}
          {dropdownOpen && searchResults.length > 0 && (
            <div className="absolute z-50 left-0 right-0 mt-1.5 bg-slate-950 border border-slate-800 rounded-xl shadow-2xl max-h-60 overflow-y-auto p-1 font-mono text-xs">
              {searchResults.map((item) => (
                <button
                  key={item.id}
                  onClick={() => handleSelectResult(item)}
                  className="w-full text-left p-2 hover:bg-slate-900 rounded-lg flex items-center justify-between text-slate-200 transition-colors"
                >
                  <div className="flex items-center gap-2">
                    <Plane className="w-3.5 h-3.5 text-cyan-400" />
                    <span className="font-bold text-white">{item.callsign || item.flightNumber || item.id}</span>
                    {item.operator && <span className="text-slate-400 text-[10px]">({item.operator})</span>}
                  </div>
                  <span className="text-[10px] text-slate-500">
                    {item.origin || "?"} → {item.destination || "?"}
                  </span>
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Airline / Operator Filter */}
        <div className="w-40">
          <Select
            value={filters.airline}
            onValueChange={(val) => onFilterChange({ airline: val })}
          >
            <SelectTrigger className="h-9 bg-slate-950 border-slate-800 text-xs">
              <SelectValue placeholder="All Airlines" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Airlines</SelectItem>
              {availableAirlines.map((airline) => (
                <SelectItem key={airline} value={airline}>
                  {airline}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        {/* Status Filter */}
        <div className="w-36">
          <Select
            value={filters.status}
            onValueChange={(val) => onFilterChange({ status: val })}
          >
            <SelectTrigger className="h-9 bg-slate-950 border-slate-800 text-xs">
              <SelectValue placeholder="All Statuses" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Statuses</SelectItem>
              <SelectItem value="EN_ROUTE">En Route</SelectItem>
              <SelectItem value="SCHEDULED">Scheduled</SelectItem>
              <SelectItem value="DEPARTED">Departed</SelectItem>
              <SelectItem value="LANDED">Landed</SelectItem>
            </SelectContent>
          </Select>
        </div>

        {/* Altitude Range Inputs */}
        <div className="flex items-center gap-1">
          <Input
            type="number"
            value={filters.minAltitude}
            onChange={(e) => onFilterChange({ minAltitude: e.target.value })}
            placeholder="Min Alt (ft)"
            className="w-24 h-9 bg-slate-950 border-slate-800 text-xs font-mono"
          />
          <span className="text-slate-600 text-xs">-</span>
          <Input
            type="number"
            value={filters.maxAltitude}
            onChange={(e) => onFilterChange({ maxAltitude: e.target.value })}
            placeholder="Max Alt (ft)"
            className="w-24 h-9 bg-slate-950 border-slate-800 text-xs font-mono"
          />
        </div>

        {/* Speed Range Inputs */}
        <div className="flex items-center gap-1">
          <Input
            type="number"
            value={filters.minSpeed}
            onChange={(e) => onFilterChange({ minSpeed: e.target.value })}
            placeholder="Min Spd (kts)"
            className="w-24 h-9 bg-slate-950 border-slate-800 text-xs font-mono"
          />
          <span className="text-slate-600 text-xs">-</span>
          <Input
            type="number"
            value={filters.maxSpeed}
            onChange={(e) => onFilterChange({ maxSpeed: e.target.value })}
            placeholder="Max Spd (kts)"
            className="w-24 h-9 bg-slate-950 border-slate-800 text-xs font-mono"
          />
        </div>

        {/* Reset Button */}
        {hasActiveFilters && (
          <Button
            onClick={onResetFilters}
            variant="ghost"
            size="sm"
            className="h-9 px-2.5 text-xs text-slate-400 hover:text-white hover:bg-slate-800"
          >
            <X className="w-3.5 h-3.5 mr-1" />
            Reset
          </Button>
        )}
      </div>
    </div>
  );
}
