import React, { useEffect, useState } from 'react';
import {
  AlertTriangle,
  BedDouble,
  Check,
  CheckCircle2,
  Clock,
  CupSoda,
  Droplets,
  Flame,
  Hexagon,
  Hourglass,
  Info,
  Milk,
  Pause,
  Play,
  RotateCcw,
  Scale,
  ShieldAlert,
  Snowflake,
  Sparkles,
  Sprout,
  Utensils,
  Wheat,
} from 'lucide-react';

const LIQUID_ICONS: Record<string, React.ComponentType<{ className?: string }>> = {
  ushnodaka: Flame,
  takra: CupSoda,
  dadhi: Snowflake,
  madhu: Hexagon,
  ghrita: Sparkles,
  godugdha: Milk,
};
import {
  KITCHEN_LIQUID_RULES,
  NITYA_SEVANIYA_STAPLES,
  PULSE_OPTIONS,
  VIRUDDHA_FOOD_ITEMS,
  VIRUDDHA_REFERENCE_PAIRS,
} from '../data/ashtangaData';
import {
  ActiveLanghanaState,
  ActivePulseSoakState,
  ActiveTimerState,
  MealsSubTab,
  ReadingDensity,
} from '../types/wellness';
import {
  checkViruddhaAhara,
  computeSoakStartTime,
  formatDuration,
} from '../utils/ayurvedaLogic';
import { CardCitation } from './CardCitation';
import { SanskritTerm } from './SanskritTerm';

interface MealsViewProps {
  activeSubTab: MealsSubTab;
  readingDensity: ReadingDensity;
  onChangeSubTab: (tab: MealsSubTab) => void;
  waterTimer: ActiveTimerState;
  mealActiveSince: number | null;
  waterCompletedToday: number;
  langhanaCompletedToday: boolean;
  pulseSoakedToday: boolean;
  onStartMeal: () => void;
  onFinishMealStartWaterTimer: () => void;
  onTogglePauseWaterTimer: () => void;
  onResetWaterTimer: () => void;
  onCompleteWaterTimerEarly: () => void;
  onRecordViruddhaCheck: () => void;
  langhana: ActiveLanghanaState;
  onUpdateLanghana: (next: ActiveLanghanaState) => void;
  onLogLanghanaComplete: () => void;
  pulseSoak: ActivePulseSoakState;
  onUpdatePulseSoak: (next: ActivePulseSoakState) => void;
  onMarkPulseSoakedToday: () => void;
}

