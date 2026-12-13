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

const COUNTRIES = [
  'Pakistan', 'United Arab Emirates', 'Saudi Arabia', 'United Kingdom', 'United States',
  '---',
  'Afghanistan', 'Albania', 'Algeria', 'Andorra', 'Angola', 'Antigua and Barbuda', 'Argentina',
  'Armenia', 'Australia', 'Austria', 'Azerbaijan', 'Bahamas', 'Bahrain', 'Bangladesh',
  'Barbados', 'Belarus', 'Belgium', 'Belize', 'Benin', 'Bhutan', 'Bolivia',
  'Bosnia and Herzegovina', 'Botswana', 'Brazil', 'Brunei', 'Bulgaria', 'Burkina Faso',
  'Burundi', 'Cabo Verde', 'Cambodia', 'Cameroon', 'Canada', 'Central African Republic', 'Chad',
  'Chile', 'China', 'Colombia', 'Comoros', 'Congo', 'Costa Rica', "Côte d'Ivoire", 'Croatia',
  'Cuba', 'Cyprus', 'Czechia', 'Democratic Republic of the Congo', 'Denmark', 'Djibouti',
  'Dominica', 'Dominican Republic', 'Ecuador', 'Egypt', 'El Salvador', 'Equatorial Guinea',
  'Eritrea', 'Estonia', 'Eswatini', 'Ethiopia', 'Fiji', 'Finland', 'France', 'Gabon', 'Gambia',
  'Georgia', 'Germany', 'Ghana', 'Greece', 'Grenada', 'Guatemala', 'Guinea', 'Guinea-Bissau',
  'Guyana', 'Haiti', 'Honduras', 'Hong Kong', 'Hungary', 'Iceland', 'India', 'Indonesia', 'Iran',
  'Iraq', 'Ireland', 'Italy', 'Jamaica', 'Japan', 'Jordan', 'Kazakhstan', 'Kenya',
  'Kiribati', 'Kosovo', 'Kuwait', 'Kyrgyzstan', 'Laos', 'Latvia', 'Lebanon', 'Lesotho', 'Liberia',
  'Libya', 'Liechtenstein', 'Lithuania', 'Luxembourg', 'Madagascar', 'Malawi', 'Malaysia',
  'Maldives', 'Mali', 'Malta', 'Marshall Islands', 'Mauritania', 'Mauritius', 'Mexico',
  'Micronesia', 'Moldova', 'Monaco', 'Mongolia', 'Montenegro', 'Morocco', 'Mozambique', 'Myanmar',
  'Namibia', 'Nauru', 'Nepal', 'Netherlands', 'New Zealand', 'Nicaragua', 'Niger', 'Nigeria',
  'North Korea', 'North Macedonia', 'Norway', 'Oman', 'Palau', 'Palestine', 'Panama',
  'Papua New Guinea', 'Paraguay', 'Peru', 'Philippines', 'Poland', 'Portugal', 'Qatar',
  'Romania', 'Russia', 'Rwanda', 'Saint Kitts and Nevis', 'Saint Lucia',
  'Saint Vincent and the Grenadines', 'Samoa', 'San Marino', 'São Tomé and Príncipe', 'Senegal',
  'Serbia', 'Seychelles', 'Sierra Leone', 'Singapore', 'Slovakia', 'Slovenia', 'Solomon Islands',
  'Somalia', 'South Africa', 'South Korea', 'South Sudan', 'Spain', 'Sri Lanka', 'Sudan',
  'Suriname', 'Sweden', 'Switzerland', 'Syria', 'Taiwan', 'Tajikistan', 'Tanzania', 'Thailand',
  'Timor-Leste', 'Togo', 'Tonga', 'Trinidad and Tobago', 'Tunisia', 'Türkiye', 'Turkmenistan',
  'Tuvalu', 'Uganda', 'Ukraine', 'Uruguay', 'Uzbekistan', 'Vanuatu', 'Vatican City', 'Venezuela',
  'Vietnam', 'Yemen', 'Zambia', 'Zimbabwe', 'Other',
];

