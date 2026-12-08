# Hyperframes Composition Brief: Yaja

## Objective
Create a short launch-style brag video for Yaja, a privacy-first, 100% offline, markdown-based journaling app for Android.

## Output
- Composition directory: `composition/`
- Rendered video: `brag.mp4`
- Format: landscape — 1920x1080
- Duration: target 19s (window 15-25s)

## Source Material
- Live marketing site: https://www.ranjithj.in/yaja/
- Repo: C:\Projects\yaja (README.md)
- Primary files read: live site (hero, feature grid, closing section), README.md, extracted site CSS vars/fonts via devtools
- Product name: Yaja ("Yet Another Journaling App")
- Tagline / strongest claim: "A blank page when you need one." / "No streaks, no reminders, no features fighting for your attention. Just your words, existing."
- Key UI or visual moment to recreate: the site's own hero typography treatment (huge two-line headline on near-black), then the real phone screenshots from the site (entry screen with inline todo; Statistics screen with streak, word totals, and the Malayalam-language breakdown)
- Copy that must appear verbatim:
  - "A blank page"
  - "when you need one."
  - "No streaks, no reminders, no features fighting for your attention."
  - "Your words can just exist."
  - "Free forever"
  - Stat figures from the real screenshot: Total Entries 3686, Total Words 82300, Current Streak 34 days, Malayalam 82%

## Creative Direction
- Tone preset: default
- Creative direction: "a calm manifesto that's secretly a power app" — understated, confident, postable. One well-earned wink, not a parody.
- Angle: The site promises calm and "no features fighting for your attention." The joke/payoff is that its own Statistics screen is a dense personal-analytics dashboard (streaks, heatmaps, offline language detection finding 82% of entries are in Malayalam). The video plays the manifesto completely straight, then cuts to the receipts.
- Hook: near-black screen, "YAJA · V3.1 · ANDROID" label, then huge type "A blank page" / "when you need one."
- Outro / punchline: "Your words can just exist." → logo/wordmark + "Free forever. Get it on Google Play."
- Avoid:
  - Generic SaaS language
  - Abstract filler visuals (no stock icons standing in for the product)
  - Unrelated visual redesign — keep the site's own near-black/off-white restraint for the manifesto beats; let the real screenshots carry their own cyan/coral/purple palette inside the phone frame only

## Visual Identity
- Background: `#0B0B0C` (near-black, exact value from live site body)
- Text: `#EDEDEC` (off-white, exact value from live site body)
- Secondary/muted text: mid-gray (site uses a dimmer gray for the second headline line / subhead — approximate `#8A8A88`)
- Site accent (used sparingly, e.g. a thin rule or the small period/dot): `#007A72`
- Display font: `Geist` (fallback `Inter, system-ui, sans-serif`) — use for all headline/UI-chrome text
- Body font: same family, regular weight, for subhead/caption lines
- Monospace option: `Geist Mono` available if a code/todo-style line is wanted (the real app UI screenshots already use a monospace-styled font for entry text — visible in the screenshots themselves)
- Visual references from the project: `assets/screenshots/main-screen.png`, `assets/screenshots/calendar-view.png`, `assets/screenshots/stats-page-top.png`, `assets/screenshots/stat-page-bottom.png` — all real, current screenshots already published on the live marketing site (no private user data; safe to feature directly, full-bleed inside a phone frame or cropped to the relevant card)

## Storyboard
Full beat-by-beat storyboard is in `brag-plan.md`. Scene summary:
1. Hook — 0.0-2.5s — "YAJA · V3.1 · ANDROID" label, then "A blank page" types/fades in on near-black
2. Hook payoff — 2.5-4.5s — "when you need one." drops in under it (dimmer tone)
3. Reveal / the wink — 4.5-7.4s — subhead fades up: "No streaks, no reminders, no features fighting for your attention."
4. Hard-cut transition — ~7.4s — whip/snap cut from manifesto screen into a phone frame
5. Highlight 1 — capture — ~7.4-10.5s — `main-screen.png` in a phone frame, real dated entry with inline `[ ] Push update to yaja` todo visible; caption "Markdown entries. Inline todos. Zero cloud."
6. Highlight 2 — the receipts — ~10.5-14.5s — cut to `stats-page-top.png` (Total Entries 3686 / Total Words 82300 / Current Streak 34 days) then `stat-page-bottom.png` (Malayalam 82%); numbers pop/count; caption builds "34-day streak. 82,300 words. 82% Malayalam."
7. Punchline — 14.5-17.0s — back to near-black, calm: "Your words can just exist."
8. Outro/CTA — 17.0-19.0s — wordmark + "Free forever. Get it on Google Play."

