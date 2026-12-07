import React, { useEffect, useState } from 'react';
import {
  ArrowRight,
  BookOpen,
  Check,
  CheckSquare,
  ChevronLeft,
  ChevronRight,
  Clock,
  CloudRain,
  Compass,
  Droplets,
  Flame,
  Flower2,
  Leaf,
  ListChecks,
  Moon,
  Scale,
  ShieldCheck,
  Snowflake,
  Sprout,
  Sun,
  Sunrise,
  Timer,
  Wind,
  X,
} from 'lucide-react';
import { DAILY_SUTRAS, DINACHARYA_STEPS, DOSHA_CLOCK_WINDOWS } from '../data/ashtangaData';
import {
  ActiveTimerState,
  DayLog,
  MainTab,
  MealsSubTab,
  ReadingDensity,
  RoutineMode,
  SeasonDetectionResult,
  SeasonId,
  StarterChecklistState,
} from '../types/wellness';
import {
  calculateImmunityScore,
  getDoshaWindowForHour,
  getDoshaWindowProgress,
} from '../utils/ayurvedaLogic';
import { CardCitation } from './CardCitation';
import { SanskritTerm } from './SanskritTerm';

const SEASON_ICONS: Record<SeasonId, React.ComponentType<{ className?: string }>> = {
  hemanta: Snowflake,
  shishira: Wind,
  vasanta: Flower2,
  grishma: Sun,
  varsha: CloudRain,
  sharad: Leaf,
};

interface TodayViewProps {
  todayLog: DayLog;
  todayKey: string;
  routineMode: RoutineMode;
  readingDensity: ReadingDensity;
  waterTimer: ActiveTimerState;
  seasonInfo: SeasonDetectionResult;
  starterChecklist: StarterChecklistState;
  currentStreak: number;
  onToggleStep: (dateKey: string, stepId: string) => void;
  onStartWaterTimer: () => void;
  onDismissStarter: () => void;
  onToggleStarterStep: (key: 'stepRoutineDone' | 'stepMealsDone' | 'stepSeasonTourDone') => void;
  onNavigate: (tab: MainTab, mealsSubTab?: MealsSubTab, sectionId?: string) => void;
  onOpenTour: () => void;
}

