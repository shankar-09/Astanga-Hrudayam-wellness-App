import test from 'node:test';
import assert from 'node:assert/strict';
import {
  calculateImmunityScore,
  calculateStreaks,
  checkViruddhaAhara,
  computeSoakStartTime,
  formatDuration,
  getDoshaWindowForHour,
  getIndianSeasonInfo,
} from './ayurvedaLogic';
import { DayLog } from '../types/wellness';

test('Dosha Clock maps all 6 four-hour windows accurately including midnight wrap', () => {
  assert.equal(getDoshaWindowForHour(2).id, 'vata-morning');
  assert.equal(getDoshaWindowForHour(5).dosha, 'Vata');
  assert.equal(getDoshaWindowForHour(6).id, 'kapha-morning');
  assert.equal(getDoshaWindowForHour(12).id, 'pitta-midday');
  assert.equal(getDoshaWindowForHour(16).id, 'vata-afternoon');
  assert.equal(getDoshaWindowForHour(20).id, 'kapha-evening');
  assert.equal(getDoshaWindowForHour(23).id, 'pitta-night');
  assert.equal(getDoshaWindowForHour(0).id, 'pitta-night');
  assert.equal(getDoshaWindowForHour(1).id, 'pitta-night');
});

test('Indian 6-season calendar detects all 6 Ritus and 14-day Ritusandhi accurately', () => {
  // Dec 6 -> Hemanta (Mid-Nov to Mid-Jan), outside Ritusandhi
  const dec6 = getIndianSeasonInfo(new Date(2026, 11, 6));
  assert.equal(dec6.currentSeason.id, 'hemanta');
  assert.equal(dec6.isRitusandhi, false);

  // Jan 10 -> Last 7 days of Hemanta (outgoing Ritusandhi day 3 of 14: Jan 8=day1, Jan 9=day2, Jan 10=day3)
  const jan10 = getIndianSeasonInfo(new Date(2026, 0, 10));
  assert.equal(jan10.currentSeason.id, 'hemanta');
  assert.equal(jan10.isRitusandhi, true);
  assert.equal(jan10.ritusandhiPhase, 'outgoing');
  assert.equal(jan10.ritusandhiDay, 3);
  assert.equal(jan10.outgoingSeason?.id, 'hemanta');
  assert.equal(jan10.incomingSeason?.id, 'shishira');

  // Jan 15 -> First day of Shishira (incoming Ritusandhi day 8 of 14)
  const jan15 = getIndianSeasonInfo(new Date(2026, 0, 15));
  assert.equal(jan15.currentSeason.id, 'shishira');
  assert.equal(jan15.isRitusandhi, true);
  assert.equal(jan15.ritusandhiPhase, 'incoming');
  assert.equal(jan15.ritusandhiDay, 8);

  // Jan 21 -> 7th day of Shishira (incoming Ritusandhi day 14 of 14)
  const jan21 = getIndianSeasonInfo(new Date(2026, 0, 21));
  assert.equal(jan21.isRitusandhi, true);
  assert.equal(jan21.ritusandhiDay, 14);

  // Jan 22 -> No longer in Ritusandhi
  const jan22 = getIndianSeasonInfo(new Date(2026, 0, 22));
  assert.equal(jan22.currentSeason.id, 'shishira');
  assert.equal(jan22.isRitusandhi, false);

  // Check remaining 4 seasons mid-points
  assert.equal(getIndianSeasonInfo(new Date(2026, 3, 10)).currentSeason.id, 'vasanta');
  assert.equal(getIndianSeasonInfo(new Date(2026, 5, 10)).currentSeason.id, 'grishma');
  assert.equal(getIndianSeasonInfo(new Date(2026, 7, 10)).currentSeason.id, 'varsha');
  assert.equal(getIndianSeasonInfo(new Date(2026, 9, 10)).currentSeason.id, 'sharad');
});

test('Viruddha Ahara checker enforces duplicate-item guard and Raw Honey + Hot Meal conflict', () => {
  // Duplicate-item guard
  const dup = checkViruddhaAhara('raw-honey', 'raw-honey');
  assert.equal(dup.status, 'duplicate');
  assert.match(dup.headline, /Same Item/i);

  // Raw Honey + Hot Meal (both directions)
  const honeyHot = checkViruddhaAhara('raw-honey', 'hot-meal');
  assert.equal(honeyHot.status, 'incompatible');
  assert.match(honeyHot.reason, /Visha-sama/i);
  assert.match(honeyHot.citation, /Ch\. 5/);

  const hotHoney = checkViruddhaAhara('hot-meal', 'raw-honey');
  assert.equal(hotHoney.status, 'incompatible');

  // Milk + Sour Fruits / Banana
  assert.equal(checkViruddhaAhara('milk', 'sour-fruits-banana').status, 'incompatible');
  // Milk + Fish
  assert.equal(checkViruddhaAhara('milk', 'fish-salty').status, 'incompatible');
  // Raw Honey + Equal-Weight Ghee
  assert.equal(checkViruddhaAhara('raw-honey', 'equal-ghee').status, 'incompatible');
  // Cold Iced Drinks + Hot Meal
  assert.equal(checkViruddhaAhara('cold-iced-drinks', 'hot-meal').status, 'incompatible');
  // Compatible pairing
  assert.equal(checkViruddhaAhara('cow-ghee', 'warm-grains-dal').status, 'compatible');
});

test('Immunity Score and Streak calculators reflect logged habits accurately', () => {
  const emptyLog: DayLog = {
    dateKey: '2026-12-06',
    completedSteps: [],
    dharaniyaChecked: [],
    reflectionNote: '',
    waterTimerCompletedCount: 0,
    viruddhaCheckedToday: false,
    langhanaCompleted: false,
    pulseSoaked: false,
  };
  assert.equal(calculateImmunityScore(emptyLog).total, 0);

  const partialLog: DayLog = {
    ...emptyLog,
    completedSteps: ['step-1-brahma-muhurta', 'step-2-oral-cleansing', 'step-3-sensory-cleansing', 'step-4-abhyanga'],
    dharaniyaChecked: ['lobha', 'irshya', 'dvesha', 'matsarya', 'raga'],
    waterTimerCompletedCount: 1,
    viruddhaCheckedToday: true,
    langhanaCompleted: true,
    pulseSoaked: true,
  };
  const score = calculateImmunityScore(partialLog);
  assert.equal(score.routinePoints, 25);
  assert.equal(score.mindPoints, 20);
  assert.equal(score.mealsWaterPoints, 20);
  assert.equal(score.resetPoints, 10);
  assert.equal(score.total, 75);

  const streaks = calculateStreaks(
    {
      '2026-12-04': { ...emptyLog, dateKey: '2026-12-04', completedSteps: ['step-1-brahma-muhurta'] },
      '2026-12-05': { ...emptyLog, dateKey: '2026-12-05', completedSteps: ['step-1-brahma-muhurta'] },
      '2026-12-06': { ...emptyLog, dateKey: '2026-12-06', completedSteps: ['step-1-brahma-muhurta'] },
    },
    new Date(2026, 11, 6)
  );
  assert.equal(streaks.currentStreak, 3);
  assert.equal(streaks.bestStreak, 3);
});

test('Pulse soak start time and duration formatting calculate cleanly across midnight', () => {
  assert.equal(computeSoakStartTime('07:30', 10), '9:30 PM');
  assert.equal(computeSoakStartTime('06:00', 8), '10:00 PM');
  assert.equal(formatDuration(300), '05:00');
  assert.equal(formatDuration(3661, true), '01:01:01');
});