export const MealsView: React.FC<MealsViewProps> = ({
  activeSubTab,
  readingDensity,
  onChangeSubTab,
  waterTimer,
  mealActiveSince,
  waterCompletedToday,
  langhanaCompletedToday,
  pulseSoakedToday,
  onStartMeal,
  onFinishMealStartWaterTimer,
  onTogglePauseWaterTimer,
  onResetWaterTimer,
  onCompleteWaterTimerEarly,
  onRecordViruddhaCheck,
  langhana,
  onUpdateLanghana,
  onLogLanghanaComplete,
  pulseSoak,
  onUpdatePulseSoak,
  onMarkPulseSoakedToday,
}) => {
  const isCompact = readingDensity === 'compact';
  const [tickNow, setTickNow] = useState<number>(() => Date.now());
  const [activeStomachPart, setActiveStomachPart] = useState<'solid' | 'liquid' | 'empty'>('solid');

  // Viruddha Ahara dual-picker state (defaults to Raw Honey + Hot Meal so user immediately sees grounded logic)
  const [itemA, setItemA] = useState<string>('raw-honey');
  const [itemB, setItemB] = useState<string>('hot-meal');

  useEffect(() => {
    const id = window.setInterval(() => setTickNow(Date.now()), 1000);
    return () => window.clearInterval(id);
  }, []);

  // Live remaining seconds for 60-min Post-Meal Water Timer
  const waterRemainingSecs = waterTimer.running && waterTimer.endTimestamp
    ? Math.max(0, Math.ceil((waterTimer.endTimestamp - tickNow) / 1000))
    : waterTimer.remainingSeconds;
  const waterElapsedSecs = waterTimer.totalSeconds - waterRemainingSecs;
  const waterProgressPct = Math.min(100, (waterElapsedSecs / waterTimer.totalSeconds) * 100);
  const reached45MinMark = waterElapsedSecs >= 45 * 60;

  // Live Langhana Fast Timer
  const langhanaTargetSecs = langhana.targetHours * 3600;
  const langhanaElapsedSecs =
    langhana.active && langhana.startedAt
      ? Math.max(0, Math.floor((tickNow - langhana.startedAt) / 1000))
      : 0;
  const langhanaRemainingSecs = Math.max(0, langhanaTargetSecs - langhanaElapsedSecs);
  const langhanaProgressPct = Math.min(100, (langhanaElapsedSecs / langhanaTargetSecs) * 100);

  const verdict = checkViruddhaAhara(itemA, itemB);

  const selectedPulse =
    PULSE_OPTIONS.find((p) => p.id === pulseSoak.pulseId) ?? PULSE_OPTIONS[0];
  const recommendedSoakTime = computeSoakStartTime(pulseSoak.cookTime, pulseSoak.soakHours);

  const handlePickerChange = (which: 'A' | 'B', val: string) => {
    if (which === 'A') setItemA(val);
    else setItemB(val);
    onRecordViruddhaCheck();
  };

  // Format 60-minute countdown consistently as MM:SS (e.g. 60:00 -> 59:59 -> 00:00)
  const formatWaterCountdown = (secs: number) => {
    const safe = Math.max(0, Math.floor(secs));
    const mins = Math.floor(safe / 60);
    const remSecs = safe % 60;
    return `${String(mins).padStart(2, '0')}:${String(remSecs).padStart(2, '0')}`;
  };

  return (
    <div className="space-y-8">
      {/* Page Header & 3 Sub-Tabs */}
      <section className="flex flex-col xl:flex-row xl:items-end justify-between gap-4 border-b border-[#E5E7EB] pb-6">
        <div className="space-y-1.5">
          <CardCitation
            citation="Ashtanga Hridayam · Sutrasthana Ch. 5, 6, 7, 8 & 14"
            secondary="Jala, Matrashitiya, Viruddha Ahara & Langhana"
          />
          <h1 className="text-3xl sm:text-4xl font-semibold tracking-tight text-[#1F2937]">
            Meals, Water & Digestive Fire
          </h1>
        </div>

        {/* 3 Sub-Tab Controls — Full-width stack on phones, crisp single horizontal row on sm+ */}
        <div
          role="tablist"
          aria-label="Meals and Water tools"
          className="flex flex-col sm:inline-flex sm:flex-row sm:flex-nowrap w-full sm:w-auto p-1 rounded-lg bg-[#ECEEE9] border border-[#E5E7EB] self-start xl:self-auto shrink-0 gap-1 sm:gap-0"
        >
          <button
            type="button"
            role="tab"
            aria-selected={activeSubTab === 'water'}
            onClick={() => onChangeSubTab('water')}
            className={`min-h-[42px] w-full sm:w-auto px-3.5 py-2 rounded-md text-sm font-medium transition-colors whitespace-nowrap shrink-0 inline-flex items-center justify-start sm:justify-center gap-1.5 ${
              activeSubTab === 'water'
                ? 'bg-[#1B4332] text-white'
                : 'text-[#1F2937] hover:text-[#1B4332]'
            }`}
          >
            <Droplets className="w-4 h-4 shrink-0" aria-hidden="true" />
            <span>Water & 4-Part Stomach</span>
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={activeSubTab === 'viruddha'}
            onClick={() => onChangeSubTab('viruddha')}
            className={`min-h-[42px] w-full sm:w-auto px-3.5 py-2 rounded-md text-sm font-medium transition-colors whitespace-nowrap shrink-0 inline-flex items-center justify-start sm:justify-center gap-1.5 ${
              activeSubTab === 'viruddha'
                ? 'bg-[#1B4332] text-white'
                : 'text-[#1F2937] hover:text-[#1B4332]'
            }`}
          >
            <Scale className="w-4 h-4 shrink-0" aria-hidden="true" />
            <span>Viruddha Ahara Checker</span>
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={activeSubTab === 'langhana'}
            onClick={() => onChangeSubTab('langhana')}
            className={`min-h-[42px] w-full sm:w-auto px-3.5 py-2 rounded-md text-sm font-medium transition-colors whitespace-nowrap shrink-0 inline-flex items-center justify-start sm:justify-center gap-1.5 ${
              activeSubTab === 'langhana'
                ? 'bg-[#1B4332] text-white'
                : 'text-[#1F2937] hover:text-[#1B4332]'
            }`}
          >
            <Hourglass className="w-4 h-4 shrink-0" aria-hidden="true" />
            <span>Langhana & Pulses</span>
          </button>
        </div>
      </section>

      {/* SUB-TAB 1: 60-Min Post-Meal Water Timer + 4-Part Stomach Diagram + 6 Kitchen Liquid Rules */}
      {activeSubTab === 'water' && (
        <div className="space-y-8">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
            {/* 60-Minute Post-Meal Water Timer */}
            <section
              aria-label="60-Minute Post-Meal Water Timer"
              className="lg:col-span-6 bg-white border border-[#E5E7EB] rounded-xl p-6 flex flex-col justify-between gap-5"
            >
              <div className="space-y-1">
                <CardCitation
                  citation="Ashtanga Hridayam · Sutrasthana Ch. 5"
                  secondary={`Bhukta-Madhya Ambupana · ${waterCompletedToday} logged today`}
                />
                <h2 className="text-2xl font-semibold text-[#1F2937] flex items-start gap-2">
                  <Droplets className="w-5 h-5 text-[#1B4332] shrink-0 mt-1" aria-hidden="true" />
                  <span>60-Min Post-Meal Water Timer</span>
                </h2>
              </div>

              <div className="p-5 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] space-y-4">
                {mealActiveSince ? (
                  <div className="text-center space-y-2">
                    <p className="text-xs font-semibold text-[#B45309]">
                      Meal in Progress — Sip Small Amounts of Warm Water (Sama)
                    </p>
                    <p className="font-mono text-3xl font-semibold text-[#1B4332] tabular-nums">
                      {formatDuration(Math.max(0, Math.floor((tickNow - mealActiveSince) / 1000)))}
                    </p>
                    <p className="text-xs text-[#4B5563]">
                      Small warm sips between bites moisten food and keep Agni balanced. Tap below
                      when you finish eating to start the 60-minute digestion window.
                    </p>
                  </div>
                ) : (
                  <div className="text-center space-y-3">
                    <p
                      data-testid="water-timer-display"
                      className="font-mono text-4xl font-semibold text-[#1B4332] tabular-nums"
                    >
                      {formatWaterCountdown(waterRemainingSecs)}
                    </p>
                    {/* Progress Bar with 45-min marker */}
                    <div className="relative w-full h-2.5 rounded-full bg-[#E5E7EB] overflow-hidden">
                      <div
                        className="h-full bg-[#1B4332] transition-all duration-300"
                        style={{ width: `${waterProgressPct}%` }}
                      />
                      <div
                        title="45-minute minimum window"
                        className="absolute top-0 bottom-0 left-[75%] w-0.5 bg-[#B45309]"
                      />
                    </div>
                    <div className="flex items-center justify-between text-[11px] font-mono text-[#4B5563] tabular-nums">
                      <span>0m (Meal End)</span>
                      <span className="text-[#B45309] font-semibold">45m Min</span>
                      <span>60m Full Glass</span>
                    </div>
                    <p className="text-xs text-[#4B5563]">
                      {waterRemainingSecs === 0
                        ? '60 minutes complete! You may now drink a full glass of lukewarm water.'
                        : reached45MinMark
                          ? '45-minute threshold reached — digestion is settling; full glass ready soon.'
                          : waterTimer.running
                            ? 'Hold off on a full glass of water so post-meal Agni stays strong and avoids Ama.'
                            : 'Log meal start or finish to protect digestive fire after eating.'}
                    </p>
                  </div>
                )}
              </div>

              {/* Timer Action Controls */}
              <div className="flex flex-wrap items-center gap-2">
                {!mealActiveSince && !waterTimer.running && waterRemainingSecs === waterTimer.totalSeconds && (
                  <>
                    <button
                      type="button"
                      onClick={onStartMeal}
                      className="flex-1 min-h-[44px] px-4 py-2 rounded-lg border border-[#1B4332]/30 text-[#1B4332] text-sm font-medium hover:bg-[#E9F0EC] transition-colors whitespace-nowrap"
                    >
                      Start Meal (Sip Warm)
                    </button>
                    <button
                      type="button"
                      onClick={onFinishMealStartWaterTimer}
                      className="flex-1 min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] transition-colors whitespace-nowrap inline-flex items-center justify-center gap-2"
                    >
                      <Play className="w-4 h-4" aria-hidden="true" />
                      Start 60-Min Timer
                    </button>
                  </>
                )}

                {mealActiveSince && (
                  <button
                    type="button"
                    onClick={onFinishMealStartWaterTimer}
                    className="w-full min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] transition-colors inline-flex items-center justify-center gap-2"
                  >
                    <Clock className="w-4 h-4" aria-hidden="true" />
                    Meal Finished — Start 60-Min Water Countdown
                  </button>
                )}

                {!mealActiveSince && !waterTimer.running && waterRemainingSecs === 0 && (
                  <button
                    type="button"
                    onClick={onResetWaterTimer}
                    className="w-full min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] transition-colors inline-flex items-center justify-center gap-2"
                  >
                    <RotateCcw className="w-4 h-4" aria-hidden="true" />
                    Reset Timer for Next Meal
                  </button>
                )}

                {!mealActiveSince &&
                  (waterTimer.running ||
                    (waterRemainingSecs < waterTimer.totalSeconds && waterRemainingSecs > 0)) && (
                    <>
                      <button
                        type="button"
                        onClick={onTogglePauseWaterTimer}
                        className="flex-1 min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] transition-colors inline-flex items-center justify-center gap-2"
                      >
                        {waterTimer.running ? (
                          <>
                            <Pause className="w-4 h-4" aria-hidden="true" />
                            Pause
                          </>
                        ) : (
                          <>
                            <Play className="w-4 h-4" aria-hidden="true" />
                            Resume
                          </>
                        )}
                      </button>
                      <button
                        type="button"
                        onClick={onCompleteWaterTimerEarly}
                        className="min-h-[44px] px-4 py-2 rounded-lg border border-[#1B4332]/30 text-[#1B4332] text-sm font-medium hover:bg-[#E9F0EC] transition-colors whitespace-nowrap"
                      >
                        Log Complete
                      </button>
                      <button
                        type="button"
                        onClick={onResetWaterTimer}
                        aria-label="Reset 60-minute post-meal water timer"
                        className="min-h-[44px] min-w-[44px] px-3 py-2 rounded-lg border border-[#E5E7EB] text-[#1F2937] hover:bg-[#F3F4F1] inline-flex items-center justify-center"
                      >
                        <RotateCcw className="w-4 h-4" aria-hidden="true" />
                      </button>
                    </>
                  )}
              </div>

              {/* Classical Quote + Morning Water (Ushapana) Distinction */}
              {!isCompact && (
                <div className="pt-3 border-t border-[#E5E7EB] space-y-2 text-xs text-[#4B5563] leading-relaxed">
                  <p>
                    <span className="font-serif italic text-[#1B4332]">
                      “Sama-sthula-krisha bhukta-madhyanta-prathamambupah”
                    </span>{' '}
                    — Excess water before eating weakens <SanskritTerm term="Agni" /> (Krisha);
                    small warm sips during keep balance (Sama); excess water right after causes{' '}
                    <SanskritTerm term="Ama" /> and weight gain (Sthula).
                  </p>
                  <p>
                    <span className="font-semibold text-[#1F2937]">Morning Water (Ushapana):</span>{' '}
                    Ashtanga Hridayam does not mandate large-volume morning water for everyone—prefer
                    1–2 glasses of lukewarm water (never ice-cold) and leave a gap before breakfast.
                  </p>
                </div>
              )}
            </section>

            {/* 4-Part Stomach Diagram (Matrashitiya) */}
            <section
              aria-label="4-Part Stomach Rule Diagram"
              className="lg:col-span-6 bg-white border border-[#E5E7EB] rounded-xl p-6 flex flex-col justify-between gap-5"
            >
              <div className="space-y-1">
                <CardCitation
                  citation="Ashtanga Hridayam · Sutrasthana Ch. 8"
                  secondary="Matrashitiya · Eating Discipline"
                />
                <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                  <Utensils className="w-5 h-5 text-[#B45309]" aria-hidden="true" />
                  The 4-Part Stomach Rule
                </h2>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-12 gap-5 items-center">
                {/* Interactive 4-Part Anatomical Vessel SVG */}
                <div className="sm:col-span-5 flex justify-center">
                  <svg
                    viewBox="0 0 180 220"
                    className="w-44 h-52"
                    role="img"
                    aria-label="4-part stomach diagram: 2 parts solid food (50%), 1 part warm liquid (25%), 1 part empty air space (25%)"
                  >
                    {/* Outer Vessel Outline */}
                    <rect
                      x="22"
                      y="14"
                      width="136"
                      height="192"
                      rx="42"
                      fill="#F3F4F1"
                      stroke="#1B4332"
                      strokeWidth="2.5"
                    />
                    <clipPath id="stomachClip">
                      <rect x="24" y="16" width="132" height="188" rx="40" />
                    </clipPath>

                    <g clipPath="url(#stomachClip)">
                      {/* Top Quarter (1 Part): Empty Air Space */}
                      <rect
                        x="24"
                        y="16"
                        width="132"
                        height="47"
                        fill={activeStomachPart === 'empty' ? '#FEF3E2' : '#F3F4F1'}
                        className="cursor-pointer transition-colors"
                        onClick={() => setActiveStomachPart('empty')}
                      />
                      {/* Second Quarter (1 Part): Liquids */}
                      <rect
                        x="24"
                        y="63"
                        width="132"
                        height="47"
                        fill={activeStomachPart === 'liquid' ? '#B45309' : '#D98A3A'}
                        fillOpacity={activeStomachPart === 'liquid' ? 0.3 : 0.2}
                        className="cursor-pointer transition-colors"
                        onClick={() => setActiveStomachPart('liquid')}
                      />
                      {/* Bottom Half (2 Parts): Solid Food */}
                      <rect
                        x="24"
                        y="110"
                        width="132"
                        height="94"
                        fill={activeStomachPart === 'solid' ? '#1B4332' : '#1B4332'}
                        fillOpacity={activeStomachPart === 'solid' ? 0.25 : 0.14}
                        className="cursor-pointer transition-colors"
                        onClick={() => setActiveStomachPart('solid')}
                      />
                      {/* Dashed Quarter Dividers */}
                      <line x1="24" y1="63" x2="156" y2="63" stroke="#1B4332" strokeDasharray="4 4" strokeOpacity="0.4" />
                      <line x1="24" y1="110" x2="156" y2="110" stroke="#1B4332" strokeDasharray="4 4" strokeOpacity="0.5" />
                      <line x1="24" y1="157" x2="156" y2="157" stroke="#1B4332" strokeDasharray="3 5" strokeOpacity="0.25" />
                    </g>

                    {/* Clear Labels inside SVG */}
                    <text x="90" y="42" textAnchor="middle" className="fill-[#1F2937] text-[11px] font-semibold pointer-events-none">
                      1 Part · Empty (25%)
                    </text>
                    <text x="90" y="90" textAnchor="middle" className="fill-[#92400E] text-[11px] font-semibold pointer-events-none">
                      1 Part · Liquids (25%)
                    </text>
                    <text x="90" y="152" textAnchor="middle" className="fill-[#1B4332] text-[12px] font-semibold pointer-events-none">
                      2 Parts · Solid Food
                    </text>
                    <text x="90" y="168" textAnchor="middle" className="fill-[#1B4332] text-[10px] font-mono pointer-events-none">
                      (50%)
                    </text>
                  </svg>
                </div>

                {/* Interactive Legend & Rules */}
                <div className="sm:col-span-7 space-y-2.5">
                  <button
                    type="button"
                    onClick={() => setActiveStomachPart('solid')}
                    className={`w-full p-3 rounded-lg border text-left transition-colors ${
                      activeStomachPart === 'solid'
                        ? 'bg-[#E9F0EC] border-[#1B4332]'
                        : 'bg-white border-[#E5E7EB] hover:bg-[#F3F4F1]'
                    }`}
                  >
                    <p className="text-sm font-semibold text-[#1B4332]">2 Parts Solid Food (50%)</p>
                    <p className="text-xs text-[#4B5563] mt-0.5">
                      Warm grains, soaked dal, and cooked seasonal vegetables. Stop heavy foods at
                      half satiation.
                    </p>
                  </button>

                  <button
                    type="button"
                    onClick={() => setActiveStomachPart('liquid')}
                    className={`w-full p-3 rounded-lg border text-left transition-colors ${
                      activeStomachPart === 'liquid'
                        ? 'bg-[#FEF3E2] border-[#B45309]'
                        : 'bg-white border-[#E5E7EB] hover:bg-[#F3F4F1]'
                    }`}
                  >
                    <p className="text-sm font-semibold text-[#B45309]">1 Part Warm Liquids (25%)</p>
                    <p className="text-xs text-[#4B5563] mt-0.5">
                      Small sips of lukewarm water, warm dal broth, or spiced buttermilk (Takra) at
                      lunch.
                    </p>
                  </button>

                  <button
                    type="button"
                    onClick={() => setActiveStomachPart('empty')}
                    className={`w-full p-3 rounded-lg border text-left transition-colors ${
                      activeStomachPart === 'empty'
                        ? 'bg-[#F3F4F1] border-[#1F2937]'
                        : 'bg-white border-[#E5E7EB] hover:bg-[#F3F4F1]'
                    }`}
                  >
                    <p className="text-sm font-semibold text-[#1F2937]">1 Part Empty Space (25%)</p>
                    <p className="text-xs text-[#4B5563] mt-0.5">
                      Left completely open so digestive gases and enzymes can churn freely without
                      bloating.
                    </p>
                  </button>
                </div>
              </div>

              <div className="pt-3 border-t border-[#E5E7EB] text-xs text-[#4B5563] leading-relaxed">
                <span className="font-semibold text-[#1F2937]">Signs of Complete Digestion:</span>{' '}
                Eat only after the previous meal digests—look for lightness in the abdomen, clear
                burps, clean natural appetite, and steady energy.
              </div>
            </section>
          </div>

          {/* 6 Kitchen Liquid Rules from Sutrasthana Ch. 5 */}
          <section aria-label="6 Kitchen Liquid Rules" className="space-y-4">
            <div className="space-y-1">
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 5"
                secondary="Dravadravya Vijnaniya · 6 Everyday Kitchen Liquids"
              />
              <h2 className="text-2xl font-semibold text-[#1F2937]">
                Six Classical Kitchen Liquid Rules
              </h2>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {KITCHEN_LIQUID_RULES.map((item) => {
                const LiquidIcon = LIQUID_ICONS[item.id] ?? Droplets;
                return (
                  <article
                    key={item.id}
                    className="bg-white border border-[#E5E7EB] rounded-xl p-5 flex flex-col justify-between gap-3"
                  >
                    <div className="space-y-2">
                      <div className="flex items-center justify-between gap-2">
                        <h3 className="text-lg font-semibold text-[#1F2937] inline-flex items-center gap-2">
                          <span
                            aria-hidden="true"
                            className="w-7 h-7 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] flex items-center justify-center text-[#1B4332] shrink-0"
                          >
                            <LiquidIcon className="w-4 h-4" />
                          </span>
                          <span>{item.liquid}</span>
                        </h3>
                        <span className="font-serif italic text-sm text-[#B45309]">
                          {item.sanskrit}
                        </span>
                      </div>
                      <p className="text-sm text-[#1F2937] leading-relaxed">{item.classicalRule}</p>
                      {!isCompact && (
                        <p className="text-xs text-[#4B5563] leading-relaxed">
                          <span className="font-semibold text-[#1B4332]">Why it matters: </span>
                          {item.whyItMatters}
                        </p>
                      )}
                    </div>
                    <CardCitation citation={item.citation} className="pt-2 border-t border-[#E5E7EB]" />
                  </article>
                );
              })}
            </div>
          </section>
        </div>
      )}

      {/* SUB-TAB 2: Viruddha Ahara Dual-Picker Checker */}
      {activeSubTab === 'viruddha' && (
        <div className="space-y-8">
          <section
            aria-label="Viruddha Ahara Dual-Picker Checker"
            className="bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-6"
          >
            <div className="space-y-1">
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 7 (Annaraksha Adhyaya)"
                secondary="Incompatible Food Combination Checker"
              />
              <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                <Scale className="w-5 h-5 text-[#1B4332] shrink-0" aria-hidden="true" />
                Check Any Two Foods or Conditions
              </h2>
              {!isCompact && (
                <p className="text-sm text-[#4B5563] max-w-3xl">
                  Vagbhata warns that incompatible pairings (<SanskritTerm term="Viruddha Ahara" />)
                  act like slow poison (Visha-garopama), disturbing Doshas and quietly eroding
                  immunity over years.
                </p>
              )}
            </div>

            {/* Dual Pickers */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-1.5">
                <label
                  htmlFor="viruddha-item-a"
                  className="block text-sm font-semibold text-[#1F2937]"
                >
                  First Food or Liquid
                </label>
                <select
                  id="viruddha-item-a"
                  value={itemA}
                  onChange={(e) => handlePickerChange('A', e.target.value)}
                  className="w-full min-h-[46px] px-3.5 py-2.5 rounded-lg border border-[#E5E7EB] bg-[#F3F4F1] text-sm text-[#1F2937] focus:outline-2 focus:outline-[#1B4332]"
                >
                  {VIRUDDHA_FOOD_ITEMS.map((item) => (
                    <option key={item.id} value={item.id}>
                      {item.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className="space-y-1.5">
                <label
                  htmlFor="viruddha-item-b"
                  className="block text-sm font-semibold text-[#1F2937]"
                >
                  Second Food, Liquid, or Condition
                </label>
                <select
                  id="viruddha-item-b"
                  value={itemB}
                  onChange={(e) => handlePickerChange('B', e.target.value)}
                  className="w-full min-h-[46px] px-3.5 py-2.5 rounded-lg border border-[#E5E7EB] bg-[#F3F4F1] text-sm text-[#1F2937] focus:outline-2 focus:outline-[#1B4332]"
                >
                  {VIRUDDHA_FOOD_ITEMS.map((item) => (
                    <option key={item.id} value={item.id}>
                      {item.label}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {/* Quick-Check Presets */}
            <div className="flex flex-wrap items-center gap-2">
              <span className="text-xs font-medium text-[#4B5563] mr-1">Quick checks:</span>
              {[
                { label: 'Raw Honey + Hot Meal', a: 'raw-honey', b: 'hot-meal' },
                { label: 'Milk + Banana / Sour Fruit', a: 'milk', b: 'sour-fruits-banana' },
                { label: 'Raw Honey + Equal Ghee', a: 'raw-honey', b: 'equal-ghee' },
                { label: 'Cold Drink + Hot Meal', a: 'cold-iced-drinks', b: 'hot-meal' },
                { label: "Cow's Ghee + Warm Dal", a: 'cow-ghee', b: 'warm-grains-dal' },
              ].map((preset) => (
                <button
                  key={preset.label}
                  type="button"
                  onClick={() => {
                    setItemA(preset.a);
                    setItemB(preset.b);
                    onRecordViruddhaCheck();
                  }}
                  className="min-h-[38px] px-3 py-1.5 rounded-lg border border-[#E5E7EB] bg-[#F3F4F1]/70 text-xs font-medium text-[#1F2937] hover:bg-[#E9F0EC] hover:border-[#1B4332]/40 transition-colors whitespace-nowrap"
                >
                  {preset.label}
                </button>
              ))}
            </div>

            {/* Verdict Card */}
            <div
              data-testid="viruddha-verdict"
              data-status={verdict.status}
              role="status"
              aria-live="polite"
              className={`p-5 rounded-xl border space-y-3 ${
                verdict.status === 'incompatible'
                  ? 'bg-[#FEF2F2] border-[#B91C1C]/35'
                  : verdict.status === 'compatible'
                    ? 'bg-[#E9F0EC] border-[#1B4332]/35'
                    : verdict.status === 'duplicate'
                      ? 'bg-[#FEF3E2] border-[#B45309]/40'
                      : 'bg-[#F3F4F1] border-[#E5E7EB]'
              }`}
            >
              <div className="flex items-start gap-3">
                {verdict.status === 'incompatible' && (
                  <ShieldAlert className="w-6 h-6 text-[#991B1B] shrink-0 mt-0.5" aria-hidden="true" />
                )}
                {verdict.status === 'compatible' && (
                  <CheckCircle2 className="w-6 h-6 text-[#1B4332] shrink-0 mt-0.5" aria-hidden="true" />
                )}
                {verdict.status === 'duplicate' && (
                  <AlertTriangle className="w-6 h-6 text-[#B45309] shrink-0 mt-0.5" aria-hidden="true" />
                )}
                {verdict.status === 'neutral' && (
                  <Info className="w-6 h-6 text-[#4B5563] shrink-0 mt-0.5" aria-hidden="true" />
                )}
                <div className="space-y-1.5">
                  <h3 className="text-lg font-semibold text-[#1F2937]">{verdict.headline}</h3>
                  <p className="text-sm text-[#1F2937] leading-relaxed">{verdict.reason}</p>
                  <p className="text-sm text-[#4B5563] leading-relaxed">
                    <span className="font-semibold text-[#1B4332]">Wholesome Alternative: </span>
                    {verdict.alternative}
                  </p>
                  <CardCitation citation={verdict.citation} className="pt-1" />
                </div>
              </div>
            </div>
          </section>

          {/* Classical Viruddha Ahara Reference Table */}
          <section className="bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-4">
            <div className="space-y-1">
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 5 & Ch. 7"
                secondary="Complete Classical Conflict Guide"
              />
              <h2 className="text-xl font-semibold text-[#1F2937]">
                Key Incompatible Combinations to Avoid
              </h2>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse text-sm">
                <thead>
                  <tr className="border-b border-[#E5E7EB] text-xs text-[#4B5563]">
                    <th className="py-3 pr-4 font-semibold">Incompatible Pairing</th>
                    <th className="py-3 pr-4 font-semibold">Classical Reason</th>
                    <th className="py-3 font-semibold">Wholesome Alternative</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#E5E7EB]">
                  {VIRUDDHA_REFERENCE_PAIRS.map((row) => (
                    <tr key={row.label} className="align-top">
                      <td className="py-3.5 pr-4 font-semibold text-[#1F2937] whitespace-nowrap">
                        {row.label}
                      </td>
                      <td className="py-3.5 pr-4 text-[#4B5563] leading-relaxed">{row.reason}</td>
                      <td className="py-3.5 text-[#1B4332] leading-relaxed">{row.alternative}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        </div>
      )}

      {/* SUB-TAB 3: Weekly Langhana 12–14 Hr Fast Timer + Overnight Pulse-Soaking Planner */}
      {activeSubTab === 'langhana' && (
        <div className="space-y-8">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
            {/* Weekly Langhana 12–14 hr Fast Timer */}
            <section
              aria-label="Weekly Langhana Fast Timer"
              className="lg:col-span-6 bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-5"
            >
              <div className="space-y-1">
                <CardCitation
                  citation="Ashtanga Hridayam · Sutrasthana Ch. 14 (Dvividhopakramaniya)"
                  secondary="Weekly Digestive Rest (Upavasa)"
                />
                <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                  <Hourglass className="w-5 h-5 text-[#B45309] shrink-0" aria-hidden="true" />
                  Weekly Langhana Fast Timer
                </h2>
              </div>

              {/* Target Hours Selector: 12 hr, 14 hr, 16 hr */}
              <div className="grid grid-cols-3 gap-2" role="group" aria-label="Langhana fasting duration">
                {([12, 14, 16] as const).map((hrs) => (
                  <button
                    key={hrs}
                    type="button"
                    aria-pressed={langhana.targetHours === hrs}
                    onClick={() => onUpdateLanghana({ ...langhana, targetHours: hrs })}
                    className={`min-h-[44px] px-3 py-2 rounded-lg text-sm font-medium border transition-colors ${
                      langhana.targetHours === hrs
                        ? 'bg-[#1B4332] text-white border-[#1B4332]'
                        : 'bg-[#F3F4F1] text-[#1F2937] border-[#E5E7EB] hover:bg-[#E9F0EC]'
                    }`}
                  >
                    {hrs} Hours
                  </button>
                ))}
              </div>

              {/* Timer Readout */}
              <div className="p-5 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] space-y-3 text-center">
                <p className="text-xs font-medium text-[#4B5563]">
                  {langhana.active ? 'Digestive Rest Elapsed' : `Ready for ${langhana.targetHours}-Hour Overnight Reset`}
                </p>
                <p
                  data-testid="langhana-timer-display"
                  className="font-mono text-3xl sm:text-4xl font-semibold text-[#1B4332] tabular-nums"
                >
                  {langhana.active
                    ? formatDuration(langhanaElapsedSecs, true)
                    : `${langhana.targetHours}:00:00`}
                </p>
                <div className="w-full h-2.5 rounded-full bg-[#E5E7EB] overflow-hidden">
                  <div
                    className="h-full bg-[#B45309] transition-all duration-300"
                    style={{ width: `${langhanaProgressPct}%` }}
                  />
                </div>
                <p className="text-xs font-mono text-[#4B5563] tabular-nums">
                  {langhana.active
                    ? langhanaRemainingSecs > 0
                      ? `${formatDuration(langhanaRemainingSecs, true)} remaining of ${langhana.targetHours}h goal`
                      : 'Target Langhana window reached — break fast gently with warm Mudga Yusha or ginger water.'
                    : 'Example: Finish dinner at 7:00 PM and take warm breakfast at 9:00 AM (14 hrs).'}
                </p>
              </div>

                <div className="flex flex-wrap gap-2">
                {!langhana.active ? (
                  <button
                    type="button"
                    onClick={() => {
                      setTickNow(Date.now());
                      onUpdateLanghana({
                        ...langhana,
                        active: true,
                        startedAt: Date.now(),
                      });
                    }}
                    className="flex-1 min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] transition-colors inline-flex items-center justify-center gap-2"
                  >
                    <Play className="w-4 h-4" aria-hidden="true" />
                    Start {langhana.targetHours}-Hr Langhana Fast
                  </button>
                ) : (
                  <>
                    <button
                      type="button"
                      onClick={() => {
                        onUpdateLanghana({ ...langhana, active: false, startedAt: null });
                        onLogLanghanaComplete();
                      }}
                      className="flex-1 min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] transition-colors"
                    >
                      Complete & Log Weekly Reset
                    </button>
                    <button
                      type="button"
                      onClick={() =>
                        onUpdateLanghana({ ...langhana, active: false, startedAt: null })
                      }
                      className="min-h-[44px] px-4 py-2 rounded-lg border border-[#E5E7EB] text-[#1F2937] text-sm font-medium hover:bg-[#F3F4F1]"
                    >
                      Cancel
                    </button>
                  </>
                )}
              </div>

              {langhanaCompletedToday && (
                <div className="p-3 rounded-lg bg-[#E9F0EC] border border-[#1B4332]/25 text-xs text-[#1B4332] font-medium flex items-center gap-2">
                  <CheckCircle2 className="w-4 h-4 shrink-0" aria-hidden="true" />
                  <span>Weekly Langhana reset logged for today (+5 Immunity Score pts).</span>
                </div>
              )}

              {/* Classical Langhana Guidance & Safety */}
              {!isCompact && (
                <div className="space-y-2.5 pt-3 border-t border-[#E5E7EB] text-xs text-[#4B5563] leading-relaxed">
                  <p>
                    <span className="font-semibold text-[#1F2937]">
                      When to Use <SanskritTerm term="Langhana & Brimhana">Langhana</SanskritTerm>:
                    </span>{' '}
                    Feel heavy, coated tongue, low appetite, mild bloating, or early seasonal
                    sluggishness. Never fast when weak, pregnant, or underweight (favor nourishing{' '}
                    <span className="italic">Brimhana</span> instead).
                  </p>
                  <p>
                    <span className="font-semibold text-[#1B4332]">Signs of Proper Langhana:</span>{' '}
                    Clear burps, mental freshness, keen natural appetite, lightness in the limbs,
                    and clean elimination. Stop immediately if dizziness, extreme dryness, or
                    irritability appears.
                  </p>
                  <p>
                    <span className="font-semibold text-[#B45309]">Weekly Mono-Meal Option:</span>{' '}
                    Warm moong soup (<span className="italic">Mudga Yusha</span>) with warm ginger
                    water lets <SanskritTerm term="Agni" /> burn <SanskritTerm term="Ama" /> without
                    aggravating Vata.
                  </p>
                </div>
              )}
            </section>

            {/* Overnight Pulse-Soaking Planner */}
            <section
              aria-label="Overnight Pulse-Soaking Planner"
              className="lg:col-span-6 bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-5"
            >
              <div className="space-y-1">
                <CardCitation
                  citation="Ashtanga Hridayam · Sutrasthana Ch. 6 & Ch. 8"
                  secondary="Nitya Sevaniya · Soaked Pulses Planner"
                />
                <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                  <Sprout className="w-5 h-5 text-[#1B4332] shrink-0" aria-hidden="true" />
                  Overnight Pulse-Soaking Planner
                </h2>
              </div>

              {/* Pulse Selection */}
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
                {PULSE_OPTIONS.map((pulse) => (
                  <button
                    key={pulse.id}
                    type="button"
                    aria-pressed={pulseSoak.pulseId === pulse.id}
                    onClick={() =>
                      onUpdatePulseSoak({
                        ...pulseSoak,
                        pulseId: pulse.id,
                        soakHours: pulse.recommendedSoakHours,
                      })
                    }
                    className={`min-h-[48px] p-3 rounded-lg border text-left transition-colors ${
                      pulseSoak.pulseId === pulse.id
                        ? 'bg-[#E9F0EC] border-[#1B4332]'
                        : 'bg-white border-[#E5E7EB] hover:bg-[#F3F4F1]'
                    }`}
                  >
                    <p className="text-xs font-semibold text-[#1F2937]">{pulse.name}</p>
                    <p className="text-[11px] font-serif italic text-[#B45309]">{pulse.sanskrit}</p>
                  </button>
                ))}
              </div>

              {/* Soak Schedule Inputs */}
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label htmlFor="pulse-cook-time" className="block text-xs font-semibold text-[#1F2937]">
                    Target Morning Cook Time
                  </label>
                  <input
                    id="pulse-cook-time"
                    type="time"
                    value={pulseSoak.cookTime}
                    onChange={(e) =>
                      onUpdatePulseSoak({ ...pulseSoak, cookTime: e.target.value })
                    }
                    className="w-full min-h-[44px] px-3 py-2 rounded-lg border border-[#E5E7EB] bg-[#F3F4F1] font-mono text-sm text-[#1F2937] tabular-nums"
                  />
                </div>
                <div className="space-y-1.5">
                  <label htmlFor="pulse-soak-hours" className="block text-xs font-semibold text-[#1F2937]">
                    Soak Duration (8–12 hrs)
                  </label>
                  <select
                    id="pulse-soak-hours"
                    value={pulseSoak.soakHours}
                    onChange={(e) =>
                      onUpdatePulseSoak({ ...pulseSoak, soakHours: Number(e.target.value) })
                    }
                    className="w-full min-h-[44px] px-3 py-2 rounded-lg border border-[#E5E7EB] bg-[#F3F4F1] font-mono text-sm text-[#1F2937] tabular-nums"
                  >
                    <option value={8}>8 hours</option>
                    <option value={10}>10 hours</option>
                    <option value={12}>12 hours</option>
                  </select>
                </div>
              </div>

              {/* Computed Soak Tonight Banner */}
              <div className="p-4 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] flex items-center justify-between gap-4">
                <div>
                  <p className="text-xs text-[#4B5563]">Start Soaking Tonight At</p>
                  <p
                    data-testid="pulse-soak-time"
                    className="font-mono text-2xl font-semibold text-[#1B4332] tabular-nums"
                  >
                    {recommendedSoakTime}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => {
                    onUpdatePulseSoak({
                      ...pulseSoak,
                      scheduledAt: new Date().toISOString(),
                      completedSteps: { ...pulseSoak.completedSteps, soaked: true },
                    });
                    onMarkPulseSoakedToday();
                  }}
                  className={`min-h-[44px] px-4 py-2 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap inline-flex items-center gap-1.5 ${
                    pulseSoakedToday
                      ? 'bg-[#E9F0EC] text-[#1B4332] border border-[#1B4332]/35'
                      : 'bg-[#1B4332] text-white hover:bg-[#143326]'
                  }`}
                >
                  {pulseSoakedToday ? (
                    <>
                      <CheckCircle2 className="w-4 h-4 shrink-0" aria-hidden="true" />
                      Soak Logged ✓
                    </>
                  ) : (
                    'Log Tonight’s Soak'
                  )}
                </button>
              </div>

              {/* 3 Preparation Checkboxes */}
              <div className="space-y-2">
                {(
                  [
                    {
                      key: 'soaked',
                      label: `Soak whole ${selectedPulse.name} for ${pulseSoak.soakHours} hours to soften skins & reduce Vata gas`,
                    },
                    {
                      key: 'rinsed',
                      label: 'Discard soaking water and rinse thoroughly before cooking',
                    },
                    {
                      key: 'steamedWithSpices',
                      label:
                        'Lightly steam with ginger, cumin, or rock salt (avoid large raw sprout bowls if prone to bloating)',
                    },
                  ] as const
                ).map((step) => {
                  const checked = pulseSoak.completedSteps[step.key];
                  return (
                    <button
                      key={step.key}
                      type="button"
                      role="checkbox"
                      aria-checked={checked}
                      onClick={() => {
                        const nextSteps = {
                          ...pulseSoak.completedSteps,
                          [step.key]: !checked,
                        };
                        onUpdatePulseSoak({ ...pulseSoak, completedSteps: nextSteps });
                        if (nextSteps.soaked) onMarkPulseSoakedToday();
                      }}
                      className="w-full min-h-[44px] px-3 py-2 rounded-lg border border-[#E5E7EB] flex items-center gap-3 text-left hover:bg-[#F3F4F1] transition-colors"
                    >
                      <span
                        className={`w-5 h-5 rounded border flex items-center justify-center shrink-0 ${
                          checked
                            ? 'bg-[#1B4332] border-[#1B4332] text-white'
                            : 'bg-white border-[#1B4332]/40 text-transparent'
                        }`}
                      >
                        <Check className="w-3.5 h-3.5" aria-hidden="true" />
                      </span>
                      <span className="text-xs text-[#1F2937] leading-relaxed">{step.label}</span>
                    </button>
                  );
                })}
              </div>

              <div className="pt-3 border-t border-[#E5E7EB] text-xs text-[#4B5563] leading-relaxed space-y-1">
                <p className="text-[#1F2937]">{selectedPulse.digestibilityNote}</p>
                <p>{selectedPulse.preparationTip}</p>
              </div>
            </section>
          </div>

          {/* Daily Immunity Staples (Nitya Sevaniya) + Nidra & Trayopastambha */}
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <section className="lg:col-span-7 bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-4">
              <div className="space-y-1">
                <CardCitation
                  citation="Ashtanga Hridayam · Sutrasthana Ch. 6 & Ch. 8"
                  secondary="Nitya Sevaniya Dravya"
                />
                <h2 className="text-xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                  <Wheat className="w-5 h-5 text-[#B45309] shrink-0" aria-hidden="true" />
                  Everyday Immunity Staples
                </h2>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                {NITYA_SEVANIYA_STAPLES.map((staple) => (
                  <div
                    key={staple.name}
                    className="p-3 rounded-lg bg-[#F3F4F1]/75 border border-[#E5E7EB]"
                  >
                    <p className="text-sm font-semibold text-[#1F2937]">
                      {staple.name}{' '}
                      <span className="font-serif italic font-normal text-[#B45309]">
                        ({staple.sanskrit})
                      </span>
                    </p>
                    <p className="text-xs text-[#4B5563] mt-0.5">{staple.note}</p>
                  </div>
                ))}
              </div>
            </section>

            <section className="lg:col-span-5 bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-4">
              <div className="space-y-1">
                <CardCitation
                  citation="Ashtanga Hridayam · Sutrasthana Ch. 7"
                  secondary="Nidra & Trayopastambha"
                />
                <h2 className="text-xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                  <BedDouble className="w-5 h-5 text-[#1B4332] shrink-0" aria-hidden="true" />
                  Three Pillars of Life & Sleep Rules
                </h2>
              </div>
              <ul className="space-y-3 text-sm text-[#1F2937]">
                <li className="pb-2.5 border-b border-[#E5E7EB]">
                  <span className="font-semibold text-[#1B4332]">Trayopastambha:</span> Balanced Food
                  (Ahara), Restorative Sleep (Nidra), and Regulated Vital Energy (Brahmacharya).
                </li>
                <li className="pb-2.5 border-b border-[#E5E7EB]">
                  <span className="font-semibold text-[#1B4332]">Avoid Night Waking (Ratri Jagarana):</span>{' '}
                  Staying up past 10:30 PM raises Vata dryness (Rukshata) and weakens next-day
                  immunity and gut motility.
                </li>
                <li className="pb-2.5 border-b border-[#E5E7EB]">
                  <span className="font-semibold text-[#1B4332]">Avoid Daytime Sleep (Divaswapna):</span>{' '}
                  Increases Kapha sluggishness in most seasons; short daytime naps are permitted
                  only in peak Summer (Grishma), for elders, young children, or recovery.
                </li>
                <li>
                  <span className="font-semibold text-[#1B4332]">2–3 Hour Post-Dinner Gap:</span>{' '}
                  Let the stomach empty before bedtime so tissues repair overnight.
                </li>
              </ul>
            </section>
          </div>
        </div>
      )}
    </div>
  );
};
