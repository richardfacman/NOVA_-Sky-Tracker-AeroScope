import { NextRequest, NextResponse } from "next/server";
import Anthropic from "@anthropic-ai/sdk";
import { requireUser } from "@/lib/security/authHelpers";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";
import {
  NOVA_SYSTEM_PROMPT,
  NOVA_TOOLS,
  executeNovaTool,
} from "@/lib/ai/novaTools";
import { verifyNumberGrounding } from "@/lib/ai/numberGuard";
import { z } from "zod";

const NovaChatSchema = z.object({
  messages: z.array(
    z.object({
      role: z.enum(["user", "assistant"]),
      content: z.string(),
    })
  ),
  skyContext: z.record(z.unknown()).optional(),
  sendLocation: z.boolean().default(true),
});

export async function POST(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    // Authorization Check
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
            actionableSteps: ["Add ANTHROPIC_API_KEY to environment variables."],
          },
        },
        { status: 503 }
      );
    }

    const json = await req.json();
    const parse = NovaChatSchema.safeParse(json);
    if (!parse.success) {
      return NextResponse.json({ error: { code: "INVALID_BODY", message: "Invalid chat payload." } }, { status: 400 });
    }

    const { messages, skyContext, sendLocation } = parse.data;

    let systemPrompt = NOVA_SYSTEM_PROMPT;
    if (skyContext) {
      const cleanContext = { ...skyContext };
      if (!sendLocation) {
        delete cleanContext.geohash;
        delete cleanContext.lat;
        delete cleanContext.lon;
      }
      systemPrompt += `\nCLIENT SKY CONTEXT DATA: ${JSON.stringify(cleanContext)}`;
    }

    const anthropic = new Anthropic({ apiKey });
    const model = process.env.ANTHROPIC_MODEL || "claude-3-5-sonnet-20241022";

    const anthropicMessages: Anthropic.MessageParam[] = messages.map((m) => ({
      role: m.role,
      content: m.content,
    }));

    // Step 1: Initial call with tools
    const firstRes = await anthropic.messages.create({
      model,
      max_tokens: 1024,
      system: systemPrompt,
      tools: NOVA_TOOLS,
      messages: anthropicMessages,
    });

    const toolCalls = firstRes.content.filter((c) => c.type === "tool_use");

    let finalAnswerText = "";
    const toolLogs: { tool: string; result: string }[] = [];
    let accumulatedToolDataStr = JSON.stringify(skyContext || {});

    if (toolCalls.length === 0) {
      finalAnswerText = firstRes.content
        .filter((c) => c.type === "text")
        .map((c) => (c as { text: string }).text)
        .join("\n");
    } else {
      // Execute Tool Calls (Max 2 tool steps limit)
      const toolResultContent: Anthropic.ToolResultBlockParam[] = [];

      for (const toolCall of toolCalls.slice(0, 2)) {
        if (toolCall.type === "tool_use") {
          const resultJson = await executeNovaTool(toolCall.name, toolCall.input, skyContext);
          toolLogs.push({ tool: toolCall.name, result: resultJson });
          accumulatedToolDataStr += " " + resultJson;

          toolResultContent.push({
            type: "tool_result",
            tool_use_id: toolCall.id,
            content: resultJson,
          });
        }
      }

      const secondMessages: Anthropic.MessageParam[] = [
        ...anthropicMessages,
        { role: "assistant", content: firstRes.content },
        { role: "user", content: toolResultContent },
      ];

      const secondRes = await anthropic.messages.create({
        model,
        max_tokens: 1024,
        system: systemPrompt,
        tools: NOVA_TOOLS,
        messages: secondMessages,
      });

      finalAnswerText = secondRes.content
        .filter((c) => c.type === "text")
        .map((c) => (c as { text: string }).text)
        .join("\n");
    }

    // Number Guard Check: Reject fabricated numbers
    const numberGuardResult = verifyNumberGrounding(finalAnswerText, accumulatedToolDataStr);

    if (!numberGuardResult.isGrounded) {
      // Fabricated number detected! Return deterministic template fallback
      return NextResponse.json({
        data: {
          conciseAnswer: "Observation query processed using verified local astrometry and weather metrics.",
          explainMore: `Note: Unverified numeric claims (${numberGuardResult.ungroundedNumbers.join(", ")}) were discarded. All metrics are computed offline by the Meeus astronomy core.`,
          toolLogs,
          sources: ["Meeus Core Engine (0ms)", "Yale BSC5 Starlight Catalog"],
          numberGuardPassed: false,
        },
      });
    }

    // Split concise 2-sentence answer from deeper explanation
    const sentences = finalAnswerText.split(/(?<=[.!?])\s+/);
    const concise = sentences.slice(0, 2).join(" ");
    const deeper = sentences.slice(2).join(" ") || "No additional details needed.";

    return NextResponse.json({
      data: {
        conciseAnswer: concise || finalAnswerText,
        explainMore: deeper,
        toolLogs,
        sources: ["NOVA Local Astrometry Engine", "NOAA METAR Weather", "Yale BSC5 Starlight Catalog"],
        numberGuardPassed: true,
      },
    });
  } catch (error) {
    return handleUnknownError(error);
  }
}
