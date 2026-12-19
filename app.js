// Now Playing — big full-screen Spotify display.
// Uses Spotify's Authorization Code + PKCE flow, so no server or secret is needed.

const SCOPES = 'user-read-currently-playing user-read-playback-state user-modify-playback-state';
const API = 'https://api.spotify.com/v1';
const LS = { client: 'np_client_id', token: 'np_token', verifier: 'np_verifier' };
const REDIRECT_URI = location.origin + location.pathname;

const $ = (id) => document.getElementById(id);

// ---------- Auth ----------
function randomString(len) {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
  const bytes = crypto.getRandomValues(new Uint8Array(len));
  return Array.from(bytes, (b) => chars[b % chars.length]).join('');
}
async function challengeFrom(verifier) {
  const hash = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(verifier));
  return btoa(String.fromCharCode(...new Uint8Array(hash)))
    .replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

async function login(clientId) {
  const verifier = randomString(64);
  localStorage.setItem(LS.verifier, verifier);
  const params = new URLSearchParams({
    response_type: 'code',
    client_id: clientId,
    scope: SCOPES,
    redirect_uri: REDIRECT_URI,
    code_challenge_method: 'S256',
    code_challenge: await challengeFrom(verifier),
  });
  location.href = 'https://accounts.spotify.com/authorize?' + params;
}

async function tokenRequest(body) {
  const res = await fetch('https://accounts.spotify.com/api/token', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams(body),
  });
  const data = await res.json();
  if (!res.ok) throw new Error(data.error_description || data.error || 'Token request failed');
  const prev = getToken() || {};
  const token = {
    access_token: data.access_token,
    refresh_token: data.refresh_token || prev.refresh_token,
    expires_at: Date.now() + (data.expires_in - 60) * 1000,
  };
  localStorage.setItem(LS.token, JSON.stringify(token));
  return token;
}

function getToken() {
  try { return JSON.parse(localStorage.getItem(LS.token)); } catch { return null; }
}

async function accessToken() {
  let t = getToken();
  if (!t) throw new Error('not logged in');
  if (Date.now() > t.expires_at) {
    t = await tokenRequest({
      grant_type: 'refresh_token',
      refresh_token: t.refresh_token,
      client_id: localStorage.getItem(LS.client),
    });
  }
  return t.access_token;
}

function logout() {
  localStorage.removeItem(LS.token);
  localStorage.removeItem(LS.verifier);
  location.replace(REDIRECT_URI);
}

// ---------- Spotify API ----------
let backoffUntil = 0;
async function api(path, opts = {}) {
  const res = await fetch(API + path, {
    ...opts,
    headers: { Authorization: 'Bearer ' + (await accessToken()), ...(opts.headers || {}) },
  });
  if (res.status === 401) {
    // Token rejected: force a refresh next time.
    const t = getToken(); if (t) { t.expires_at = 0; localStorage.setItem(LS.token, JSON.stringify(t)); }
  }
  if (res.status === 429) backoffUntil = Date.now() + (Number(res.headers.get('Retry-After')) || 5) * 1000;
  return res;
}

// ---------- Player UI ----------
const state = { item: null, playing: false, progress: 0, duration: 0, at: 0, artUrl: '' };
let bgFront = 'A';

function fmt(ms) {
  const s = Math.max(0, Math.floor(ms / 1000));
  return Math.floor(s / 60) + ':' + String(s % 60).padStart(2, '0');
}

function setArt(url) {
  if (!url || url === state.artUrl) return;
  state.artUrl = url;
  const img = new Image();
  img.onload = () => {
    $('art').src = url;
    const back = bgFront === 'A' ? 'B' : 'A';
    $('bg' + back).style.backgroundImage = `url("${url}")`;
    $('bg' + back).classList.add('on');
    $('bg' + bgFront).classList.remove('on');
    bgFront = back;
  };
  img.src = url;
}

function render(data) {
  const player = $('player');
  const item = data && data.item;
  if (!item) {
    player.classList.add('is-idle');
    $('idle').hidden = false;
    state.item = null;
    return;
  }
  player.classList.remove('is-idle');
  $('idle').hidden = true;

  const images = (item.album && item.album.images) || item.images || (item.show && item.show.images) || [];
  setArt(images[0] && images[0].url);

  const artist = item.artists ? item.artists.map((a) => a.name).join(', ') : (item.show ? item.show.name : '');
  if ($('title').textContent !== item.name) $('title').textContent = item.name;
  $('artist').textContent = artist;
  document.title = `${item.name} · ${artist}`;

  state.item = item;
  state.playing = !!data.is_playing;
  state.progress = data.progress_ms || 0;
  state.duration = item.duration_ms || 0;
  state.at = performance.now();

  showPlaying(state.playing);
  $('device').textContent = data.device ? 'Playing on ' + data.device.name : '';
}

