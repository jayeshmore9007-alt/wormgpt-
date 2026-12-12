import express from "express";
import cors from "cors";
import helmet from "helmet";
import rateLimit from "express-rate-limit";
import { GoogleGenAI } from "@google/genai";

const app = express();
app.use(helmet());
app.use(cors({ origin: process.env.ALLOWED_ORIGIN || "*" }));
app.use(express.json({ limit: "32kb" }));
app.use(rateLimit({ windowMs: 60_000, limit: 20, standardHeaders: true, legacyHeaders: false }));

app.get("/health", (_req, res) => res.json({ ok: true, service: "WormAI Studio API" }));

app.post("/api/chat", async (req, res) => {
  try {
    const prompt = typeof req.body?.prompt === "string" ? req.body.prompt.trim() : "";
    if (!prompt || prompt.length > 12000) return res.status(400).json({ error: "Prompt must be 1–12000 characters." });
    if (!process.env.GEMINI_API_KEY) return res.status(503).json({ error: "Gemini API is not configured on the server." });

    const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY });
    const result = await ai.models.generateContent({
      model: process.env.GEMINI_MODEL || "gemini-2.5-flash",
      contents: prompt
    });
    res.json({ text: result.text || "Gemini returned an empty response." });
  } catch (error) {
    console.error("Gemini request failed:", error?.message || error);
    res.status(502).json({ error: "Gemini request failed. Check server logs and API quota." });
  }
});

const port = Number(process.env.PORT || 3000);
app.listen(port, () => console.log(`WormAI API listening on ${port}`));
