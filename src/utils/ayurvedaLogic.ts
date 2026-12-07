import {
  DINACHARYA_STEPS,
  DHARANIYA_VEGAS,
  DOSHA_CLOCK_WINDOWS,
  INDIAN_SEASONS,
  VIRUDDHA_FOOD_ITEMS,
  VIRUDDHA_REFERENCE_PAIRS,
} from '../data/ashtangaData';
import {
  DayLog,
  DoshaWindow,
  IndianSeason,
  SeasonDetectionResult,
  ViruddhaVerdict,
} from '../types/wellness';

/**
 * Formats a local Date into YYYY-MM-DD key.
 */
export function formatDateKey(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

/**
 * Returns the active Dosha Clock window (6 classical 4-hour windows) for a given hour (0-23).
 */
export function getDoshaWindowForHour(hour: number): DoshaWindow {
  const normalizedHour = ((Math.floor(hour) % 24) + 24) % 24;
  for (const w of DOSHA_CLOCK_WINDOWS) {
    if (w.startHour < w.endHour) {
      if (normalizedHour >= w.startHour && normalizedHour < w.endHour) {
        return w;
      }
    } else {
      // Wraps midnight (22:00 - 2:00)
      if (normalizedHour >= w.startHour || normalizedHour < w.endHour) {
        return w;
      }
    }
  }
  return DOSHA_CLOCK_WINDOWS[0];
}

/**
 * Computes progress (0..1) inside the current 4-hour Dosha window.
 */
export function getDoshaWindowProgress(hour: number, minute: number): number {
  const windowObj = getDoshaWindowForHour(hour);
  const totalMinutes = hour * 60 + minute;
  let startMinutes = windowObj.startHour * 60;
  let elapsed = totalMinutes - startMinutes;
  if (elapsed < 0) {
    elapsed += 24 * 60;
  }
  return Math.max(0, Math.min(1, elapsed / (4 * 60)));
}

/**
 * Detects the current Indian Ritu (Shad Ritu) and 14-day Ritusandhi window
 * based on Sutrasthana Ch. 3 (6 two-month seasons starting on the 15th of
 * Jan, Mar, May, Jul, Sep, Nov; Ritusandhi = last 7 days of outgoing season +
 * first 7 days of incoming season).
 */
export function getIndianSeasonInfo(inputDate: Date): SeasonDetectionResult {
  const date = new Date(inputDate.getFullYear(), inputDate.getMonth(), inputDate.getDate());
  const year = date.getFullYear();

  // Ordered season boundary starts across adjacent years for exact diff math
  const seasonOrder: IndianSeason[] = [
    INDIAN_SEASONS.find((s) => s.id === 'shishira')!, // Jan 15
    INDIAN_SEASONS.find((s) => s.id === 'vasanta')!, // Mar 15
    INDIAN_SEASONS.find((s) => s.id === 'grishma')!, // May 15
    INDIAN_SEASONS.find((s) => s.id === 'varsha')!, // Jul 15
    INDIAN_SEASONS.find((s) => s.id === 'sharad')!, // Sep 15
    INDIAN_SEASONS.find((s) => s.id === 'hemanta')!, // Nov 15
  ];

  interface Boundary {
    date: Date;
    incoming: IndianSeason;
    outgoing: IndianSeason;
  }

  const boundaries: Boundary[] = [];
  for (const yr of [year - 1, year, year + 1]) {
    for (let i = 0; i < seasonOrder.length; i++) {
      const incoming = seasonOrder[i];
      const outgoing = seasonOrder[(i + seasonOrder.length - 1) % seasonOrder.length];
      boundaries.push({
        date: new Date(yr, incoming.startMonth - 1, incoming.startDay),
        incoming,
        outgoing,
      });
    }
  }

  const MS_PER_DAY = 24 * 60 * 60 * 1000;
  const dayDiff = (a: Date, b: Date) => Math.round((a.getTime() - b.getTime()) / MS_PER_DAY);

  // Find current active boundary: largest boundary <= date
  let currentBoundaryIndex = 0;
  for (let i = 0; i < boundaries.length; i++) {
    if (boundaries[i].date.getTime() <= date.getTime()) {
      currentBoundaryIndex = i;
    } else {
      break;
    }
  }

  const currentBoundary = boundaries[currentBoundaryIndex];
  const nextBoundary = boundaries[currentBoundaryIndex + 1];
  const currentSeason = currentBoundary.incoming;

  const daysSinceStart = dayDiff(date, currentBoundary.date); // 0 on start day (e.g. Jan 15)
  const daysUntilNextBoundary = dayDiff(nextBoundary.date, date); // 1 on Jan 14, 7 on Jan 8

  let isRitusandhi = false;
  let ritusandhiDay: number | null = null;
  let ritusandhiPhase: 'outgoing' | 'incoming' | null = null;
  let outgoingSeason: IndianSeason | null = null;
  let incomingSeason: IndianSeason | null = null;

  // First 7 days of incoming season: daysSinceStart 0..6 => Transition Day 8..14
  if (daysSinceStart >= 0 && daysSinceStart < 7) {
    isRitusandhi = true;
    ritusandhiDay = 8 + daysSinceStart;
    ritusandhiPhase = 'incoming';
    outgoingSeason = currentBoundary.outgoing;
    incomingSeason = currentBoundary.incoming;
  } else if (daysUntilNextBoundary >= 1 && daysUntilNextBoundary <= 7) {
    // Last 7 days of outgoing season: daysUntilNextBoundary 7..1 => Transition Day 1..7
    isRitusandhi = true;
    ritusandhiDay = 8 - daysUntilNextBoundary;
    ritusandhiPhase = 'outgoing';
    outgoingSeason = nextBoundary.outgoing;
    incomingSeason = nextBoundary.incoming;
  }

  // Next Ritusandhi window starts 7 days before nextBoundary (or the one after if we're already in outgoing phase)
  const upcomingBoundary =
    ritusandhiPhase === 'outgoing' ? boundaries[currentBoundaryIndex + 2] : nextBoundary;
  const nextRitusandhiStart = new Date(
    upcomingBoundary.date.getFullYear(),
    upcomingBoundary.date.getMonth(),
    upcomingBoundary.date.getDate() - 7
  );
  const daysUntilNextRitusandhi = Math.max(0, dayDiff(nextRitusandhiStart, date));

  return {
    currentSeason,
    isRitusandhi,
    ritusandhiDay,
    ritusandhiPhase,
    outgoingSeason,
    incomingSeason,
    nextRitusandhiStart,
    nextTransitionPair: {
      from: upcomingBoundary.outgoing,
      to: upcomingBoundary.incoming,
    },
    daysUntilNextRitusandhi,
  };
}

/**
 * Evaluates a dual-picker food/condition pairing against Vagbhata's
 * Viruddha Ahara rules (Sutrasthana Ch. 5 & Ch. 7), including a strict
 * duplicate-item guard and Raw Honey + Hot Meal conflict.
 */
export function checkViruddhaAhara(itemAId: string, itemBId: string): ViruddhaVerdict {
  if (!itemAId || !itemBId) {
    return {
      status: 'neutral',
      headline: 'Select Two Items to Check',
      reason: 'Choose two distinct foods, liquids, or conditions above to evaluate compatibility.',
      alternative: 'Try checking Raw Honey + Hot Meal, or Milk + Sour Fruits / Banana.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 7',
    };
  }

  // Duplicate-item guard
  if (itemAId === itemBId) {
    const label = VIRUDDHA_FOOD_ITEMS.find((i) => i.id === itemAId)?.label ?? itemAId;
    return {
      status: 'duplicate',
      headline: 'Same Item Selected Twice',
      reason: `You selected "${label}" in both pickers. Viruddha Ahara evaluates how two different substances or temperatures interact inside digestive fire (Agni).`,
      alternative: 'Select a different second food, liquid, or temperature condition to run a valid compatibility check.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 7',
    };
  }

  const pairMatches = (a: string, b: string) =>
    (itemAId === a && itemBId === b) || (itemAId === b && itemBId === a);

  // Check all classical PDF incompatible pairs
  for (const ref of VIRUDDHA_REFERENCE_PAIRS) {
    if (pairMatches(ref.pairA, ref.pairB)) {
      return {
        status: 'incompatible',
        headline: `Incompatible Pairing (Viruddha Ahara): ${ref.label}`,
        reason: ref.reason,
        alternative: ref.alternative,
        citation: ref.citation,
      };
    }
  }

  // Additional direct combinations implied by Sutrasthana Ch. 5 & 7 rules in the PDF
  if (pairMatches('raw-honey', 'nighttime-heating')) {
    return {
      status: 'incompatible',
      headline: 'Incompatible Pairing (Viruddha Ahara): Heated Honey',
      reason:
        'Vagbhata strictly warns against heating honey in cooked dishes or hot infusions, as heat transforms honey into a toxic, hard-to-digest substance (Visha-sama).',
      alternative: 'Consume raw honey strictly at room or lukewarm temperature.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 5 & Ch. 7',
    };
  }

  if (pairMatches('curd', 'hot-meal')) {
    return {
      status: 'incompatible',
      headline: 'Caution (Viruddha Ahara): Heating Curd',
      reason:
        'Curd (Dadhi) should never be heated or eaten heavily without digestive spices; heating distorts its heavy, channel-obstructing (Abhishyandi) nature.',
      alternative: 'Pair warm midday meals with freshly churned, spiced buttermilk (Takra) instead.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 5 & Ch. 7',
    };
  }

  // Known wholesome / classical compatible pairings from the PDF
  if (pairMatches('milk', 'turmeric-ginger')) {
    return {
      status: 'compatible',
      headline: 'Wholesome Classical Pairing',
      reason:
        'Warm boiled cow’s milk with a pinch of turmeric or ginger calms Vata and Pitta, improves digestibility, and acts as a gentle nighttime rejuvenator (Rasayana).',
      alternative: 'Enjoy warm at night, separated by 3–4 hours from sour fruits, salt, or fish.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 5',
    };
  }

  if (pairMatches('cow-ghee', 'warm-grains-dal') || pairMatches('cow-ghee', 'hot-meal')) {
    return {
      status: 'compatible',
      headline: 'Wholesome Daily Pairing (Nitya Sevaniya)',
      reason:
        'Adding 1–2 teaspoons of pure cow’s ghee (Ghrita) to warm grains or moong dal nourishes memory, eyesight, immunity (Ojas), and digestive fire without aggravating Pitta.',
      alternative: 'Keep quantity balanced within the 4-part stomach rule.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 5 & Ch. 6',
    };
  }

  if (pairMatches('spiced-buttermilk', 'warm-grains-dal') || pairMatches('spiced-buttermilk', 'hot-meal')) {
    return {
      status: 'compatible',
      headline: 'Wholesome Lunchtime Pairing',
      reason:
        'Freshly churned, spiced buttermilk (Takra) is light to digest (Laghu), strengthens gut absorption, and balances Kapha and Vata at midday without clogging channels.',
      alternative: 'Enjoy at lunchtime as part of the 1 liquid quarter of the 4-part stomach.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 5 & Ch. 8',
    };
  }

  if (pairMatches('warm-grains-dal', 'turmeric-ginger')) {
    return {
      status: 'compatible',
      headline: 'Wholesome Daily Immunity Staple',
      reason:
        'Overnight-soaked whole moong (Mudga) lightly cooked with ginger, cumin, and rock salt is Vagbhata’s supreme daily legume—light, clean protein that minimizes Vata gas.',
      alternative: 'Ideal for everyday lunch or weekly Langhana reset soup (Mudga Yusha).',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 6 & Ch. 14',
    };
  }

  if (pairMatches('raw-honey', 'lukewarm-water')) {
    return {
      status: 'compatible',
      headline: 'Wholesome Pairing (Keep Water Lukewarm)',
      reason:
        'Raw honey stirred into lukewarm—never hot or boiling—water is recommended especially in Spring (Vasanta) to clear melting Kapha gently.',
      alternative: 'Always test water temperature first so it is comfortably lukewarm before adding honey.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 3 & Ch. 5',
    };
  }

  if (pairMatches('lukewarm-water', 'hot-meal') || pairMatches('lukewarm-water', 'warm-grains-dal')) {
    return {
      status: 'compatible',
      headline: 'Wholesome Mealtime Hydration (Sama)',
      reason:
        'Sipping small amounts of warm boiled water (Ushnodaka) between bites moistens food and keeps digestion balanced (Sama).',
      alternative: 'Wait 45–60 minutes after finishing your meal before drinking a full glass.',
      citation: 'Ashtanga Hridayam · Sutrasthana Ch. 5',
    };
  }

  return {
    status: 'neutral',
    headline: 'No Classical Conflict Listed',
    reason:
      'This specific pair is not listed as a Viruddha Ahara conflict in Ashtanga Hridayam Sutrasthana Ch. 5–7. Still observe individual digestion, temperature balance, and meal spacing.',
    alternative:
      'Eat only after the previous meal digests, fill 2 parts solid / 1 part liquid / 1 part empty, and sip warm water.',
    citation: 'Ashtanga Hridayam · Sutrasthana Ch. 7 & Ch. 8',
  };
}

/**
 * Calculates the user's real-time daily Immunity Score (0–100) directly from
 * logged habits across Dinacharya, Water/Meals, Evening Mind, and Reset/Pulses.
 */
export function calculateImmunityScore(log: DayLog): {
  total: number;
  routinePoints: number;
  mindPoints: number;
  mealsWaterPoints: number;
  resetPoints: number;
} {
  const totalSteps = DINACHARYA_STEPS.length; // 8
  const completedStepsCount = Math.min(totalSteps, new Set(log.completedSteps).size);
  // Up to 50 points for Dinacharya routine
  const routinePoints = Math.round((completedStepsCount / totalSteps) * 50);

  // Up to 20 points for Evening Dharaniya Vegas reflection
  const totalVegas = DHARANIYA_VEGAS.length; // 5
  const checkedVegasCount = Math.min(totalVegas, new Set(log.dharaniyaChecked).size);
  const mindPoints = Math.round((checkedVegasCount / totalVegas) * 20);

  // Up to 20 points for Meals & Water discipline (post-meal water timer + Viruddha awareness)
  const waterPts = log.waterTimerCompletedCount > 0 ? 14 : 0;
  const viruddhaPts = log.viruddhaCheckedToday ? 6 : 0;
  const mealsWaterPoints = waterPts + viruddhaPts;

  // Up to 10 points for Langhana weekly reset or overnight pulse soaking
  const resetPoints = (log.langhanaCompleted ? 5 : 0) + (log.pulseSoaked ? 5 : 0);

  return {
    total: Math.min(100, routinePoints + mindPoints + mealsWaterPoints + resetPoints),
    routinePoints,
    mindPoints,
    mealsWaterPoints,
    resetPoints,
  };
}

/**
 * Returns whether a DayLog counts as an active habit day (at least 1 Dinacharya step or reflection).
 */
export function isDayActive(log?: DayLog): boolean {
  if (!log) return false;
  return (
    log.completedSteps.length > 0 ||
    log.dharaniyaChecked.length > 0 ||
    log.waterTimerCompletedCount > 0
  );
}

/**
 * Computes current consecutive streak and best streak from persisted logs.
 */
export function calculateStreaks(
  logsByDate: Record<string, DayLog>,
  todayDate: Date = new Date()
): { currentStreak: number; bestStreak: number } {
  const today = new Date(todayDate.getFullYear(), todayDate.getMonth(), todayDate.getDate());
  const todayKey = formatDateKey(today);

  // Current streak: start from today if active, otherwise yesterday
  let currentStreak = 0;
  const startOffset = isDayActive(logsByDate[todayKey]) ? 0 : 1;
  for (let i = startOffset; i < 365; i++) {
    const d = new Date(today);
    d.setDate(today.getDate() - i);
    const key = formatDateKey(d);
    if (isDayActive(logsByDate[key])) {
      currentStreak++;
    } else {
      break;
    }
  }

  // Best streak across all recorded dates
  const activeDates = Object.keys(logsByDate)
    .filter((k) => isDayActive(logsByDate[k]))
    .sort();

  let bestStreak = currentStreak;
  let running = 0;
  let prevTime: number | null = null;
  const MS_PER_DAY = 24 * 60 * 60 * 1000;

  for (const key of activeDates) {
    const [y, m, d] = key.split('-').map(Number);
    const t = new Date(y, m - 1, d).getTime();
    if (prevTime !== null && Math.round((t - prevTime) / MS_PER_DAY) === 1) {
      running++;
    } else {
      running = 1;
    }
    if (running > bestStreak) bestStreak = running;
    prevTime = t;
  }

  return { currentStreak, bestStreak };
}

/**
 * Computes the 7-day habit strip ending on todayDate.
 */
export function getLast7Days(todayDate: Date = new Date()): {
  dateKey: string;
  weekdayShort: string;
  dayNum: number;
  isToday: boolean;
}[] {
  const weekdays = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
  const result = [];
  for (let i = 6; i >= 0; i--) {
    const d = new Date(todayDate.getFullYear(), todayDate.getMonth(), todayDate.getDate() - i);
    result.push({
      dateKey: formatDateKey(d),
      weekdayShort: weekdays[d.getDay()],
      dayNum: d.getDate(),
      isToday: i === 0,
    });
  }
  return result;
}

/**
 * Calculates the recommended evening time to start soaking pulses
 * given a morning cook time (HH:MM) and soak duration in hours (8–12).
 */
export function computeSoakStartTime(cookTimeHHMM: string, soakHours: number): string {
  const [rawH, rawM] = cookTimeHHMM.split(':').map(Number);
  const h = Number.isFinite(rawH) ? rawH : 7;
  const m = Number.isFinite(rawM) ? rawM : 30;
  const totalCookMins = h * 60 + m;
  let startMins = totalCookMins - Math.round(soakHours * 60);
  while (startMins < 0) startMins += 24 * 60;
  startMins = startMins % (24 * 60);

  const startH24 = Math.floor(startMins / 60);
  const startM = startMins % 60;
  const period = startH24 >= 12 ? 'PM' : 'AM';
  const startH12 = startH24 % 12 === 0 ? 12 : startH24 % 12;
  return `${startH12}:${String(startM).padStart(2, '0')} ${period}`;
}

/**
 * Formats seconds into MM:SS or HH:MM:SS tabular string.
 */
export function formatDuration(seconds: number, includeHours = false): string {
  const safe = Math.max(0, Math.floor(seconds));
  const hrs = Math.floor(safe / 3600);
  const mins = Math.floor((safe % 3600) / 60);
  const secs = safe % 60;
  if (includeHours || hrs > 0) {
    return `${String(hrs).padStart(2, '0')}:${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
  }
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}
