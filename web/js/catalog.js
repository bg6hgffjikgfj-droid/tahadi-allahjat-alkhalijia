import { GULF_COUNTRIES } from './models.js';
import { saudiAndQatarPhrases } from './phrases/saudiQatarPhrases.js';
import { uaeAndKuwaitPhrases } from './phrases/uaeKuwaitPhrases.js';
import { omanAndBahrainPhrases } from './phrases/omanBahrainPhrases.js';

export const ALL_PHRASES = [
  ...saudiAndQatarPhrases,
  ...uaeAndKuwaitPhrases,
  ...omanAndBahrainPhrases
];

export function shuffleArray(list) {
  const arr = [...list];
  for (let i = arr.length - 1; i > 0; i -= 1) {
    const j = Math.floor(Math.random() * (i + 1));
    [arr[i], arr[j]] = [arr[j], arr[i]];
  }
  return arr;
}

export function phrasesFor(level, selectedCountryId) {
  const countryFiltered = selectedCountryId
    ? ALL_PHRASES.filter((item) => item.countryId === selectedCountryId)
    : ALL_PHRASES;

  let preferred;
  switch (level.id) {
    case 'beginner':
      preferred = countryFiltered.filter(
        (it) => it.difficulty === 'BEGINNER' || it.difficulty === 'FUNNY'
      );
      break;
    case 'pro':
      preferred = countryFiltered.filter(
        (it) => it.difficulty === 'PRO' || it.difficulty === 'BEGINNER'
      );
      break;
    case 'experts':
      preferred = countryFiltered.filter(
        (it) => it.difficulty === 'EXPERT' || it.difficulty === 'PRO'
      );
      break;
    case 'impossible':
      preferred = countryFiltered.filter(
        (it) => it.difficulty === 'IMPOSSIBLE' || it.difficulty === 'EXPERT'
      );
      break;
    case 'laugh_guess':
      preferred = countryFiltered.filter(
        (it) => it.difficulty === 'FUNNY' || it.difficulty === 'PRO'
      );
      break;
    default:
      preferred = countryFiltered;
  }

  if (preferred.length >= level.questionCount) {
    return preferred;
  }
  const preferredIds = new Set(preferred.map((p) => p.id));
  return [...preferred, ...countryFiltered.filter((p) => !preferredIds.has(p.id))];
}

export function phrasesForMode(mode, level, selectedCountryId, usedIdsSet) {
  if (mode.id === 'who_knows') {
    const picked = [];
    for (const country of GULF_COUNTRIES) {
      const pool = ALL_PHRASES.filter((p) => p.countryId === country.id);
      const fresh = pool.filter((p) => !usedIdsSet.has(p.id));
      const source = fresh.length >= 2 ? fresh : pool;
      picked.push(...shuffleArray(source).slice(0, 2));
    }
    const finalPicked = shuffleArray(picked);
    for (const item of finalPicked) {
      usedIdsSet.add(item.id);
    }
    return finalPicked;
  }

  const targetCount = mode.id === 'level' ? level.questionCount : mode.questionCount;
  let fullPool;
  switch (mode.id) {
    case 'level':
      fullPool = phrasesFor(level, selectedCountryId);
      break;
    case 'country': {
      const chosenId =
        selectedCountryId ||
        GULF_COUNTRIES[Math.floor(Math.random() * GULF_COUNTRIES.length)].id;
      fullPool = ALL_PHRASES.filter((p) => p.countryId === chosenId);
      break;
    }
    case 'speed':
      fullPool = ALL_PHRASES.filter(
        (it) =>
          it.difficulty === 'BEGINNER' ||
          it.difficulty === 'PRO' ||
          it.difficulty === 'FUNNY'
      );
      break;
    default:
      fullPool = selectedCountryId
        ? ALL_PHRASES.filter((p) => p.countryId === selectedCountryId)
        : ALL_PHRASES;
      break;
  }

  let available = fullPool.filter((p) => !usedIdsSet.has(p.id));
  const needed = Math.min(targetCount, fullPool.length);
  if (available.length < needed) {
    usedIdsSet.clear();
    available = fullPool;
  }

  const picked = shuffleArray(available).slice(0, Math.min(targetCount, available.length));
  for (const item of picked) {
    usedIdsSet.add(item.id);
  }
  return picked;
}

export function dailyPhraseOfTheDay(now = new Date()) {
  const start = new Date(now.getFullYear(), 0, 0);
  const diff = now - start;
  const dayOfYear = Math.floor(diff / (1000 * 60 * 60 * 24));
  const seed = now.getFullYear() * 366 + dayOfYear;
  return ALL_PHRASES[seed % ALL_PHRASES.length];
}

export function funnyCorrectMessage() {
  const msgs = [
    '🎉 كفو والله! طلعت ولد الديرة الأصلي!',
    '🔥 عيني عليك باردة! جبتها بالثانية!',
    '☕ تستاهل دلة قهوة عربية على هالإجابة!',
    '🌟 ما شاء الله! ما تطوف عليك رمسة الخليج!',
    '⚡ يا سلام! صايدها وهي طايرة!'
  ];
  return msgs[Math.floor(Math.random() * msgs.length)];
}

export function funnyWrongMessage() {
  const msgs = [
    '😅 راحت عليك هالمرة، بس الجاية أكيد لك!',
    '🤭 هذي صعبة شوي، يبيلها فنجان كرك وتضبط!',
    '😂 لا تحاتي، حتى أهل الخليج أحياناً يحتارون فيها!',
    '🌴 معلومة جديدة انضافت لرصيدك الخليجي!'
  ];
  return msgs[Math.floor(Math.random() * msgs.length)];
}

export function funnyHomeGreeting(points) {
  if (points >= 1000) return 'حيّ الله ملك اللهجات! الديوانية اليوم تحت أمرك 👑';
  if (points >= 600) return 'يا مرحبا بالأسطورة! مستعد تكسر رقمك القياسي؟ 🌟';
  if (points >= 300) return 'هلا بالخبير! القهوة جاهزة والتحديات بانتظارك ☕';
  if (points >= 120) return 'منوّر يا عاشق اللهجات! كل يوم كلمة خليجية جديدة 🌴';
  return 'حيّاك الله في مجلس الخليج! تقدر تفهم كلام أهلها؟ 🐪';
}
