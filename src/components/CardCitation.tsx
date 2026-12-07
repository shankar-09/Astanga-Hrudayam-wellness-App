import React from 'react';

interface CardCitationProps {
  citation: string;
  secondary?: string;
  className?: string;
}

export const CardCitation: React.FC<CardCitationProps> = ({
  citation,
  secondary,
  className = '',
}) => {
  return (
    <p
      className={`text-xs font-medium tracking-normal text-[#4B5563] flex flex-wrap items-center gap-x-2 gap-y-0.5 ${className}`}
    >
      <span className="text-[#1B4332]">{citation}</span>
      {secondary && (
        <>
          <span aria-hidden="true" className="text-[#B45309]/70">
            ·
          </span>
          <span>{secondary}</span>
        </>
      )}
    </p>
  );
};
