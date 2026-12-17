const WHEEL_SLICES = [
  { label: '+10', points: 10, color: '#0D6E6E' },
  { label: '+25', points: 25, color: '#D98A16' },
  { label: '+50', points: 50, color: '#198754' },
  { label: '+15', points: 15, color: '#B84A39' },
  { label: '+100 👑', points: 100, color: '#F5B041' },
  { label: '+20', points: 20, color: '#149191' },
  { label: '+30', points: 30, color: '#7B3FA0' },
  { label: '+5', points: 5, color: '#3E6B89' }
];

export function launchConfetti() {
  const existing = document.querySelector('.confetti-canvas');
  if (existing) existing.remove();

  const canvas = document.createElement('canvas');
  canvas.className = 'confetti-canvas';
  canvas.width = window.innerWidth;
  canvas.height = window.innerHeight;
  document.body.appendChild(canvas);

  const ctx = canvas.getContext('2d');
  const palette = ['#0D6E6E', '#D98A16', '#F5B041', '#198754', '#B84A39', '#4CD6CB'];
  const pieces = Array.from({ length: 75 }, () => ({
    x: Math.random() * canvas.width,
    y: -20 - Math.random() * 240,
    w: 7 + Math.random() * 7,
    h: 5 + Math.random() * 6,
    vy: 2.8 + Math.random() * 3.8,
    vx: (Math.random() - 0.5) * 2.5,
    angle: Math.random() * Math.PI * 2,
    spin: (Math.random() - 0.5) * 0.18,
    color: palette[Math.floor(Math.random() * palette.length)]
  }));

  let frame = 0;
  function tick() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    let active = false;
    for (const p of pieces) {
      p.x += p.vx;
      p.y += p.vy;
      p.angle += p.spin;
      if (p.y < canvas.height + 30) active = true;
      ctx.save();
      ctx.translate(p.x, p.y);
      ctx.rotate(p.angle);
      ctx.fillStyle = p.color;
      ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
      ctx.restore();
    }
    frame += 1;
    if (active && frame < 190) {
      requestAnimationFrame(tick);
    } else {
      canvas.remove();
    }
  }
  requestAnimationFrame(tick);
}

function createModalShell(titleText, onClose, allowBackdropClose = true) {
  const backdrop = document.createElement('div');
  backdrop.className = 'modal-backdrop';
  backdrop.setAttribute('role', 'dialog');
  backdrop.setAttribute('aria-modal', 'true');

  const card = document.createElement('div');
  card.className = 'modal-card';

  const header = document.createElement('div');
  header.className = 'section-header';

  const title = document.createElement('h3');
  title.className = 'section-title';
  title.textContent = titleText;

  const closeBtn = document.createElement('button');
  closeBtn.type = 'button';
  closeBtn.className = 'icon-btn small-icon-btn';
  closeBtn.setAttribute('aria-label', 'إغلاق');
  closeBtn.textContent = '✕';
  closeBtn.addEventListener('click', () => onClose());

  header.append(title, closeBtn);
  card.appendChild(header);
  backdrop.appendChild(card);

  if (allowBackdropClose) {
    backdrop.addEventListener('click', (e) => {
      if (e.target === backdrop) onClose();
    });
  }

  return { backdrop, card, closeBtn };
}

