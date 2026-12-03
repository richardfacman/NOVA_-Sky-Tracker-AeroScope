import { NextRequest, NextResponse } from "next/server";
import Anthropic from "@anthropic-ai/sdk";
import { requireUser } from "@/lib/security/authHelpers";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";
import {
  SYSTEM_PROMPT,
  ANTHROPIC_COPILOT_TOOLS,
  executeCopilotTool,
} from "@/lib/ai/copilotTools";
import { z } from "zod";

const CopilotRequestBodySchema = z.object({
  messages: z.array(
    z.object({
      role: z.enum(["user", "assistant"]),
      content: z.string(),
    })
  ),
  selectedFlightId: z.string().optional(),
});

export async function POST(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    // Authorization Check: Allow if authenticated user OR valid CRON_SECRET header
    const cronHeader = req.headers.get("x-cron-secret") || req.headers.get("authorization")?.replace("Bearer ", "");
    const expectedCronSecret = process.env.CRON_SECRET;
    const isCronAuthorized = expectedCronSecret && cronHeader === expectedCronSecret;

    if (!isCronAuthorized) {
      const userOrRes = await requireUser();
      if (userOrRes instanceof NextResponse) return userOrRes;
    }

    const apiKey = process.env.ANTHROPIC_API_KEY || process.env.CLAUDE_API_KEY;
    if (!apiKey) {
      return NextResponse.json(
        {
          error: {
            code: "SETUP_REQUIRED",
            message: "Anthropic API key is missing on the server.",
            actionableSteps: [
              "Add ANTHROPIC_API_KEY=your_key_here to .env.local",
              "Restart the Next.js development server.",
            ],
          },
        },
        { status: 503 }
      );
    }

    const json = await req.json();
    const parseResult = CopilotRequestBodySchema.safeParse(json);
    if (!parseResult.success) {
      return NextResponse.json(
        { error: { code: "INVALID_BODY", message: "Invalid copilot message payload." } },
        { status: 400 }
      );
    }

    const { messages, selectedFlightId } = parseResult.data;

    // Inject system context if flight selected
    let contextPrompt = SYSTEM_PROMPT;
    if (selectedFlightId) {
      contextPrompt += `\nCURRENT SELECTED TARGET IN UI: Flight ID "${selectedFlightId}". Query tool get_flight_detail for telemetry parameters if relevant.`;
    }

    const anthropic = new Anthropic({ apiKey });

    // Construct message history for Anthropic API
    const anthropicMessages: Anthropic.MessageParam[] = messages.map((m) => ({
      role: m.role,
      content: m.content,
    }));

    const model = process.env.ANTHROPIC_MODEL || "claude-sonnet-5-5";

    // 1st Assistant Call with Tools
    const firstResponse = await anthropic.messages.create({
      model,
      max_tokens: 1024,
      system: contextPrompt,
      tools: ANTHROPIC_COPILOT_TOOLS,
      messages: anthropicMessages,
    });

    const toolCalls = firstResponse.content.filter((c) => c.type === "tool_use");

    if (toolCalls.length === 0) {
      // Direct text response
      const textBlocks = firstResponse.content
        .filter((c) => c.type === "text")
        .map((c) => (c as { text: string }).text)
        .join("\n");

      return NextResponse.json({
        data: {
          reply: textBlocks,
          toolLogs: [],
          sourceCitations: ["AeroScope Telemetry Engine"],
        },
      });
    }

    // Execute Tool Calls and build tool_result messages
    const toolLogs: { tool: string; result: string }[] = [];
    const toolResultContent: Anthropic.ToolResultBlockParam[] = [];

    for (const toolCall of toolCalls) {
      if (toolCall.type === "tool_use") {
        const resultJson = await executeCopilotTool(toolCall.name, toolCall.input);
        toolLogs.push({ tool: toolCall.name, result: resultJson });

        toolResultContent.push({
          type: "tool_result",
          tool_use_id: toolCall.id,
          content: resultJson,
        });
      }
    }

    // 2nd Assistant Call with Tool Results
    const secondMessages: Anthropic.MessageParam[] = [
      ...anthropicMessages,
      { role: "assistant", content: firstResponse.content },
      { role: "user", content: toolResultContent },
    ];

    const finalResponse = await anthropic.messages.create({
      model,
      max_tokens: 1024,
      system: contextPrompt,
      tools: ANTHROPIC_COPILOT_TOOLS,
      messages: secondMessages,
    });

    const finalReply = finalResponse.content
      .filter((c) => c.type === "text")
      .map((c) => (c as { text: string }).text)
      .join("\n");

    return NextResponse.json({
      data: {
        reply: finalReply,
        toolLogs,
        sourceCitations: ["AeroScope Telemetry Provider", "AviationWeather.gov / NOAA"],
      },
    });
  } catch (error) {
    return handleUnknownError(error);
  }
}
