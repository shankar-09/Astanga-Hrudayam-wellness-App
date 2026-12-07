import React, { useMemo, useState } from 'react';
import {
  Activity,
  AlertCircle,
  Bookmark,
  BookOpen,
  Calendar,
  CircleDot,
  Coins,
  Droplet,
  Droplets,
  Eye,
  Flame,
  GlassWater,
  HeartPulse,
  Leaf,
  Moon,
  Scale,
  Search,
  Shield,
  Smile,
  Stethoscope,
  Sunrise,
  Utensils,
  Wind,
  X,
  Zap,
} from 'lucide-react';
import {
  DHARANIYA_VEGAS,
  NATURAL_URGES_13,
  STRUCTURED_LIBRARY_TIPS,
} from '../data/ashtangaData';
import { LibraryCategory, ReadingDensity } from '../types/wellness';
import { CardCitation } from './CardCitation';
import { SanskritTerm } from './SanskritTerm';

const LIBRARY_CATEGORIES: LibraryCategory[] = [
  'Dinacharya & Sleep',
  'Water & Diet',
  '13 Natural Urges',
  'Fasting & Seasons',
  'Rasayana & Ojas',
];

const CATEGORY_ICONS: Record<LibraryCategory, React.ComponentType<{ className?: string }>> = {
  'Dinacharya & Sleep': Sunrise,
  'Water & Diet': Utensils,
  '13 Natural Urges': Activity,
  'Fasting & Seasons': Calendar,
  'Rasayana & Ojas': Leaf,
};

const URGE_ICONS: Record<number, React.ComponentType<{ className?: string }>> = {
  1: Wind,
  2: CircleDot,
  3: Droplet,
  4: Wind,
  5: GlassWater,
  6: Utensils,
  7: Moon,
  8: Stethoscope,
  9: HeartPulse,
  10: Smile,
  11: Droplets,
  12: AlertCircle,
  13: Shield,
};

const VEGA_ICONS: Record<string, React.ComponentType<{ className?: string }>> = {
  lobha: Coins,
  irshya: Eye,
  dvesha: Flame,
  matsarya: Scale,
  raga: Zap,
};

interface LibraryViewProps {
  readingDensity: ReadingDensity;
  savedTipIds: string[];
  onToggleSaveTip: (tipId: string) => void;
}

