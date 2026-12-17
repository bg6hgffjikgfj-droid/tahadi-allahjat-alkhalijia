import test from 'node:test';
import assert from 'node:assert/strict';

import {
  ALL_PHRASES,
  dailyPhraseOfTheDay,
  phrasesFor,
  phrasesForMode
} from '../js/catalog.js';
import {
  BADGE_DEFINITIONS,
  CHALLENGE_LEVELS,
  CHALLENGE_MODES,
  GULF_COUNTRIES,
  MODE_BY_ID,
  PLAYER_TITLES,
  getPlayerTitleForPoints
} from '../js/models.js';

test('database contains exactly 120 unique phrases across 6 GCC countries (20 each)', () => {
  assert.equal(GULF_COUNTRIES.length, 6);
  assert.equal(ALL_PHRASES.length, 120);

  const ids = new Set(ALL_PHRASES.map((p) => p.id));
  const phrases = new Set(ALL_PHRASES.map((p) => p.phrase));
  assert.equal(ids.size, 120);
  assert.equal(phrases.size, 120);

  for (const country of GULF_COUNTRIES) {
    const count = ALL_PHRASES.filter((p) => p.countryId === country.id).length;
    assert.equal(count, 20, `Expected 20 phrases for ${country.id}, got ${count}`);
  }
});

test('every phrase has non-empty meaning, 3 distinct wrong meanings, example, and explanation', () => {
  for (const item of ALL_PHRASES) {
    assert.ok(item.phrase.trim().length > 0);
    assert.ok(item.correctMeaning.trim().length > 0);
    assert.equal(item.wrongMeanings.length, 3);
    assert.ok(item.wrongMeanings.every((w) => w.trim().length > 0 && w !== item.correctMeaning));
    assert.equal(new Set(item.wrongMeanings).size, 3);
    assert.ok(item.exampleSentence.trim().length > 0);
    assert.ok(item.funExplanation.trim().length > 0);
  }
});

test('who_knows mode returns 12 phrases with exactly 2 from each GCC country', () => {
  const used = new Set();
  const picked = phrasesForMode(MODE_BY_ID.who_knows, CHALLENGE_LEVELS[0], null, used);
  assert.equal(picked.length, 12);
  for (const country of GULF_COUNTRIES) {
    assert.equal(picked.filter((p) => p.countryId === country.id).length, 2);
  }
});

test('no-repeat pool avoids duplicates until pool exhaustion', () => {
  const used = new Set();
  const first = phrasesForMode(MODE_BY_ID.twenty, CHALLENGE_LEVELS[0], null, used);
  const second = phrasesForMode(MODE_BY_ID.twenty, CHALLENGE_LEVELS[0], null, used);
  assert.equal(first.length, 20);
  assert.equal(second.length, 20);
  const firstIds = new Set(first.map((p) => p.id));
  for (const p of second) {
    assert.equal(firstIds.has(p.id), false);
  }
});

test('levels, modes, titles, badges, and daily phrase resolve properly', () => {
  assert.equal(CHALLENGE_LEVELS.length, 5);
  assert.equal(CHALLENGE_MODES.length, 9);
  assert.equal(PLAYER_TITLES.length, 5);
  assert.equal(BADGE_DEFINITIONS.length, 10);
  assert.equal(getPlayerTitleForPoints(0).id, 'GULF_BEGINNER');
  assert.equal(getPlayerTitleForPoints(1000).id, 'GULF_KING');
  assert.ok(phrasesFor(CHALLENGE_LEVELS[0], null).length >= CHALLENGE_LEVELS[0].questionCount);
  assert.ok(dailyPhraseOfTheDay(new Date(2026, 11, 16)).id >= 1);
});

test('booster link URL, 5-minute cooldown, and localStorage bonus points persist properly', async () => {
  const store = new Map();
  globalThis.window = {
    localStorage: {
      getItem: (k) => (store.has(k) ? store.get(k) : null),
      setItem: (k, v) => store.set(k, String(v))
    }
  };

  const { BOOSTER_AD_URL, HILLTOPADS_BANNER_SLOTS } = await import('../js/ads.js');
  const {
    BOOSTER_COOLDOWN_MS,
    BOOSTER_REWARD_POINTS,
    buildProgressSnapshot,
    formatCooldownMmSs,
    getBoosterCooldownRemainingMs,
    settlePendingBoosterPoints,
    startBoosterSession
  } = await import('../js/storage.js');

  assert.equal(BOOSTER_AD_URL, 'https://motionless-bus.com/Nyl9cJ');
  assert.ok(HILLTOPADS_BANNER_SLOTS.home);
  assert.equal(BOOSTER_COOLDOWN_MS, 5 * 60 * 1000);
  assert.equal(formatCooldownMmSs(90_000), '01:30');

  const t0 = 1_700_000_000_000;
  const startRes = startBoosterSession({ kind: 'points', points: BOOSTER_REWARD_POINTS, now: t0 });
  assert.equal(startRes.started, true);
  assert.equal(getBoosterCooldownRemainingMs(t0 + 60_000), 4 * 60 * 1000);

  // Blocked while inside 5-minute cooldown
  const blockedRes = startBoosterSession({ kind: 'hint', points: 0, now: t0 + 60_000 });
  assert.equal(blockedRes.started, false);
  assert.equal(blockedRes.remainingMs, 4 * 60 * 1000);

  // Awarded on return after opening link
  const settleRes = settlePendingBoosterPoints({ now: t0 + 2_000 });
  assert.equal(settleRes.awardedPoints, 50);
  assert.equal(settleRes.progress.totalPoints, 50);
  assert.equal(settleRes.progress.bonusPoints, 50);

  // No double-award on second return event
  const secondSettle = settlePendingBoosterPoints({ now: t0 + 3_000 });
  assert.equal(secondSettle.awardedPoints, 0);
  assert.equal(buildProgressSnapshot().bonusPoints, 50);

  // Available again after 5 minutes
  assert.equal(getBoosterCooldownRemainingMs(t0 + BOOSTER_COOLDOWN_MS), 0);
  const afterCooldown = startBoosterSession({ kind: 'hint', points: 0, now: t0 + BOOSTER_COOLDOWN_MS });
  assert.equal(afterCooldown.started, true);
});

