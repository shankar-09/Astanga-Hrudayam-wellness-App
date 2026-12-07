import React, { useEffect, useState } from 'react';
import { ArrowLeft, ArrowRight, Check, Clock, Sun, Utensils, X } from 'lucide-react';
import { CardCitation } from './CardCitation';

interface WalkthroughTourModalProps {
  open: boolean;
  onClose: () => void;
  onComplete: () => void;
}

const TOUR_STEPS = [
  {
    stepNum: 1,
    icon: Clock,
    title: 'Align Your Day with the Dosha Clock & Dinacharya',
    citation: 'Ashtanga Hridayam · Sutrasthana Ch. 2 & Ch. 4',
    summary:
      'Start on the Today dashboard to see which of the 6 four-hour Dosha windows is active right now, then open Routine to follow Vagbhata’s 8-step Dinacharya.',
    bullets: [
      'Switch between 20-Min Urban Mode and full Classical Mode anytime.',
      'Use the built-in 5-minute Oil-Pulling (Gandusha) timer and track your 7-day habit streak.',
      'Close each evening with a 1-minute reflection on the 5 Dharaniya Vegas (mental impulses to restrain).',
    ],
  },
  {
    stepNum: 2,
    icon: Utensils,
    title: 'Protect Digestive Fire (Agni) Around Meals & Water',
    citation: 'Ashtanga Hridayam · Sutrasthana Ch. 5, 6, 7, 8 & 14',
    summary:
      'Most modern digestive strain stems from drinking water at the wrong time, overfilling the stomach, or pairing incompatible foods.',
    bullets: [
      'Start the 60-Min Post-Meal Water Timer after eating—sip warm water during meals and wait 45–60 minutes for a full glass.',
      'Check food pairs in the Viruddha Ahara Checker (such as Raw Honey + Hot Meal or Milk + Banana).',
      'Schedule a weekly 12–14 hr Langhana fast and overnight soaking for whole green moong (Mudga).',
    ],
  },
  {
    stepNum: 3,
    icon: Sun,
    title: 'Adapt to India’s 6 Seasons & Explore the Library',
    citation: 'Ashtanga Hridayam · Sutrasthana Ch. 3 & Uttarasthana Ch. 39',
    summary:
      'Your body’s strength and Agni shift across India’s six two-month seasons (Shad Ritu). Ashtanga Wellness auto-detects today’s season and alerts you during Ritusandhi.',
    bullets: [
      'Watch for the automatic 14-day Ritusandhi Transition Alert six times a year to shift diet gradually.',
      'Browse the searchable Library across 5 categories—including all 13 Natural Urges never to suppress.',
      'Tap “? Guide” in the top bar anytime for plain-English Sanskrit definitions.',
    ],
  },
];

export const WalkthroughTourModal: React.FC<WalkthroughTourModalProps> = ({
  open,
  onClose,
  onComplete,
}) => {
  const [stepIndex, setStepIndex] = useState(0);

  useEffect(() => {
    if (!open) return;
    setStepIndex(0);
    const handleKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', handleKey);
    return () => window.removeEventListener('keydown', handleKey);
  }, [open, onClose]);

  if (!open) return null;

  const step = TOUR_STEPS[stepIndex];
  const StepIcon = step.icon;
  const isLast = stepIndex === TOUR_STEPS.length - 1;

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="tour-modal-title"
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-[#1F2937]/50 backdrop-blur-xs"
      onClick={onClose}
    >
      <div
        className="w-full max-w-xl bg-white border border-[#E5E7EB] rounded-2xl p-6 sm:p-7 space-y-6 shadow-xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-start justify-between gap-4">
          <div className="space-y-1.5">
            <CardCitation
              citation={step.citation}
              secondary={`Beginner Walkthrough · Step ${step.stepNum} of ${TOUR_STEPS.length}`}
            />
            <h2
              id="tour-modal-title"
              className="text-2xl font-semibold text-[#1F2937] flex items-center gap-2.5"
            >
              <span className="w-9 h-9 rounded-lg bg-[#F3F4F1] border border-[#E5E7EB] inline-flex items-center justify-center shrink-0">
                <StepIcon className="w-5 h-5 text-[#1B4332]" aria-hidden="true" />
              </span>
              <span>{step.title}</span>
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close beginner walkthrough tour"
            className="min-h-[44px] min-w-[44px] rounded-lg border border-[#E5E7EB] flex items-center justify-center text-[#4B5563] hover:text-[#1F2937] hover:bg-[#F3F4F1] shrink-0"
          >
            <X className="w-5 h-5" aria-hidden="true" />
          </button>
        </div>

        {/* Step Progress Indicator */}
        <div className="grid grid-cols-3 gap-2" aria-hidden="true">
          {TOUR_STEPS.map((s, idx) => (
            <div
              key={s.stepNum}
              className={`h-1.5 rounded-full transition-colors ${
                idx <= stepIndex ? 'bg-[#1B4332]' : 'bg-[#E5E7EB]'
              }`}
            />
          ))}
        </div>

        <div className="space-y-4">
          <p className="text-sm text-[#1F2937] leading-relaxed">{step.summary}</p>
          <ul className="space-y-2.5 bg-[#F3F4F1] border border-[#E5E7EB] rounded-xl p-4">
            {step.bullets.map((b) => (
              <li key={b} className="flex items-start gap-2.5 text-sm text-[#1F2937] leading-relaxed">
                <Check className="w-4 h-4 text-[#1B4332] shrink-0 mt-0.5" aria-hidden="true" />
                <span>{b}</span>
              </li>
            ))}
          </ul>
        </div>

        <div className="flex items-center justify-between gap-3 pt-2 border-t border-[#E5E7EB]">
          <button
            type="button"
            disabled={stepIndex === 0}
            onClick={() => setStepIndex((i) => Math.max(0, i - 1))}
            className="min-h-[44px] px-4 py-2 rounded-lg border border-[#E5E7EB] text-sm font-medium text-[#1F2937] hover:bg-[#F3F4F1] disabled:opacity-40 disabled:cursor-not-allowed inline-flex items-center gap-1.5"
          >
            <ArrowLeft className="w-4 h-4" aria-hidden="true" />
            Previous
          </button>

          {!isLast ? (
            <button
              type="button"
              onClick={() => setStepIndex((i) => Math.min(TOUR_STEPS.length - 1, i + 1))}
              className="min-h-[44px] px-5 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] inline-flex items-center gap-1.5"
            >
              Next Step
              <ArrowRight className="w-4 h-4" aria-hidden="true" />
            </button>
          ) : (
            <button
              type="button"
              onClick={onComplete}
              className="min-h-[44px] px-5 py-2 rounded-lg bg-[#1B4332] text-white text-sm font-medium hover:bg-[#143326] inline-flex items-center gap-1.5"
            >
              <Check className="w-4 h-4" aria-hidden="true" />
              Finish Walkthrough
            </button>
          )}
        </div>
      </div>
    </div>
  );
};
