"use client";

import React from "react";
import { Newspaper, ExternalLink, Calendar } from "lucide-react";
import { Badge } from "@/components/ui/badge";

interface NewsItem {
  id: string;
  title: string;
  summary: string;
  category: string;
  publishedAt: string;
  source: string;
  isSample: boolean;
}

const NEWS_FEED: NewsItem[] = [
  {
    id: "news_01",
    title: "FAA Modernizes Ground-Based ADS-B Surveillance Towers Across North America",
    summary: "The FAA announces NextGen surveillance upgrades replacing legacy secondary surveillance radars with space-based and terrestrial ADS-B receivers.",
    category: "Air Traffic Management",
    publishedAt: "2026-03-01 14:30 UTC",
    source: "AeroScope Aviation News Dispatch",
    isSample: true,
  },
  {
    id: "news_02",
    title: "ICAO Issues Updated Guidance on Transatlantic High-Level Airspace (NAT HLA)",
    summary: "New flight planning procedures and reduced lateral separation minima implemented across North Atlantic oceanic flight corridors.",
    category: "Oceanic Airspace",
    publishedAt: "2026-03-01 11:15 UTC",
    source: "ICAO Global Air Navigation Bulletin",
    isSample: true,
  },
  {
    id: "news_03",
    title: "NOAA Aviation Weather Center Enhances High-Resolution NEXRAD Radar Tiles",
    summary: "Updated 1-minute precipitation radar tile maps integrated across major international terminal airspace areas.",
    category: "Aviation Weather",
    publishedAt: "2026-02-28 18:45 UTC",
    source: "Aviation Weather Center Dispatch",
    isSample: true,
  },
];

export default function NewsPage() {
  return (
    <div className="space-y-6 max-w-5xl mx-auto">
      {/* Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <Newspaper className="w-6 h-6 text-cyan-400" />
            Aviation News & Advisory Feed
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Industry dispatches, FAA NOTAM advisories, and airspace surveillance news updates.
          </p>
        </div>
      </div>

      {/* News Feed List */}
      <div className="space-y-4">
        {NEWS_FEED.map((news) => (
          <div key={news.id} className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-3 shadow-xl text-xs">
            <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-800/80 pb-2">
              <div className="flex items-center gap-2">
                <Badge variant="outline" className="border-cyan-500/30 text-cyan-300 font-mono text-[10px]">
                  {news.category}
                </Badge>
                {news.isSample && (
                  <Badge variant="warning" className="font-mono text-[10px]">
                    SAMPLE CONTENT
                  </Badge>
                )}
              </div>

              <span className="text-[10px] text-slate-500 font-mono flex items-center gap-1">
                <Calendar className="w-3 h-3 text-slate-500" /> {news.publishedAt}
              </span>
            </div>

            <div className="space-y-1.5">
              <h2 className="text-base font-bold text-white tracking-tight leading-snug flex items-center gap-2">
                {news.title}
                <ExternalLink className="w-3.5 h-3.5 text-slate-500 shrink-0" />
              </h2>
              <p className="text-slate-300 leading-relaxed text-xs">{news.summary}</p>
            </div>

            <div className="pt-2 flex justify-between items-center text-[10px] text-slate-500 font-mono">
              <span>Publisher: {news.source}</span>
              <span className="text-cyan-400 font-semibold cursor-pointer hover:underline">Read Full Article $\to$</span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
