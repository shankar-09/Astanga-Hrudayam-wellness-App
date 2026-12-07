export type MainTab = 'today' | 'routine' | 'meals' | 'seasons' | 'library';
export type MealsSubTab = 'water' | 'viruddha' | 'langhana';
export type RoutineMode = 'classical' | 'urban';
export type ThemeMode = 'daylight' | 'evening';
export type ReadingDensity = 'full' | 'compact';
export type LibraryCategory =
  | 'Dinacharya & Sleep'
  | 'Water & Diet'
  | '13 Natural Urges'
  | 'Fasting & Seasons'
  | 'Rasayana & Ojas';

export type DoshaType = 'Vata' | 'Pitta' | 'Kapha';

export interface DoshaWindow {
  id: string;
  startHour: number; // 0-23 inclusive
  endHour: number; // 0-24 exclusive (wraps past midnight when endHour < startHour)
  label: string;
  dosha: DoshaType;
  focusTitle: string;
  recommendation: string;
  citation: string;
}

export interface DinacharyaStep {
  id: string;
  number: number;
  title: string;
  sanskritTerm: string;
  classicalDuration: string;
  urbanDuration: string;
  classicalSummary: string;
  urbanSummary: string;
  detailedRule: string;
  benefit: string;
  priorityZones?: string[];
  hasOilPullingTimer?: boolean;
  citation: string;
}

export interface DharaniyaVega {
  id: string;
  sanskrit: string;
  english: string;
  reflectionPrompt: string;
  citation: string;
}

export interface KitchenLiquidRule {
  id: string;
  liquid: string;
  sanskrit: string;
  classicalRule: string;
  whyItMatters: string;
  citation: string;
}

export interface ViruddhaFoodItem {
  id: string;
  label: string;
  category: 'Liquid / Dairy' | 'Food / Ingredient' | 'Temperature / Timing';
}

export interface ViruddhaVerdict {
  status: 'duplicate' | 'incompatible' | 'compatible' | 'neutral';
  headline: string;
  reason: string;
  alternative: string;
  citation: string;
}

export interface PulseOption {
  id: string;
  name: string;
  sanskrit: string;
  recommendedSoakHours: number;
  digestibilityNote: string;
  preparationTip: string;
  citation: string;
}

export type SeasonId = 'hemanta' | 'shishira' | 'vasanta' | 'grishma' | 'varsha' | 'sharad';

export interface IndianSeason {
  id: SeasonId;
  name: string;
  english: string;
  monthsLabel: string;
  solarCycle: 'Adana Kala' | 'Visarga Kala';
  solarCycleNote: string;
  strengthAndAgni: string;
  dietAndLifestyle: string;
  favorList: string[];
  avoidList: string[];
  seasonalRasayana: string;
  startMonth: number; // 1-12
  startDay: number;
  citation: string;
}

export interface SeasonDetectionResult {
  currentSeason: IndianSeason;
  isRitusandhi: boolean;
  ritusandhiDay: number | null; // 1..14
  ritusandhiPhase: 'outgoing' | 'incoming' | null;
  outgoingSeason: IndianSeason | null;
  incomingSeason: IndianSeason | null;
  nextRitusandhiStart: Date;
  nextTransitionPair: { from: IndianSeason; to: IndianSeason };
  daysUntilNextRitusandhi: number;
}

export interface NaturalUrge {
  number: number;
  id: string;
  english: string;
  sanskrit: string;
  consequence: string;
  preventiveTip: string;
  citation: string;
}

export interface StructuredTip {
  tip_id: string;
  category: LibraryCategory;
  sanskrit_term: string;
  source_chapter: string;
  title: string;
  action_rule: string;
  benefit: string;
  season_tags: string[];
  time_trigger: string;
}

export interface DailySutra {
  id: string;
  sanskrit: string;
  translation: string;
  practice: string;
  citation: string;
}

export interface GlossaryEntry {
  term: string;
  pronunciation: string;
  plainEnglish: string;
  category: string;
  citation: string;
}

export interface ReminderItem {
  id: string;
  label: string;
  time: string; // HH:MM
  enabled: boolean;
  doshaWindow: string;
  citation: string;
}

export interface DayLog {
  dateKey: string; // YYYY-MM-DD
  completedSteps: string[];
  dharaniyaChecked: string[];
  reflectionNote: string;
  waterTimerCompletedCount: number;
  viruddhaCheckedToday: boolean;
  langhanaCompleted: boolean;
  pulseSoaked: boolean;
}

export interface StarterChecklistState {
  dismissed: boolean;
  stepRoutineDone: boolean;
  stepMealsDone: boolean;
  stepSeasonTourDone: boolean;
}

export interface ActiveTimerState {
  running: boolean;
  endTimestamp: number | null; // epoch ms when timer finishes
  remainingSeconds: number; // fallback when paused
  totalSeconds: number;
  startedAt: number | null;
}

export interface ActiveLanghanaState {
  active: boolean;
  startedAt: number | null; // epoch ms
  targetHours: 12 | 14 | 16;
}

export interface ActivePulseSoakState {
  pulseId: string;
  soakHours: number;
  cookTime: string; // HH:MM
  scheduledAt: string | null; // ISO date
  completedSteps: {
    soaked: boolean;
    rinsed: boolean;
    steamedWithSpices: boolean;
  };
}

export interface AppPersistedState {
  routineMode: RoutineMode;
  themeMode: ThemeMode;
  readingDensity: ReadingDensity;
  logsByDate: Record<string, DayLog>;
  starterChecklist: StarterChecklistState;
  tourCompleted: boolean;
  reminders: ReminderItem[];
  waterTimer: ActiveTimerState;
  mealActiveSince: number | null;
  langhana: ActiveLanghanaState;
  pulseSoak: ActivePulseSoakState;
  savedTipIds: string[];
}
