// The gaming grid renders itself from /api/gaming, so adding a tile is an
// edit to data/gaming.json rather than a change here.

function esc(str) {
  const div = document.createElement('div');
  div.textContent = str == null ? '' : str;
  return div.innerHTML;
}

// Only ever emit links we built ourselves or that point somewhere http(s),
// so a bad entry in the data file cannot inject a javascript: URL.
function safeUrl(url) {
  if (!url) return '';
  try {
    const u = new URL(url, window.location.origin);
    return (u.protocol === 'http:' || u.protocol === 'https:') ? u.href : '';
  } catch (e) {
    return '';
  }
}

function tileHtml(tile) {
  const video = safeUrl(tile.videoUrl);
  const caption = esc(tile.caption || '');
  const img = `<img src="${esc(tile.image)}" alt="${caption}" loading="lazy">`;

  const inner = `
    ${img}
    <span class="gaming-tile-play" aria-hidden="true">▶</span>
    ${caption ? `<span class="gaming-tile-caption">${caption}</span>` : ''}`;

  // A tile with no usable video link stays in the grid but is not a link.
  return video
    ? `<a class="gaming-tile" href="${esc(video)}" target="_blank" rel="noopener noreferrer">${inner}</a>`
    : `<div class="gaming-tile gaming-tile-plain">${inner}</div>`;
}

async function initGaming() {
  const root = document.getElementById('gaming-root');
  if (!root) return;

  let data;
  try {
    const res = await fetch('/api/gaming');
    if (!res.ok) throw new Error('Request failed with ' + res.status);
    data = await res.json();
  } catch (e) {
    root.innerHTML = '<p class="gaming-empty">Couldn\'t load the grid right now.</p>';
    return;
  }

  document.title = `${data.title} — Shariq Tech`;

  const ig = safeUrl(data.instagramUrl);
  const yt = safeUrl(data.youtubeUrl);
  const links = [
    ig ? `<a href="${esc(ig)}" target="_blank" rel="noopener noreferrer">Instagram</a>` : '',
    yt ? `<a href="${esc(yt)}" target="_blank" rel="noopener noreferrer">YouTube</a>` : '',
  ].filter(Boolean).join('');

  const grid = data.posts && data.posts.length
    ? `<div class="gaming-grid">${data.posts.map(tileHtml).join('')}</div>`
    : `<p class="gaming-empty">Clips are on the way — check back soon.</p>`;

  root.innerHTML = `
    <section class="gaming-header">
      <div class="container">
        <h1>${esc(data.title)}</h1>
        <p class="gaming-intro">${esc(data.intro)}</p>
        ${links ? `<div class="gaming-links">${links}</div>` : ''}
      </div>
    </section>
    <section class="gaming-body">
      <div class="container">${grid}</div>
    </section>`;
}

document.addEventListener('DOMContentLoaded', initGaming);