export function openLuckyWheelModal({ canSpinToday, onRewardWon }) {
  let isSpinning = false;
  let wonPoints = null;
  let currentRotation = 0;

  const { backdrop, card, closeBtn } = createModalShell(
    '🎡 عجلة الحظ الخليجية اليومية',
    () => {
      if (!isSpinning) backdrop.remove();
    },
    false
  );

  backdrop.addEventListener('click', (e) => {
    if (e.target === backdrop && !isSpinning) backdrop.remove();
  });

  const wheelBox = document.createElement('div');
  wheelBox.className = 'wheel-box';
  const pointer = document.createElement('div');
  pointer.className = 'wheel-pointer';
  const canvas = document.createElement('canvas');
  canvas.width = 236;
  canvas.height = 236;
  wheelBox.append(pointer, canvas);

  const statusArea = document.createElement('div');
  statusArea.style.textAlign = 'center';

  const actions = document.createElement('div');
  actions.style.display = 'flex';
  actions.style.gap = '10px';
  actions.style.justifyContent = 'flex-end';

  function drawWheel(deg) {
    const ctx = canvas.getContext('2d');
    const w = canvas.width;
    const h = canvas.height;
    const cx = w / 2;
    const cy = h / 2;
    const radius = w / 2 - 4;
    const sweep = (Math.PI * 2) / WHEEL_SLICES.length;
    ctx.clearRect(0, 0, w, h);

    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate((deg * Math.PI) / 180);

    WHEEL_SLICES.forEach((slice, idx) => {
      const start = idx * sweep - Math.PI / 2;
      const end = start + sweep;
      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.arc(0, 0, radius, start, end);
      ctx.closePath();
      ctx.fillStyle = slice.color;
      ctx.fill();

      const mid = start + sweep / 2;
      ctx.save();
      ctx.translate(Math.cos(mid) * radius * 0.62, Math.sin(mid) * radius * 0.62);
      ctx.fillStyle = '#FFFFFF';
      ctx.font = 'bold 13px Cairo, sans-serif';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillText(slice.label, 0, 0);
      ctx.restore();
    });

    ctx.restore();

    ctx.beginPath();
    ctx.arc(cx, cy, 18, 0, Math.PI * 2);
    ctx.fillStyle = '#FFFFFF';
    ctx.fill();

    ctx.beginPath();
    ctx.arc(cx, cy, 12, 0, Math.PI * 2);
    ctx.fillStyle = '#0D6E6E';
    ctx.fill();
  }

  function refreshFooter() {
    statusArea.innerHTML = '';
    actions.innerHTML = '';

    if (wonPoints !== null) {
      const box = document.createElement('div');
      box.className = 'card card-secondary-container card-padded';
      box.textContent = `🎉 مبروك! ربحت +${wonPoints} نقطة إضافية!`;
      statusArea.appendChild(box);
    } else if (!canSpinToday) {
      const p = document.createElement('p');
      p.className = 'muted-text';
      p.textContent = 'لقد استخدمت دورتك المجانية اليوم! عد غداً لدورة جديدة ☀️';
      statusArea.appendChild(p);
    } else {
      const p = document.createElement('p');
      p.className = 'muted-text';
      p.textContent = 'لديك لفة مجانية واحدة اليوم للحصول على نقاط إضافية!';
      statusArea.appendChild(p);

      const spinBtn = document.createElement('button');
      spinBtn.type = 'button';
      spinBtn.className = 'btn btn-primary';
      spinBtn.textContent = isSpinning ? 'تدور العجلة...' : 'أدر العجلة الآن! 🎡';
      spinBtn.disabled = isSpinning;
      spinBtn.addEventListener('click', () => {
        if (isSpinning) return;
        isSpinning = true;
        closeBtn.disabled = true;
        refreshFooter();

        const chosenIdx = Math.floor(Math.random() * WHEEL_SLICES.length);
        const sliceDeg = 360 / WHEEL_SLICES.length;
        const targetOffset = 360 - (chosenIdx * sliceDeg + sliceDeg / 2);
        const startRot = currentRotation;
        const targetRot = startRot + 360 * 5 + targetOffset - (startRot % 360);
        const duration = 3200;
        const startTime = performance.now();

        function animate(now) {
          const t = Math.min(1, (now - startTime) / duration);
          const eased = 1 - Math.pow(1 - t, 3);
          currentRotation = startRot + (targetRot - startRot) * eased;
          drawWheel(currentRotation);
          if (t < 1) {
            requestAnimationFrame(animate);
          } else {
            isSpinning = false;
            closeBtn.disabled = false;
            wonPoints = WHEEL_SLICES[chosenIdx].points;
            onRewardWon(wonPoints);
            refreshFooter();
          }
        }
        requestAnimationFrame(animate);
      });
      actions.appendChild(spinBtn);
    }

    const dismiss = document.createElement('button');
    dismiss.type = 'button';
    dismiss.className = 'btn btn-text';
    dismiss.textContent = 'إغلاق';
    dismiss.disabled = isSpinning;
    dismiss.addEventListener('click', () => {
      if (!isSpinning) backdrop.remove();
    });
    actions.appendChild(dismiss);
  }

  drawWheel(0);
  refreshFooter();
  card.append(wheelBox, statusArea, actions);
  document.body.appendChild(backdrop);
}

