import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  BookOpen,
  BookOpenText,
  Calendar,
  CheckSquare,
  HelpCircle,
  Leaf,
  Lock,
  Moon,
  ScanText,
  Sun,
  Utensils,
} from 'lucide-react';
import { RESPONSIBLE_WELLNESS_DISCLAIMER } from './data/ashtangaData';
import {
  ActiveLanghanaState,
  ActivePulseSoakState,
  AppPersistedState,
  DayLog,
  MainTab,
  MealsSubTab,
  ReminderItem,
  RoutineMode,
} from './types/wellness';
import {
  calculateStreaks,
  formatDateKey,
  getIndianSeasonInfo,
} from './utils/ayurvedaLogic';
import {
  createEmptyDayLog,
  loadPersistedState,
  playGentleBell,
  savePersistedState,
} from './utils/storage';
import { TodayView } from './components/TodayView';
import { RoutineView } from './components/RoutineView';
import { MealsView } from './components/MealsView';
import { SeasonsView } from './components/SeasonsView';
import { LibraryView } from './components/LibraryView';
import { GuideModal } from './components/GuideModal';
import { WalkthroughTourModal } from './components/WalkthroughTourModal';

const NAV_ITEMS: { id: MainTab; label: string; shortLabel: string; icon: React.ComponentType<{ className?: string }> }[] = [
  { id: 'today', label: 'Today', shortLabel: 'Today', icon: Sun },
  { id: 'routine', label: 'Routine', shortLabel: 'Routine', icon: CheckSquare },
  { id: 'meals', label: 'Meals & Water', shortLabel: 'Meals', icon: Utensils },
  { id: 'seasons', label: 'Seasons', shortLabel: 'Seasons', icon: Calendar },
  { id: 'library', label: 'Library', shortLabel: 'Library', icon: BookOpen },
];

