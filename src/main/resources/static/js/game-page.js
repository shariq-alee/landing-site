// Shared renderer for the game product / support / privacy pages.
// Each page names its own API base in data-api on the root element, so the
// same code serves Glimmora, 2 Sharks and anything added later.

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
  el.innerHTML = `<p class="gamepage-empty">Couldn't load ${what} right now.</p>`;
}

/* ---------------- product page ---------------- */

function heroHtml(g) {
  const a = g.availability;
  const cta = a.appStoreUrl
    ? `<a class="btn btn-primary gamepage-cta" href="${esc(a.appStoreUrl)}">Download on the App Store</a>`
    : `<span class="gamepage-cta-soon">${esc(a.status)}</span>`;

  const hero = g.heroImage
    ? `<img class="gamepage-hero-img gamepage-hero-${esc(g.heroImageKind || 'banner')}"
            src="${esc(g.heroImage)}" alt="${esc(g.heroImageAlt || g.name)}" loading="eager">`
    : '';

  return `
    <section class="gamepage-hero">
      <div class="container">
        ${hero}
        <h1 class="gamepage-title">${esc(g.fullName)}</h1>
        <p class="gamepage-tagline">${esc(g.tagline)}</p>
        <p class="gamepage-promo">${esc(g.promo)}</p>
        <div class="gamepage-actions">${cta}</div>
        <ul class="gamepage-facts">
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
  const shots = (g.screenshots || []).map(s => `
    <figure class="gamepage-shot">
      <img src="${esc(s.src)}" alt="${esc(s.alt)}" loading="lazy">
      <figcaption>${esc(s.caption)}</figcaption>
    </figure>`).join('');

  return `
    <section class="gamepage-shots">
      <div class="container">
        <h2>${esc(g.intro)}</h2>
        ${g.description.map(p => `<p class="gamepage-lede">${esc(p)}</p>`).join('')}
        ${shots ? `<div class="gamepage-shot-row">${shots}</div>` : ''}
      </div>
    </section>`;
}

function featuresHtml(g) {
  const cards = g.features.map(f => `
    <div class="gamepage-feature">
      <div class="gamepage-feature-icon" aria-hidden="true">${esc(f.icon)}</div>
      <h3>${esc(f.title)}</h3>
      <p>${esc(f.body)}</p>
    </div>`).join('');

  return `
    <section class="gamepage-features">
      <div class="container">
        <h2>${esc(g.featuresTitle || 'Features')}</h2>
        <div class="gamepage-feature-grid">${cards}</div>
      </div>
    </section>`;
}

function tableHtml(g) {
  if (!g.table || !g.table.length) return '';
  const rows = g.table.map(r => `
    <tr><td>${esc(r.event)}</td><td>${esc(r.points)}</td></tr>`).join('');

  return `
    <section class="gamepage-scoring">
      <div class="container container-narrow">
        <h2>${esc(g.tableTitle)}</h2>
        <div class="gamepage-table-wrap">
        <table class="gamepage-table">
          <thead><tr><th>${esc(g.tableHeadings[0])}</th><th>${esc(g.tableHeadings[1])}</th></tr></thead>
          <tbody>${rows}</tbody>
        </table>
        </div>
      </div>
    </section>`;
}

function linksHtml(base) {
  return `
    <section class="gamepage-links">
      <div class="container">
        <a href="${esc(base)}/support">Support &amp; FAQ</a>
        <a href="${esc(base)}/privacy">Privacy Policy</a>
      </div>
    </section>`;
}

async function initProductPage() {
  const root = document.getElementById('game-root');
  if (!root) return;
  const api = root.dataset.api;

  let g;
  try {
    g = await getJson(api);
  } catch (e) {
    fail(root, 'the page');
    return;
  }

  document.title = `${g.fullName} — Shariq Tech`;
  root.innerHTML = heroHtml(g) + shotsHtml(g) + featuresHtml(g) + tableHtml(g) + linksHtml(root.dataset.base);
}

/* ---------------- support page ---------------- */

async function initSupportPage() {
  const root = document.getElementById('support-root');
  if (!root) return;

  let s;
  try {
    s = await getJson(root.dataset.api + '/support');
  } catch (e) {
    fail(root, 'support');
    return;
  }

  document.getElementById('support-intro').textContent = s.intro;
  const contact = document.getElementById('support-contact');
  contact.textContent = s.contactLabel;
  contact.href = s.contactUrl;

  root.innerHTML = `<div class="gamepage-faq">` + s.faq.map(item => `
    <details class="gamepage-faq-item">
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
    p = await getJson(root.dataset.api + '/privacy');
  } catch (e) {
    fail(root, 'the privacy policy');
    return;
  }

  document.getElementById('privacy-summary').textContent = p.summary;
  document.getElementById('privacy-updated').textContent = 'Last updated: ' + p.lastUpdated;

  root.innerHTML = p.sections.map(section => `
    <section class="gamepage-policy">
      <h2>${esc(section.heading)}</h2>
      ${section.body.map(line => `<p>${esc(line)}</p>`).join('')}
    </section>`).join('');
}

document.addEventListener('DOMContentLoaded', () => {
  initProductPage();
  initSupportPage();
  initPrivacyPage();
});
