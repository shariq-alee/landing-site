// Article covers: a custom line icon per topic, drawn in the site's own style
// (1.5px strokes on a 24px grid) instead of platform emoji, which look
// different on every device. Icons are matched from the tags, then the title.
const COVER_ICONS = {
  api: '<path d="M8 7 3.5 12 8 17M16 7l4.5 5-4.5 5"/><path d="m13.5 5-3 14"/>',
  observability: '<path d="M3 4v16h18"/><path d="m6.5 14 3.5-4 3 2.5 5-6"/><circle cx="18" cy="6.5" r="1.2"/>',
  kubernetes: '<path d="m12 3 7.8 4.5v9L12 21l-7.8-4.5v-9z"/><circle cx="12" cy="12" r="2.4"/><path d="M12 3v6.6M19.8 16.5l-5.7-3.3M4.2 16.5l5.7-3.3"/>',
  container: '<path d="m12 3 8 4.5-8 4.5-8-4.5z"/><path d="M4 7.5v9l8 4.5 8-4.5v-9M12 12v9"/>',
  database: '<ellipse cx="12" cy="5.5" rx="7.5" ry="2.8"/><path d="M4.5 5.5v13c0 1.5 3.4 2.8 7.5 2.8s7.5-1.3 7.5-2.8v-13"/><path d="M4.5 12c0 1.5 3.4 2.8 7.5 2.8s7.5-1.3 7.5-2.8"/>',
  messaging: '<rect x="3" y="5" width="4" height="14" rx="1"/><rect x="17" y="5" width="4" height="14" rx="1"/><path d="M7 9h8m-2-2 2 2-2 2M17 15H9m2-2-2 2 2 2"/>',
  cloud: '<path d="M7 18.5a4.5 4.5 0 0 1-.6-9 6 6 0 0 1 11.4 1.6A3.8 3.8 0 0 1 17.5 18.5z"/><path d="M12 11v5m-2.5-2.5L12 16l2.5-2.5"/>',
  java: '<path d="M5 10h11v4.5a5 5 0 0 1-5 5h-1a5 5 0 0 1-5-5z"/><path d="M16 11.5h1.5a2.5 2.5 0 0 1 0 5H16M4 21h14"/><path d="M9 3.5c-1 1.2 1 2 0 3.5M12.5 3.5c-1 1.2 1 2 0 3.5"/>',
  ai: '<path d="M12 3c.6 3.6 2.4 5.4 6 6-3.6.6-5.4 2.4-6 6-.6-3.6-2.4-5.4-6-6 3.6-.6 5.4-2.4 6-6z"/><path d="M18.5 14.5c.3 1.8 1.2 2.7 3 3-1.8.3-2.7 1.2-3 3-.3-1.8-1.2-2.7-3-3 1.8-.3 2.7-1.2 3-3z"/>',
  package: '<path d="m12 3 8 4v10l-8 4-8-4V7z"/><path d="m4 7 8 4 8-4M12 11v10M8 5l8 4"/>',
  security: '<path d="M12 3 4.5 6v5.5c0 4.5 3.2 8 7.5 9.5 4.3-1.5 7.5-5 7.5-9.5V6z"/><path d="m9 12 2.2 2.2L15.5 10"/>',
  article: '<rect x="5" y="3" width="14" height="18" rx="2"/><path d="M8.5 8h7M8.5 12h7M8.5 16h4"/>',
};

const ICON_RULES = [
  ['observability', /observab|monitor|metric|logging|tracing/],
  ['api', /\bapi\b|rest|graphql|endpoint/],
  ['kubernetes', /kubernetes|k8s|helm|eks/],
  ['container', /docker|container/],
  ['database', /database|postgres|sql|schema|query/],
  ['messaging', /messag|kafka|queue|event/],
  ['ai', /\bai\b|llm|machine learning|genai/],
  ['security', /security|vulnerab|auth/],
  ['package', /package|maven|gradle|npm|dependenc/],
  ['cloud', /aws|cloud|serverless/],
  ['java', /java|spring|jvm/],
];

// Each icon family gets its own hue, all from the site's blue-violet range.
const ICON_HUE = {
  api: 'blue', observability: 'cyan', kubernetes: 'indigo', container: 'cyan', database: 'violet',
  messaging: 'indigo', cloud: 'blue', java: 'violet', ai: 'violet', package: 'blue',
  security: 'cyan', article: 'blue',
};

function iconKeyFor(post) {
  const haystacks = [(post.tags || []).join(' ').toLowerCase(), (post.title || '').toLowerCase()];
  for (const text of haystacks) {
    for (const [key, re] of ICON_RULES) if (re.test(text)) return key;
  }
  return 'article';
}

function coverHtml(post, className) {
  const key = iconKeyFor(post);
  return `
    <div class="${className} cover cover-${ICON_HUE[key]}" aria-hidden="true">
      <span class="cover-ring"></span>
      <span class="cover-tile">
        <svg viewBox="0 0 24 24" class="cover-icon">${COVER_ICONS[key]}</svg>
      </span>
    </div>`;
}

