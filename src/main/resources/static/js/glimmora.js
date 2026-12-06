// Every Glimmora page renders itself from its own endpoint, so editing
// data/glimmora.json is enough to change the marketing copy, the support
// answers or the privacy policy.

function esc(str) {
  const div = document.createElement('div');
  div.textContent = str == null ? '' : str;
  return div.innerHTML;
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
        <img class="glimmora-banner" src="/img/glimmora/banner.webp"
             alt="Glimmora logo: four glowing gems under an aurora sky" loading="eager">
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
        <div class="glimmora-shot-row">${shots}</div>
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
        <h2>What makes it Glimmora</h2>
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
        <h2>How scoring works</h2>
        <div class="glimmora-table-wrap">
        <table class="glimmora-table">
          <thead><tr><th>Event</th><th>Points</th></tr></thead>
          <tbody>${rows}</tbody>
        </table>
        </div>
      </div>
    </section>`;
}

function footerLinksHtml() {
  return `
    <section class="glimmora-links">
      <div class="container">
        <a href="/glimmora/support">Support &amp; FAQ</a>
        <a href="/glimmora/privacy">Privacy Policy</a>
      </div>
    </section>`;
}

async function initProductPage() {
  const root = document.getElementById('glimmora-root');
  if (!root) return;

  let g;
  try {
    g = await getJson('/api/glimmora');
  } catch (e) {
    fail(root, 'the page');
    return;
  }

  document.title = `${g.fullName} — Shariq Tech`;
  root.innerHTML = heroHtml(g) + shotsHtml(g) + featuresHtml(g) + scoringHtml(g) + footerLinksHtml();
}

/* ---------------- support page ---------------- */

async function initSupportPage() {
  const root = document.getElementById('support-root');
  if (!root) return;

  let s;
  try {
    s = await getJson('/api/glimmora/support');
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
      <p>${esc(item.answer)}</p>
    </details>`).join('') + `</div>`;
}

/* ---------------- privacy page ---------------- */

async function initPrivacyPage() {
  const root = document.getElementById('privacy-root');
  if (!root) return;

  let p;
  try {
    p = await getJson('/api/glimmora/privacy');
  } catch (e) {
    fail(root, 'the privacy policy');
    return;
  }

  document.getElementById('privacy-summary').textContent = p.summary;
  document.getElementById('privacy-updated').textContent = 'Last updated: ' + p.lastUpdated;

  root.innerHTML = p.sections.map(section => `
    <section class="glimmora-policy">
      <h2>${esc(section.heading)}</h2>
      ${section.body.map(line => `<p>${esc(line)}</p>`).join('')}
    </section>`).join('');
}

document.addEventListener('DOMContentLoaded', () => {
  initProductPage();
  initSupportPage();
  initPrivacyPage();
});
