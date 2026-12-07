import React, { useEffect, useState } from 'react';
import {
  Activity,
  Award,
  Bath,
  Bell,
  CalendarDays,
  Check,
  ChevronDown,
  ChevronUp,
  Clock,
  Coins,
  Droplets,
  Eye,
  Flame,
  Hand,
  HeartHandshake,
  Moon,
  Pause,
  Play,
  RotateCcw,
  Scale,
  ScrollText,
  Sparkles,
  Sunrise,
  Timer,
  Utensils,
  Zap,
} from 'lucide-react';

const STEP_ICONS: Record<string, React.ComponentType<{ className?: string }>> = {
  'step-1-brahma-muhurta': Sunrise,
  'step-2-oral-cleansing': Sparkles,
  'step-3-sensory-cleansing': Droplets,
  'step-4-abhyanga': Hand,
  'step-5-vyayama': Activity,
  'step-6-udvartana-snana': Bath,
  'step-7-midday-meal-early-dinner': Utensils,
  'step-8-sadvritta': HeartHandshake,
};

const VEGA_ICONS: Record<string, React.ComponentType<{ className?: string }>> = {
  lobha: Coins,
  irshya: Eye,
  dvesha: Flame,
  matsarya: Scale,
  raga: Zap,
};
import { DHARANIYA_VEGAS, DINACHARYA_STEPS } from '../data/ashtangaData';
import { DayLog, ReadingDensity, ReminderItem, RoutineMode } from '../types/wellness';
import { formatDuration, getLast7Days } from '../utils/ayurvedaLogic';
import { playGentleBell } from '../utils/storage';
import { CardCitation } from './CardCitation';
import { SanskritTerm } from './SanskritTerm';

interface RoutineViewProps {
  routineMode: RoutineMode;
  readingDensity: ReadingDensity;
  selectedDateKey: string;
  todayKey: string;
  logsByDate: Record<string, DayLog>;
  currentStreak: number;
  bestStreak: number;
  reminders: ReminderItem[];
  onSetRoutineMode: (mode: RoutineMode) => void;
  onSelectDateKey: (dateKey: string) => void;
  onToggleStep: (dateKey: string, stepId: string) => void;
  onToggleDharaniya: (dateKey: string, vegaId: string) => void;
  onUpdateReflectionNote: (dateKey: string, note: string) => void;
  onUpdateReminder: (id: string, patch: Partial<ReminderItem>) => void;
}

