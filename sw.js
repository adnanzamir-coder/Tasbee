// Minimal service worker so the app can be installed to the home screen.
// It always goes to the network: song data must be live.
self.addEventListener('install', () => self.skipWaiting());
self.addEventListener('activate', (e) => e.waitUntil(self.clients.claim()));
self.addEventListener('fetch', () => {});