## Audio
- Audio role: warm, confident, moderate-energy bed; sparse, well-placed SFX — matches `default` tone guidance (3-5 SFX at key moments)
- Audio arc: bed fades in low under the manifesto (quiet, let the typography breathe), stays steady and unobtrusive through the UI highlights, thins out under the punchline line for readability, soft final accent on the logo lockup
- Music: `happy-beats-business-moves-vol-9-by-ende-dot-app.mp3` (mid-energy, slightly laid-back — fits "calm manifesto" better than the more energetic vol-1), copied to `composition/assets/music/`
- Music treatment: bed in at ~0.0-0.3s fade, hold around 0.30-0.35 volume through scenes 1-6, duck toward ~0.18-0.20 under the punchline line (scene 7) for clarity, small lift back for the final logo hit, full fade out by end of video
- Music cue guidance: bundled preset at `composition/assets/music/cues/happy-beats-business-moves-vol-9-by-ende-dot-app.music-cues.json` (and matching .md). Tempo ~114.8 BPM. Strong cues in the 0-25s planning window include 3.70s, 4.23s, 5.28s, 6.34s, 7.92s, 8.44s, 10.54s, 11.60s, 12.65s, 23.17s. These are optional timing hints — bias the hard-cut transition (beat 4) toward the cue near 7.4-7.9s, and the "receipts" stat pop-ins (beat 6) toward the cues near 10.5s and 12.65s, within the ±0.15s (major) / ±0.10s (sequential) tolerances in `audio.md`. Ignore any cue that would rush the readable stat captions.
- Audio-reactive treatment: subtle — let the hero glow/background warmth on the manifesto beats breathe gently with RMS, and let the phone-frame's drop shadow/presence firm up slightly with bass during the stats highlight. No waveform/equalizer/visualizer graphics, no strobing.
- Audio-coupled moments:
  - Scene 1-2 (headline lines appearing) — soft typed/fade-in accent, one dry tick per line, not per character (copy is short, don't overdo it)
  - Scene 4 (hard cut) — a single transition hit landing at the cut
  - Scene 6 (stat pop-ins) — a light accent on the "34-day streak" and the "82% Malayalam" numbers specifically (the two numbers that carry the joke); skip accenting every single stat to avoid clutter
  - Scene 8 (logo lockup) — one soft final hit as the bed thins out
- SFX selection guidance: keep the palette coherent — favor `interface/drop_*` or soft `impact/impactSoft_medium_*` for reveals, one `impact/impactBell_heavy_*` or `interface/bong_001` for the single biggest payoff (the Malayalam stat, since that's the punch line of the whole video), nothing aggressive or glitchy (this is `default`, not `chaotic`)
- SFX analysis guidance: consult `<hyperframes-skill-dir>/references` SFX analysis (bundled under the brag skill's `assets/sfx/sfx-analysis.md`) if finer file selection is needed; prefer low/medium high-frequency-risk files since several moments repeat across the video
- Exact SFX choice: Hyperframes should pick exact filenames/timestamps/density/volume once the animation timing is implemented
- Audio files: copy chosen music/SFX into `composition/assets/` (music already copied; SFX to be copied once chosen)

## Hyperframes Instructions
Load the composition-building Hyperframes skills — `hyperframes` (composition contract + `data-*` timing, `references/format.md`; motion/eases in `references/motion.md`; look in `references/look.md`), `hyperframes-registry` (ready-made effects/transitions/titles), `media-use` (music, SFX, audio-reactive data), and `hyperframes-cli` (lint/check/render). This is the `/brag` workflow: skip the `hyperframes` storyline step — don't read `references/types/*` or `references/story.md`, don't propose storylines, and don't write a `SPEC.md`. This brief and `brag-plan.md` replace them, including the LOOK line `references/look.md` asks for:

> LOOK: near-black editorial minimalism (site-matched `#0B0B0C` / `#EDEDEC`, Geist display type, generous negative space) hard-cutting into the product's own saturated in-app UI (cyan/coral/purple inside a phone frame) — the tonal contrast between "calm manifesto" and "data-dense app" IS the visual joke.

Also skip `usage`, `history`, `feedback` and REVIEW.md steps; `check` is the single gate before render.

Requirements:
- Show at least one real UI, copy, or visual element from the source project (four real screenshots are provided in `composition/assets/screenshots/`).
- Keep all text readable in the final render (short labels settle ~0.8s+, sentences ~0.3s/word).
- Keep total duration 15-25 seconds (target 19s).
- Include the planned music/SFX layer (not disabled by the user).
- Treat the audio notes above as guidance, not a fixed cue sheet — choose exact SFX after the visual animation exists.
- Treat music cue metadata as optional timing hints; ignore cues that hurt readability, pacing, or the product story.
- Use 1-3 strong cue locks max; mark any beat-locked tween `// beat-locked: Xs` and any beat-grid-snapped sequence `// beat-grid: ...`.
- Run `npm run check` (hyperframes check) before render — single gate.
- Keep creation and rendering local; no remote/publishing workflow.

## Privacy check
No secrets, API keys, tokens, internal hostnames, or private personal data are used anywhere in this brief, the plan, or the source screenshots. The journal-entry content shown is the developer's own public placeholder copy, already live on the marketing site.