function formatDate(dateStr) {
  const d = new Date(dateStr + 'T00:00:00');
  return d.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
}

async function fetchPosts(tag) {
  const url = tag ? `/api/blogs?tag=${encodeURIComponent(tag)}` : '/api/blogs';
  const res = await fetch(url);
  if (!res.ok) throw new Error('Failed to load posts');
  return res.json();
}

async function fetchPost(slug) {
  const res = await fetch(`/api/blogs/${encodeURIComponent(slug)}`);
  if (!res.ok) return null;
  return res.json();
}

function tagPillsHtml(tags) {
  return tags.map(t => `<span class="tag-pill">${escapeHtml(t)}</span>`).join('');
}

function escapeHtml(str) {
  const div = document.createElement('div');
  div.textContent = str;
  return div.innerHTML;
}

function blogCard(post) {
  const card = document.createElement('a');
  card.className = 'blog-card';
  card.href = `/post.html?slug=${encodeURIComponent(post.slug)}`;

  card.innerHTML = `
    ${coverHtml(post, 'blog-card-cover')}
    <div class="blog-card-body">
      <div class="blog-card-tags">${tagPillsHtml(post.tags)}</div>
      <h3>${escapeHtml(post.title)}</h3>
      <p class="blog-card-excerpt">${escapeHtml(post.excerpt)}</p>
      <div class="blog-card-meta">
        <span class="avatar">${escapeHtml(post.authorInitials || '?')}</span>
        <span class="blog-card-meta-text">
          ${escapeHtml(post.author)} &middot; ${formatDate(post.publishedAt)} &middot; ${post.readTimeMinutes} min read
        </span>
      </div>
    </div>
  `;
  return card;
}

function renderGrid(container, posts, emptyMessage) {
  container.innerHTML = '';
  if (!posts.length) {
    container.innerHTML = `<p class="blog-empty">${emptyMessage}</p>`;
    return;
  }
  posts.forEach(post => container.appendChild(blogCard(post)));
}

async function initHomePreview() {
  const grid = document.getElementById('home-blog-grid');
  if (!grid) return;
  const limit = parseInt(grid.dataset.limit || '3', 10);
  try {
    const posts = await fetchPosts();
    renderGrid(grid, posts.slice(0, limit), 'New articles are on the way - check back soon.');
  } catch (e) {
    grid.innerHTML = '<p class="blog-empty">Couldn\'t load articles right now.</p>';
  }
}

async function initBlogPage() {
  const grid = document.getElementById('blog-grid');
  if (!grid) return;
  const tagFilter = document.getElementById('tag-filter');

  let allPosts = [];
  try {
    allPosts = await fetchPosts();
  } catch (e) {
    grid.innerHTML = '<p class="blog-empty">Couldn\'t load articles right now.</p>';
    return;
  }

  // A topic picked from the nav menu arrives as ?tag= and pre-filters the list.
  const requestedTag = new URLSearchParams(window.location.search).get('tag');
  const matchingTag = requestedTag
    ? [...new Set(allPosts.flatMap(p => p.tags))].find(t => t.toLowerCase() === requestedTag.toLowerCase())
    : null;

  showPosts(matchingTag);

  if (tagFilter && allPosts.length) {
    const tags = [...new Set(allPosts.flatMap(p => p.tags))].sort();
    const allBtn = document.createElement('button');
    allBtn.className = 'tag-filter-btn';
    allBtn.textContent = 'All';
    allBtn.addEventListener('click', () => {
      setActiveFilter(allBtn);
      showPosts(null);
    });
    tagFilter.appendChild(allBtn);

    tags.forEach(tag => {
      const btn = document.createElement('button');
      btn.className = 'tag-filter-btn';
      btn.textContent = tag;
      btn.addEventListener('click', () => {
        setActiveFilter(btn);
        showPosts(tag);
      });
      tagFilter.appendChild(btn);
      if (tag === matchingTag) setActiveFilter(btn);
    });

    if (!matchingTag) setActiveFilter(allBtn);
  }

  function showPosts(tag) {
    if (!tag) {
      renderGrid(grid, allPosts, 'New articles are on the way - check back soon.');
      return;
    }
    renderGrid(grid, allPosts.filter(p => p.tags.includes(tag)), `No articles tagged "${tag}" yet.`);
  }

  function setActiveFilter(activeBtn) {
    tagFilter.querySelectorAll('.tag-filter-btn').forEach(b => b.classList.remove('active'));
    activeBtn.classList.add('active');
  }
}


// Keeps the description and canonical URL in step with what the page shows,
// for search engines that render JavaScript.
function setPageMeta(description, canonicalUrl) {
  let desc = document.querySelector('meta[name="description"]');
  if (!desc) {
    desc = document.createElement('meta');
    desc.name = 'description';
    document.head.appendChild(desc);
  }
  desc.content = description;
  const canonical = document.getElementById('canonical');
  if (canonical) canonical.href = canonicalUrl;
}