export function openDailyPhraseAndBoxModal({
  dailyPhrase,
  country,
  canOpenSurpriseBox,
  onOpenSurpriseBox
}) {
  let boxReward = null;
  const { backdrop, card } = createModalShell('☀️ عبارة اليوم وصندوق المفاجأة', () =>
    backdrop.remove()
  );

  const phraseCard = document.createElement('div');
  phraseCard.className = 'card card-primary-container card-padded';
  phraseCard.style.display = 'flex';
  phraseCard.style.flexDirection = 'column';
  phraseCard.style.gap = '6px';
  phraseCard.innerHTML = `
    <strong>${country.flagEmoji} عبارة اليوم: «${dailyPhrase.phrase}»</strong>
    <span><strong>المعنى:</strong> ${dailyPhrase.correctMeaning}</span>
    <span>💬 مثال: «${dailyPhrase.exampleSentence}»</span>
    <span>${dailyPhrase.funExplanation}</span>
  `;

  const boxCard = document.createElement('div');
  boxCard.className = 'card card-secondary-container card-padded';
  boxCard.style.textAlign = 'center';
  boxCard.style.display = 'flex';
  boxCard.style.flexDirection = 'column';
  boxCard.style.alignItems = 'center';
  boxCard.style.gap = '8px';

  function renderBox() {
    boxCard.innerHTML = '';
    const icon = document.createElement('div');
    icon.style.fontSize = '2.4rem';
    icon.textContent = boxReward !== null || !canOpenSurpriseBox ? '🎊' : '🎁';

    const title = document.createElement('strong');
    title.textContent = 'صندوق المفاجأة اليومي';

    boxCard.append(icon, title);

    if (boxReward !== null) {
      const msg = document.createElement('strong');
      msg.style.color = 'var(--correct)';
      msg.textContent = `🎉 حصلت على +${boxReward} نقطة إضافية!`;
      boxCard.appendChild(msg);
    } else if (!canOpenSurpriseBox) {
      const msg = document.createElement('p');
      msg.className = 'muted-text';
      msg.textContent = 'تم فتح صندوق اليوم مسبقاً، ننتظرك غداً بمفاجأة جديدة!';
      boxCard.appendChild(msg);
    } else {
      const openBtn = document.createElement('button');
      openBtn.type = 'button';
      openBtn.className = 'btn btn-secondary';
      openBtn.textContent = 'افتح الصندوق الآن 🎁';
      openBtn.addEventListener('click', () => {
        const reward = onOpenSurpriseBox();
        if (reward !== null) {
          boxReward = reward;
          renderBox();
        }
      });
      boxCard.appendChild(openBtn);
    }
  }

  renderBox();

  const okBtn = document.createElement('button');
  okBtn.type = 'button';
  okBtn.className = 'btn btn-primary';
  okBtn.textContent = 'تم';
  okBtn.addEventListener('click', () => backdrop.remove());

  card.append(phraseCard, boxCard, okBtn);
  document.body.appendChild(backdrop);
}

