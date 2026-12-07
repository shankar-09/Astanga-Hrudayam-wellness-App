import React, { useState } from 'react';
import {
  AlertTriangle,
  Calendar,
  Check,
  CloudRain,
  Flower2,
  Leaf,
  Moon,
  RotateCcw,
  Snowflake,
  Sparkles,
  Sun,
  Wind,
  X,
} from 'lucide-react';
import { INDIAN_SEASONS } from '../data/ashtangaData';
import { ReadingDensity, SeasonDetectionResult, SeasonId } from '../types/wellness';
import { formatDateKey, getIndianSeasonInfo } from '../utils/ayurvedaLogic';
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

interface SeasonsViewProps {
  liveSeasonInfo: SeasonDetectionResult;
  readingDensity: ReadingDensity;
}

export const SeasonsView: React.FC<SeasonsViewProps> = ({
  liveSeasonInfo,
  readingDensity,
}) => {
  const isCompact = readingDensity === 'compact';
  const [previewDateStr, setPreviewDateStr] = useState<string>('');

  const isPreviewing = Boolean(previewDateStr);
  const activeInfo: SeasonDetectionResult = (() => {
    if (!previewDateStr) return liveSeasonInfo;
    const [y, m, d] = previewDateStr.split('-').map(Number);
    if (!y || !m || !d) return liveSeasonInfo;
    return getIndianSeasonInfo(new Date(y, m - 1, d));
  })();

  const activeSeason = activeInfo.currentSeason;
  const ActiveSeasonIcon = SEASON_ICONS[activeSeason.id];

  const handlePreviewRitusandhi = () => {
    // Jump directly to Day 4 of the next upcoming 14-day Ritusandhi window so user can inspect the alert
    const d = new Date(activeInfo.nextRitusandhiStart);
    d.setDate(d.getDate() + 3);
    setPreviewDateStr(formatDateKey(d));
  };

  return (
    <div className="space-y-8">
      {/* Header + Optional Date Preview Control */}
      <section className="flex flex-col lg:flex-row lg:items-end justify-between gap-4 border-b border-[#E5E7EB] pb-6">
        <div className="space-y-1.5">
          <CardCitation
            citation="Ashtanga Hridayam · Sutrasthana Ch. 3 (Ritucharya Adhyaya)"
            secondary="India's 6-Season Preventive Calendar (Shad Ritu)"
          />
          <h1 className="text-3xl sm:text-4xl font-semibold tracking-tight text-[#1F2937]">
            Seasons (<SanskritTerm term="Ritucharya & Ritusandhi">Ritucharya</SanskritTerm>)
          </h1>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <label htmlFor="season-preview-date" className="text-xs font-medium text-[#4B5563]">
            Preview date:
          </label>
          <input
            id="season-preview-date"
            type="date"
            value={previewDateStr}
            onChange={(e) => setPreviewDateStr(e.target.value)}
            className="min-h-[42px] px-3 py-1.5 rounded-lg border border-[#E5E7EB] bg-white font-mono text-xs text-[#1F2937] tabular-nums"
          />
          {!activeInfo.isRitusandhi && (
            <button
              type="button"
              onClick={handlePreviewRitusandhi}
              className="min-h-[42px] px-3.5 py-2 rounded-lg border border-[#B45309]/40 bg-[#FEF3E2] text-[#92400E] text-xs font-semibold hover:bg-[#FDE6C4] transition-colors whitespace-nowrap"
            >
              Preview 14-Day Ritusandhi
            </button>
          )}
          {isPreviewing && (
            <button
              type="button"
              onClick={() => setPreviewDateStr('')}
              className="min-h-[42px] px-3 py-2 rounded-lg border border-[#E5E7EB] bg-white text-xs font-medium text-[#1F2937] hover:bg-[#F3F4F1] inline-flex items-center gap-1.5 whitespace-nowrap"
            >
              <RotateCcw className="w-3.5 h-3.5" aria-hidden="true" />
              Back to Today
            </button>
          )}
        </div>
      </section>

      {/* 14-Day Ritusandhi Alert Banner (Triggered Automatically or via Preview) */}
      {activeInfo.isRitusandhi && activeInfo.outgoingSeason && activeInfo.incomingSeason ? (
        <section
          data-testid="ritusandhi-alert"
          role="status"
          aria-label="14-Day Ritusandhi Transition Alert"
          className="bg-[#FEF3E2] border border-[#B45309]/45 rounded-xl p-6 space-y-3"
        >
          <div className="flex items-start gap-3">
            <AlertTriangle className="w-6 h-6 text-[#B45309] shrink-0 mt-0.5" aria-hidden="true" />
            <div className="space-y-2 flex-1">
              <div className="flex flex-wrap items-baseline justify-between gap-2">
                <h2 className="text-xl font-semibold text-[#1F2937]">
                  Ritusandhi Transition Mode Active — Day {activeInfo.ritusandhiDay} of 14
                </h2>
                <span className="font-mono text-xs font-semibold text-[#92400E]">
                  {activeInfo.outgoingSeason.name} → {activeInfo.incomingSeason.name}
                </span>
              </div>
              <p className="text-sm text-[#1F2937] leading-relaxed">
                Vagbhata explains that seasonal fevers, colds, and gut upsets strike most often
                during Ritusandhi—the last 7 days of {activeInfo.outgoingSeason.name} (
                {activeInfo.outgoingSeason.english}) and the first 7 days of{' '}
                {activeInfo.incomingSeason.name} ({activeInfo.incomingSeason.english}). Phase out
                outgoing seasonal foods gradually over 14 days rather than switching abruptly.
              </p>
              <div className="w-full h-2 rounded-full bg-[#B45309]/20 overflow-hidden">
                <div
                  className="h-full bg-[#B45309]"
                  style={{ width: `${((activeInfo.ritusandhiDay ?? 1) / 14) * 100}%` }}
                />
              </div>
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 3"
                secondary={
                  activeInfo.ritusandhiPhase === 'outgoing'
                    ? 'Phase 1 (Days 1–7): Gradually reduce outgoing seasonal habits'
                    : 'Phase 2 (Days 8–14): Gradually adopt incoming seasonal diet'
                }
              />
            </div>
          </div>
        </section>
      ) : (
        <section className="bg-white border border-[#E5E7EB] rounded-xl p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="space-y-1">
            <CardCitation
              citation="Ashtanga Hridayam · Sutrasthana Ch. 3"
              secondary="14-Day Ritusandhi Immunity Window"
            />
            <p className="text-sm text-[#1F2937]">
              Next seasonal transition begins on{' '}
              <span className="font-semibold text-[#1B4332]">
                {activeInfo.nextRitusandhiStart.toLocaleDateString([], {
                  month: 'long',
                  day: 'numeric',
                })}
              </span>{' '}
              ({activeInfo.nextTransitionPair.from.name} → {activeInfo.nextTransitionPair.to.name})
              — in{' '}
              <span className="font-mono font-semibold tabular-nums">
                {activeInfo.daysUntilNextRitusandhi}
              </span>{' '}
              days.
            </p>
          </div>
          <span className="text-xs text-[#4B5563] shrink-0">
            Triggers automatically 6 times a year
          </span>
        </section>
      )}

      {/* Active Season Spotlight Card */}
      <section
        aria-label="Current Indian Season Spotlight"
        className="bg-white border border-[#1B4332]/30 rounded-xl p-6 space-y-6"
      >
        <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4">
          <div className="space-y-1.5">
            <CardCitation
              citation={activeSeason.citation}
              secondary={`${isPreviewing ? 'Previewed Season' : 'Auto-Detected Current Ritu'} · ${activeSeason.solarCycle}`}
            />
            <h2 className="text-2xl sm:text-3xl font-semibold text-[#1F2937] inline-flex items-center gap-2.5">
              <span className="w-9 h-9 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] inline-flex items-center justify-center shrink-0">
                <ActiveSeasonIcon className="w-5 h-5 text-[#B45309]" aria-hidden="true" />
              </span>
              {activeSeason.name} — {activeSeason.english}
            </h2>
            <p className="text-sm font-medium text-[#1B4332]">
              {activeSeason.monthsLabel} <span aria-hidden="true">·</span>{' '}
              {activeSeason.strengthAndAgni}
            </p>
          </div>
          <div className="p-3.5 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] max-w-xs">
            <p className="text-xs font-semibold text-[#1B4332] inline-flex items-center gap-1.5">
              {activeSeason.solarCycle === 'Adana Kala' ? (
                <Sun className="w-3.5 h-3.5 text-[#B45309] shrink-0" aria-hidden="true" />
              ) : (
                <Moon className="w-3.5 h-3.5 text-[#1B4332] shrink-0" aria-hidden="true" />
              )}
              {activeSeason.solarCycle}
            </p>
            <p className="text-xs text-[#4B5563] mt-0.5 leading-relaxed">
              {activeSeason.solarCycleNote}
            </p>
          </div>
        </div>

        <p className="text-base text-[#1F2937] leading-relaxed">{activeSeason.dietAndLifestyle}</p>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="p-4 rounded-lg bg-[#E9F0EC]/70 border border-[#1B4332]/20 space-y-2">
            <h3 className="text-sm font-semibold text-[#1B4332]">Favor This Season</h3>
            <ul className="space-y-1.5 text-sm text-[#1F2937]">
              {activeSeason.favorList.map((item) => (
                <li key={item} className="flex items-start gap-2">
                  <Check className="w-4 h-4 text-[#1B4332] shrink-0 mt-0.5" aria-hidden="true" />
                  <span>{item}</span>
                </li>
              ))}
            </ul>
          </div>

          <div className="p-4 rounded-lg bg-[#FEF3E2]/70 border border-[#B45309]/25 space-y-2">
            <h3 className="text-sm font-semibold text-[#92400E]">Avoid This Season</h3>
            <ul className="space-y-1.5 text-sm text-[#1F2937]">
              {activeSeason.avoidList.map((item) => (
                <li key={item} className="flex items-start gap-2">
                  <X className="w-4 h-4 text-[#B45309] shrink-0 mt-0.5" aria-hidden="true" />
                  <span>{item}</span>
                </li>
              ))}
            </ul>
          </div>
        </div>

        <div className="pt-3 border-t border-[#E5E7EB] flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs text-[#4B5563]">
          <p className="inline-flex items-start sm:items-center gap-1.5">
            <Sparkles className="w-3.5 h-3.5 text-[#B45309] shrink-0 mt-0.5 sm:mt-0" aria-hidden="true" />
            <span>
              <span className="font-semibold text-[#1F2937]">Seasonal Rasayana Anchor: </span>
              {activeSeason.seasonalRasayana}
            </span>
          </p>
          <span className="text-[#1B4332] font-medium whitespace-nowrap">
            Uttarasthana Ch. 39 & Sutrasthana Ch. 3
          </span>
        </div>
      </section>

      {/* Two Solar Cycles Explainer */}
      {!isCompact && (
        <section className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <article className="bg-white border border-[#E5E7EB] rounded-xl p-5 space-y-2">
            <CardCitation
              citation="Ashtanga Hridayam · Sutrasthana Ch. 3"
              secondary="Northern Solstice · Mid-Jan to Mid-Jul"
            />
            <h3 className="text-lg font-semibold text-[#1F2937] inline-flex items-center gap-2">
              <span className="w-7 h-7 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] inline-flex items-center justify-center shrink-0">
                <Sun className="w-4 h-4 text-[#B45309]" aria-hidden="true" />
              </span>
              Adana Kala (Shishira · Vasanta · Grishma)
            </h3>
            <p className="text-sm text-[#4B5563] leading-relaxed">
              As the sun moves northward, rising heat and dry winds gradually draw physical strength
              from the body—calling for lighter spring cleansing and cooling, hydrating summer foods.
            </p>
          </article>
          <article className="bg-white border border-[#E5E7EB] rounded-xl p-5 space-y-2">
            <CardCitation
              citation="Ashtanga Hridayam · Sutrasthana Ch. 3"
              secondary="Southern Solstice · Mid-Jul to Mid-Jan"
            />
            <h3 className="text-lg font-semibold text-[#1F2937] inline-flex items-center gap-2">
              <span className="w-7 h-7 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] inline-flex items-center justify-center shrink-0">
                <Moon className="w-4 h-4 text-[#1B4332]" aria-hidden="true" />
              </span>
              Visarga Kala (Varsha · Sharad · Hemanta)
            </h3>
            <p className="text-sm text-[#4B5563] leading-relaxed">
              As the sun moves southward, lunar coolness and rain gradually restore body strength—from
              careful monsoon soups through autumn Pitta-cooling to peak winter nourishment.
            </p>
          </article>
        </section>
      )}

      {/* Complete 6-Season Indian Calendar Grid */}
      <section aria-label="All 6 Indian Seasons" className="space-y-4">
        <div className="space-y-1">
          <CardCitation
            citation="Ashtanga Hridayam · Sutrasthana Ch. 3"
            secondary="Shad Ritu Complete Year"
          />
          <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
            <Calendar className="w-5 h-5 text-[#1B4332]" aria-hidden="true" />
            All Six Indian Seasons (Shad Ritu)
          </h2>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {INDIAN_SEASONS.map((season) => {
            const isActive = season.id === activeSeason.id;
            const SeasonIcon = SEASON_ICONS[season.id];
            return (
              <article
                key={season.id}
                className={`rounded-xl p-5 border flex flex-col justify-between gap-4 transition-colors ${
                  isActive
                    ? 'bg-[#E9F0EC]/50 border-[#1B4332]'
                    : 'bg-white border-[#E5E7EB]'
                }`}
              >
                <div className="space-y-2">
                  <div className="flex items-start justify-between gap-2">
                    <div className="flex items-center gap-2 min-w-0">
                      <span
                        className={`w-7 h-7 rounded-lg border inline-flex items-center justify-center shrink-0 ${
                          isActive
                            ? 'bg-white border-[#1B4332]/25 text-[#1B4332]'
                            : 'bg-[#F3F4F1] border-[#E5E7EB] text-[#B45309]'
                        }`}
                      >
                        <SeasonIcon className="w-4 h-4" aria-hidden="true" />
                      </span>
                      <h3 className="text-lg font-semibold text-[#1F2937] leading-snug">
                        {season.name} ({season.english})
                      </h3>
                    </div>
                    <span className="font-mono text-xs text-[#4B5563] whitespace-nowrap pt-1">
                      {season.monthsLabel}
                    </span>
                  </div>
                  <p className="text-xs font-semibold text-[#B45309]">
                    {season.strengthAndAgni} <span aria-hidden="true">·</span> {season.solarCycle}
                  </p>
                  {!isCompact && (
                    <p className="text-sm text-[#1F2937] leading-relaxed">
                      {season.dietAndLifestyle}
                    </p>
                  )}
                </div>

                <div className="pt-3 border-t border-[#E5E7EB] flex items-center justify-between gap-2">
                  <CardCitation citation={season.citation} />
                  {isActive ? (
                    <span className="text-xs font-semibold text-[#1B4332] whitespace-nowrap">
                      Active Ritu
                    </span>
                  ) : (
                    <button
                      type="button"
                      onClick={() => {
                        const yr = new Date().getFullYear();
                        setPreviewDateStr(
                          formatDateKey(new Date(yr, season.startMonth - 1, season.startDay + 12))
                        );
                      }}
                      className="text-xs font-semibold text-[#1B4332] hover:underline underline-offset-4 whitespace-nowrap"
                    >
                      Inspect →
                    </button>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      </section>
    </div>
  );
};
