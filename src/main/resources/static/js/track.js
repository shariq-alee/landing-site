// First-party site analytics. Sends page views, link clicks and, when the
// visitor leaves, how long the page was visible and how far they scrolled.
// Everything goes to /api/track on this site; nothing goes to a third party.
//
// Visitors whose browser sends Do Not Track or Global Privacy Control are not
// tracked, and neither are automated browsers.
(function () {
  'use strict';

  var dnt = navigator.doNotTrack === '1' || window.doNotTrack === '1' || navigator.msDoNotTrack === '1';
  if (dnt || navigator.globalPrivacyControl === true || navigator.webdriver) return;

  var ENDPOINT = '/api/track';

  function newId() {
    if (window.crypto && crypto.randomUUID) return crypto.randomUUID();
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function (c) {
      var r = Math.random() * 16 | 0;
      return (c === 'x' ? r : (r & 0x3 | 0x8)).toString(16);
    });
  }

  function stored(storage, key) {
    try {
      var id = storage.getItem(key);
      if (id) return { id: id, created: false };
      id = newId();
      storage.setItem(key, id);
      return { id: id, created: true };
    } catch (e) {
      return { id: newId(), created: true }; // storage blocked: count the visit anyway
    }
  }

  var visitor = stored(localStorage, 'st_vid');
  var session = stored(sessionStorage, 'st_sid');

  function cut(s, n) {
    return s == null ? null : String(s).replace(/\s+/g, ' ').trim().slice(0, n) || null;
  }

  var params = new URLSearchParams(location.search);
  var base = {
    path: cut(location.pathname, 500) || '/',
    title: cut(document.title, 300),
    visitorId: visitor.id,
    sessionId: session.id,
    language: cut(navigator.language, 35),
    timezone: cut(Intl.DateTimeFormat().resolvedOptions().timeZone, 64),
    screenWidth: screen.width,
    screenHeight: screen.height
  };

  function send(type, extra) {
    var body = Object.assign({ type: type }, base, {
      viewportWidth: window.innerWidth,
      viewportHeight: window.innerHeight
    }, extra || {});
    var json = JSON.stringify(body);
    try {
      if (navigator.sendBeacon && navigator.sendBeacon(ENDPOINT, new Blob([json], { type: 'application/json' }))) return;
    } catch (e) { /* fall through to fetch */ }
    try {
      fetch(ENDPOINT, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: json, keepalive: true })
        .catch(function () {});
    } catch (e) { /* analytics must never break the page */ }
  }

  // ---- page view ----
  send('pageview', {
    referrer: cut(document.referrer, 1000),
    newVisitor: visitor.created,
    utmSource: cut(params.get('utm_source'), 200),
    utmMedium: cut(params.get('utm_medium'), 200),
    utmCampaign: cut(params.get('utm_campaign'), 200),
    utmTerm: cut(params.get('utm_term'), 200),
    utmContent: cut(params.get('utm_content'), 200)
  });

  // ---- clicks on links and buttons ----
  document.addEventListener('click', function (e) {
    var el = e.target.closest && e.target.closest('a[href], button, [data-track]');
    if (!el) return;
    var label = el.getAttribute('data-track') || el.getAttribute('aria-label') || el.textContent;
    var href = el.getAttribute('href');
    send('click', {
      linkUrl: href ? cut(el.href || href, 1000) : null,
      linkText: cut(label, 200) || cut(el.tagName.toLowerCase(), 200)
    });
  }, true);

  // ---- form submissions (the contact form) ----
  document.addEventListener('submit', function (e) {
    var form = e.target;
    send('click', { linkText: cut('form submit: ' + (form.id || form.getAttribute('name') || 'form'), 200) });
  }, true);

  // ---- time on page and scroll depth, sent once when the visitor leaves ----
  var visibleSince = document.visibilityState === 'visible' ? Date.now() : null;
  var engaged = 0;
  var maxScroll = 0;
  var sentLeave = false;

  function trackScroll() {
    var doc = document.documentElement;
    var scrollable = doc.scrollHeight - window.innerHeight;
    var pct = scrollable <= 0 ? 100 : Math.round((window.scrollY / scrollable) * 100);
    if (pct > maxScroll) maxScroll = Math.min(100, Math.max(0, pct));
  }
  window.addEventListener('scroll', trackScroll, { passive: true });
  trackScroll();

  function leave() {
    if (visibleSince) { engaged += Date.now() - visibleSince; visibleSince = null; }
    if (sentLeave) return;
    sentLeave = true;
    send('leave', { engagedMs: Math.min(engaged, 86400000), scrollPct: maxScroll });
  }

  document.addEventListener('visibilitychange', function () {
    if (document.visibilityState === 'hidden') leave();
    else if (!visibleSince) visibleSince = Date.now();
  });
  window.addEventListener('pagehide', leave);
})();
