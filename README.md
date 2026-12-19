# Now Playing

A full-screen "Now Playing" display for Spotify, in the style of Apple Music: big album art, a blurred, moving album-colour background, and play/pause/skip controls. It keeps your screen awake while it's open.

It runs in the browser, with no server and no passwords stored. You log in through Spotify's own sign-in page.

## 1. Put it online (free)

Spotify only accepts `https://` addresses, so the page needs hosting:

- **GitHub Pages**: in this repo go to **Settings → Pages**, choose **Deploy from a branch**, pick the branch, folder `/ (root)`, and save. Your address will be `https://adnanzamir-coder.github.io/Tasbee/`.
- **Or Netlify Drop**: drag this folder onto https://app.netlify.com/drop.

## 2. Create a Spotify app (one time, about 2 minutes)

1. Go to https://developer.spotify.com/dashboard and log in.
2. **Create app**. Name it anything. Tick **Web API**.
3. For **Redirect URI**, enter your page address exactly, e.g. `https://adnanzamir-coder.github.io/Tasbee/` (the app's setup screen shows the exact value, with a Copy button).
4. Save, then copy the **Client ID**.

## 3. Connect

Open your page on your phone, paste the Client ID, and tap **Connect Spotify**.

Then add it to your home screen:
- **iPhone (Safari)**: Share → **Add to Home Screen**.
- **Android (Chrome)**: ⋮ menu → **Add to Home screen / Install app**.

Opening it from the home-screen icon runs it full-screen with no browser bars.

## Good to know

- **Lock screen:** no app can replace the phone's own lock-screen player; only the operating system controls it. This app is for when the phone is unlocked. Tip: put the phone on a stand and leave this open, and the screen stays on.
- **Controls** (play, pause, skip) need **Spotify Premium**; that's a Spotify rule. The display works on any account.
- While your Spotify app is in "Development mode", only accounts you add under **User Management** in the dashboard can log in. Your own account works.
- Podcasts show too.

## Files

`index.html`, `style.css`, `app.js` (all logic: Spotify PKCE login, polling, UI), `manifest.webmanifest` + `sw.js` (home-screen install), icons.
