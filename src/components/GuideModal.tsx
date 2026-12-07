import React, { useEffect, useState } from 'react';
import { BookOpen, Compass, Leaf, RotateCcw, Search, ShieldAlert, X } from 'lucide-react';
import {
  RESPONSIBLE_WELLNESS_DISCLAIMER,
  SANSKRIT_GLOSSARY,
} from '../data/ashtangaData';
import { CardCitation } from './CardCitation';

interface GuideModalProps {
  open: boolean;
  starterDismissed: boolean;
  onClose: () => void;
  onOpenTour: () => void;
  onRestoreStarter: () => void;
}

export const GuideModal: React.FC<GuideModalProps> = ({
  open,
  starterDismissed,
  onClose,
  onOpenTour,
  onRestoreStarter,
}) => {
  const [search, setSearch] = useState('');

  useEffect(() => {
    if (!open) return;
    const handleKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', handleKey);
    return () => window.removeEventListener('keydown', handleKey);
  }, [open, onClose]);

  if (!open) return null;

  const q = search.trim().toLowerCase();
  const filtered = SANSKRIT_GLOSSARY.filter((entry) => {
    if (!q) return true;
    return (
      entry.term.toLowerCase().includes(q) ||
      entry.plainEnglish.toLowerCase().includes(q) ||
      entry.category.toLowerCase().includes(q) ||
      entry.citation.toLowerCase().includes(q)
    );
  });

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="guide-modal-title"
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-[#1F2937]/50 backdrop-blur-xs"
      onClick={onClose}
    >
      <div
        className="w-full max-w-3xl max-h-[86vh] bg-[#FAF9F6] border border-[#E5E7EB] rounded-2xl flex flex-col overflow-hidden shadow-xl"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="p-6 bg-white border-b border-[#E5E7EB] flex items-start justify-between gap-4">
          <div className="space-y-1">
            <CardCitation
              citation="Ashtanga Hridayam · Plain-English Sanskrit Glossary"
              secondary={`${SANSKRIT_GLOSSARY.length} Classical Terms`}
            />
            <h2
              id="guide-modal-title"
              className="text-2xl font-semibold text-[#1F2937] inline-flex items-center gap-2"
            >
              <BookOpen className="w-5 h-5 text-[#1B4332]" aria-hidden="true" />
              Sanskrit Guide & Orientation
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close Sanskrit Guide"
            className="min-h-[44px] min-w-[44px] rounded-lg border border-[#E5E7EB] flex items-center justify-center text-[#4B5563] hover:text-[#1F2937] hover:bg-[#FAF9F6]"
          >
            <X className="w-5 h-5" aria-hidden="true" />
          </button>
        </div>

        {/* Search & Quick Actions */}
        <div className="p-5 bg-white/80 border-b border-[#E5E7EB] flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
          <div className="relative flex-1">
            <label htmlFor="glossary-search" className="sr-only">
              Search Sanskrit terms
            </label>
            <Search
              className="w-4 h-4 text-[#4B5563] absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none"
              aria-hidden="true"
            />
            <input
              id="glossary-search"
              type="search"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Look up any Sanskrit term (e.g. Agni, Ama, Ojas, Gandusha, Ritusandhi)..."
              className="w-full min-h-[44px] pl-9 pr-3 py-2 rounded-lg border border-[#E5E7EB] bg-white text-sm text-[#1F2937] focus:outline-2 focus:outline-[#1B4332]"
            />
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <button
              type="button"
              onClick={() => {
                onClose();
                onOpenTour();
              }}
              className="min-h-[44px] px-4 py-2 rounded-lg bg-[#1B4332] text-white text-xs font-semibold hover:bg-[#143326] inline-flex items-center gap-1.5 whitespace-nowrap"
            >
              <Compass className="w-4 h-4" aria-hidden="true" />
              3-Step Tour
            </button>
            {starterDismissed && (
              <button
                type="button"
                onClick={() => {
                  onRestoreStarter();
                  onClose();
                }}
                className="min-h-[44px] px-3 py-2 rounded-lg border border-[#E5E7EB] bg-white text-xs font-medium text-[#1F2937] hover:bg-[#FAF9F6] inline-flex items-center gap-1.5 whitespace-nowrap"
              >
                <RotateCcw className="w-3.5 h-3.5" aria-hidden="true" />
                Restore Checklist
              </button>
            )}
          </div>
        </div>

        {/* Scrollable Glossary List */}
        <div className="p-5 overflow-y-auto space-y-3 flex-1">
          {filtered.length === 0 ? (
            <p className="text-sm text-[#4B5563] text-center py-8">
              No glossary entries match “{search}”. Try Agni, Dinacharya, Takra, or Rasayana.
            </p>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {filtered.map((entry) => (
                <article
                  key={entry.term}
                  className="bg-white border border-[#E5E7EB] rounded-xl p-4 space-y-1.5"
                >
                  <div className="flex items-baseline justify-between gap-2">
                    <h3 className="font-serif text-base font-semibold text-[#1B4332] inline-flex items-center gap-1.5">
                      <Leaf className="w-3.5 h-3.5 text-[#B45309] shrink-0" aria-hidden="true" />
                      {entry.term}
                    </h3>
                    <span className="font-mono text-[11px] text-[#B45309]">
                      {entry.pronunciation}
                    </span>
                  </div>
                  <p className="text-xs text-[#1F2937] leading-relaxed">{entry.plainEnglish}</p>
                  <CardCitation
                    citation={`Ashtanga Hridayam · ${entry.citation}`}
                    secondary={entry.category}
                    className="pt-1"
                  />
                </article>
              ))}
            </div>
          )}

          {/* Section 8 Responsible Wellness Notice inside Guide */}
          <div className="mt-4 p-4 rounded-xl bg-white border border-[#E5E7EB] text-xs text-[#4B5563] leading-relaxed flex items-start gap-2.5">
            <ShieldAlert className="w-4 h-4 text-[#B45309] shrink-0 mt-0.5" aria-hidden="true" />
            <div>
              <span className="font-semibold text-[#1F2937]">Responsible Wellness Notice: </span>
              {RESPONSIBLE_WELLNESS_DISCLAIMER}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
