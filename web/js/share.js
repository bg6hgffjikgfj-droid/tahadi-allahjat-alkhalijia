import { COUNTRY_BY_ID } from './models.js';

export function buildChallengeLink(mode, country, scorePercent) {
  const base = `${window.location.origin}/challenge`;
  const params = new URLSearchParams();
  params.set('mode', mode.id);
  params.set('score', String(scorePercent));
  if (country) {
    params.set('country', country.id);
  }
  return `${base}?${params.toString()}`;
}

export function buildResultShareText(summary) {
  const percent =
    summary.totalCount > 0
      ? Math.floor((summary.correctCount / summary.totalCount) * 100)
      : 0;
  const link = buildChallengeLink(summary.mode, summary.countryFilter, percent);

  if (summary.isTwoPlayer) {
    let winnerText = 'تعادل مثير! 🤝';
    if (summary.player1Score > summary.player2Score) {
      winnerText = `الفائز: ${summary.player1Name} 🏆`;
    } else if (summary.player2Score > summary.player1Score) {
      winnerText = `الفائز: ${summary.player2Name} 🏆`;
    }
    return `نتيجة تحدي اللهجات الخليجية بين ${summary.player1Name} (${summary.player1Score} نقطة) و${summary.player2Name} (${summary.player2Score} نقطة)! ${winnerText} 😂🇸🇦🇶🇦🇦🇪🇰🇼🇴🇲🇧🇭\nجربوا التحدي الآن:\n${link}`;
  }

  const flags = summary.countryFilter ? summary.countryFilter.flagEmoji : '🇸🇦🇶🇦🇦🇪🇰🇼🇴🇲🇧🇭';
  return `أنا جبت ${percent}% في تحدي اللهجات الخليجية! 😂${flags} هل تقدر تتفوق علي؟ ادخل التحدي واختبر نفسك!\n${link}`;
}

export function buildFriendChallengeText(summary) {
  const percent =
    summary.totalCount > 0
      ? Math.floor((summary.correctCount / summary.totalCount) * 100)
      : 0;
  const link = buildChallengeLink(summary.mode, summary.countryFilter, percent);
  return `أتحدّاك تكسر رقمي (${percent}%) في ${summary.mode.titleAr} بتطبيق تحدي اللهجات الخليجية! 🔥🇸🇦🇰🇼🇦🇪\nافتح الرابط وابدأ نفس التحدي فوراً:\n${link}`;
}

export function buildHardestPhraseText(phrase, mode) {
  const country = COUNTRY_BY_ID[phrase.countryId];
  const link = buildChallengeLink(mode, country, 0);
  return `أصعب عبارة واجهتني في تحدي اللهجات الخليجية 😂\nوش معنى «${phrase.phrase}»؟ ${country.flagEmoji}\nتقدر تخمن معناها؟ ادخل التحدي الآن:\n${link}`;
}

export async function shareContent(text, title, onFallbackCopied) {
  if (navigator.share) {
    try {
      await navigator.share({ title, text });
      return;
    } catch (err) {
      if (err && err.name === 'AbortError') return;
    }
  }
  try {
    await navigator.clipboard.writeText(text);
    onFallbackCopied('تم نسخ نص التحدي والرابط! شاركه مع أصدقائك 📋');
  } catch {
    onFallbackCopied('انسخ الرابط وشاركه مع أصدقائك: ' + text);
  }
}

export function openWhatsAppShare(text) {
  const url = `https://wa.me/?text=${encodeURIComponent(text)}`;
  window.open(url, '_blank', 'noopener,noreferrer');
}

export function openTelegramShare(text, link) {
  const url = `https://t.me/share/url?url=${encodeURIComponent(link)}&text=${encodeURIComponent(text)}`;
  window.open(url, '_blank', 'noopener,noreferrer');
}

export function openFacebookShare(text, link) {
  const url = `https://www.facebook.com/sharer/sharer.php?u=${encodeURIComponent(link)}&quote=${encodeURIComponent(text)}`;
  window.open(url, '_blank', 'noopener,noreferrer');
}
