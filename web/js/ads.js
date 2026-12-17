/**
 * إعدادات إعلانات HilltopAds (Banner Slots + Booster Link).
 *
 * - يتم فتح رابط Booster عند ضغط المستخدم الصريح فقط في نافذة جديدة (_blank).
 * - لا يتم استخدام Popunder أو فتح روابط تلقائياً عند تشغيل التطبيق أو بدء اللعب.
 */
export const BOOSTER_AD_URL = 'https://motionless-bus.com/Nyl9cJ';

export function openBoosterAdLink() {
  if (typeof window === 'undefined') return null;
  return window.open(BOOSTER_AD_URL, '_blank', 'noopener,noreferrer');
}

export const HILLTOPADS_BANNER_SLOTS = {
  home: {
    id: 'hilltopads-banner-home',
    labelAr: 'مساحة إعلان بانر (HilltopAds) — الرئيسية',
    sizeHintAr: 'متجاوب 320×50 للجوال / 728×90 للحاسوب',
    bannerHtml: '' // ضع كود HilltopAds Banner هنا عند الجاهزية
  },
  result: {
    id: 'hilltopads-banner-result',
    labelAr: 'مساحة إعلان بانر (HilltopAds) — بعد الجولة',
    sizeHintAr: 'متجاوب 320×50 للجوال / 728×90 للحاسوب',
    bannerHtml: '' // ضع كود HilltopAds Banner هنا عند الجاهزية
  },
  challenges: {
    id: 'hilltopads-banner-challenges',
    labelAr: 'مساحة إعلان بانر (HilltopAds) — التحديات اليومية',
    sizeHintAr: 'متجاوب 320×50 للجوال / 728×90 للحاسوب',
    bannerHtml: '' // ضع كود HilltopAds Banner هنا عند الجاهزية
  },
  encyclopedia: {
    id: 'hilltopads-banner-encyclopedia',
    labelAr: 'مساحة إعلان بانر (HilltopAds) — الموسوعة',
    sizeHintAr: 'متجاوب 320×50 للجوال / 728×90 للحاسوب',
    bannerHtml: '' // ضع كود HilltopAds Banner هنا عند الجاهزية
  }
};

export function createHilltopBannerSlot(slotKey, onDismiss) {
  const slot = HILLTOPADS_BANNER_SLOTS[slotKey];
  if (!slot) return null;

  const wrapper = document.createElement('section');
  wrapper.className = 'ad-banner-slot card';
  wrapper.id = slot.id;
  wrapper.setAttribute('data-hilltopads-slot', slotKey);
  wrapper.setAttribute('aria-label', 'مساحة إعلان بانر');

  const header = document.createElement('div');
  header.className = 'ad-banner-header';

  const badge = document.createElement('span');
  badge.className = 'ad-badge';
  badge.textContent = '📢 إعلان ممول • HilltopAds Banner';

  const closeBtn = document.createElement('button');
  closeBtn.type = 'button';
  closeBtn.className = 'icon-btn small-icon-btn';
  closeBtn.setAttribute('aria-label', 'إخفاء مساحة الإعلان');
  closeBtn.title = 'إخفاء';
  closeBtn.textContent = '✕';
  closeBtn.addEventListener('click', () => {
    if (onDismiss) onDismiss();
  });

  header.append(badge, closeBtn);
  wrapper.appendChild(header);

  const container = document.createElement('div');
  container.className = 'ad-banner-frame';

  if (slot.bannerHtml && slot.bannerHtml.trim().length > 0) {
    container.innerHTML = slot.bannerHtml;
    const scripts = container.querySelectorAll('script');
    scripts.forEach((oldScript) => {
      const s = document.createElement('script');
      for (const attr of oldScript.attributes) {
        s.setAttribute(attr.name, attr.value);
      }
      if (oldScript.textContent) s.textContent = oldScript.textContent;
      oldScript.replaceWith(s);
    });
  } else {
    const placeholder = document.createElement('div');
    placeholder.className = 'ad-banner-placeholder';
    const title = document.createElement('strong');
    title.textContent = slot.labelAr;
    const hint = document.createElement('span');
    hint.textContent = `${slot.sizeHintAr} — جاهز لتركيب كود البانر من HilltopAds`;
    placeholder.append(title, hint);
    container.appendChild(placeholder);
  }

  wrapper.appendChild(container);
  return wrapper;
}