function showPlaying(playing) {
  $('player').classList.toggle('paused', !playing);
  // SVG elements have no .hidden property, so toggle the attribute.
  $('icoPlay').toggleAttribute('hidden', playing);
  $('icoPause').toggleAttribute('hidden', !playing);
}

function tick() {
  if (state.item) {
    const pos = Math.min(state.duration,
      state.progress + (state.playing ? performance.now() - state.at : 0));
    $('barFill').style.width = (state.duration ? (pos / state.duration) * 100 : 0) + '%';
    $('elapsed').textContent = fmt(pos);
    $('remaining').textContent = '-' + fmt(state.duration - pos);
    // Song ended locally — poll soon for the next one.
    if (state.playing && pos >= state.duration && !tick.ended) { tick.ended = true; setTimeout(poll, 600); }
    if (pos < state.duration) tick.ended = false;
  }
  requestAnimationFrame(tick);
}

let pollTimer;
async function poll() {
  clearTimeout(pollTimer);
  try {
    if (Date.now() >= backoffUntil) {
      // /me/player includes the device; additional_types lets podcasts show too.
      const res = await api('/me/player?additional_types=track,episode');
      if (res.status === 204) render(null);
      else if (res.ok) render(await res.json());
    }
  } catch (e) {
    if (String(e.message).includes('not logged in')) return logout();
    console.warn(e);
  }
  pollTimer = setTimeout(poll, document.hidden ? 15000 : 3000);
}

let toastTimer;
function toast(msg) {
  $('toast').textContent = msg; $('toast').hidden = false;
  clearTimeout(toastTimer); toastTimer = setTimeout(() => ($('toast').hidden = true), 3500);
}

async function control(method, path) {
  try {
    const res = await api(path, { method });
    if (res.status === 403) toast('Controls need Spotify Premium');
    else if (res.status === 404) toast('Open Spotify on a device first');
    setTimeout(poll, 350);
  } catch (e) { toast('Could not reach Spotify'); }
}

// Keep the screen awake while the page is visible.
let wakeLock = null;
async function keepAwake() {
  try {
    if ('wakeLock' in navigator && !document.hidden) wakeLock = await navigator.wakeLock.request('screen');
  } catch { /* not supported or denied */ }
}

function startPlayer() {
  $('player').hidden = false;
  $('play').onclick = () => {
    // Optimistic: freeze/unfreeze the progress bar right away.
    state.progress += state.playing ? performance.now() - state.at : 0;
    state.at = performance.now();
    state.playing = !state.playing;
    showPlaying(state.playing);
    control('PUT', state.playing ? '/me/player/play' : '/me/player/pause');
  };
  $('next').onclick = () => control('POST', '/me/player/next');
  $('prev').onclick = () => control('POST', '/me/player/previous');
  $('logout').onclick = () => { if (confirm('Disconnect Spotify?')) logout(); };
  $('fullscreen').onclick = () => {
    const el = document.documentElement;
    if (document.fullscreenElement) document.exitFullscreen();
    else (el.requestFullscreen || el.webkitRequestFullscreen || (() => toast('Add to Home Screen for full screen'))).call(el);
  };
  document.addEventListener('visibilitychange', () => {
    if (!document.hidden) { keepAwake(); poll(); }
  });
  keepAwake();
  poll();
  requestAnimationFrame(tick);
}

function showSetup(error) {
  $('setup').hidden = false;
  $('redirectUri').textContent = REDIRECT_URI;
  $('clientId').value = localStorage.getItem(LS.client) || '';
  if (error) { $('setupError').textContent = error; $('setupError').hidden = false; }
  $('copyRedirect').onclick = async () => {
    try { await navigator.clipboard.writeText(REDIRECT_URI); $('copyRedirect').textContent = 'Copied'; } catch {}
  };
  $('setupForm').onsubmit = (e) => {
    e.preventDefault();
    const id = $('clientId').value.trim();
    localStorage.setItem(LS.client, id);
    login(id);
  };
}

// ---------- Boot ----------
(async function boot() {
  const q = new URLSearchParams(location.search);
  if (q.get('error')) {
    history.replaceState(null, '', REDIRECT_URI);
    return showSetup('Spotify said: ' + q.get('error'));
  }
  if (q.get('code')) {
    try {
      await tokenRequest({
        grant_type: 'authorization_code',
        code: q.get('code'),
        redirect_uri: REDIRECT_URI,
        client_id: localStorage.getItem(LS.client),
        code_verifier: localStorage.getItem(LS.verifier),
      });
      history.replaceState(null, '', REDIRECT_URI);
    } catch (e) {
      history.replaceState(null, '', REDIRECT_URI);
      return showSetup('Login failed: ' + e.message);
    }
  }
  if (getToken()) startPlayer();
  else showSetup();
})();

if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});
