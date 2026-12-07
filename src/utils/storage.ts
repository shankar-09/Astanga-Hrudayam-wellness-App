import { DEFAULT_REMINDERS } from '../data/ashtangaData';
import { AppPersistedState, DayLog } from '../types/wellness';
import { formatDateKey } from './ayurvedaLogic';

const STORAGE_KEY = 'ashtanga_wellness_state_v1';

export function createEmptyDayLog(dateKey: string): DayLog {
  return {
    dateKey,
    completedSteps: [],
    dharaniyaChecked: [],
    reflectionNote: '',
    waterTimerCompletedCount: 0,
    viruddhaCheckedToday: false,
    langhanaCompleted: false,
    pulseSoaked: false,
  };
}

export function getDefaultState(): AppPersistedState {
  const todayKey = formatDateKey(new Date());
  return {
    routineMode: 'urban',
    themeMode: 'daylight',
    readingDensity: 'full',
    logsByDate: {
      [todayKey]: createEmptyDayLog(todayKey),
    },
    starterChecklist: {
      dismissed: false,
      stepRoutineDone: false,
      stepMealsDone: false,
      stepSeasonTourDone: false,
    },
    tourCompleted: false,
    reminders: DEFAULT_REMINDERS,
    waterTimer: {
      running: false,
      endTimestamp: null,
      remainingSeconds: 60 * 60,
      totalSeconds: 60 * 60,
      startedAt: null,
    },
    mealActiveSince: null,
    langhana: {
      active: false,
      startedAt: null,
      targetHours: 14,
    },
    pulseSoak: {
      pulseId: 'mudga',
      soakHours: 10,
      cookTime: '07:30',
      scheduledAt: null,
      completedSteps: {
        soaked: false,
        rinsed: false,
        steamedWithSpices: false,
      },
    },
    savedTipIds: [],
  };
}

export function loadPersistedState(): AppPersistedState {
  const fallback = getDefaultState();
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return fallback;
    const parsed = JSON.parse(raw) as Partial<AppPersistedState>;
    return {
      ...fallback,
      ...parsed,
      starterChecklist: {
        ...fallback.starterChecklist,
        ...(parsed.starterChecklist ?? {}),
      },
      waterTimer: {
        ...fallback.waterTimer,
        ...(parsed.waterTimer ?? {}),
      },
      langhana: {
        ...fallback.langhana,
        ...(parsed.langhana ?? {}),
      },
      pulseSoak: {
        ...fallback.pulseSoak,
        ...(parsed.pulseSoak ?? {}),
        completedSteps: {
          ...fallback.pulseSoak.completedSteps,
          ...(parsed.pulseSoak?.completedSteps ?? {}),
        },
      },
      reminders:
        Array.isArray(parsed.reminders) && parsed.reminders.length > 0
          ? parsed.reminders
          : fallback.reminders,
      logsByDate: parsed.logsByDate ?? fallback.logsByDate,
      savedTipIds: Array.isArray(parsed.savedTipIds) ? parsed.savedTipIds : [],
    };
  } catch {
    return fallback;
  }
}

export function savePersistedState(state: AppPersistedState): void {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota / private mode failures gracefully
  }
}

/**
 * Plays a gentle warm bell tone using Web Audio API when timers finish.
 */
export function playGentleBell(): void {
  try {
    const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return;
    const ctx = new AudioCtx();
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(528, ctx.currentTime);
    gain.gain.setValueAtTime(0.001, ctx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.12, ctx.currentTime + 0.05);
    gain.gain.exponentialRampToValueAtTime(0.0001, ctx.currentTime + 1.4);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start();
    osc.stop(ctx.currentTime + 1.45);
  } catch {
    // Ignore audio context restrictions gracefully
  }
}
