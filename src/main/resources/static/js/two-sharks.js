// Every 2 Sharks page renders itself from its own endpoint, so editing
// data/two-sharks.json is enough to change the marketing copy, the support
// answers or the privacy policy.

function esc(str) {
  const div = document.createElement('div');
  div.textContent = str == null ? '' : str;
  return div.innerHTML;
}

// The policy and FAQ text carries a little Markdown: **bold**, *italic* and
// [label](https://example.com) links. Everything is escaped first, so only these
// three shapes ever become HTML, and a link has to be http(s) to survive.
function inline(str) {
  return esc(str)
    .replace(/\[([^\]]+)\]\((https?:\/\/[^\s)"'<>]+)\)/g,
      (m, label, href) => `<a href="${href}" target="_blank" rel="noopener noreferrer">${label}</a>`)
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/\*([^*]+)\*/g, '<em>$1</em>');
}

// Turns a section's lines into paragraphs, with runs of "- " lines collected
// into a single list.
function bodyHtml(lines) {
  let html = '';
  let bullets = [];
  const flush = () => {
    if (bullets.length) {
      html += `<ul class="glimmora-policy-list">${bullets.join('')}</ul>`;
      bullets = [];
    }
  };
  for (const line of lines) {
    if (line.startsWith('- ')) {
      bullets.push(`<li>${inline(line.slice(2))}</li>`);
    } else {
      flush();
      html += `<p>${inline(line)}</p>`;
    }
  }
  flush();
  return html;
}

async function getJson(url) {
  const res = await fetch(url);
  if (!res.ok) throw new Error('Request failed with ' + res.status);
  return res.json();
}

function fail(el, what) {
  el.innerHTML = `<p class="glimmora-empty">Couldn't load ${what} right now.</p>`;
}

/* ---------------- product page ---------------- */

function heroHtml(g) {
  const a = g.availability;
  const cta = a.appStoreUrl
    ? `<a class="btn btn-primary glimmora-cta" href="${esc(a.appStoreUrl)}">Download on the App Store</a>`
    : `<span class="glimmora-cta-soon">${esc(a.status)}</span>`;

  return `
    <section class="glimmora-hero">
      <div class="container">
        <img class="sharks-icon" src="/img/two-sharks/icon.webp" width="160" height="160"
             alt="2 Sharks app icon: a blue shark and a coral shark side by side, each about to catch a fish" loading="eager">
        <h1 class="glimmora-title">${esc(g.fullName)}</h1>
        <p class="glimmora-tagline">${esc(g.tagline)}</p>
        <p class="glimmora-promo">${esc(g.promo)}</p>
        <div class="glimmora-actions">${cta}</div>
        <ul class="glimmora-facts">
          <li>${esc(a.platforms)}</li>
          <li>${esc(a.price)}</li>
          <li>${esc(a.ageRating)}</li>
          <li>${esc(a.category)}</li>
          <li>${esc(a.requires)}</li>
        </ul>
      </div>
    </section>`;
}

function shotsHtml(g) {
  const shots = g.screenshots.map(s => `
    <figure class="glimmora-shot">
      <img src="${esc(s.src)}" alt="${esc(s.alt)}" loading="lazy">
      <figcaption>${esc(s.caption)}</figcaption>
    </figure>`).join('');

  return `
    <section class="glimmora-shots">
      <div class="container">
        <h2>${esc(g.intro)}</h2>
        ${g.description.map(p => `<p class="glimmora-lede">${esc(p)}</p>`).join('')}
        ${g.screenshots.length ? `<div class="glimmora-shot-row">${shots}</div>` : ''}
      </div>
    </section>`;
}

function featuresHtml(g) {
  const cards = g.features.map(f => `
    <div class="glimmora-feature">
      <div class="glimmora-feature-icon" aria-hidden="true">${esc(f.icon)}</div>
      <h3>${esc(f.title)}</h3>
      <p>${esc(f.body)}</p>
    </div>`).join('');

  return `
    <section class="glimmora-features">
      <div class="container">
        <h2>What makes it 2 Sharks</h2>
        <div class="glimmora-feature-grid">${cards}</div>
      </div>
    </section>`;
}

function scoringHtml(g) {
  const rows = g.scoring.map(r => `
    <tr><td>${esc(r.event)}</td><td>${esc(r.points)}</td></tr>`).join('');

  return `
    <section class="glimmora-scoring">
      <div class="container container-narrow">
        <h2>How a dive works</h2>
        <table class="glimmora-table">
          <thead><tr><th>What happens</th><th>Result</th></tr></thead>
          <tbody>${rows}</tbody>
        </table>
      </div>
    </section>`;
}