function addArticleSchema(post) {
  const ld = document.createElement('script');
  ld.type = 'application/ld+json';
  ld.textContent = JSON.stringify({
    '@context': 'https://schema.org',
    '@type': 'BlogPosting',
    headline: post.title,
    description: post.excerpt,
    datePublished: post.publishedAt,
    keywords: post.tags.join(', '),
    author: { '@type': 'Person', name: post.author, url: 'https://shariq.tech/' },
    publisher: { '@type': 'Organization', name: 'Shariq Tech', url: 'https://shariq.tech/' },
    mainEntityOfPage: `https://shariq.tech/post.html?slug=${encodeURIComponent(post.slug)}`,
  });
  document.head.appendChild(ld);
}

async function initPostPage() {
  const container = document.getElementById('article-container');
  if (!container) return;

  const slug = new URLSearchParams(window.location.search).get('slug');
  if (!slug) {
    container.innerHTML = '<p class="blog-empty">No article specified.</p>';
    return;
  }

  const post = await fetchPost(slug);
  if (!post) {
    container.innerHTML = `
      <p class="blog-empty">This article couldn't be found.</p>
      <a href="/blog.html" class="link-arrow">&larr; Back to all articles</a>
    `;
    return;
  }

  document.title = `${post.title} | Shariq Tech`;
  setPageMeta(post.excerpt, `https://shariq.tech/post.html?slug=${encodeURIComponent(post.slug)}`);
  addArticleSchema(post);

  container.innerHTML = `
    <a href="/blog.html" class="link-arrow back-link">&larr; Back to all articles</a>
    ${coverHtml(post, 'article-cover')}
    <div class="article-tags">${tagPillsHtml(post.tags)}</div>
    <h1 class="article-title">${escapeHtml(post.title)}</h1>
    <div class="article-meta">
      <span class="avatar avatar-lg">${escapeHtml(post.authorInitials || '?')}</span>
      <div>
        <div class="article-meta-author">${escapeHtml(post.author)}</div>
        <div class="article-meta-sub">${formatDate(post.publishedAt)} &middot; ${post.readTimeMinutes} min read</div>
      </div>
    </div>
    <div class="article-body">${post.content}</div>
  `;
}

// Each topic in the menu bar has its own backend endpoint; the page just
// calls the one matching ?topic= and renders whatever it returns.
const TOPICS = [
  { slug: 'enterprise-ai', label: 'Enterprise AI' },
  { slug: 'aws', label: 'AWS' },
  { slug: 'java', label: 'Java' },
  { slug: 'kubernetes', label: 'Kubernetes' },
  { slug: 'docker', label: 'Docker' },
  { slug: 'databases', label: 'Databases' },
  { slug: 'messaging', label: 'Messaging' },
  { slug: 'package-management', label: 'Package Management' },
];

function markActiveTopic(slug) {
  document.querySelectorAll('.nav-links a').forEach(a => {
    if (a.getAttribute('href') === `/${slug}`) a.classList.add('active');
  });
}

// Topic pages are served at a readable path such as /aws, which the server
// forwards to this markup, so the slug comes from the URL path.
function slugFromPath() {
  return window.location.pathname.replace(/^\/+|\/+$/g, '').toLowerCase();
}

async function initTopicPage() {
  const grid = document.getElementById('topic-grid');
  if (!grid) return;

  const topic = TOPICS.find(t => t.slug === slugFromPath());
  const title = document.getElementById('topic-title');
  const count = document.getElementById('topic-count');

  if (!topic) {
    title.textContent = 'Unknown topic';
    grid.innerHTML = '<p class="blog-empty">Pick a topic from the menu above.</p>';
    return;
  }

  document.title = `${topic.label} articles | Shariq Tech`;
  setPageMeta(`Articles on ${topic.label} from Shariq Tech: practical notes on backend and cloud engineering.`,
    `https://shariq.tech/${topic.slug}`);
  title.textContent = topic.label;
  markActiveTopic(topic.slug);

  let posts = [];
  try {
    const res = await fetch(`/api/${topic.slug}`);
    if (!res.ok) throw new Error('Request failed with ' + res.status);
    posts = await res.json();
  } catch (e) {
    count.textContent = '';
    grid.innerHTML = '<p class="blog-empty">Couldn\'t load articles right now.</p>';
    return;
  }

  count.textContent = posts.length
    ? `${posts.length} article${posts.length === 1 ? '' : 's'}`
    : '';
  renderGrid(grid, posts, `No ${topic.label} articles yet - check back soon.`);
}

document.addEventListener('DOMContentLoaded', () => {
  initTopicPage();
  initHomePreview();
  initBlogPage();
  initPostPage();
});
