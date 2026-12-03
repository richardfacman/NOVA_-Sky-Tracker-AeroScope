"use client";

import React, { useState } from "react";
import { BookOpen, Languages, HelpCircle, CheckCircle, XCircle, RotateCcw } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";

interface QuizQuestion {
  questionEn: string;
  questionBn: string;
  optionsEn: string[];
  optionsBn: string[];
  correctIndex: number;
  explanationEn: string;
  explanationBn: string;
}

const QUIZ_QUESTIONS: QuizQuestion[] = [
  {
    questionEn: "What does ADS-B stand for in modern aviation surveillance?",
    questionBn: "আধুনিক বিমান নজরদারিতে ADS-B এর পূর্ণরূপ কী?",
    optionsEn: [
      "Automatic Dependent Surveillance-Broadcast",
      "Air Defense Safety Beacon",
      "Automated Distance Detection System",
      "Aircraft Directional Signal Base",
    ],
    optionsBn: [
      "Automatic Dependent Surveillance-Broadcast",
      "এয়ার ডিফেন্স সেফটি বিকন",
      "অটোমেটেড ডিস্টেন্স ডিটেকশন সিস্টেম",
      "এয়ারক্রাফট ডিরেকশনাল সিগন্যাল বেস",
    ],
    correctIndex: 0,
    explanationEn: "ADS-B relies on aircraft GPS positioning and broadcasts vector parameters every second.",
    explanationBn: "ADS-B বিমানের জিপিএস পজিশনিংয়ের ওপর নির্ভর করে প্রতি সেকেন্ডে ভৌগোলিক তথ্য সম্প্রচার করে।",
  },
  {
    questionEn: "In METAR weather reports, what does the code '10SM' indicate?",
    questionBn: "METAR আবহাওয়া রিপোর্টে '10SM' কোডের অর্থ কী?",
    optionsEn: [
      "10 Statute Miles visibility",
      "10 Surface Meters wind speed",
      "10 Standard Minutes delay",
      "10 Stratosphere Measurement level",
    ],
    optionsBn: [
      "১০ স্ট্যাটিউট মাইল দৃশ্যমানতা (Visibility)",
      "১০ সারফেস মিটার বাতাসের গতি",
      "১০ স্ট্যান্ডার্ড মিনিট বিলম্ব",
      "১০ স্ট্র্যাটোস্ফিয়ার পরিমাপ স্তর",
    ],
    correctIndex: 0,
    explanationEn: "10SM represents 10 Statute Miles of unobstructed horizontal visibility.",
    explanationBn: "10SM বলতে ১০ স্ট্যাটিউট মাইল অনুভূমিক দৃশ্যমানতা নির্দেশ করে।",
  },
  {
    questionEn: "Which emergency transponder squawk code indicates radio communication failure?",
    questionBn: "কোন ইমার্জেন্সি ট্রান্সপন্ডার স্কোয়াক কোড রেডিও যোগাযোগ ব্যর্থতা নির্দেশ করে?",
    optionsEn: ["7500", "7600", "7700", "1200"],
    optionsBn: ["৭৫০০", "৭৬০০", "৭৭০০", "১২০০"],
    correctIndex: 1,
    explanationEn: "7600 indicates Lost Communications (NORDO). 7500 is Hijack, 7700 is General Emergency.",
    explanationBn: "৭৬০০ রেডিও যোগাযোগ বিচ্ছিন্নতা প্রকাশ করে। ৭৫০০ হাইজ্যাক এবং ৭৭০০ সাধারণ জরুরি অবস্থা।",
  },
];