export const RoutineView: React.FC<RoutineViewProps> = ({
  routineMode,
  readingDensity,
  selectedDateKey,
  todayKey,
  logsByDate,
  currentStreak,
  bestStreak,
  reminders,
  onSetRoutineMode,
  onSelectDateKey,
  onToggleStep,
  onToggleDharaniya,
  onUpdateReflectionNote,
  onUpdateReminder,
}) => {
  const isCompact = readingDensity === 'compact';
  const [expandedStepIds, setExpandedStepIds] = useState<string[]>(['step-3-sensory-cleansing']);

  // 5-Minute Oil-Pulling (Gandusha) Timer state (default 5:00 = 300s, optional 10:00 classical)
  const [oilDurationSecs, setOilDurationSecs] = useState<number>(300);
  const [oilRemaining, setOilRemaining] = useState<number>(300);
  const [oilRunning, setOilRunning] = useState<boolean>(false);
  const [oilFinishedNotice, setOilFinishedNotice] = useState<boolean>(false);

  // Browser notification feedback banner (never window.alert)
  const [reminderStatus, setReminderStatus] = useState<string>('');

  useEffect(() => {
    if (!oilRunning) return;
    const interval = window.setInterval(() => {
      setOilRemaining((prev) => {
        if (prev <= 1) {
          setOilRunning(false);
          setOilFinishedNotice(true);
          playGentleBell();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(interval);
  }, [oilRunning]);

  const activeLog: DayLog = logsByDate[selectedDateKey] ?? {
    dateKey: selectedDateKey,
    completedSteps: [],
    dharaniyaChecked: [],
    reflectionNote: '',
    waterTimerCompletedCount: 0,
    viruddhaCheckedToday: false,
    langhanaCompleted: false,
    pulseSoaked: false,
  };

  const last7Days = getLast7Days(new Date());
  const completedCount = activeLog.completedSteps.length;

  const toggleExpand = (stepId: string) => {
    setExpandedStepIds((prev) =>
      prev.includes(stepId) ? prev.filter((id) => id !== stepId) : [...prev, stepId]
    );
  };

  const handleSelectOilDuration = (secs: number) => {
    setOilRunning(false);
    setOilFinishedNotice(false);
    setOilDurationSecs(secs);
    setOilRemaining(secs);
  };

  const handleRequestNotification = async () => {
    if (typeof window === 'undefined' || !('Notification' in window)) {
      setReminderStatus(
        'Browser push notifications are unavailable here. Your reminder schedule is saved locally and checked while the app is open.'
      );
      return;
    }
    try {
      const perm = await Notification.requestPermission();
      if (perm === 'granted') {
        new Notification('Ashtanga Wellness Reminders Enabled', {
          body: 'You will receive gentle Dosha Clock prompts for your active Dinacharya anchors.',
        });
        setReminderStatus('Browser notifications granted and test reminder sent.');
      } else {
        setReminderStatus(
          'Notification permission not granted. Reminders remain saved locally inside Ashtanga Wellness.'
        );
      }
    } catch {
      setReminderStatus(
        'In-iframe notification prompt blocked by browser policy. Reminder times are saved locally.'
      );
    }
  };

  const oilProgress = 1 - oilRemaining / oilDurationSecs;

  return (
    <div className="space-y-8">
      {/* Header & Classical vs 20-Min Urban Mode Toggle */}
      <section className="flex flex-col md:flex-row md:items-end justify-between gap-4 border-b border-[#E5E7EB] pb-6">
        <div className="space-y-1.5">
          <CardCitation
            citation="Ashtanga Hridayam · Sutrasthana Ch. 2"
            secondary="Dinacharya Adhyaya · 8-Step Preventive Daily Routine"
          />
          <h1 className="text-3xl sm:text-4xl font-semibold tracking-tight text-[#1F2937]">
            Daily Routine (<SanskritTerm term="Dinacharya" />)
          </h1>
        </div>

        {/* Classical vs 20-Min Urban Segmented Switch */}
        <div
          role="group"
          aria-label="Routine pace mode"
          className="inline-flex p-1 rounded-lg bg-[#ECEEE9] border border-[#E5E7EB] self-start md:self-auto"
        >
          <button
            type="button"
            aria-pressed={routineMode === 'urban'}
            onClick={() => onSetRoutineMode('urban')}
            className={`min-h-[44px] px-4 py-2 rounded-md text-sm font-medium transition-colors whitespace-nowrap shrink-0 inline-flex items-center gap-1.5 ${
              routineMode === 'urban'
                ? 'bg-[#1B4332] text-white'
                : 'text-[#1F2937] hover:text-[#1B4332]'
            }`}
          >
            <Clock className="w-4 h-4 shrink-0" aria-hidden="true" />
            <span>20-Min Urban Mode</span>
          </button>
          <button
            type="button"
            aria-pressed={routineMode === 'classical'}
            onClick={() => onSetRoutineMode('classical')}
            className={`min-h-[44px] px-4 py-2 rounded-md text-sm font-medium transition-colors whitespace-nowrap shrink-0 inline-flex items-center gap-1.5 ${
              routineMode === 'classical'
                ? 'bg-[#1B4332] text-white'
                : 'text-[#1F2937] hover:text-[#1B4332]'
            }`}
          >
            <ScrollText className="w-4 h-4 shrink-0" aria-hidden="true" />
            <span>Classical Mode</span>
          </button>
        </div>
      </section>

      {/* 7-Day Habit Strip & Streak Counter */}
      <section
        aria-label="7-Day Habit Strip and Streak Counter"
        className="bg-white border border-[#E5E7EB] rounded-xl p-6"
      >
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-6">
          <div className="space-y-1">
            <CardCitation
              citation="Ashtanga Hridayam · Sutrasthana Ch. 2"
              secondary={
                selectedDateKey === todayKey
                  ? `Viewing Today · ${completedCount} of 8 steps complete`
                  : `Viewing ${selectedDateKey} · ${completedCount} of 8 steps complete`
              }
            />
            <h2 className="text-xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
              <CalendarDays className="w-5 h-5 text-[#1B4332] shrink-0" aria-hidden="true" />
              7-Day Consistency Strip
            </h2>
          </div>

          {/* Streak Metrics */}
          <div className="flex items-center gap-6 shrink-0">
            <div className="flex items-center gap-2.5">
              <Flame className="w-5 h-5 text-[#B45309]" aria-hidden="true" />
              <div>
                <p
                  data-testid="current-streak"
                  className="font-mono text-xl font-semibold text-[#1F2937] tabular-nums leading-none"
                >
                  {currentStreak} {currentStreak === 1 ? 'day' : 'days'}
                </p>
                <p className="text-xs text-[#4B5563] mt-0.5">Current Streak</p>
              </div>
            </div>
            <div className="h-8 w-px bg-[#E5E7EB]" aria-hidden="true" />
            <div className="flex items-center gap-2.5">
              <Award className="w-5 h-5 text-[#1B4332]" aria-hidden="true" />
              <div>
                <p className="font-mono text-xl font-semibold text-[#1B4332] tabular-nums leading-none">
                  {bestStreak} {bestStreak === 1 ? 'day' : 'days'}
                </p>
                <p className="text-xs text-[#4B5563] mt-0.5">Best Streak</p>
              </div>
            </div>
          </div>
        </div>

        {/* 7 Interactive Day Buttons */}
        <div className="mt-5 grid grid-cols-7 gap-2">
          {last7Days.map((day) => {
            const log = logsByDate[day.dateKey];
            const stepCount = log ? log.completedSteps.length : 0;
            const isSelected = day.dateKey === selectedDateKey;
            return (
              <button
                key={day.dateKey}
                type="button"
                onClick={() => onSelectDateKey(day.dateKey)}
                aria-current={isSelected ? 'date' : undefined}
                aria-label={`${day.weekdayShort} ${day.dayNum}, ${stepCount} of 8 steps done`}
                className={`min-h-[68px] py-2.5 px-1.5 rounded-lg border flex flex-col items-center justify-center gap-1 transition-colors ${
                  isSelected
                    ? 'bg-[#1B4332] text-white border-[#1B4332]'
                    : 'bg-[#F3F4F1]/70 text-[#1F2937] border-[#E5E7EB] hover:bg-[#E9F0EC]'
                }`}
              >
                <span
                  className={`text-[11px] font-medium ${
                    isSelected ? 'text-white/80' : 'text-[#4B5563]'
                  }`}
                >
                  {day.isToday ? 'Today' : day.weekdayShort}
                </span>
                <span className="font-mono text-base font-semibold tabular-nums">
                  {day.dayNum}
                </span>
                <span
                  className={`font-mono text-[11px] tabular-nums ${
                    isSelected
                      ? 'text-[#FEF3E2]'
                      : stepCount > 0
                        ? 'text-[#1B4332] font-semibold'
                        : 'text-[#4B5563]'
                  }`}
                >
                  {stepCount}/8
                </span>
              </button>
            );
          })}
        </div>
      </section>

      {/* Main Split: 8 Expandable Dinacharya Steps (Left) + Oil-Pulling Timer & Reminders (Right) */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* 8 Expandable Dinacharya Steps */}
        <section
          aria-label="8 Dinacharya Steps"
          className="lg:col-span-8 bg-white border border-[#E5E7EB] rounded-xl divide-y divide-[#E5E7EB]"
        >
          <div className="p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
            <div className="space-y-1">
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 2"
                secondary={
                  routineMode === 'urban'
                    ? '20-Min Urban Morning Adaptation'
                    : 'Full Classical Sequence'
                }
              />
              <h2 className="text-2xl font-semibold text-[#1F2937]">
                The 8 Classical Steps
              </h2>
            </div>
            <span className="font-mono text-sm font-semibold text-[#1B4332] tabular-nums">
              {completedCount} / 8 logged
            </span>
          </div>

          {selectedDateKey !== todayKey && (
            <div className="px-5 sm:px-6 py-3 bg-[#FEF3E2]/80 flex flex-wrap items-center justify-between gap-2 text-xs">
              <p className="text-[#92400E] font-medium">
                Viewing past date ({selectedDateKey}) — changes apply to that day’s log.
              </p>
              <button
                type="button"
                onClick={() => onSelectDateKey(todayKey)}
                className="font-semibold text-[#1B4332] hover:underline underline-offset-4 whitespace-nowrap"
              >
                Jump Back to Today →
              </button>
            </div>
          )}

          {DINACHARYA_STEPS.map((step) => {
            const isChecked = activeLog.completedSteps.includes(step.id);
            const isExpanded = expandedStepIds.includes(step.id);
            const StepIcon = STEP_ICONS[step.id] ?? Sunrise;
            const modeDuration =
              routineMode === 'urban' ? step.urbanDuration : step.classicalDuration;
            const modeSummary =
              routineMode === 'urban' ? step.urbanSummary : step.classicalSummary;

            return (
              <article key={step.id} className="p-5 sm:px-6 transition-colors">
                <div className="flex items-start gap-4">
                  {/* Accessible 44px Checkbox Target */}
                  <button
                    type="button"
                    role="checkbox"
                    aria-checked={isChecked}
                    aria-label={`Mark step ${step.number}: ${step.title} complete`}
                    onClick={() => onToggleStep(selectedDateKey, step.id)}
                    className="-ml-2 -mt-1 min-w-[44px] min-h-[44px] flex items-center justify-center shrink-0 rounded-lg focus-visible:outline-2 focus-visible:outline-[#1B4332]"
                  >
                    <span
                      className={`w-6 h-6 rounded border flex items-center justify-center transition-colors ${
                        isChecked
                          ? 'bg-[#1B4332] border-[#1B4332] text-white'
                          : 'bg-white border-[#1B4332]/40 text-transparent hover:border-[#1B4332]'
                      }`}
                    >
                      <Check className="w-4 h-4" aria-hidden="true" />
                    </span>
                  </button>

                  <div className="flex-1 min-w-0">
                    <div className="flex items-start justify-between gap-3">
                      <div className="flex items-start gap-3">
                        <span
                          aria-hidden="true"
                          className={`mt-0.5 w-8 h-8 rounded-lg flex items-center justify-center shrink-0 border ${
                            isChecked
                              ? 'bg-[#E9F0EC] border-[#1B4332]/20 text-[#1B4332]'
                              : 'bg-[#F3F4F1] border-[#E5E7EB] text-[#B45309]'
                          }`}
                        >
                          <StepIcon className="w-4 h-4" />
                        </span>
                        <div className="space-y-1">
                          <p className="text-xs text-[#4B5563]">
                            <span className="font-mono font-semibold text-[#B45309]">
                              0{step.number}.
                            </span>{' '}
                            <span>{step.sanskritTerm}</span> <span aria-hidden="true">·</span>{' '}
                            <span>{modeDuration}</span>
                          </p>
                          <h3
                            className={`text-lg font-semibold ${
                              isChecked ? 'line-through text-[#4B5563]' : 'text-[#1F2937]'
                            }`}
                          >
                            {step.title}
                          </h3>
                        </div>
                      </div>

                      <button
                        type="button"
                        aria-expanded={isExpanded}
                        aria-label={`${isExpanded ? 'Collapse' : 'Expand'} details for ${step.title}`}
                        onClick={() => toggleExpand(step.id)}
                        className="min-h-[44px] min-w-[44px] rounded-lg border border-[#E5E7EB] flex items-center justify-center text-[#4B5563] hover:text-[#1F2937] hover:bg-[#F3F4F1] transition-colors shrink-0"
                      >
                        {isExpanded ? (
                          <ChevronUp className="w-4 h-4" aria-hidden="true" />
                        ) : (
                          <ChevronDown className="w-4 h-4" aria-hidden="true" />
                        )}
                      </button>
                    </div>

                    {!isCompact && (
                      <p className="mt-2 text-sm text-[#1F2937] leading-relaxed">{modeSummary}</p>
                    )}

                    {isExpanded && (
                      <div className="mt-4 p-4 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] space-y-3">
                        <p className="text-sm text-[#1F2937] leading-relaxed">
                          <span className="font-semibold text-[#1B4332]">Classical Practice: </span>
                          {step.detailedRule}
                        </p>
                        {step.priorityZones && (
                          <div className="space-y-1">
                            <p className="text-xs font-semibold text-[#B45309]">
                              Vagbhata’s 3 Daily Priority Zones
                            </p>
                            <ul className="list-disc pl-5 text-sm text-[#1F2937] space-y-0.5">
                              {step.priorityZones.map((zone) => (
                                <li key={zone}>{zone}</li>
                              ))}
                            </ul>
                          </div>
                        )}
                        <p className="text-sm text-[#4B5563]">
                          <span className="font-semibold text-[#1F2937]">Benefit: </span>
                          {step.benefit}
                        </p>
                        <CardCitation citation={step.citation} />
                      </div>
                    )}
                  </div>
                </div>
              </article>
            );
          })}
        </section>

        {/* Right Sidebar Column: 5-Minute Oil-Pulling Timer + Browser Reminders */}
        <div className="lg:col-span-4 space-y-6">
          {/* 5-Minute Oil-Pulling Timer (Gandusha) */}
          <section
            id="oil-pulling-section"
            aria-label="Oil Pulling Timer"
            className="scroll-mt-20 bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-5"
          >
            <div className="space-y-1">
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 2"
                secondary="Gandusha · Step 3"
              />
              <h2 className="text-xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                <Timer className="w-5 h-5 text-[#B45309]" aria-hidden="true" />
                Oil-Pulling Timer
              </h2>
            </div>

            {/* Duration Toggle: 5 Min (Urban) vs 10 Min (Classical) */}
            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => handleSelectOilDuration(300)}
                aria-pressed={oilDurationSecs === 300}
                className={`min-h-[40px] px-3 py-1.5 rounded-lg text-xs font-medium border transition-colors ${
                  oilDurationSecs === 300
                    ? 'bg-[#E9F0EC] border-[#1B4332] text-[#1B4332] font-semibold'
                    : 'bg-white border-[#E5E7EB] text-[#4B5563] hover:bg-[#F3F4F1]'
                }`}
              >
                5 Min (Standard)
              </button>
              <button
                type="button"
                onClick={() => handleSelectOilDuration(600)}
                aria-pressed={oilDurationSecs === 600}
                className={`min-h-[40px] px-3 py-1.5 rounded-lg text-xs font-medium border transition-colors ${
                  oilDurationSecs === 600
                    ? 'bg-[#E9F0EC] border-[#1B4332] text-[#1B4332] font-semibold'
                    : 'bg-white border-[#E5E7EB] text-[#4B5563] hover:bg-[#F3F4F1]'
                }`}
              >
                10 Min (Extended)
              </button>
            </div>

            {/* Digital Timer + Progress Bar */}
            <div className="p-5 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] text-center space-y-3">
              <p
                data-testid="oil-timer-display"
                className="font-mono text-4xl font-semibold text-[#1B4332] tabular-nums"
              >
                {formatDuration(oilRemaining)}
              </p>
              <div className="w-full h-2 rounded-full bg-[#E5E7EB] overflow-hidden">
                <div
                  className="h-full bg-[#1B4332] transition-all duration-300"
                  style={{ width: `${Math.min(100, oilProgress * 100)}%` }}
                />
              </div>
              <p className="text-xs text-[#4B5563] leading-relaxed">
                Swish warm sesame oil gently without swallowing. Spit into a tissue and rinse with
                warm water.
              </p>
            </div>

            {oilFinishedNotice && (
              <div className="p-3.5 rounded-lg bg-[#E9F0EC] border border-[#1B4332]/30 text-xs text-[#1B4332] space-y-2">
                <p className="font-semibold">
                  Gandusha session complete! Rinse gently with warm water.
                </p>
                {!activeLog.completedSteps.includes('step-3-sensory-cleansing') && (
                  <button
                    type="button"
                    onClick={() => onToggleStep(selectedDateKey, 'step-3-sensory-cleansing')}
                    className="font-semibold underline underline-offset-4"
                  >
                    Mark Step 3 (Sensory Cleansing) Complete
                  </button>
                )}
              </div>
            )}

            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => {
                  setOilFinishedNotice(false);
                  if (oilRemaining === 0) setOilRemaining(oilDurationSecs);
                  setOilRunning((prev) => !prev);
                }}
                className="flex-1 min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] transition-colors inline-flex items-center justify-center gap-2"
              >
                {oilRunning ? (
                  <>
                    <Pause className="w-4 h-4" aria-hidden="true" />
                    Pause Timer
                  </>
                ) : (
                  <>
                    <Play className="w-4 h-4" aria-hidden="true" />
                    {oilRemaining < oilDurationSecs && oilRemaining > 0
                      ? 'Resume'
                      : `Start ${Math.round(oilDurationSecs / 60)}-Min Timer`}
                  </>
                )}
              </button>
              <button
                type="button"
                onClick={() => {
                  setOilRunning(false);
                  setOilFinishedNotice(false);
                  setOilRemaining(oilDurationSecs);
                }}
                aria-label="Reset oil-pulling timer"
                className="min-h-[44px] min-w-[44px] px-3 py-2 rounded-lg border border-[#E5E7EB] text-[#1F2937] hover:bg-[#F3F4F1] transition-colors inline-flex items-center justify-center"
              >
                <RotateCcw className="w-4 h-4" aria-hidden="true" />
              </button>
            </div>
          </section>

          {/* Browser Reminders Panel */}
          <section
            aria-label="Dosha Clock Browser Reminders"
            className="bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-4"
          >
            <div className="space-y-1">
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 2 & 7"
                secondary="Daily Notification Schedule"
              />
              <h2 className="text-xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                <Bell className="w-5 h-5 text-[#1B4332]" aria-hidden="true" />
                Browser Reminders
              </h2>
            </div>

            <div className="divide-y divide-[#E5E7EB]">
              {reminders.map((rem) => (
                <div key={rem.id} className="py-3 flex items-center justify-between gap-3">
                  <div className="min-w-0">
                    <label
                      htmlFor={`rem-time-${rem.id}`}
                      className="block text-sm font-medium text-[#1F2937] truncate"
                    >
                      {rem.label}
                    </label>
                    <p className="text-xs text-[#4B5563]">{rem.doshaWindow}</p>
                  </div>
                  <div className="flex items-center gap-2 shrink-0">
                    <input
                      id={`rem-time-${rem.id}`}
                      type="time"
                      value={rem.time}
                      onChange={(e) => onUpdateReminder(rem.id, { time: e.target.value })}
                      className="min-h-[38px] px-2 py-1 rounded-md border border-[#E5E7EB] bg-[#F3F4F1] font-mono text-xs text-[#1F2937] tabular-nums"
                    />
                    <button
                      type="button"
                      role="switch"
                      aria-checked={rem.enabled}
                      aria-label={`Toggle ${rem.label} reminder`}
                      onClick={() => onUpdateReminder(rem.id, { enabled: !rem.enabled })}
                      className={`min-h-[38px] px-3 rounded-md text-xs font-semibold border transition-colors ${
                        rem.enabled
                          ? 'bg-[#1B4332] text-white border-[#1B4332]'
                          : 'bg-white text-[#4B5563] border-[#E5E7EB] hover:bg-[#F3F4F1]'
                      }`}
                    >
                      {rem.enabled ? 'On' : 'Off'}
                    </button>
                  </div>
                </div>
              ))}
            </div>

            <button
              type="button"
              onClick={handleRequestNotification}
              className="w-full min-h-[44px] px-4 py-2 rounded-lg border border-[#1B4332]/30 text-[#1B4332] text-sm font-medium hover:bg-[#E9F0EC] transition-colors"
            >
              Enable & Test Browser Notifications
            </button>

            {reminderStatus && (
              <p className="text-xs text-[#4B5563] leading-relaxed bg-[#F3F4F1] p-3 rounded-lg border border-[#E5E7EB]">
                {reminderStatus}
              </p>
            )}
          </section>
        </div>
      </div>

      {/* 5 Dharaniya Vegas Evening Reflection */}
      <section
        id="dharaniya-reflection-section"
        aria-label="5 Dharaniya Vegas Evening Reflection"
        className="scroll-mt-20 bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-5"
      >
        <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-3">
          <div className="space-y-1">
            <CardCitation
              citation="Ashtanga Hridayam · Sutrasthana Ch. 4"
              secondary="1-Minute Evening Mindfulness Reflection"
            />
            <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
              <Moon className="w-5 h-5 text-[#1B4332]" aria-hidden="true" />
              <span>
                The 5 <SanskritTerm term="Dharaniya Vegas" /> (Mental Impulses to Restrain)
              </span>
            </h2>
            {!isCompact && (
              <p className="text-sm text-[#4B5563] max-w-3xl">
                While physical urges must flow naturally, Vagbhata instructs us to consciously
                restrain five destructive mental waves each evening. Check each impulse you met with
                calm restraint today.
              </p>
            )}
          </div>
          <span className="font-mono text-sm font-semibold text-[#1B4332] tabular-nums shrink-0">
            {activeLog.dharaniyaChecked.length} / 5 practiced
          </span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-5 gap-3">
          {DHARANIYA_VEGAS.map((vega) => {
            const checked = activeLog.dharaniyaChecked.includes(vega.id);
            const VegaIcon = VEGA_ICONS[vega.id] ?? Moon;
            return (
              <button
                key={vega.id}
                type="button"
                role="checkbox"
                aria-checked={checked}
                onClick={() => onToggleDharaniya(selectedDateKey, vega.id)}
                className={`p-4 rounded-lg border text-left flex flex-col justify-between gap-3 transition-colors ${
                  checked
                    ? 'bg-[#E9F0EC] border-[#1B4332]'
                    : 'bg-[#F3F4F1]/70 border-[#E5E7EB] hover:bg-[#F3F4F1]'
                }`}
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <p className="font-serif text-base font-semibold text-[#1B4332] inline-flex items-center gap-1.5">
                      <VegaIcon className="w-4 h-4 text-[#B45309] shrink-0" aria-hidden="true" />
                      <span>{vega.sanskrit}</span>
                    </p>
                    <p className="text-xs font-medium text-[#B45309]">{vega.english}</p>
                  </div>
                  <span
                    className={`w-5 h-5 rounded border flex items-center justify-center shrink-0 ${
                      checked
                        ? 'bg-[#1B4332] border-[#1B4332] text-white'
                        : 'bg-white border-[#1B4332]/30 text-transparent'
                    }`}
                  >
                    <Check className="w-3.5 h-3.5" aria-hidden="true" />
                  </span>
                </div>
                <p className="text-xs text-[#4B5563] leading-relaxed">{vega.reflectionPrompt}</p>
              </button>
            );
          })}
        </div>

        <div className="space-y-1.5">
          <label htmlFor="evening-reflection-note" className="block text-xs font-semibold text-[#1F2937]">
            Evening Journal Note (Saved Locally for {selectedDateKey === todayKey ? 'Today' : selectedDateKey})
          </label>
          <textarea
            id="evening-reflection-note"
            rows={2}
            value={activeLog.reflectionNote}
            onChange={(e) => onUpdateReflectionNote(selectedDateKey, e.target.value)}
            placeholder="Note one moment of calm speech, contentment, or mental steadiness today..."
            className="w-full rounded-lg border border-[#E5E7EB] bg-[#F3F4F1]/60 px-4 py-3 text-sm text-[#1F2937] placeholder:text-[#4B5563]/70 focus:outline-2 focus:outline-[#1B4332]"
          />
        </div>
      </section>
    </div>
  );
};