const countrySelect = document.getElementById('country');
COUNTRIES.forEach((c) => {
  const opt = document.createElement('option');
  if (c === '---') {
    opt.disabled = true;
    opt.textContent = '──────────';
  } else {
    opt.value = c;
    opt.textContent = c;
  }
  countrySelect.appendChild(opt);
});

/* Attachment: show the chosen file, allow drag and drop, enforce the size limit */
const MAX_FILE_BYTES = 10 * 1024 * 1024;
const ALLOWED_EXT = ['pdf', 'doc', 'docx', 'ppt', 'pptx', 'xls', 'xlsx', 'txt', 'png', 'jpg', 'jpeg'];
const fileInput = document.getElementById('attachment');
const fileDrop = fileInput.closest('.file-drop');
const fileName = document.getElementById('file-name');

function fileProblem(file) {
  if (!file) return null;
  const ext = file.name.split('.').pop().toLowerCase();
  if (!ALLOWED_EXT.includes(ext)) return 'That file type isn\'t supported. Please attach a PDF, Office document, text file or image.';
  if (file.size > MAX_FILE_BYTES) return 'That file is over 10 MB. Please attach a smaller one, or mention a link in your message.';
  return null;
}

function showFile() {
  const file = fileInput.files[0];
  fileDrop.classList.toggle('has-file', Boolean(file));
  const size = file && (file.size < 1024 * 1024
    ? `${Math.max(1, Math.round(file.size / 1024))} KB`
    : `${(file.size / 1024 / 1024).toFixed(1)} MB`);
  fileName.textContent = file ? `${file.name} (${size})` : 'Choose a file';
}

fileInput.addEventListener('change', showFile);
['dragenter', 'dragover'].forEach(ev => fileDrop.addEventListener(ev, (e) => {
  e.preventDefault();
  fileDrop.classList.add('dragging');
}));
['dragleave', 'drop'].forEach(ev => fileDrop.addEventListener(ev, () => fileDrop.classList.remove('dragging')));
fileDrop.addEventListener('drop', (e) => {
  e.preventDefault();
  if (e.dataTransfer.files.length) {
    fileInput.files = e.dataTransfer.files;
    showFile();
  }
});

const FIELD_LABELS = {
  firstName: 'your first name',
  lastName: 'your last name',
  email: 'your work email',
  company: 'your company name',
  jobTitle: 'your job title',
  country: 'your country',
  message: 'a short message',
};

// Clear an old error as soon as the visitor starts fixing things.
form.addEventListener('input', () => {
  if (statusEl.classList.contains('error')) {
    statusEl.textContent = '';
    statusEl.className = 'form-status';
  }
});

function setError(text) {
  statusEl.textContent = text;
  statusEl.className = 'form-status error';
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();

  form.querySelectorAll('[aria-invalid]').forEach(el => el.removeAttribute('aria-invalid'));

  // Check the required fields here first, so the visitor gets one clear message.
  for (const [id, label] of Object.entries(FIELD_LABELS)) {
    const el = document.getElementById(id);
    if (!el.value.trim()) {
      el.setAttribute('aria-invalid', 'true');
      el.focus();
      setError(`Please add ${label}.`);
      return;
    }
  }
  const emailEl = document.getElementById('email');
  if (!emailEl.checkValidity()) {
    emailEl.setAttribute('aria-invalid', 'true');
    emailEl.focus();
    setError('That email address doesn\'t look right.');
    return;
  }
  const problem = fileProblem(fileInput.files[0]);
  if (problem) {
    setError(problem);
    return;
  }
  const consentEl = document.getElementById('privacyAccepted');
  if (!consentEl.checked) {
    consentEl.focus();
    setError('Please agree to the privacy policy so I can reply to you.');
    return;
  }

  const data = new FormData();
  Object.keys(FIELD_LABELS).forEach(id => data.append(id, document.getElementById(id).value.trim()));
  data.append('privacyAccepted', 'true');
  if (fileInput.files[0]) data.append('attachment', fileInput.files[0]);

  submitBtn.disabled = true;
  statusEl.textContent = 'Sending...';
  statusEl.className = 'form-status';

  try {
    const res = await fetch('/api/contact', { method: 'POST', body: data });
    const body = await res.json().catch(() => ({}));

    if (res.ok) {
      statusEl.textContent = body.message || 'Thanks! Message sent.';
      statusEl.className = 'form-status success';
      form.reset();
      showFile();
    } else {
      const errors = body.errors || {};
      const firstField = Object.keys(errors)[0];
      const el = firstField && document.getElementById(firstField);
      if (el) el.setAttribute('aria-invalid', 'true');
      setError(body.message || (firstField ? errors[firstField] : null)
        || 'Something went wrong. Please check your details and try again.');
    }
  } catch (err) {
    setError('Network error - please try again.');
  } finally {
    submitBtn.disabled = false;
  }
});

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