export default function LearnPage() {
  const [lang, setLang] = useState<"en" | "bn">("en");
  const [selectedAnswers, setSelectedAnswers] = useState<Record<number, number>>({});
  const [submitted, setSubmitted] = useState(false);

  const handleSelectOption = (qIdx: number, optIdx: number) => {
    if (submitted) return;
    setSelectedAnswers((prev) => ({ ...prev, [qIdx]: optIdx }));
  };

  const handleCalculateScore = () => {
    setSubmitted(true);
  };

  const handleResetQuiz = () => {
    setSelectedAnswers({});
    setSubmitted(false);
  };

  const score = Object.entries(selectedAnswers).reduce((acc, [qIdxStr, optIdx]) => {
    const qIdx = Number(qIdxStr);
    return optIdx === QUIZ_QUESTIONS[qIdx].correctIndex ? acc + 1 : acc;
  }, 0);

  return (
    <div className="space-y-6 max-w-5xl mx-auto">
      {/* Header with Language Toggle */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <BookOpen className="w-6 h-6 text-cyan-400" />
            {lang === "en" ? "Aviation Knowledge & Learning Portal" : "বিমানচালনা বিদ্যা ও শিক্ষা পোর্টাল"}
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            {lang === "en"
              ? "Master ADS-B telemetry, decode METAR/TAF weather strings, and test your aviation domain knowledge."
              : "এডিএস-বি ট্র্যাকিং, মেটার আবহাওয়া রিপোর্ট ডিকোডিং এবং বিমান চালনা জ্ঞান শিখুন।"}
          </p>
        </div>

        <Button
          onClick={() => setLang(lang === "en" ? "bn" : "en")}
          variant="outline"
          size="sm"
          className="border-slate-800 bg-slate-900 text-slate-200 text-xs gap-1.5"
        >
          <Languages className="w-4 h-4 text-cyan-400" />
          <span>{lang === "en" ? "বাংলা ভার্সন" : "English Version"}</span>
        </Button>
      </div>

      {/* Section 1: Aviation Glossary */}
      <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-4 shadow-xl">
        <h2 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2 border-b border-slate-800 pb-2">
          <BookOpen className="w-4 h-4 text-cyan-400" />
          {lang === "en" ? "Core Aviation Glossary" : "মূল বিমানচালনা পরিভাষা"}
        </h2>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-xs">
          <div className="p-3 bg-slate-950 border border-slate-800 rounded-lg space-y-1">
            <strong className="text-cyan-400 font-mono block">ADS-B (Automatic Dependent Surveillance-Broadcast)</strong>
            <p className="text-slate-300">
              {lang === "en"
                ? "Satellite GPS-guided surveillance technology broadcasting position, altitude, velocity, and tail number once per second."
                : "স্যাটেলাইট জিপিএস প্রযুক্তি যা প্রতি সেকেন্ডে বিমানের অবস্থান, উচ্চতা এবং গতি সম্প্রচার করে।"}
            </p>
          </div>

          <div className="p-3 bg-slate-950 border border-slate-800 rounded-lg space-y-1">
            <strong className="text-cyan-400 font-mono block">Squawk Code (Transponder Code)</strong>
            <p className="text-slate-300">
              {lang === "en"
                ? "4-digit octal transponder code assigned by ATC for radar identification (e.g., 7700 Emergency, 7600 Radio Loss, 7500 Hijack)."
                : "এটিসি দ্বারা নির্ধারিত ৪-সংখ্যার ট্রান্সপন্ডার কোড (যেমন ৭৭০০ জরুরি অবস্থা, ৭৬০০ রেডিও যোগাযোগ বিচ্ছিন্ন)।"}
            </p>
          </div>

          <div className="p-3 bg-slate-950 border border-slate-800 rounded-lg space-y-1">
            <strong className="text-cyan-400 font-mono block">METAR / TAF Weather Observation</strong>
            <p className="text-slate-300">
              {lang === "en"
                ? "Standardized encoded surface weather reports (METAR) and 24-30 hour terminal aerodrome forecasts (TAF)."
                : "মানসম্মত আবহাওয়া রিপোর্ট (METAR) এবং টার্মিনাল এরোড্রোম পূর্বাভাস (TAF)।"}
            </p>
          </div>

          <div className="p-3 bg-slate-950 border border-slate-800 rounded-lg space-y-1">
            <strong className="text-cyan-400 font-mono block">ICAO24 Transponder Hex Code</strong>
            <p className="text-slate-300">
              {lang === "en"
                ? "Unique 24-bit binary/hexadecimal address assigned to every registered airframe globally by ICAO."
                : "আইসিএও দ্বারা প্রতিটি নিবন্ধিত বিমানে বরাদ্দকৃত অনন্য ২৪-বিট হেক্সাডেসিমেল কোড।"}
            </p>
          </div>
        </div>
      </div>

      {/* Section 2: Interactive Quiz */}
      <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-5 shadow-xl">
        <div className="flex items-center justify-between border-b border-slate-800 pb-2">
          <h2 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
            <HelpCircle className="w-4 h-4 text-purple-400" />
            {lang === "en" ? "Interactive Aviation Knowledge Quiz" : "ইন্টারেক্টিভ এভিয়েশন নলেজ কুইজ"}
          </h2>

          {submitted && (
            <Badge variant="outline" className="font-mono text-cyan-300 border-cyan-500/30">
              {lang === "en" ? `Score: ${score} / ${QUIZ_QUESTIONS.length}` : `স্কোর: ${score} / ${QUIZ_QUESTIONS.length}`}
            </Badge>
          )}
        </div>

        <div className="space-y-6">
          {QUIZ_QUESTIONS.map((q, qIdx) => {
            const isCorrect = selectedAnswers[qIdx] === q.correctIndex;

            return (
              <div key={qIdx} className="p-4 bg-slate-950 border border-slate-800 rounded-xl space-y-3 text-xs">
                <p className="font-semibold text-white text-sm">
                  {qIdx + 1}. {lang === "en" ? q.questionEn : q.questionBn}
                </p>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                  {(lang === "en" ? q.optionsEn : q.optionsBn).map((opt, optIdx) => {
                    const selected = selectedAnswers[qIdx] === optIdx;
                    let optionStyle = "bg-slate-900 border-slate-800 text-slate-300 hover:bg-slate-800";

                    if (submitted) {
                      if (optIdx === q.correctIndex) {
                        optionStyle = "bg-emerald-950/60 border-emerald-500/50 text-emerald-200 font-bold";
                      } else if (selected && !isCorrect) {
                        optionStyle = "bg-red-950/60 border-red-500/50 text-red-200";
                      }
                    } else if (selected) {
                      optionStyle = "bg-cyan-950/80 border-cyan-500/50 text-cyan-200 font-bold";
                    }

                    return (
                      <button
                        key={optIdx}
                        onClick={() => handleSelectOption(qIdx, optIdx)}
                        className={`p-3 text-left border rounded-lg transition-colors font-mono ${optionStyle}`}
                      >
                        {opt}
                      </button>
                    );
                  })}
                </div>

                {submitted && (
                  <div className={`p-2.5 rounded-lg flex items-start gap-2 text-[11px] ${
                    isCorrect ? "bg-emerald-950/40 text-emerald-300 border border-emerald-500/30" : "bg-red-950/40 text-red-300 border border-red-500/30"
                  }`}>
                    {isCorrect ? <CheckCircle className="w-4 h-4 text-emerald-400 shrink-0 mt-0.5" /> : <XCircle className="w-4 h-4 text-red-400 shrink-0 mt-0.5" />}
                    <div>
                      <strong className="block mb-0.5">{isCorrect ? (lang === "en" ? "Correct!" : "সঠিক উত্তর!") : (lang === "en" ? "Incorrect" : "ভুল উত্তর")}</strong>
                      <span>{lang === "en" ? q.explanationEn : q.explanationBn}</span>
                    </div>
                  </div>
                )}
              </div>
            );
          })}
        </div>

        <div className="flex items-center justify-between pt-2">
          {!submitted ? (
            <Button
              onClick={handleCalculateScore}
              disabled={Object.keys(selectedAnswers).length === 0}
              className="bg-purple-600 hover:bg-purple-500 text-white font-semibold text-xs px-6"
            >
              {lang === "en" ? "Submit Answers" : "উত্তর জমা দিন"}
            </Button>
          ) : (
            <Button
              onClick={handleResetQuiz}
              variant="outline"
              className="border-slate-800 bg-slate-900 text-slate-200 text-xs gap-1.5"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              <span>{lang === "en" ? "Retake Quiz" : "পুনরায় কুইজ দিন"}</span>
            </Button>
          )}
        </div>
      </div>
    </div>
  );
}