export const LibraryView: React.FC<LibraryViewProps> = ({
  readingDensity,
  savedTipIds,
  onToggleSaveTip,
}) => {
  const isCompact = readingDensity === 'compact';
  const [activeCategory, setActiveCategory] = useState<LibraryCategory>('Dinacharya & Sleep');
  const [query, setQuery] = useState<string>('');
  const [onlySaved, setOnlySaved] = useState<boolean>(false);

  const normalizedQuery = query.trim().toLowerCase();
  const isSearching = normalizedQuery.length > 0;

  // Filter structured JSON tips (searches globally across all categories when query is non-empty)
  const matchingTips = useMemo(() => {
    return STRUCTURED_LIBRARY_TIPS.filter((tip) => {
      if (onlySaved && !savedTipIds.includes(tip.tip_id)) return false;
      if (!isSearching && tip.category !== activeCategory) return false;
      if (!isSearching) return true;

      const haystack = [
        tip.title,
        tip.sanskrit_term,
        tip.source_chapter,
        tip.action_rule,
        tip.benefit,
        tip.category,
        tip.season_tags.join(' '),
      ]
        .join(' ')
        .toLowerCase();
      return haystack.includes(normalizedQuery);
    });
  }, [activeCategory, isSearching, normalizedQuery, onlySaved, savedTipIds]);

  // Filter 13 Natural Urges (visible in '13 Natural Urges' tab OR globally during search)
  const matchingUrges = useMemo(() => {
    if (onlySaved) return [];
    if (!isSearching && activeCategory !== '13 Natural Urges') return [];
    if (!isSearching) return NATURAL_URGES_13;

    return NATURAL_URGES_13.filter((u) => {
      const haystack = [
        u.english,
        u.sanskrit,
        u.consequence,
        u.preventiveTip,
        'natural urges',
        'adharaniya vegas',
        'vegadharana',
        'roganutpadaniya',
        'sutrasthana ch. 4',
      ]
        .join(' ')
        .toLowerCase();
      return haystack.includes(normalizedQuery);
    });
  }, [activeCategory, isSearching, normalizedQuery, onlySaved]);

  const totalMatches = matchingTips.length + matchingUrges.length;

  return (
    <div className="space-y-8">
      {/* Header & Global Search */}
      <section className="space-y-5 border-b border-[#E5E7EB] pb-6">
        <div className="flex flex-col md:flex-row md:items-end justify-between gap-4">
          <div className="space-y-1.5">
            <CardCitation
              citation="Ashtanga Hridayam · Sutrasthana Ch. 2–8, 14 & Uttarasthana Ch. 39"
              secondary="Grounded Preventive Knowledge Base"
            />
            <h1 className="text-3xl sm:text-4xl font-semibold tracking-tight text-[#1F2937]">
              Classical Wellness Library
            </h1>
          </div>

          <button
            type="button"
            aria-pressed={onlySaved}
            onClick={() => setOnlySaved((prev) => !prev)}
            className={`min-h-[44px] px-4 py-2 rounded-lg border text-sm font-medium inline-flex items-center gap-2 transition-colors self-start md:self-auto whitespace-nowrap ${
              onlySaved
                ? 'bg-[#1B4332] text-white border-[#1B4332]'
                : 'bg-white text-[#1F2937] border-[#E5E7EB] hover:bg-[#F3F4F1]'
            }`}
          >
            <Bookmark className="w-4 h-4" aria-hidden="true" />
            Saved Tips ({savedTipIds.length})
          </button>
        </div>

        {/* Global Search Bar */}
        <div className="relative max-w-2xl">
          <label htmlFor="library-global-search" className="sr-only">
            Search tips, Sanskrit terms, chapters, or the 13 Natural Urges
          </label>
          <Search
            className="w-4 h-4 text-[#4B5563] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
            aria-hidden="true"
          />
          <input
            id="library-global-search"
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search across all 5 categories, Sanskrit terms, chapters, or 13 urges (e.g. Triphala, Flatus, Honey, Ch. 5)..."
            className="w-full min-h-[46px] pl-10 pr-10 py-2.5 rounded-lg border border-[#E5E7EB] bg-white text-sm text-[#1F2937] placeholder:text-[#4B5563]/80 focus:outline-2 focus:outline-[#1B4332]"
          />
          {query && (
            <button
              type="button"
              onClick={() => setQuery('')}
              aria-label="Clear search query"
              className="absolute right-2 top-1/2 -translate-y-1/2 min-h-[36px] min-w-[36px] flex items-center justify-center rounded-md text-[#4B5563] hover:text-[#1F2937]"
            >
              <X className="w-4 h-4" aria-hidden="true" />
            </button>
          )}
        </div>

        {/* 5 Category Tabs */}
        <div
          role="tablist"
          aria-label="Library knowledge categories"
          className="flex flex-wrap gap-1.5 p-1 rounded-lg bg-[#ECEEE9] border border-[#E5E7EB]"
        >
          {LIBRARY_CATEGORIES.map((cat) => {
            const isSelected = !isSearching && !onlySaved && activeCategory === cat;
            const CategoryIcon = CATEGORY_ICONS[cat];
            return (
              <button
                key={cat}
                type="button"
                role="tab"
                aria-selected={isSelected}
                onClick={() => {
                  setActiveCategory(cat);
                  setOnlySaved(false);
                  if (isSearching) setQuery('');
                }}
                className={`min-h-[42px] px-3.5 py-2 rounded-md text-sm font-medium transition-colors inline-flex items-center gap-1.5 whitespace-nowrap shrink-0 ${
                  isSelected
                    ? 'bg-[#1B4332] text-white'
                    : 'text-[#1F2937] hover:text-[#1B4332]'
                }`}
              >
                <CategoryIcon className="w-4 h-4 shrink-0" aria-hidden="true" />
                {cat}
              </button>
            );
          })}
        </div>

        {isSearching && (
          <p className="text-xs text-[#4B5563]">
            Global search across all 5 categories & 13 Natural Urges:{' '}
            <span className="font-mono font-semibold text-[#1B4332] tabular-nums">
              {totalMatches}
            </span>{' '}
            {totalMatches === 1 ? 'match' : 'matches'} for “{query}”.
          </p>
        )}
      </section>

      {/* Empty Search / Saved State */}
      {totalMatches === 0 && (
        <section className="bg-white border border-[#E5E7EB] rounded-xl p-8 text-center space-y-3">
          <BookOpen className="w-8 h-8 text-[#4B5563] mx-auto" aria-hidden="true" />
          <h2 className="text-xl font-semibold text-[#1F2937]">
            {onlySaved ? 'No Saved Tips Yet' : 'No Matching Classical Entries'}
          </h2>
          <p className="text-sm text-[#4B5563] max-w-md mx-auto">
            {onlySaved
              ? 'Tap the bookmark icon on any library tip card to save it locally for quick review.'
              : 'Try searching for terms like Agni, Mudga, Triphala, Amalaki, Ritusandhi, Flatus, or Sutrasthana Ch. 4.'}
          </p>
          <button
            type="button"
            onClick={() => {
              setQuery('');
              setOnlySaved(false);
            }}
            className="min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326]"
          >
            Reset Filters
          </button>
        </section>
      )}

      {/* 13 Natural Urges Showcase (Roganutpadaniya, Sutrasthana Ch. 4) */}
      {matchingUrges.length > 0 && (
        <section aria-label="13 Natural Urges Never to Suppress" className="space-y-5">
          <div className="bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-2">
            <CardCitation
              citation="Ashtanga Hridayam · Sutrasthana Ch. 4 (Roganutpadaniya)"
              secondary={`${matchingUrges.length} of 13 Adharaniya Vegas`}
            />
            <h2 className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
              <Activity className="w-5 h-5 text-[#1B4332] shrink-0" aria-hidden="true" />
              <span>
                13 Natural Urges Never to Suppress (<SanskritTerm term="Adharaniya Vegas" />)
              </span>
            </h2>
            {!isCompact && (
              <p className="text-sm text-[#4B5563] leading-relaxed max-w-4xl">
                Chapter 4 is literally titled “the prevention of the origin of diseases.” Vagbhata
                teaches that nearly all chronic internal imbalances begin with{' '}
                <span className="italic text-[#1F2937]">Vegadharana</span>—repeatedly forcing back
                these 13 natural exit impulses while failing to restrain destructive mental impulses.
              </p>
            )}
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {matchingUrges.map((urge) => {
              const UrgeIcon = URGE_ICONS[urge.number] ?? Activity;
              return (
                <article
                  key={urge.id}
                  data-testid="natural-urge-card"
                  className="bg-white border border-[#E5E7EB] rounded-xl p-5 flex flex-col justify-between gap-3"
                >
                  <div className="space-y-2">
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex items-center gap-2 min-w-0">
                        <span className="w-7 h-7 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] inline-flex items-center justify-center shrink-0">
                          <UrgeIcon className="w-3.5 h-3.5 text-[#1B4332]" aria-hidden="true" />
                        </span>
                        <h3 className="text-lg font-semibold text-[#1F2937] leading-snug">
                          <span className="font-mono text-sm text-[#B45309] mr-1.5">
                            {String(urge.number).padStart(2, '0')}.
                          </span>
                          {urge.english}
                        </h3>
                      </div>
                      <span className="font-serif italic text-sm text-[#1B4332] shrink-0 pt-0.5">
                        {urge.sanskrit}
                      </span>
                    </div>
                    <p className="text-xs text-[#4B5563] leading-relaxed">
                      <span className="font-semibold text-[#92400E]">If suppressed: </span>
                      {urge.consequence}
                    </p>
                    <p className="text-sm text-[#1F2937] leading-relaxed">
                      <span className="font-semibold text-[#1B4332]">Preventive habit: </span>
                      {urge.preventiveTip}
                    </p>
                  </div>
                  <CardCitation
                    citation={urge.citation}
                    className="pt-2.5 border-t border-[#E5E7EB]"
                  />
                </article>
              );
            })}
          </div>

          {/* Paired Summary of the 5 Dharaniya Vegas (Mental Impulses to Restrain) */}
          {!isSearching && (
            <div className="bg-white border border-[#E5E7EB] rounded-xl p-6 space-y-3">
              <CardCitation
                citation="Ashtanga Hridayam · Sutrasthana Ch. 4"
                secondary="The 5 Dharaniya Vegas (Mental Urges to Restrain)"
              />
              <h3 className="text-xl font-semibold text-[#1F2937] inline-flex items-center gap-2">
                <Shield className="w-5 h-5 text-[#1B4332] shrink-0" aria-hidden="true" />
                Five Mental Waves to Consciously Restrain
              </h3>
              <p className="text-sm text-[#4B5563]">
                While physical urges must flow naturally, Vagbhata pairs them with five mental
                impulses to restrain—tracked nightly in your Routine evening reflection:
              </p>
              <div className="grid grid-cols-1 sm:grid-cols-5 gap-3 pt-1">
                {DHARANIYA_VEGAS.map((v) => {
                  const VegaIcon = VEGA_ICONS[v.id] ?? Shield;
                  return (
                    <div
                      key={v.id}
                      className="p-3 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] space-y-1"
                    >
                      <p className="font-serif font-semibold text-[#1B4332] inline-flex items-center gap-1.5">
                        <VegaIcon className="w-3.5 h-3.5 text-[#B45309] shrink-0" aria-hidden="true" />
                        {v.sanskrit}
                      </p>
                      <p className="text-xs text-[#4B5563]">{v.english}</p>
                    </div>
                  );
                })}
              </div>
            </div>
          )}
        </section>
      )}

      {/* Structured JSON Tip Cards */}
      {matchingTips.length > 0 && (
        <section aria-label="Structured Classical Tips" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
            {matchingTips.map((tip) => {
              const isSaved = savedTipIds.includes(tip.tip_id);
              const TipCategoryIcon = CATEGORY_ICONS[tip.category] ?? BookOpen;
              return (
                <article
                  key={tip.tip_id}
                  className="bg-white border border-[#E5E7EB] rounded-xl p-6 flex flex-col justify-between gap-4"
                >
                  <div className="space-y-3">
                    <div className="flex items-start justify-between gap-3">
                      <div className="flex items-start gap-2.5 min-w-0">
                        <span className="w-8 h-8 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] inline-flex items-center justify-center shrink-0 mt-0.5">
                          <TipCategoryIcon className="w-4 h-4 text-[#1B4332]" aria-hidden="true" />
                        </span>
                        <div className="space-y-1 min-w-0">
                          <p className="text-xs text-[#4B5563]">
                            <span className="font-medium text-[#B45309]">{tip.category}</span>{' '}
                            <span aria-hidden="true">·</span>{' '}
                            <span className="font-serif italic text-[#1B4332]">
                              {tip.sanskrit_term}
                            </span>
                          </p>
                          <h3 className="text-xl font-semibold text-[#1F2937] leading-snug">
                            {tip.title}
                          </h3>
                        </div>
                      </div>

                      <button
                        type="button"
                        aria-pressed={isSaved}
                        aria-label={`${isSaved ? 'Remove' : 'Save'} tip "${tip.title}"`}
                        onClick={() => onToggleSaveTip(tip.tip_id)}
                        className={`min-h-[44px] min-w-[44px] rounded-lg border flex items-center justify-center shrink-0 transition-colors ${
                          isSaved
                            ? 'bg-[#1B4332] border-[#1B4332] text-white'
                            : 'bg-[#F3F4F1] border-[#E5E7EB] text-[#4B5563] hover:text-[#1B4332]'
                        }`}
                      >
                        <Bookmark className="w-4 h-4" aria-hidden="true" />
                      </button>
                    </div>

                    <p className="text-sm text-[#1F2937] leading-relaxed">
                      <span className="font-semibold text-[#1B4332]">Action Rule: </span>
                      {tip.action_rule}
                    </p>
                    {!isCompact && (
                      <p className="text-sm text-[#4B5563] leading-relaxed">
                        <span className="font-semibold text-[#1F2937]">Benefit: </span>
                        {tip.benefit}
                      </p>
                    )}
                  </div>

                  <div className="pt-3 border-t border-[#E5E7EB] flex flex-wrap items-center justify-between gap-2">
                    <CardCitation
                      citation={tip.source_chapter}
                      secondary={`Seasons: ${tip.season_tags.join(', ')}`}
                    />
                  </div>
                </article>
              );
            })}
          </div>
        </section>
      )}
    </div>
  );
};
