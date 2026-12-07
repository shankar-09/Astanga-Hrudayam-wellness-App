import React, { useEffect, useId, useRef, useState } from 'react';
import { BookOpen, X } from 'lucide-react';
import { SANSKRIT_GLOSSARY } from '../data/ashtangaData';

interface SanskritTermProps {
  /** Term to look up in SANSKRIT_GLOSSARY (exact or partial case-insensitive match). */
  term: string;
  /** Optional visible text; defaults to `term`. */
  children?: React.ReactNode;
  className?: string;
}

function findGlossaryEntry(query: string) {
  const q = query.trim().toLowerCase();
  return (
    SANSKRIT_GLOSSARY.find((e) => e.term.toLowerCase() === q) ??
    SANSKRIT_GLOSSARY.find((e) => e.term.toLowerCase().includes(q)) ??
    SANSKRIT_GLOSSARY.find((e) => q.includes(e.term.toLowerCase()))
  );
}

/**
 * Inline tap-to-understand Sanskrit term tooltip grounded in SANSKRIT_GLOSSARY.
 * Works cleanly on touch phones and desktop keyboards without visual clutter.
 */
export const SanskritTerm: React.FC<SanskritTermProps> = ({
  term,
  children,
  className = '',
}) => {
  const [open, setOpen] = useState(false);
  const containerRef = useRef<HTMLSpanElement>(null);
  const popoverId = useId();

  const entry = findGlossaryEntry(term);

  useEffect(() => {
    if (!open) return;
    const handleOutside = (e: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    };
    const handleKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setOpen(false);
    };
    document.addEventListener('mousedown', handleOutside);
    window.addEventListener('keydown', handleKey);
    return () => {
      document.removeEventListener('mousedown', handleOutside);
      window.removeEventListener('keydown', handleKey);
    };
  }, [open]);

  if (!entry) {
    return <span className={className}>{children ?? term}</span>;
  }

  return (
    <span ref={containerRef} className="relative inline-block">
      <button
        type="button"
        aria-expanded={open}
        aria-controls={open ? popoverId : undefined}
        onClick={(e) => {
          e.stopPropagation();
          setOpen((prev) => !prev);
        }}
        title={`Tap to understand "${entry.term}"`}
        className={`inline font-inherit text-inherit border-b border-dotted border-[#1B4332]/60 hover:border-[#B45309] hover:text-[#1B4332] transition-colors cursor-pointer focus-visible:outline-2 focus-visible:outline-[#1B4332] rounded-xs ${className}`}
      >
        {children ?? term}
      </button>

      {open && (
        <span
          id={popoverId}
          role="dialog"
          aria-label={`Plain-English meaning of ${entry.term}`}
          onClick={(e) => e.stopPropagation()}
          className="absolute z-40 left-0 sm:left-1/2 sm:-translate-x-1/2 mt-2 w-72 max-w-[calc(100vw-2rem)] p-3.5 rounded-xl bg-white border border-[#1B4332]/30 shadow-lg text-left block font-sans not-italic font-normal"
        >
          <span className="flex items-start justify-between gap-2">
            <span className="inline-flex items-center gap-1.5 text-sm font-serif font-semibold text-[#1B4332]">
              <BookOpen className="w-3.5 h-3.5 text-[#B45309] shrink-0" aria-hidden="true" />
              {entry.term}
            </span>
            <button
              type="button"
              onClick={() => setOpen(false)}
              aria-label={`Close ${entry.term} definition`}
              className="p-0.5 rounded text-[#4B5563] hover:text-[#1F2937]"
            >
              <X className="w-3.5 h-3.5" aria-hidden="true" />
            </button>
          </span>
          <span className="block font-mono text-[11px] text-[#B45309] mt-0.5">
            {entry.pronunciation}
          </span>
          <span className="block text-xs text-[#1F2937] leading-relaxed mt-1.5">
            {entry.plainEnglish}
          </span>
          <span className="block text-[11px] text-[#4B5563] mt-2 pt-1.5 border-t border-[#E5E7EB]">
            Ashtanga Hridayam · {entry.citation}
          </span>
        </span>
      )}
    </span>
  );
};
