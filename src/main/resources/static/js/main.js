document.getElementById('year').textContent = new Date().getFullYear();

const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

/* ---------- Contact form ---------- */
const form = document.getElementById('contact-form');
const statusEl = document.getElementById('form-status');
const submitBtn = document.getElementById('submit-btn');

// Buttons with data-prefill start the contact message for the visitor,
// unless they have already typed something.
document.querySelectorAll('[data-prefill]').forEach((link) => {
  link.addEventListener('click', () => {
    const messageEl = document.getElementById('message');
    if (messageEl && !messageEl.value.trim()) {
      messageEl.value = link.dataset.prefill;
      setTimeout(() => {
        messageEl.focus({ preventScroll: true });
        messageEl.setSelectionRange(messageEl.value.length, messageEl.value.length);
      }, 400);
    }
  });
});

form.addEventListener('submit', async (e) => {
  e.preventDefault();

  const payload = {
    name: document.getElementById('name').value.trim(),
    email: document.getElementById('email').value.trim(),
    message: document.getElementById('message').value.trim(),
  };

  submitBtn.disabled = true;
  statusEl.textContent = 'Sending...';
  statusEl.className = 'form-status';

  try {
    const res = await fetch('/api/contact', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });

    const data = await res.json();

    if (res.ok) {
      statusEl.textContent = data.message || 'Thanks! Message sent.';
      statusEl.className = 'form-status success';
      form.reset();
    } else {
      const firstError = data.errors ? Object.values(data.errors)[0] : null;
      statusEl.textContent = firstError || 'Something went wrong. Please check your input.';
      statusEl.className = 'form-status error';
    }
  } catch (err) {
    statusEl.textContent = 'Network error - please try again.';
    statusEl.className = 'form-status error';
  } finally {
    submitBtn.disabled = false;
  }
});

/* ---------- Article count in the hero stats ---------- */
(async () => {
  const el = document.getElementById('stat-articles');
  if (!el) return;
  try {
    const res = await fetch('/api/blogs');
    if (!res.ok) throw new Error();
    const posts = await res.json();
    el.textContent = posts.length;
  } catch (e) {
    el.parentElement.remove();
  }
})();

/* ---------- Statement: split into words that brighten on scroll ---------- */
const revealEl = document.querySelector('[data-reveal]');
let revealWords = [];
if (revealEl) {
  const words = revealEl.textContent.trim().split(/\s+/);
  revealEl.setAttribute('aria-label', words.join(' '));
  revealEl.innerHTML = words.map(w => `<span class="w" aria-hidden="true">${w}</span>`).join(' ');
  revealWords = [...revealEl.querySelectorAll('.w')];
  if (reduceMotion) revealWords.forEach(w => w.classList.add('on'));
}

function updateReveal() {
  if (!revealWords.length || reduceMotion) return;
  const rect = revealEl.getBoundingClientRect();
  const vh = window.innerHeight;
  // 0 when the paragraph's top reaches 85% of the viewport, 1 when its bottom reaches 45%.
  const start = vh * 0.85;
  const end = vh * 0.45;
  const progress = (start - rect.top) / (start - end + rect.height);
  const lit = Math.round(Math.min(Math.max(progress, 0), 1) * revealWords.length);
  revealWords.forEach((w, i) => w.classList.toggle('on', i < lit));
}

/* ---------- Principles: highlight the item nearest the viewport centre ---------- */
const principles = [...document.querySelectorAll('.principle')];
const principleIndex = document.getElementById('principle-index');

function updatePrinciples() {
  if (!principles.length) return;
  const mid = window.innerHeight / 2;
  let best = 0;
  let bestDist = Infinity;
  principles.forEach((p, i) => {
    const r = p.getBoundingClientRect();
    const d = Math.abs(r.top + r.height / 2 - mid);
    if (d < bestDist) { bestDist = d; best = i; }
  });
  principles.forEach((p, i) => p.classList.toggle('active', i === best));
  if (principleIndex) principleIndex.textContent = String(best + 1).padStart(2, '0');
}

let ticking = false;
function onScroll() {
  if (ticking) return;
  ticking = true;
  requestAnimationFrame(() => {
    updateReveal();
    updatePrinciples();
    ticking = false;
  });
}
window.addEventListener('scroll', onScroll, { passive: true });
window.addEventListener('resize', onScroll);
onScroll();

/* ---------- Hero: floating tiles drift with the pointer ---------- */
const hero = document.querySelector('.hero');
const tiles = [...document.querySelectorAll('.tile[data-depth]')];
if (hero && tiles.length && !reduceMotion && window.matchMedia('(pointer: fine)').matches) {
  hero.addEventListener('pointermove', (e) => {
    const r = hero.getBoundingClientRect();
    const x = (e.clientX - r.left) / r.width - 0.5;
    const y = (e.clientY - r.top) / r.height - 0.5;
    tiles.forEach(t => {
      const depth = parseFloat(t.dataset.depth);
      t.style.translate = `${(-x * 28 * depth).toFixed(1)}px ${(-y * 20 * depth).toFixed(1)}px`;
    });
  });
  hero.addEventListener('pointerleave', () => tiles.forEach(t => { t.style.translate = ''; }));
}

/* ---------- AI card: typed prompts ---------- */
const typingEl = document.getElementById('typing-text');
if (typingEl) {
  const prompts = [
    'refactor OrderService into domain modules',
    'write tests for the payment retry logic',
    'review this merge request for N+1 queries',
  ];
  if (reduceMotion) {
    typingEl.textContent = prompts[0];
  } else {
    let p = 0;
    let c = 0;
    let deleting = false;
    const tick = () => {
      const text = prompts[p];
      c += deleting ? -1 : 1;
      typingEl.textContent = text.slice(0, c);
      let delay = deleting ? 22 : 48;
      if (!deleting && c === text.length) { deleting = true; delay = 1800; }
      else if (deleting && c === 0) { deleting = false; p = (p + 1) % prompts.length; delay = 400; }
      setTimeout(tick, delay);
    };
    tick();
  }
}