export function openHowToPlayModal() {
  const { backdrop, card } = createModalShell('📖 كيفية اللعب', () => backdrop.remove());
  const lines = [
    '1. اختر تحدياً عشوائياً، أو دولة خليجية محددة، أو تحدياً خاصاً (السرعة، بدون أخطاء، 10/20 سؤالاً، أو منافسة شخصين).',
    '2. تخمن معنى العبارة الخليجية من بين 4 خيارات. بعد الإجابة تظهر الدولة، الشرح الممتع، والمثال!',
    '3. نظام النقاط: +10 للإجابة الصحيحة، +مكافأة السلسلة المتتالية، +5 للسرعة (أقل من 5 ثوانٍ)، و+30 لجولة بلا أخطاء!',
    '4. افتح المستويات الخمسة، اجمع الشارات النادرة والسرية، وجرّب عجلة الحظ وصندوق المفاجأة يومياً!'
  ];
  for (const text of lines) {
    const p = document.createElement('p');
    p.className = 'muted-text';
    p.textContent = text;
    card.appendChild(p);
  }
  const btn = document.createElement('button');
  btn.type = 'button';
  btn.className = 'btn btn-primary';
  btn.textContent = 'فهمت، يلا نبدأ!';
  btn.addEventListener('click', () => backdrop.remove());
  card.appendChild(btn);
  document.body.appendChild(backdrop);
}

export function openTwoPlayerSetupModal(onStart) {
  const { backdrop, card } = createModalShell('⚔️ تحدي شخصين على نفس الجهاز', () =>
    backdrop.remove()
  );

  const info = document.createElement('p');
  info.className = 'muted-text';
  info.textContent = 'سؤال للّاعب الأول ثم تمرير الجهاز للّاعب الثاني في جولة من 10 عبارات خليجية!';

  const p1Input = document.createElement('input');
  p1Input.type = 'text';
  p1Input.className = 'search-input';
  p1Input.value = 'اللاعب الأول';
  p1Input.placeholder = 'اسم اللاعب الأول';
  p1Input.setAttribute('aria-label', 'اسم اللاعب الأول');

  const p2Input = document.createElement('input');
  p2Input.type = 'text';
  p2Input.className = 'search-input';
  p2Input.value = 'اللاعب الثاني';
  p2Input.placeholder = 'اسم اللاعب الثاني';
  p2Input.setAttribute('aria-label', 'اسم اللاعب الثاني');

  const row = document.createElement('div');
  row.style.display = 'flex';
  row.style.gap = '10px';
  row.style.justifyContent = 'flex-end';

  const cancelBtn = document.createElement('button');
  cancelBtn.type = 'button';
  cancelBtn.className = 'btn btn-outline';
  cancelBtn.textContent = 'إلغاء';
  cancelBtn.addEventListener('click', () => backdrop.remove());

  const startBtn = document.createElement('button');
  startBtn.type = 'button';
  startBtn.className = 'btn btn-primary';
  startBtn.textContent = 'ابدأ المنافسة! ⚔️';
  startBtn.addEventListener('click', () => {
    backdrop.remove();
    onStart(p1Input.value.trim() || 'اللاعب الأول', p2Input.value.trim() || 'اللاعب الثاني');
  });

  row.append(cancelBtn, startBtn);
  card.append(info, p1Input, p2Input, row);
  document.body.appendChild(backdrop);
}

export function openIosInstallGuideModal() {
  const { backdrop, card } = createModalShell('📲 تثبيت التطبيق على جهازك', () =>
    backdrop.remove()
  );
  const steps = [
    '• على أجهزة الآيفون والآيباد (Safari): اضغط على زر المشاركة (Share) أسفل الشاشة ثم اختر «إضافة إلى الشاشة الرئيسية» (Add to Home Screen).',
    '• على أجهزة Android أو Chrome: اضغط على قائمة المتصفح (⋮) ثم اختر «تثبيت التطبيق» أو «إضافة إلى الشاشة الرئيسية».'
  ];
  for (const s of steps) {
    const p = document.createElement('p');
    p.className = 'muted-text';
    p.textContent = s;
    card.appendChild(p);
  }
  const okBtn = document.createElement('button');
  okBtn.type = 'button';
  okBtn.className = 'btn btn-primary';
  okBtn.textContent = 'تم';
  okBtn.addEventListener('click', () => backdrop.remove());
  card.appendChild(okBtn);
  document.body.appendChild(backdrop);
}