function oceanHtml(g) {
  const zones = g.biomes.map((b, i) => `
    <li class="sharks-zone sharks-zone-${i}">
      <span class="sharks-zone-name">${esc(b.name)}</span>
      <span class="sharks-zone-score">${b.score === 0 ? 'Start' : esc(b.score) + '+ points'}</span>
    </li>`).join('');
  const days = g.dailyGifts.map((p, i) => `
    <li${i === g.dailyGifts.length - 1 ? ' class="sharks-gift-big"' : ''}>
      <span>Day ${i + 1}</span><b>${esc(p)}</b>
    </li>`).join('');
  return `
    <section class="sharks-ocean">
      <div class="container">
        <h2>Dive deeper</h2>
        <p class="glimmora-lede">Every dive starts at the reef. Score higher in one dive and the ocean changes around you.</p>
        <ol class="sharks-zones">${zones}</ol>
        <h2 class="sharks-gifts-title">Come back every day</h2>
        <p class="glimmora-lede">A pearl gift waits each day you play. Keep the streak going for the big one on day seven.</p>
        <ol class="sharks-gifts">${days}</ol>
      </div>
    </section>`;
}

function wardrobeHtml(g) {
  const cards = g.sharks.map(s => `
    <li class="sharks-skin">
      <span class="sharks-skin-name">${esc(s.name)}</span>
      <span class="sharks-skin-look">${esc(s.look)}</span>
      <span class="sharks-skin-price">${s.price === 0 ? 'Free' : esc(s.price.toLocaleString('en-US')) + ' pearls'}</span>
    </li>`).join('');
  return `
    <section class="sharks-wardrobe">
      <div class="container">
        <h2>Ten sharks to unlock</h2>
        <p class="glimmora-lede">Earn pearls by playing and spend them in the wardrobe. Pearls can't be bought.</p>
        <ul class="sharks-skins">${cards}</ul>
        <p class="sharks-langs">Available in ${esc(g.languages.length)} languages: ${esc(g.languages.join(', '))}.</p>
      </div>
    </section>`;
}

function footerLinksHtml() {
  return `
    <section class="glimmora-links">
      <div class="container">
        <a href="/two-sharks/support">Support &amp; FAQ</a>
        <a href="/two-sharks/privacy">Privacy Policy</a>
      </div>
    </section>`;
}

async function initProductPage() {
  const root = document.getElementById('sharks-root');
  if (!root) return;

  let g;
  try {
    g = await getJson('/api/two-sharks');
  } catch (e) {
    fail(root, 'the page');
    return;
  }

  document.title = `${g.fullName} — Shariq Tech`;
  root.innerHTML = heroHtml(g) + shotsHtml(g) + featuresHtml(g) + scoringHtml(g) + oceanHtml(g) + wardrobeHtml(g) + footerLinksHtml();
}

/* ---------------- support page ---------------- */

async function initSupportPage() {
  const root = document.getElementById('support-root');
  if (!root) return;

  let s;
  try {
    s = await getJson('/api/two-sharks/support');
  } catch (e) {
    fail(root, 'support');
    return;
  }

  document.getElementById('support-intro').textContent = s.intro;
  const contact = document.getElementById('support-contact');
  contact.textContent = s.contactLabel;
  contact.href = s.contactUrl;

  root.innerHTML = `<div class="glimmora-faq">` + s.faq.map(item => `
    <details class="glimmora-faq-item">
      <summary>${esc(item.question)}</summary>
      <p>${inline(item.answer)}</p>
    </details>`).join('') + `</div>`;
}

/* ---------------- privacy page ---------------- */

async function initPrivacyPage() {
  const root = document.getElementById('privacy-root');
  if (!root) return;

  let p;
  try {
    p = await getJson('/api/two-sharks/privacy');
  } catch (e) {
    fail(root, 'the privacy policy');
    return;
  }

  document.getElementById('privacy-summary').textContent = p.summary;
  document.getElementById('privacy-updated').textContent = 'Last updated: ' + p.lastUpdated;

  root.innerHTML = p.sections.map(section => `
    <section class="glimmora-policy">
      <h2>${esc(section.heading)}</h2>
      ${bodyHtml(section.body)}
    </section>`).join('');
}

document.addEventListener('DOMContentLoaded', () => {
  initProductPage();
  initSupportPage();
  initPrivacyPage();
});
