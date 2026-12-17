let sharedAudioCtx = null;

function getAudioContext() {
  if (sharedAudioCtx) return sharedAudioCtx;
  const Ctx = window.AudioContext || window.webkitAudioContext;
  if (!Ctx) return null;
  sharedAudioCtx = new Ctx();
  return sharedAudioCtx;
}

function playNotes(notes, volume) {
  try {
    const ctx = getAudioContext();
    if (!ctx) return;
    if (ctx.state === 'suspended') {
      ctx.resume().catch(() => {});
    }

    let startOffset = ctx.currentTime + 0.01;
    for (const [freq, durationMs] of notes) {
      const dur = durationMs / 1000;
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(freq, startOffset);

      const fade = Math.min(dur * 0.2, 0.025);
      gain.gain.setValueAtTime(0.0001, startOffset);
      gain.gain.linearRampToValueAtTime(volume, startOffset + fade);
      gain.gain.setValueAtTime(volume, Math.max(startOffset + fade, startOffset + dur - fade));
      gain.gain.linearRampToValueAtTime(0.0001, startOffset + dur);

      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(startOffset);
      osc.stop(startOffset + dur + 0.01);

      startOffset += dur;
    }
  } catch {
    // Ignore audio errors if blocked
  }
}

export const soundPlayer = {
  playCorrect(enabled) {
    if (!enabled) return;
    playNotes(
      [
        [523.25, 90],
        [659.25, 120],
        [783.99, 160]
      ],
      0.16
    );
  },
  playWrong(enabled) {
    if (!enabled) return;
    playNotes(
      [
        [311.13, 130],
        [246.94, 200]
      ],
      0.14
    );
  },
  playCelebration(enabled) {
    if (!enabled) return;
    playNotes(
      [
        [523.25, 90],
        [659.25, 90],
        [783.99, 90],
        [1046.5, 260]
      ],
      0.18
    );
  }
};