export default function App() {
  const [state, setState] = useState<AppPersistedState>(() => loadPersistedState());
  const [activeTab, setActiveTab] = useState<MainTab>('today');
  const [mealsSubTab, setMealsSubTab] = useState<MealsSubTab>('water');
  const todayKey = formatDateKey(new Date());
  const [selectedDateKey, setSelectedDateKey] = useState<string>(todayKey);

  const [guideOpen, setGuideOpen] = useState<boolean>(false);
  const [tourOpen, setTourOpen] = useState<boolean>(() => {
    if (typeof window === 'undefined') return false;
    const params = new URLSearchParams(window.location.search);
    return params.get('tour') === '1';
  });
  const [activeAlertMessage, setActiveAlertMessage] = useState<string>('');
  const firedRemindersRef = useRef<Set<string>>(new Set());

  // Persist every state change to localStorage
  useEffect(() => {
    savePersistedState(state);
  }, [state]);

  // Sync Warm Evening / Daylight theme attribute on <html>
  useEffect(() => {
    document.documentElement.setAttribute('data-theme', state.themeMode);
  }, [state.themeMode]);

  // Monitor active 60-min post-meal water timer completion & browser reminders
  useEffect(() => {
    const interval = window.setInterval(() => {
      const now = Date.now();
      // Check water timer completion
      setState((prev) => {
        if (prev.waterTimer.running && prev.waterTimer.endTimestamp && now >= prev.waterTimer.endTimestamp) {
          playGentleBell();
          const key = formatDateKey(new Date());
          const existing = prev.logsByDate[key] ?? createEmptyDayLog(key);
          setActiveAlertMessage(
            '60-minute post-meal water wait complete (Sutrasthana Ch. 5). You may now drink a full glass of lukewarm water.'
          );
          if (typeof Notification !== 'undefined' && Notification.permission === 'granted') {
            new Notification('Post-Meal Water Window Ready', {
              body: '60 minutes have passed since your meal. You may drink a full glass of warm water.',
            });
          }
          return {
            ...prev,
            waterTimer: {
              ...prev.waterTimer,
              running: false,
              endTimestamp: null,
              remainingSeconds: 0,
            },
            starterChecklist: {
              ...prev.starterChecklist,
              stepMealsDone: true,
            },
            logsByDate: {
              ...prev.logsByDate,
              [key]: {
                ...existing,
                waterTimerCompletedCount: existing.waterTimerCompletedCount + 1,
              },
            },
          };
        }
        return prev;
      });

      // Check enabled reminders for current HH:MM
      const dateObj = new Date();
      const hhmm = `${String(dateObj.getHours()).padStart(2, '0')}:${String(dateObj.getMinutes()).padStart(2, '0')}`;
      const dayPrefix = formatDateKey(dateObj);
      state.reminders.forEach((rem) => {
        const fireKey = `${dayPrefix}-${rem.id}-${rem.time}`;
        if (rem.enabled && rem.time === hhmm && !firedRemindersRef.current.has(fireKey)) {
          firedRemindersRef.current.add(fireKey);
          playGentleBell();
          setActiveAlertMessage(`Reminder (${rem.doshaWindow}): ${rem.label}`);
          if (typeof Notification !== 'undefined' && Notification.permission === 'granted') {
            new Notification(`Ashtanga Wellness: ${rem.label}`, {
              body: `${rem.doshaWindow} · ${rem.citation}`,
            });
          }
        }
      });
    }, 1000);

    return () => window.clearInterval(interval);
  }, [state.reminders]);

  const seasonInfo = useMemo(() => getIndianSeasonInfo(new Date()), []);
  const todayLog: DayLog = state.logsByDate[todayKey] ?? createEmptyDayLog(todayKey);
  const streaks = useMemo(() => calculateStreaks(state.logsByDate, new Date()), [state.logsByDate]);

  const updateDayLog = (dateKey: string, updater: (log: DayLog) => DayLog) => {
    setState((prev) => {
      const current = prev.logsByDate[dateKey] ?? createEmptyDayLog(dateKey);
      return {
        ...prev,
        logsByDate: {
          ...prev.logsByDate,
          [dateKey]: updater(current),
        },
      };
    });
  };

  const handleNavigate = (tab: MainTab, subTab?: MealsSubTab, sectionId?: string) => {
    setActiveTab(tab);
    if (subTab) setMealsSubTab(subTab);
    if (sectionId) {
      window.setTimeout(() => {
        const el = document.getElementById(sectionId);
        if (el) {
          el.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      }, 60);
    } else {
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  };

  const handleToggleTheme = () => {
    setState((prev) => ({
      ...prev,
      themeMode: prev.themeMode === 'daylight' ? 'evening' : 'daylight',
    }));
  };

  const handleToggleReadingDensity = () => {
    setState((prev) => ({
      ...prev,
      readingDensity: prev.readingDensity === 'full' ? 'compact' : 'full',
    }));
  };

  const handleToggleStep = (dateKey: string, stepId: string) => {
    setState((prev) => {
      const current = prev.logsByDate[dateKey] ?? createEmptyDayLog(dateKey);
      const exists = current.completedSteps.includes(stepId);
      const nextSteps = exists
        ? current.completedSteps.filter((id) => id !== stepId)
        : [...current.completedSteps, stepId];
      return {
        ...prev,
        starterChecklist: {
          ...prev.starterChecklist,
          stepRoutineDone: prev.starterChecklist.stepRoutineDone || nextSteps.length > 0,
        },
        logsByDate: {
          ...prev.logsByDate,
          [dateKey]: {
            ...current,
            completedSteps: nextSteps,
          },
        },
      };
    });
  };

  const handleToggleDharaniya = (dateKey: string, vegaId: string) => {
    updateDayLog(dateKey, (log) => {
      const exists = log.dharaniyaChecked.includes(vegaId);
      return {
        ...log,
        dharaniyaChecked: exists
          ? log.dharaniyaChecked.filter((id) => id !== vegaId)
          : [...log.dharaniyaChecked, vegaId],
      };
    });
  };

  const handleUpdateReflectionNote = (dateKey: string, note: string) => {
    updateDayLog(dateKey, (log) => ({ ...log, reflectionNote: note }));
  };

  const handleSetRoutineMode = (mode: RoutineMode) => {
    setState((prev) => ({ ...prev, routineMode: mode }));
  };

  const handleUpdateReminder = (id: string, patch: Partial<ReminderItem>) => {
    setState((prev) => ({
      ...prev,
      reminders: prev.reminders.map((r) => (r.id === id ? { ...r, ...patch } : r)),
    }));
  };

  const handleStartMeal = () => {
    setState((prev) => ({
      ...prev,
      mealActiveSince: Date.now(),
      waterTimer: {
        running: false,
        endTimestamp: null,
        remainingSeconds: 60 * 60,
        totalSeconds: 60 * 60,
        startedAt: null,
      },
    }));
  };

  const handleFinishMealStartWaterTimer = () => {
    const now = Date.now();
    const total = 60 * 60;
    setState((prev) => ({
      ...prev,
      mealActiveSince: null,
      starterChecklist: { ...prev.starterChecklist, stepMealsDone: true },
      waterTimer: {
        running: true,
        endTimestamp: now + total * 1000,
        remainingSeconds: total,
        totalSeconds: total,
        startedAt: now,
      },
    }));
  };

  const handleTogglePauseWaterTimer = () => {
    setState((prev) => {
      if (prev.waterTimer.running && prev.waterTimer.endTimestamp) {
        const remaining = Math.max(0, Math.ceil((prev.waterTimer.endTimestamp - Date.now()) / 1000));
        return {
          ...prev,
          waterTimer: {
            ...prev.waterTimer,
            running: false,
            endTimestamp: null,
            remainingSeconds: remaining,
          },
        };
      }
      const rem = prev.waterTimer.remainingSeconds > 0 ? prev.waterTimer.remainingSeconds : 60 * 60;
      return {
        ...prev,
        waterTimer: {
          ...prev.waterTimer,
          running: true,
          endTimestamp: Date.now() + rem * 1000,
          remainingSeconds: rem,
        },
      };
    });
  };

  const handleResetWaterTimer = () => {
    setState((prev) => ({
      ...prev,
      mealActiveSince: null,
      waterTimer: {
        running: false,
        endTimestamp: null,
        remainingSeconds: 60 * 60,
        totalSeconds: 60 * 60,
        startedAt: null,
      },
    }));
  };

  const handleCompleteWaterTimerEarly = () => {
    setState((prev) => {
      const current = prev.logsByDate[todayKey] ?? createEmptyDayLog(todayKey);
      return {
        ...prev,
        mealActiveSince: null,
        starterChecklist: { ...prev.starterChecklist, stepMealsDone: true },
        waterTimer: {
          running: false,
          endTimestamp: null,
          remainingSeconds: 60 * 60,
          totalSeconds: 60 * 60,
          startedAt: null,
        },
        logsByDate: {
          ...prev.logsByDate,
          [todayKey]: {
            ...current,
            waterTimerCompletedCount: current.waterTimerCompletedCount + 1,
          },
        },
      };
    });
    setActiveAlertMessage(
      'Post-meal water wait logged for today (Sutrasthana Ch. 5). Your Immunity Score has been updated.'
    );
  };

  const handleRecordViruddhaCheck = () => {
    setState((prev) => {
      const current = prev.logsByDate[todayKey] ?? createEmptyDayLog(todayKey);
      if (current.viruddhaCheckedToday && prev.starterChecklist.stepMealsDone) return prev;
      return {
        ...prev,
        starterChecklist: { ...prev.starterChecklist, stepMealsDone: true },
        logsByDate: {
          ...prev.logsByDate,
          [todayKey]: {
            ...current,
            viruddhaCheckedToday: true,
          },
        },
      };
    });
  };

  const handleUpdateLanghana = (next: ActiveLanghanaState) => {
    setState((prev) => ({ ...prev, langhana: next }));
  };

  const handleLogLanghanaComplete = () => {
    updateDayLog(todayKey, (log) => ({ ...log, langhanaCompleted: true }));
    setActiveAlertMessage(
      'Weekly Langhana digestive rest logged for today (Sutrasthana Ch. 14). Break your fast gently with warm food or ginger water.'
    );
  };

  const handleUpdatePulseSoak = (next: ActivePulseSoakState) => {
    setState((prev) => ({ ...prev, pulseSoak: next }));
  };

  const handleMarkPulseSoakedToday = () => {
    updateDayLog(todayKey, (log) => ({ ...log, pulseSoaked: true }));
    setActiveAlertMessage(
      'Overnight pulse soak logged for tonight (Sutrasthana Ch. 6). Soaking softens skins and keeps Vata calm.'
    );
  };

  const handleToggleSaveTip = (tipId: string) => {
    setState((prev) => {
      const exists = prev.savedTipIds.includes(tipId);
      return {
        ...prev,
        savedTipIds: exists
          ? prev.savedTipIds.filter((id) => id !== tipId)
          : [...prev.savedTipIds, tipId],
      };
    });
  };

  return (
    <div className="min-h-screen flex flex-col bg-[#FAF9F6] text-[#1F2937]">
      {/* Top Navigation Bar — Strictly 3 Zones on Desktop; Compact 52px on Mobile */}
      <header className="sticky top-0 z-30 h-[52px] md:h-16 bg-white/95 backdrop-blur-sm border-b border-[#E5E7EB]">
        <div className="max-w-6xl mx-auto h-full px-4 sm:px-6 flex items-center justify-between gap-2 sm:gap-6">
          {/* Zone 1: Single-line Brand Wordmark */}
          <button
            type="button"
            onClick={() => handleNavigate('today')}
            className="font-serif text-base sm:text-xl font-semibold tracking-tight text-[#1B4332] whitespace-nowrap shrink-0 focus-visible:outline-2 focus-visible:outline-[#1B4332] rounded inline-flex items-center gap-1.5 sm:gap-2"
          >
            <Leaf className="w-5 h-5 text-[#1B4332] shrink-0" aria-hidden="true" />
            <span>Ashtanga Wellness</span>
          </button>

          {/* Zone 2: 5 Clean Single-Line Nav Links (Desktop) */}
          <nav
            aria-label="Primary navigation"
            className="hidden md:flex items-center gap-5 lg:gap-6 text-sm font-medium"
          >
            {NAV_ITEMS.map((item) => {
              const Icon = item.icon;
              const isActive = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  aria-current={isActive ? 'page' : undefined}
                  onClick={() => handleNavigate(item.id)}
                  className={`py-1 whitespace-nowrap shrink-0 transition-colors border-b-2 inline-flex items-center gap-1.5 ${
                    isActive
                      ? 'text-[#1B4332] border-[#1B4332] font-semibold'
                      : 'text-[#4B5563] border-transparent hover:text-[#1F2937] hover:border-[#B45309]/40'
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0" aria-hidden="true" />
                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>

          {/* Zone 3: Quick Scan, Warm Evening Theme, and ? Guide Glossary */}
          <div className="flex items-center gap-1.5 sm:gap-2 shrink-0">
            <button
              type="button"
              onClick={handleToggleReadingDensity}
              aria-pressed={state.readingDensity === 'compact'}
              aria-label={
                state.readingDensity === 'compact'
                  ? 'Switch to Full Study reading view'
                  : 'Switch to Quick Scan compact reading view'
              }
              title={
                state.readingDensity === 'compact'
                  ? 'Quick Scan active — click for Full Study view'
                  : 'Full Study active — click for Quick Scan compact view'
              }
              className={`min-h-[38px] min-w-[38px] px-2 lg:px-3 py-1.5 rounded-lg border text-xs font-medium transition-colors whitespace-nowrap shrink-0 inline-flex items-center justify-center gap-1.5 ${
                state.readingDensity === 'compact'
                  ? 'bg-[#1B4332] text-white border-[#1B4332]'
                  : 'border-[#E5E7EB] bg-[#FAF9F6] text-[#1F2937] hover:bg-[#E9F0EC] hover:border-[#1B4332]/30'
              }`}
            >
              {state.readingDensity === 'compact' ? (
                <ScanText className="w-4 h-4 shrink-0" aria-hidden="true" />
              ) : (
                <BookOpenText className="w-4 h-4 shrink-0 text-[#1B4332]" aria-hidden="true" />
              )}
              <span className="hidden lg:inline">
                {state.readingDensity === 'compact' ? 'Quick Scan' : 'Full Study'}
              </span>
            </button>

            <button
              type="button"
              onClick={handleToggleTheme}
              aria-pressed={state.themeMode === 'evening'}
              aria-label={
                state.themeMode === 'evening'
                  ? 'Switch to Daylight Alabaster theme'
                  : 'Switch to Warm Evening theme'
              }
              title={
                state.themeMode === 'evening'
                  ? 'Warm Evening Mode active — click for Daylight'
                  : 'Switch to Warm Evening Mode for calm night reading'
              }
              className="min-h-[38px] min-w-[38px] px-2 py-1.5 rounded-lg border border-[#E5E7EB] bg-[#FAF9F6] text-[#1B4332] hover:bg-[#E9F0EC] hover:border-[#1B4332]/30 transition-colors shrink-0 inline-flex items-center justify-center"
            >
              {state.themeMode === 'evening' ? (
                <Sun className="w-4 h-4 text-[#B45309]" aria-hidden="true" />
              ) : (
                <Moon className="w-4 h-4" aria-hidden="true" />
              )}
            </button>

            <button
              type="button"
              onClick={() => setGuideOpen(true)}
              aria-label="Open plain-English Sanskrit Guide glossary"
              className="min-h-[38px] px-2.5 sm:px-3.5 py-1.5 rounded-lg border border-[#E5E7EB] bg-[#FAF9F6] text-[#1B4332] text-xs sm:text-sm font-medium hover:bg-[#E9F0EC] hover:border-[#1B4332]/30 transition-colors whitespace-nowrap shrink-0 inline-flex items-center gap-1.5"
            >
              <HelpCircle className="w-4 h-4 shrink-0" aria-hidden="true" />
              <span>? Guide</span>
            </button>
          </div>
        </div>
      </header>

      {/* Non-blocking In-App Alert Banner (for completed timers or reminders) */}
      {activeAlertMessage && (
        <div
          role="status"
          className="bg-[#1B4332] text-white px-4 py-3 text-sm"
        >
          <div className="max-w-6xl mx-auto flex items-center justify-between gap-4">
            <p>{activeAlertMessage}</p>
            <button
              type="button"
              onClick={() => setActiveAlertMessage('')}
              className="text-xs font-semibold underline underline-offset-4 whitespace-nowrap shrink-0"
            >
              Dismiss
            </button>
          </div>
        </div>
      )}

      {/* Main Content Container */}
      <main className="flex-1 w-full max-w-6xl mx-auto px-4 sm:px-6 py-6 sm:py-8 pb-24 md:pb-12">
        {activeTab === 'today' && (
          <TodayView
            todayLog={todayLog}
            todayKey={todayKey}
            routineMode={state.routineMode}
            readingDensity={state.readingDensity}
            waterTimer={state.waterTimer}
            seasonInfo={seasonInfo}
            starterChecklist={state.starterChecklist}
            currentStreak={streaks.currentStreak}
            onToggleStep={handleToggleStep}
            onStartWaterTimer={handleFinishMealStartWaterTimer}
            onDismissStarter={() =>
              setState((prev) => ({
                ...prev,
                starterChecklist: { ...prev.starterChecklist, dismissed: true },
              }))
            }
            onToggleStarterStep={(key) =>
              setState((prev) => ({
                ...prev,
                starterChecklist: {
                  ...prev.starterChecklist,
                  [key]: !prev.starterChecklist[key],
                },
              }))
            }
            onNavigate={handleNavigate}
            onOpenTour={() => setTourOpen(true)}
          />
        )}

        {activeTab === 'routine' && (
          <RoutineView
            routineMode={state.routineMode}
            readingDensity={state.readingDensity}
            selectedDateKey={selectedDateKey}
            todayKey={todayKey}
            logsByDate={state.logsByDate}
            currentStreak={streaks.currentStreak}
            bestStreak={streaks.bestStreak}
            reminders={state.reminders}
            onSetRoutineMode={handleSetRoutineMode}
            onSelectDateKey={setSelectedDateKey}
            onToggleStep={handleToggleStep}
            onToggleDharaniya={handleToggleDharaniya}
            onUpdateReflectionNote={handleUpdateReflectionNote}
            onUpdateReminder={handleUpdateReminder}
          />
        )}

        {activeTab === 'meals' && (
          <MealsView
            activeSubTab={mealsSubTab}
            readingDensity={state.readingDensity}
            onChangeSubTab={setMealsSubTab}
            waterTimer={state.waterTimer}
            mealActiveSince={state.mealActiveSince}
            waterCompletedToday={todayLog.waterTimerCompletedCount}
            langhanaCompletedToday={todayLog.langhanaCompleted}
            pulseSoakedToday={todayLog.pulseSoaked}
            onStartMeal={handleStartMeal}
            onFinishMealStartWaterTimer={handleFinishMealStartWaterTimer}
            onTogglePauseWaterTimer={handleTogglePauseWaterTimer}
            onResetWaterTimer={handleResetWaterTimer}
            onCompleteWaterTimerEarly={handleCompleteWaterTimerEarly}
            onRecordViruddhaCheck={handleRecordViruddhaCheck}
            langhana={state.langhana}
            onUpdateLanghana={handleUpdateLanghana}
            onLogLanghanaComplete={handleLogLanghanaComplete}
            pulseSoak={state.pulseSoak}
            onUpdatePulseSoak={handleUpdatePulseSoak}
            onMarkPulseSoakedToday={handleMarkPulseSoakedToday}
          />
        )}

        {activeTab === 'seasons' && (
          <SeasonsView liveSeasonInfo={seasonInfo} readingDensity={state.readingDensity} />
        )}

        {activeTab === 'library' && (
          <LibraryView
            readingDensity={state.readingDensity}
            savedTipIds={state.savedTipIds}
            onToggleSaveTip={handleToggleSaveTip}
          />
        )}
      </main>

      {/* Section 8 Responsible Wellness Disclaimer Footer */}
      <footer className="border-t border-[#E5E7EB] bg-white mt-auto pb-20 md:pb-8">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 py-6 space-y-3">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs text-[#4B5563]">
            <p className="font-semibold text-[#1B4332]">
              Ashtanga Wellness · Grounded exclusively in Acharya Vagbhata’s Ashtanga Hridayam
              (Sutrasthana & Uttarasthana)
            </p>
            <div className="flex items-center gap-4">
              <button
                type="button"
                onClick={() => setTourOpen(true)}
                className="text-[#1B4332] font-medium hover:underline underline-offset-4 whitespace-nowrap"
              >
                3-Step Tour
              </button>
              <button
                type="button"
                onClick={() => setGuideOpen(true)}
                className="text-[#1B4332] font-medium hover:underline underline-offset-4 whitespace-nowrap"
              >
                Sanskrit Glossary
              </button>
            </div>
          </div>
          <p className="text-xs text-[#4B5563] inline-flex items-center gap-1.5">
            <Lock className="w-3.5 h-3.5 text-[#1B4332] shrink-0" aria-hidden="true" />
            <span>
              100% private on your device — habits, timers, and evening reflections are stored locally
              in your browser with no account or tracking.
            </span>
          </p>
          <p
            data-testid="wellness-disclaimer"
            className="text-xs text-[#4B5563] leading-relaxed"
          >
            <span className="font-semibold text-[#1F2937]">Responsible Wellness Notice: </span>
            {RESPONSIBLE_WELLNESS_DISCLAIMER}
          </p>
        </div>
      </footer>

      {/* Mobile Fixed Bottom Navigation Bar (56px height; total mobile sticky = 52+56 = 108px = 12.8% <= 15% cap) */}
      <nav
        aria-label="Mobile navigation"
        className="md:hidden fixed bottom-0 left-0 right-0 z-30 h-14 bg-white/95 backdrop-blur-md border-t border-[#E5E7EB] grid grid-cols-5 items-center"
      >
        {NAV_ITEMS.map((item) => {
          const Icon = item.icon;
          const isActive = activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              aria-current={isActive ? 'page' : undefined}
              onClick={() => handleNavigate(item.id)}
              className={`h-full flex flex-col items-center justify-center gap-0.5 transition-colors ${
                isActive ? 'text-[#1B4332] font-semibold' : 'text-[#4B5563]'
              }`}
            >
              <Icon className="w-5 h-5" aria-hidden="true" />
              <span className="text-[10px] tracking-tight whitespace-nowrap">
                {item.shortLabel}
              </span>
            </button>
          );
        })}
      </nav>

      {/* Modals: Plain-English Sanskrit ? Guide Glossary & 3-Step Beginner Walkthrough Tour */}
      <GuideModal
        open={guideOpen}
        starterDismissed={state.starterChecklist.dismissed}
        onClose={() => setGuideOpen(false)}
        onOpenTour={() => setTourOpen(true)}
        onRestoreStarter={() =>
          setState((prev) => ({
            ...prev,
            starterChecklist: { ...prev.starterChecklist, dismissed: false },
          }))
        }
      />

      <WalkthroughTourModal
        open={tourOpen}
        onClose={() => setTourOpen(false)}
        onComplete={() => {
          setTourOpen(false);
          setState((prev) => ({
            ...prev,
            tourCompleted: true,
            starterChecklist: {
              ...prev.starterChecklist,
              stepSeasonTourDone: true,
            },
          }));
        }}
      />
    </div>
  );
}
