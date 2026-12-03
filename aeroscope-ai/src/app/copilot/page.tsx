"use client";

import React, { useState } from "react";
import { Sparkles, Send, Bot, User, Cpu, AlertTriangle, ShieldCheck } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { ScrollArea } from "@/components/ui/scroll-area";
import { toast } from "sonner";

interface ChatMessage {
  id: string;
  role: "user" | "assistant";
  content: string;
  toolLogs?: { tool: string; result: string }[];
  citations?: string[];
  timestamp: string;
}

export default function CopilotPage() {
  const [messages, setMessages] = useState<ChatMessage[]>([
    {
      id: "welcome",
      role: "assistant",
      content:
        "Welcome to AeroScope AI Aviation Copilot. I am connected to live telemetry providers and NOAA AviationWeather.gov. How can I assist with flight vectors, airspace density, or METAR weather analysis today?",
      citations: ["AeroScope Spatial Engine"],
      timestamp: new Date().toLocaleTimeString(),
    },
  ]);
  const [inputQuery, setInputQuery] = useState("");
  const [loading, setLoading] = useState(false);
  const [selectedFlightId, setSelectedFlightId] = useState("a00001");

  const handleSendMessage = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!inputQuery.trim() || loading) return;

    const userMsg: ChatMessage = {
      id: `user-${Date.now()}`,
      role: "user",
      content: inputQuery,
      timestamp: new Date().toLocaleTimeString(),
    };

    setMessages((prev) => [...prev, userMsg]);
    setInputQuery("");
    setLoading(true);

    try {
      const history = [...messages, userMsg].map((m) => ({
        role: m.role,
        content: m.content,
      }));

      const res = await fetch("/api/copilot", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          messages: history,
          selectedFlightId,
        }),
      });

      const json = await res.json();

      if (!res.ok) {
        toast.error(json.error?.message || "Copilot query failed. Verify authentication.");
        setMessages((prev) => [
          ...prev,
          {
            id: `err-${Date.now()}`,
            role: "assistant",
            content: `Copilot Notice: ${json.error?.message || "Unable to reach Claude AI copilot service."}`,
            timestamp: new Date().toLocaleTimeString(),
          },
        ]);
        return;
      }

      const botMsg: ChatMessage = {
        id: `bot-${Date.now()}`,
        role: "assistant",
        content: json.data?.reply || "No reply generated.",
        toolLogs: json.data?.toolLogs || [],
        citations: json.data?.sourceCitations || ["AeroScope Spatial Engine"],
        timestamp: new Date().toLocaleTimeString(),
      };

      setMessages((prev) => [...prev, botMsg]);
    } catch {
      toast.error("Network error executing Copilot query.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6 max-w-5xl mx-auto flex flex-col h-[calc(100vh-8.5rem)]">
      {/* Header */}
      <div className="pb-3 border-b border-slate-800 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 shrink-0">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <Sparkles className="w-6 h-6 text-purple-400" />
            AI Aviation Copilot (Claude API)
          </h1>
          <p className="text-xs text-slate-400 mt-0.5">
            Server-side Tool Use (function calling) • Fact/Forecast separation • Source citations
          </p>
        </div>

        <div className="flex items-center gap-2">
          <Badge variant="outline" className="border-purple-500/30 text-purple-300 font-mono text-xs">
            Model: claude-3-5-sonnet-20241022
          </Badge>
        </div>
      </div>

      {/* Main Chat Box Container */}
      <div className="flex-1 bg-slate-900/70 border border-slate-800 rounded-xl overflow-hidden flex flex-col shadow-2xl">
        {/* Messages Scroll Area */}
        <ScrollArea className="flex-1 p-4">
          <div className="space-y-4">
            {messages.map((m) => (
              <div
                key={m.id}
                className={`flex gap-3 max-w-3xl ${
                  m.role === "user" ? "ml-auto flex-row-reverse" : "mr-auto"
                }`}
              >
                <div
                  className={`p-2 rounded-lg shrink-0 h-8 w-8 flex items-center justify-center ${
                    m.role === "user"
                      ? "bg-cyan-600 text-white"
                      : "bg-purple-600/20 border border-purple-500/30 text-purple-300"
                  }`}
                >
                  {m.role === "user" ? <User className="w-4 h-4" /> : <Bot className="w-4 h-4" />}
                </div>

                <div
                  className={`p-4 rounded-xl space-y-2 text-xs leading-relaxed ${
                    m.role === "user"
                      ? "bg-cyan-950/60 border border-cyan-500/30 text-slate-100"
                      : "bg-slate-950/80 border border-slate-800 text-slate-200"
                  }`}
                >
                  <div className="whitespace-pre-wrap">{m.content}</div>

                  {/* Tool Execution Logs */}
                  {m.toolLogs && m.toolLogs.length > 0 && (
                    <div className="pt-2 border-t border-slate-800 space-y-1">
                      <span className="text-[10px] font-mono text-purple-400 font-bold uppercase tracking-wider flex items-center gap-1">
                        <Cpu className="w-3 h-3" /> Tools Executed ({m.toolLogs.length})
                      </span>
                      {m.toolLogs.map((tl, i) => (
                        <div key={i} className="p-2 bg-slate-900 border border-slate-800 rounded font-mono text-[10px] text-slate-300">
                          <strong className="text-cyan-400">{tl.tool}()</strong> → {tl.result}
                        </div>
                      ))}
                    </div>
                  )}

                  {/* Citations & Timestamp Footer */}
                  {m.citations && (
                    <div className="pt-1.5 flex flex-wrap items-center justify-between text-[10px] text-slate-500 font-mono">
                      <span className="flex items-center gap-1">
                        <ShieldCheck className="w-3 h-3 text-emerald-400" /> Source: {m.citations.join(", ")}
                      </span>
                      <span>{m.timestamp}</span>
                    </div>
                  )}
                </div>
              </div>
            ))}

            {loading && (
              <div className="flex gap-3 mr-auto items-center text-xs text-purple-400 font-mono animate-pulse p-2">
                <Bot className="w-4 h-4" />
                <span>Copilot evaluating telemetry tools and executing query...</span>
              </div>
            )}
          </div>
        </ScrollArea>

        {/* Operational Compliance Banner */}
        <div className="p-2 bg-amber-950/20 border-t border-slate-800 text-[10px] text-amber-200/80 text-center flex items-center justify-center gap-1.5">
          <AlertTriangle className="w-3 h-3 text-amber-400 shrink-0" />
          <span>
            Copilot outputs are for situational awareness only. Answers cite retrieved data. Never replaces ATC or pilot operational briefing.
          </span>
        </div>

        {/* Input Form */}
        <form onSubmit={handleSendMessage} className="p-3 bg-slate-950 border-t border-slate-800 flex items-center gap-2">
          <Input
            value={inputQuery}
            onChange={(e) => setInputQuery(e.target.value)}
            placeholder="Ask Copilot (e.g. 'What is the altitude and weather for AAL100?', 'Get METAR for KJFK')..."
            className="bg-slate-900 border-slate-800 text-xs flex-1"
          />

          <div className="w-32 hidden sm:block">
            <Input
              value={selectedFlightId}
              onChange={(e) => setSelectedFlightId(e.target.value)}
              placeholder="Target Flight ID"
              className="bg-slate-900 border-slate-800 text-xs font-mono"
            />
          </div>

          <Button type="submit" disabled={loading} size="sm" className="bg-purple-600 hover:bg-purple-500 text-white gap-1.5 px-4">
            <Send className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">Send</span>
          </Button>
        </form>
      </div>
    </div>
  );
}