/* ---------- Scroll reveal: fade sections and cards up as they arrive ---------- */
const REVEAL_SELECTORS = [
  '.strip-label', '.section-head', '.section-heading-row', '.card', '.center-cta',
  '.apple-pay-intro > *', '.checkout-mock', '.apple-pay-note',
  '.about-visual', '.about-copy', '.principles-intro', '.faq-intro', '.faq-item',
  '.topic-index li', '.blog-card', '.contact-copy', '.contact-form', '.ribbons svg',
];

let revealNew = () => {};

if (!reduceMotion && 'IntersectionObserver' in window) {
  const revealObserver = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        entry.target.classList.add('in');
        revealObserver.unobserve(entry.target);
      }
    });
  }, { rootMargin: '0px 0px -8% 0px', threshold: 0.12 });

  const prepareReveal = (root) => {
    root.querySelectorAll(REVEAL_SELECTORS.join(',')).forEach((el) => {
      if (el.classList.contains('reveal') || el.closest('.hero')) return;
      // Siblings that arrive together come in one after another.
      const index = [...el.parentElement.children].filter(c => c.matches(REVEAL_SELECTORS.join(','))).indexOf(el);
      el.style.setProperty('--d', `${Math.min(index, 5) * 90}ms`);
      el.classList.add('reveal');
      revealObserver.observe(el);
    });
  };
  prepareReveal(document);

  revealNew = prepareReveal;
}

/* ---------- Touch screens: the item in the middle of the screen gets the hover look ---------- */
const touchOnly = window.matchMedia('(hover: none)').matches;
let focusObserver = null;

function watchFocus(root) {
  if (!focusObserver) return;
  root.querySelectorAll('.card, .blog-card, .topic-index a').forEach((el) => {
    if (el.dataset.focusWatched) return;
    el.dataset.focusWatched = '1';
    focusObserver.observe(el);
  });
}

if (touchOnly && 'IntersectionObserver' in window) {
  const topicIndex = document.querySelector('.topic-index');
  // A thin band across the middle of the screen: whatever crosses it is "hovered".
  // Of everything inside the band, only the one closest to the centre lights up.
  const inBand = new Set();
  focusObserver = new IntersectionObserver((entries) => {
    entries.forEach(entry => (entry.isIntersecting ? inBand.add(entry.target) : inBand.delete(entry.target)));
    const mid = window.innerHeight / 2;
    let closest = null;
    let best = Infinity;
    inBand.forEach((el) => {
      const r = el.getBoundingClientRect();
      const d = Math.abs(r.top + r.height / 2 - mid);
      if (d < best) { best = d; closest = el; }
    });
    document.querySelectorAll('.is-focus').forEach(el => el !== closest && el.classList.remove('is-focus'));
    if (closest) closest.classList.add('is-focus');
    if (topicIndex) topicIndex.classList.toggle('has-focus', !!topicIndex.querySelector('a.is-focus'));
  }, { rootMargin: '-40% 0px -40% 0px', threshold: [0, 0.25, 0.5, 0.75, 1] });
  watchFocus(document);
}

// Article cards are rendered after the page loads, so pick them up when they appear.
const blogGrid = document.getElementById('home-blog-grid');
if (blogGrid) {
  new MutationObserver(() => { revealNew(blogGrid); watchFocus(blogGrid); })
    .observe(blogGrid, { childList: true });
}