export const TodayView: React.FC<TodayViewProps> = ({
  todayLog,
  todayKey,
  routineMode,
  readingDensity,
  waterTimer,
  seasonInfo,
  starterChecklist,
  currentStreak,
  onToggleStep,
  onStartWaterTimer,
  onDismissStarter,
  onToggleStarterStep,
  onNavigate,
  onOpenTour,
}) => {
  const [now, setNow] = useState<Date>(() => new Date());
  const [selectedWindowId, setSelectedWindowId] = useState<string | null>(null);

  // Deterministic sutra index by day-of-year, user can cycle freely
  const dayOfYear = Math.floor(
    (now.getTime() - new Date(now.getFullYear(), 0, 0).getTime()) / (1000 * 60 * 60 * 24)
  );
  const [sutraOffset, setSutraOffset] = useState<number>(0);

  useEffect(() => {
    const id = window.setInterval(() => setNow(new Date()), 1000);
    return () => window.clearInterval(id);
  }, []);

  const liveWindow = getDoshaWindowForHour(now.getHours());
  const displayedWindow =
    DOSHA_CLOCK_WINDOWS.find((w) => w.id === selectedWindowId) ?? liveWindow;
  const isViewingLiveWindow = displayedWindow.id === liveWindow.id;
  const windowProgress = getDoshaWindowProgress(now.getHours(), now.getMinutes());

  const score = calculateImmunityScore(todayLog);
  const ringRadius = 54;
  const ringCircumference = 2 * Math.PI * ringRadius;
  const ringOffset = ringCircumference * (1 - score.total / 100);

  const sutraIndex =
    (((dayOfYear + sutraOffset) % DAILY_SUTRAS.length) + DAILY_SUTRAS.length) %
    DAILY_SUTRAS.length;
  const activeSutra = DAILY_SUTRAS[sutraIndex];

  const starterCount =
    (starterChecklist.stepRoutineDone ? 1 : 0) +
    (starterChecklist.stepMealsDone ? 1 : 0) +
    (starterChecklist.stepSeasonTourDone ? 1 : 0);

  const SeasonIcon = SEASON_ICONS[seasonInfo.currentSeason.id] ?? Sun;
  const isCompact = readingDensity === 'compact';

  const nextUncompletedStep = DINACHARYA_STEPS.find(
    (s) => !todayLog.completedSteps.includes(s.id)
  );

  const waterRemainingSecs =
    waterTimer.running && waterTimer.endTimestamp
      ? Math.max(0, Math.ceil((waterTimer.endTimestamp - now.getTime()) / 1000))
      : waterTimer.remainingSeconds;
  const waterCountdownText = `${String(Math.floor(waterRemainingSecs / 60)).padStart(2, '0')}:${String(
    waterRemainingSecs % 60
  ).padStart(2, '0')}`;

  const scoreEncouragement = (() => {
    if (score.total >= 75) {
      return currentStreak > 0
        ? `${currentStreak}-day streak · Strong rhythm aligned with Vagbhata’s Dinacharya.`
        : 'Strong preventive rhythm today — well aligned with Dinacharya.';
    }
    if (score.total >= 40) {
      return currentStreak > 0
        ? `${currentStreak}-day streak · Steady daily rhythm actively building Ojas.`
        : 'Steady progress today — your habits are actively nourishing Agni and Ojas.';
    }
    if (score.total > 0) {
      return currentStreak > 0
        ? `${currentStreak}-day streak · Gentle start — every small habit counts.`
        : 'Gentle start today — every small, consistent habit nurtures Ojas.';
    }
    return 'No rush — log one small Dinacharya step, water check, or evening reflection to begin.';
  })();

  const formattedClock = now.toLocaleTimeString([], {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  });

  const formattedDate = now.toLocaleDateString([], {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
  });

  // Compute angle for each of the 6 Dosha windows on the 24h SVG ring
  const polarToCartesian = (cx: number, cy: number, r: number, angleDeg: number) => {
    const rad = ((angleDeg - 90) * Math.PI) / 180;
    return { x: cx + r * Math.cos(rad), y: cy + r * Math.sin(rad) };
  };

  const describeArc = (cx: number, cy: number, r: number, startAngle: number, endAngle: number) => {
    const start = polarToCartesian(cx, cy, r, endAngle);
    const end = polarToCartesian(cx, cy, r, startAngle);
    const largeArc = endAngle - startAngle <= 180 ? '0' : '1';
    return `M ${start.x} ${start.y} A ${r} ${r} 0 ${largeArc} 0 ${end.x} ${end.y}`;
  };

  // Current time pointer angle on 24h dial (0h = top, clockwise)
  const currentTimeAngle = ((now.getHours() + now.getMinutes() / 60) / 24) * 360;
  const pointerPos = polarToCartesian(110, 110, 70, currentTimeAngle);

  const doshaArcColor = (dosha: string, isActive: boolean) => {
    if (isActive) return dosha === 'Pitta' ? '#B45309' : '#1B4332';
    return '#DFE3DC';
  };

  return (
    <div className="space-y-6">
      {/* Page Intro Row */}
      <section className="flex flex-col sm:flex-row sm:items-end justify-between gap-3 border-b border-[#E5E7EB] pb-4">
        <div className="space-y-1">
          <p className="text-xs font-medium text-[#4B5563]">
            {formattedDate} <span aria-hidden="true">·</span> {seasonInfo.currentSeason.name} (
            {seasonInfo.currentSeason.english}) <span aria-hidden="true">·</span>{' '}
            {liveWindow.dosha} Window
          </p>
          <h1 className="text-2xl sm:text-3xl font-semibold tracking-tight text-[#1F2937]">
            Today’s Preventive Rhythm
          </h1>
        </div>
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={() => onNavigate('routine')}
            className="min-h-[44px] px-5 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] transition-colors whitespace-nowrap shrink-0 inline-flex items-center gap-2 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#1B4332]"
          >
            Open Dinacharya
            <ArrowRight className="w-4 h-4" aria-hidden="true" />
          </button>
        </div>
      </section>

      {/* Right Now: Next Recommended Habit + 4 One-Tap Quick Actions */}
      <section
        aria-label="Quick Actions for Right Now"
        className="bg-white border border-[#E5E7EB] rounded-xl p-4 sm:p-5 space-y-4"
      >
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-3 pb-3.5 border-b border-[#E5E7EB]">
          <div className="space-y-0.5 min-w-0">
            <p className="text-xs font-medium text-[#4B5563]">
              Next <SanskritTerm term="Dinacharya" /> Step ·{' '}
              {routineMode === 'urban' ? '20-Min Urban Mode' : 'Classical Mode'}
            </p>
            {nextUncompletedStep ? (
              <p className="text-sm sm:text-base font-semibold text-[#1F2937]">
                <span className="font-mono text-xs text-[#B45309] mr-1.5">
                  0{nextUncompletedStep.number}.
                </span>
                {nextUncompletedStep.title}{' '}
                <span className="text-xs font-normal text-[#4B5563]">
                  (
                  {routineMode === 'urban'
                    ? nextUncompletedStep.urbanDuration
                    : nextUncompletedStep.classicalDuration}
                  )
                </span>
              </p>
            ) : (
              <p className="text-sm sm:text-base font-semibold text-[#1B4332]">
                All 8 Dinacharya steps logged for today — steady Ojas!
              </p>
            )}
          </div>
          {nextUncompletedStep && (
            <button
              type="button"
              onClick={() => onToggleStep(todayKey, nextUncompletedStep.id)}
              className="min-h-[40px] px-4 py-1.5 rounded-lg bg-[#E9F0EC] border border-[#1B4332]/30 text-[#1B4332] text-xs font-semibold hover:bg-[#1B4332] hover:text-white transition-colors whitespace-nowrap shrink-0 inline-flex items-center gap-1.5 self-start md:self-auto"
            >
              <Check className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
              Mark Step {nextUncompletedStep.number} Done
            </button>
          )}
        </div>

        <div className="grid grid-cols-2 lg:grid-cols-4 gap-2.5">
          <button
            type="button"
            onClick={() => onNavigate('routine', undefined, 'oil-pulling-section')}
            className="min-h-[46px] px-2.5 sm:px-3.5 py-2.5 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] hover:border-[#1B4332]/40 hover:bg-[#E9F0EC]/60 text-left transition-colors flex items-center gap-2 sm:gap-2.5"
          >
            <Timer className="w-4 h-4 text-[#B45309] shrink-0" aria-hidden="true" />
            <div className="min-w-0">
              <p className="text-xs font-semibold text-[#1F2937] truncate">Oil-Pulling Timer</p>
              <p className="text-[11px] text-[#4B5563] truncate">5-min Gandusha</p>
            </div>
          </button>

          <button
            type="button"
            onClick={() => {
              if (!waterTimer.running && waterRemainingSecs === waterTimer.totalSeconds) {
                onStartWaterTimer();
              }
              onNavigate('meals', 'water');
            }}
            className={`min-h-[46px] px-2.5 sm:px-3.5 py-2.5 rounded-lg border text-left transition-colors flex items-center gap-2 sm:gap-2.5 ${
              waterTimer.running
                ? 'bg-[#E9F0EC] border-[#1B4332]/40'
                : 'bg-[#F3F4F1] border-[#E5E7EB] hover:border-[#1B4332]/40 hover:bg-[#E9F0EC]/60'
            }`}
          >
            <Droplets className="w-4 h-4 text-[#1B4332] shrink-0" aria-hidden="true" />
            <div className="min-w-0">
              <p className="text-xs font-semibold text-[#1F2937] truncate">
                {waterTimer.running ? `Water · ${waterCountdownText}` : 'Start Water Timer'}
              </p>
              <p className="text-[11px] text-[#4B5563] truncate">
                {waterTimer.running ? 'Tap to view timer' : '60-min post-meal'}
              </p>
            </div>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('meals', 'viruddha')}
            className="min-h-[46px] px-2.5 sm:px-3.5 py-2.5 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] hover:border-[#1B4332]/40 hover:bg-[#E9F0EC]/60 text-left transition-colors flex items-center gap-2 sm:gap-2.5"
          >
            <Scale className="w-4 h-4 text-[#B45309] shrink-0" aria-hidden="true" />
            <div className="min-w-0">
              <p className="text-xs font-semibold text-[#1F2937] truncate">Check Food Pair</p>
              <p className="text-[11px] text-[#4B5563] truncate">Viruddha Ahara</p>
            </div>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('routine', undefined, 'dharaniya-reflection-section')}
            className="min-h-[46px] px-2.5 sm:px-3.5 py-2.5 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] hover:border-[#1B4332]/40 hover:bg-[#E9F0EC]/60 text-left transition-colors flex items-center gap-2 sm:gap-2.5"
          >
            <Moon className="w-4 h-4 text-[#1B4332] shrink-0" aria-hidden="true" />
            <div className="min-w-0">
              <p className="text-xs font-semibold text-[#1F2937] truncate">Evening Check-In</p>
              <p className="text-[11px] text-[#4B5563] truncate">
                {todayLog.dharaniyaChecked.length}/5 Vegas logged
              </p>
            </div>
          </button>
        </div>
      </section>

      {/* Dismissible 3-Step Beginner Starter Checklist */}
      {!starterChecklist.dismissed && (
        <section
          aria-label="Beginner Starter Checklist"
          className="bg-white border border-[#E5E7EB] rounded-xl p-5 space-y-3.5"
        >
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
            <div className="space-y-0.5">
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 2, 3 & 5"
                secondary={`Starter Checklist · ${starterCount} of 3 complete`}
              />
              <h2 className="text-lg font-semibold text-[#1F2937] inline-flex items-center gap-2">
                <ListChecks className="w-4 h-4 text-[#1B4332] shrink-0" aria-hidden="true" />
                Three First Steps to Begin Today
              </h2>
            </div>
            <div className="flex items-center gap-2 shrink-0">
              <button
                type="button"
                onClick={onOpenTour}
                className="min-h-[40px] px-3.5 py-1.5 rounded-lg border border-[#1B4332]/25 text-[#1B4332] text-xs font-semibold hover:bg-[#E9F0EC] transition-colors whitespace-nowrap shrink-0 inline-flex items-center gap-1.5"
              >
                <Compass className="w-4 h-4" aria-hidden="true" />
                Take 3-Step Tour
              </button>
              <button
                type="button"
                onClick={onDismissStarter}
                aria-label="Dismiss beginner starter checklist"
                className="min-h-[40px] min-w-[40px] px-2.5 py-1.5 rounded-lg text-[#4B5563] hover:text-[#1F2937] hover:bg-[#F3F4F1] transition-colors inline-flex items-center justify-center gap-1 text-xs font-medium"
              >
                <X className="w-4 h-4" aria-hidden="true" />
                <span className="hidden sm:inline">Dismiss</span>
              </button>
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
            {/* Step 1 */}
            <div className="p-3.5 rounded-lg bg-[#F3F4F1]/75 border border-[#E5E7EB] flex flex-col justify-between gap-2">
              <div className="flex items-start gap-2.5">
                <button
                  type="button"
                  role="checkbox"
                  aria-checked={starterChecklist.stepRoutineDone}
                  aria-label="Mark Step 1: Log a morning Dinacharya habit complete"
                  onClick={() => onToggleStarterStep('stepRoutineDone')}
                  className={`mt-0.5 w-5 h-5 min-w-[20px] rounded border flex items-center justify-center transition-colors ${
                    starterChecklist.stepRoutineDone
                      ? 'bg-[#1B4332] border-[#1B4332] text-white'
                      : 'bg-white border-[#1B4332]/40 text-transparent hover:border-[#1B4332]'
                  }`}
                >
                  <Check className="w-3.5 h-3.5" aria-hidden="true" />
                </button>
                <div className="space-y-0.5">
                  <p className="text-sm font-semibold text-[#1F2937] flex items-start gap-1.5">
                    <Sunrise className="w-3.5 h-3.5 text-[#B45309] shrink-0 mt-0.5" aria-hidden="true" />
                    <span>1. Check off one Dinacharya habit</span>
                  </p>
                  <p className="text-xs text-[#4B5563] leading-snug">
                    Try 20-Min Urban Mode or the 5-min oil-pulling timer.
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => onNavigate('routine')}
                className="self-start text-xs font-semibold text-[#1B4332] hover:underline underline-offset-4 pl-7"
              >
                Go to Routine →
              </button>
            </div>

            {/* Step 2 */}
            <div className="p-3.5 rounded-lg bg-[#F3F4F1]/75 border border-[#E5E7EB] flex flex-col justify-between gap-2">
              <div className="flex items-start gap-2.5">
                <button
                  type="button"
                  role="checkbox"
                  aria-checked={starterChecklist.stepMealsDone}
                  aria-label="Mark Step 2: Test a food pairing or post-meal water timer complete"
                  onClick={() => onToggleStarterStep('stepMealsDone')}
                  className={`mt-0.5 w-5 h-5 min-w-[20px] rounded border flex items-center justify-center transition-colors ${
                    starterChecklist.stepMealsDone
                      ? 'bg-[#1B4332] border-[#1B4332] text-white'
                      : 'bg-white border-[#1B4332]/40 text-transparent hover:border-[#1B4332]'
                  }`}
                >
                  <Check className="w-3.5 h-3.5" aria-hidden="true" />
                </button>
                <div className="space-y-0.5">
                  <p className="text-sm font-semibold text-[#1F2937] flex items-start gap-1.5">
                    <Scale className="w-3.5 h-3.5 text-[#B45309] shrink-0 mt-0.5" aria-hidden="true" />
                    <span>2. Check Viruddha Ahara or water timing</span>
                  </p>
                  <p className="text-xs text-[#4B5563] leading-snug">
                    Test Raw Honey + Hot Meal or the 60-min Water Timer.
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => onNavigate('meals', 'viruddha')}
                className="self-start text-xs font-semibold text-[#1B4332] hover:underline underline-offset-4 pl-7"
              >
                Open Meals & Water →
              </button>
            </div>

            {/* Step 3 */}
            <div className="p-3.5 rounded-lg bg-[#F3F4F1]/75 border border-[#E5E7EB] flex flex-col justify-between gap-2">
              <div className="flex items-start gap-2.5">
                <button
                  type="button"
                  role="checkbox"
                  aria-checked={starterChecklist.stepSeasonTourDone}
                  aria-label="Mark Step 3: Review current Indian Ritu and complete walkthrough tour"
                  onClick={() => onToggleStarterStep('stepSeasonTourDone')}
                  className={`mt-0.5 w-5 h-5 min-w-[20px] rounded border flex items-center justify-center transition-colors ${
                    starterChecklist.stepSeasonTourDone
                      ? 'bg-[#1B4332] border-[#1B4332] text-white'
                      : 'bg-white border-[#1B4332]/40 text-transparent hover:border-[#1B4332]'
                  }`}
                >
                  <Check className="w-3.5 h-3.5" aria-hidden="true" />
                </button>
                <div className="space-y-0.5">
                  <p className="text-sm font-semibold text-[#1F2937] flex items-start gap-1.5">
                    <SeasonIcon className="w-3.5 h-3.5 text-[#B45309] shrink-0 mt-0.5" aria-hidden="true" />
                    <span>3. Review today’s Ritu & take the tour</span>
                  </p>
                  <p className="text-xs text-[#4B5563] leading-snug">
                    Align with {seasonInfo.currentSeason.name} ({seasonInfo.currentSeason.english}) & Ritusandhi.
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => onNavigate('seasons')}
                className="self-start text-xs font-semibold text-[#1B4332] hover:underline underline-offset-4 pl-7"
              >
                Explore Seasons →
              </button>
            </div>
          </div>

          {starterCount === 3 && (
            <div className="pt-2 border-t border-[#E5E7EB] flex flex-col sm:flex-row sm:items-center justify-between gap-2.5 text-xs">
              <p className="text-[#1B4332] font-medium">
                All 3 starter steps complete — you’re ready for calm daily practice. (You can always reopen this checklist from ? Guide.)
              </p>
              <button
                type="button"
                onClick={onDismissStarter}
                className="min-h-[36px] px-3.5 py-1.5 rounded-lg bg-[#1B4332] text-white font-semibold hover:bg-[#143326] transition-colors whitespace-nowrap self-start sm:self-auto"
              >
                Done, Hide Checklist
              </button>
            </div>
          )}
        </section>
      )}

      {/* Primary Dashboard Grid: 6-Window Dosha Clock (Focal Anchor) + Immunity Score Ring */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
        {/* Live 6-Window Dosha Clock */}
        <section
          aria-label="Live 6-Window Dosha Clock"
          className="lg:col-span-8 bg-white border border-[#E5E7EB] rounded-xl p-6 flex flex-col justify-between gap-5"
        >
          <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-3">
            <div className="space-y-1">
              <CardCitation
                citation={displayedWindow.citation}
                secondary="Live 6-Window Dosha Clock"
              />
              <h2 className="text-2xl font-semibold text-[#1F2937]">
                {displayedWindow.dosha} Window · {displayedWindow.label}
              </h2>
            </div>
            <div className="text-left sm:text-right shrink-0">
              <div className="font-mono text-xl font-semibold text-[#1B4332] tabular-nums inline-flex items-center gap-2">
                <Clock className="w-4 h-4 text-[#B45309]" aria-hidden="true" />
                <span>{formattedClock}</span>
              </div>
              <p className="text-xs text-[#4B5563]">
                {isViewingLiveWindow
                  ? `${Math.round(windowProgress * 100)}% through current window`
                  : 'Previewing another window'}
              </p>
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-12 gap-5 items-center">
            {/* 24-Hour Classical Dosha Dial SVG */}
            <div className="md:col-span-5 flex flex-col items-center">
              <svg
                viewBox="0 0 220 220"
                className="w-52 h-52 sm:w-56 sm:h-56"
                role="img"
                aria-label={`24-hour Dosha Clock dial currently in ${liveWindow.dosha} window (${liveWindow.label})`}
              >
                <circle
                  cx="110"
                  cy="110"
                  r="70"
                  fill="none"
                  stroke="#F3F4F1"
                  strokeWidth="15"
                />
                {DOSHA_CLOCK_WINDOWS.map((w) => {
                  const startDeg = (w.startHour / 24) * 360 + 2;
                  const endHourAdj = w.endHour > w.startHour ? w.endHour : w.endHour + 24;
                  const endDeg = (endHourAdj / 24) * 360 - 2;
                  const isSelected = w.id === displayedWindow.id;
                  return (
                    <path
                      key={w.id}
                      d={describeArc(110, 110, 70, startDeg, endDeg)}
                      fill="none"
                      stroke={doshaArcColor(w.dosha, isSelected)}
                      strokeWidth={isSelected ? 15 : 10}
                      strokeLinecap="butt"
                      className="cursor-pointer transition-all"
                      onClick={() => setSelectedWindowId(w.id)}
                    />
                  );
                })}
                {/* Current time indicator dot on outer track */}
                <circle
                  cx={pointerPos.x}
                  cy={pointerPos.y}
                  r="6"
                  fill="#B45309"
                  stroke="#FFFFFF"
                  strokeWidth="2.5"
                />
                {/* Hour cardinal labels with generous clearance */}
                <text x="110" y="18" textAnchor="middle" className="fill-[#4B5563] text-[10px] font-mono">
                  12 AM
                </text>
                <text x="202" y="114" textAnchor="middle" className="fill-[#4B5563] text-[10px] font-mono">
                  6 AM
                </text>
                <text x="110" y="210" textAnchor="middle" className="fill-[#4B5563] text-[10px] font-mono">
                  12 PM
                </text>
                <text x="18" y="114" textAnchor="middle" className="fill-[#4B5563] text-[10px] font-mono">
                  6 PM
                </text>
                {/* Center readout */}
                <text
                  x="110"
                  y="105"
                  textAnchor="middle"
                  className="fill-[#1B4332] text-[19px] font-serif font-semibold"
                >
                  {displayedWindow.dosha}
                </text>
                <text
                  x="110"
                  y="124"
                  textAnchor="middle"
                  className="fill-[#4B5563] text-[10px]"
                >
                  {isViewingLiveWindow ? 'Active Now' : 'Selected'}
                </text>
              </svg>
              {!isViewingLiveWindow && (
                <button
                  type="button"
                  onClick={() => setSelectedWindowId(null)}
                  className="mt-1 text-xs font-semibold text-[#B45309] hover:underline underline-offset-4"
                >
                  Return to live window ({liveWindow.dosha})
                </button>
              )}
            </div>

            {/* Active Window Guidance + 6 Window Selector */}
            <div className="md:col-span-7 space-y-3.5">
              <div className="p-4 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] space-y-1">
                <p className="text-sm font-semibold text-[#1B4332]">
                  {displayedWindow.focusTitle}
                </p>
                <p className="text-sm text-[#1F2937] leading-relaxed">
                  {displayedWindow.recommendation}
                </p>
              </div>

              <div className="grid grid-cols-2 gap-2" role="list" aria-label="All 6 Dosha Windows">
                {DOSHA_CLOCK_WINDOWS.map((w) => {
                  const isLive = w.id === liveWindow.id;
                  const isSelected = w.id === displayedWindow.id;
                  const DoshaIcon =
                    w.dosha === 'Pitta' ? Flame : w.dosha === 'Kapha' ? Droplets : Wind;
                  return (
                    <button
                      key={w.id}
                      type="button"
                      onClick={() => setSelectedWindowId(w.id)}
                      className={`min-h-[46px] px-3 py-2 rounded-lg text-left border transition-colors ${
                        isSelected
                          ? 'bg-[#1B4332] text-white border-[#1B4332]'
                          : 'bg-white text-[#1F2937] border-[#E5E7EB] hover:bg-[#F3F4F1]'
                      }`}
                    >
                      <div className="flex items-center justify-between gap-1">
                        <span className="text-xs font-semibold whitespace-nowrap inline-flex items-center gap-1.5">
                          <DoshaIcon
                            className={`w-3.5 h-3.5 shrink-0 ${
                              isSelected ? 'text-[#FEF3E2]' : 'text-[#B45309]'
                            }`}
                            aria-hidden="true"
                          />
                          {w.dosha}
                        </span>
                        {isLive && (
                          <span
                            className={`text-[11px] font-medium whitespace-nowrap ${
                              isSelected ? 'text-[#FEF3E2]' : 'text-[#B45309]'
                            }`}
                          >
                            Now
                          </span>
                        )}
                      </div>
                      <span
                        className={`block text-[11px] font-mono tabular-nums whitespace-nowrap mt-0.5 ${
                          isSelected ? 'text-white/85' : 'text-[#4B5563]'
                        }`}
                      >
                        {w.label}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>
          </div>
        </section>

        {/* Immunity Score Ring (Ojas & Daily Discipline) */}
        <section
          aria-label="Immunity Score"
          className="lg:col-span-4 bg-white border border-[#E5E7EB] rounded-xl p-6 flex flex-col justify-between gap-5"
        >
          <div className="space-y-1">
            <CardCitation
              citation="Ashtanga Hridayam · Uttarasthana Ch. 39"
              secondary="Daily Ojas Progress"
            />
            <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
              <ShieldCheck className="w-5 h-5 text-[#1B4332] shrink-0" aria-hidden="true" />
              Immunity Score
            </h2>
          </div>

          <div className="flex flex-col items-center py-2">
            <div className="relative w-36 h-36 flex items-center justify-center">
              <svg viewBox="0 0 132 132" className="w-full h-full -rotate-90" aria-hidden="true">
                <circle
                  cx="66"
                  cy="66"
                  r={ringRadius}
                  fill="none"
                  stroke="#F3F4F1"
                  strokeWidth="12"
                />
                <circle
                  cx="66"
                  cy="66"
                  r={ringRadius}
                  fill="none"
                  stroke={score.total >= 60 ? '#1B4332' : '#B45309'}
                  strokeWidth="12"
                  strokeDasharray={ringCircumference}
                  strokeDashoffset={ringOffset}
                  strokeLinecap="round"
                  className="transition-all duration-300"
                />
              </svg>
              <div className="absolute inset-0 flex flex-col items-center justify-center">
                <span
                  data-testid="immunity-score-value"
                  className="font-mono text-3xl font-semibold text-[#1F2937] tabular-nums"
                >
                  {score.total}
                </span>
                <span className="text-xs text-[#4B5563]">of 100 pts</span>
              </div>
            </div>
            <p className="mt-3 text-xs text-[#4B5563] text-center leading-relaxed">
              {scoreEncouragement}
            </p>
          </div>

          <dl className="divide-y divide-[#E5E7EB] border-t border-[#E5E7EB] text-xs">
            <div className="py-2 flex items-center justify-between">
              <dt className="text-[#4B5563] inline-flex items-center gap-1.5">
                <CheckSquare className="w-3.5 h-3.5 text-[#1B4332] shrink-0" aria-hidden="true" />
                Dinacharya Routine (8 steps)
              </dt>
              <dd className="font-mono font-medium text-[#1F2937] tabular-nums">
                {score.routinePoints} / 50
              </dd>
            </div>
            <div className="py-2 flex items-center justify-between">
              <dt className="text-[#4B5563] inline-flex items-center gap-1.5">
                <Moon className="w-3.5 h-3.5 text-[#1B4332] shrink-0" aria-hidden="true" />
                Evening Dharaniya Reflection
              </dt>
              <dd className="font-mono font-medium text-[#1F2937] tabular-nums">
                {score.mindPoints} / 20
              </dd>
            </div>
            <div className="py-2 flex items-center justify-between">
              <dt className="text-[#4B5563] inline-flex items-center gap-1.5">
                <Droplets className="w-3.5 h-3.5 text-[#B45309] shrink-0" aria-hidden="true" />
                Post-Meal Water & Pairing
              </dt>
              <dd className="font-mono font-medium text-[#1F2937] tabular-nums">
                {score.mealsWaterPoints} / 20
              </dd>
            </div>
            <div className="pt-2 flex items-center justify-between">
              <dt className="text-[#4B5563] inline-flex items-center gap-1.5">
                <Sprout className="w-3.5 h-3.5 text-[#1B4332] shrink-0" aria-hidden="true" />
                Langhana / Soaked Pulses
              </dt>
              <dd className="font-mono font-medium text-[#1F2937] tabular-nums">
                {score.resetPoints} / 10
              </dd>
            </div>
          </dl>
        </section>
      </div>

      {/* Bottom Row: Auto-Detected Indian Season Card + Daily Sutra */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
        {/* Auto-Detected Indian Season Card */}
        <section
          aria-label="Current Indian Season"
          className="lg:col-span-6 bg-white border border-[#E5E7EB] rounded-xl p-6 flex flex-col justify-between gap-4"
        >
          <div className="space-y-2">
            <CardCitation
              citation={seasonInfo.currentSeason.citation}
              secondary={`Auto-Detected Ritu · ${seasonInfo.currentSeason.solarCycle}`}
            />
            <div className="flex items-baseline justify-between gap-3 flex-wrap">
              <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                <SeasonIcon className="w-5 h-5 text-[#B45309] shrink-0" aria-hidden="true" />
                {seasonInfo.currentSeason.name} ({seasonInfo.currentSeason.english})
              </h2>
              <span className="text-xs font-mono text-[#4B5563]">
                {seasonInfo.currentSeason.monthsLabel}
              </span>
            </div>
            <p className="text-sm font-medium text-[#1B4332]">
              {seasonInfo.currentSeason.strengthAndAgni}
            </p>
            {!isCompact && (
              <p className="text-sm text-[#1F2937] leading-relaxed">
                {seasonInfo.currentSeason.dietAndLifestyle}
              </p>
            )}
          </div>

          {seasonInfo.isRitusandhi && seasonInfo.outgoingSeason && seasonInfo.incomingSeason ? (
            <div className="p-4 rounded-lg bg-[#FEF3E2] border border-[#B45309]/30 space-y-1">
              <p className="text-xs font-semibold text-[#B45309]">
                <SanskritTerm term="Ritucharya & Ritusandhi">Ritusandhi</SanskritTerm> Transition
                Active · Day {seasonInfo.ritusandhiDay} of 14
              </p>
              <p className="text-xs text-[#1F2937] leading-relaxed">
                Transitioning gradually from {seasonInfo.outgoingSeason.name} to{' '}
                {seasonInfo.incomingSeason.name}. Phase out outgoing foods slowly over 14 days to
                prevent seasonal colds and gut upsets.
              </p>
            </div>
          ) : (
            <p className="text-xs text-[#4B5563] pt-2 border-t border-[#E5E7EB]">
              Next 14-day <SanskritTerm term="Ritucharya & Ritusandhi">Ritusandhi</SanskritTerm>{' '}
              window begins in{' '}
              <span className="font-mono font-semibold text-[#1F2937] tabular-nums">
                {seasonInfo.daysUntilNextRitusandhi}
              </span>{' '}
              days ({seasonInfo.nextTransitionPair.from.name} →{' '}
              {seasonInfo.nextTransitionPair.to.name}).
            </p>
          )}

          <div className="flex items-center justify-between pt-1">
            <button
              type="button"
              onClick={() => onNavigate('seasons')}
              className="min-h-[44px] text-sm font-semibold text-[#1B4332] hover:underline underline-offset-4 inline-flex items-center gap-1.5"
            >
              View 6-Season Ritucharya Calendar
              <ArrowRight className="w-4 h-4" aria-hidden="true" />
            </button>
          </div>
        </section>

        {/* Daily Sutra Card */}
        <section
          aria-label="Daily Sutra"
          className="lg:col-span-6 bg-white border border-[#E5E7EB] rounded-xl p-6 flex flex-col justify-between gap-5"
        >
          <div className="flex items-start justify-between gap-3">
            <div className="space-y-1">
              <CardCitation
                citation={activeSutra.citation}
                secondary={`Daily Sutra ${sutraIndex + 1} of ${DAILY_SUTRAS.length}`}
              />
              <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                <BookOpen className="w-5 h-5 text-[#1B4332]" aria-hidden="true" />
                Vagbhata’s Daily Sutra
              </h2>
            </div>
            <div className="flex items-center gap-1 shrink-0">
              <button
                type="button"
                onClick={() => setSutraOffset((prev) => prev - 1)}
                aria-label="Previous daily sutra"
                className="min-h-[44px] min-w-[44px] rounded-lg border border-[#E5E7EB] flex items-center justify-center text-[#1F2937] hover:bg-[#F3F4F1] transition-colors"
              >
                <ChevronLeft className="w-4 h-4" aria-hidden="true" />
              </button>
              <button
                type="button"
                onClick={() => setSutraOffset((prev) => prev + 1)}
                aria-label="Next daily sutra"
                className="min-h-[44px] min-w-[44px] rounded-lg border border-[#E5E7EB] flex items-center justify-center text-[#1F2937] hover:bg-[#F3F4F1] transition-colors"
              >
                <ChevronRight className="w-4 h-4" aria-hidden="true" />
              </button>
            </div>
          </div>

          <blockquote className="p-4 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] space-y-2">
            <p className="font-serif italic text-lg text-[#1B4332] leading-snug">
              “{activeSutra.sanskrit}”
            </p>
            {!isCompact && (
              <p className="text-sm text-[#1F2937] leading-relaxed">{activeSutra.translation}</p>
            )}
          </blockquote>

          <div className="space-y-1 pt-1">
            <p className="text-xs font-semibold text-[#B45309]">Today’s Practical Anchor</p>
            <p className="text-sm text-[#4B5563] leading-relaxed">{activeSutra.practice}</p>
          </div>
        </section>
      </div>
    </div>
  );
};
