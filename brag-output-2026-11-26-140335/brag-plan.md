# Brag Plan — Yaja

Source: https://www.ranjithj.in/yaja/ (live marketing site) + repo README.md
Output dir: `brag-output-2026-11-26-140335/`

## 9-question rubric

1. **What is the app?**
   Yaja ("Yet Another Journaling App") is a privacy-first, 100% offline, markdown-based personal journal for Android. Entries are plain `.md` files on your own device — with inline todos, templates, people/places tracking, and a surprisingly deep personal-analytics layer (streaks, heatmaps, even offline language detection).

2. **Funniest / most impressive claim?**
   The site's own pitch: *"No streaks, no reminders, no features fighting for your attention. Just your words, existing."* — immediately undercut by its own Statistics screen, which has a flame-icon "Current Streak: 34 days," a writing heatmap, and language detection that reports **82% Malayalam**. The joke: it promises calm, then quietly builds you a whole dashboard anyway. That tension (manifesto vs. receipts) is the spine of the video.

3. **Visual hook?**
   The site itself: huge, confident black-and-white typography ("A blank page / when you need one.") on a near-black (`#0B0B0C`) background — then a hard cut into the actual app's screenshots, which are saturated cyan/periwinkle/coral against near-black. That light↔dense contrast IS the hook.

4. **What to show from the real UI?**
   - Hero headline from the live site.
   - `main-screen.png` — a real daily entry with an inline `[ ]` todo.
   - `calendar-view.png` — month grid + consistency chart.
   - `stats-page-top.png` — Total Entries 3686 / Total Words 82,300 / Current Streak 34 days.
   - `stat-page-bottom.png` — Languages card (Malayalam 82%) + Writing Activity Heatmap.
   All four PNGs already downloaded to `assets/` from the live site (public marketing screenshots, not private user data — safe to use as-is).

5. **Shortest satisfying video?**
   19 seconds. Enough to land hook → reveal → two highlights → punchline without padding.

6. **Tone?**
   Preset: `default` (playful, clean, postable).
   Creative direction: *"a calm manifesto that's secretly a power app"* — deadpan confidence matching the site's own minimalism, one well-timed wink (the streak/heatmap reveal), never silly or chaotic.

7. **Audio?**
   Quiet, confident lo-fi/ambient instrumental bed (matches the dark minimalist aesthetic) — no vocals. One soft paper/typewriter-tick accent synced to the entry text appearing. A subtle low whoosh on the hard cut from manifesto → app UI. Final beat: bed drops out a touch under the "Free forever" line for clarity, tiny soft hit on the logo lockup.

8. **Share caption?**
   "Yaja says no streaks, no reminders, no noise. Then its own stats page tells you you've written 82,300 words — 82% of them in Malayalam. 100% offline journaling for Android. Free forever."

9. **User flow worth showing (entry → key action → result)?**
   Entry: blank search/entries screen → key action: a real dated entry with an inline todo (`[ ] Push update to yaja`) → result: the Statistics screen revealing streak, heatmap and language split — the "it secretly knows everything" payoff.

## Storyboard (19s, landscape 1920×1080)

| # | Time | Beat | Visual | Text on screen | Audio |
|---|------|------|--------|-----------------|-------|
| 1 | 0.0–2.5s | **Hook** | Near-black bg, huge type, centered | "YAJA · V3.1 · ANDROID" (label) → "A blank page" | Bed fades in low |
| 2 | 2.5–4.5s | **Hook payoff** | Second line drops in under it | "when you need one." | tick |
| 3 | 4.5–7.0s | **Reveal / the wink** | Subhead line types/fades in | "No streaks, no reminders, no features fighting for your attention." | bed continues |
| 4 | 7.0–7.6s | **Hard cut transition** | Whip/whoosh into phone frame | — | whoosh |
| 5 | 7.6–10.8s | **Highlight 1 — capture** | `main-screen.png` in phone frame, entry + todo visible | "Markdown entries. Inline todos. Zero cloud." | soft tick on text |
| 6 | 10.8–14.5s | **Highlight 2 — the receipts** | Cut to `stats-page-top.png` → quick cut to `stat-page-bottom.png` (streak, then language chart) | "34-day streak. 82,300 words. 82% Malayalam." (numbers count up / land) | two ticks on number pops |
| 7 | 14.5–17.0s | **Punchline** | Back to black bg, calm | "Your words can just exist." | bed thins out |
| 8 | 17.0–19.0s | **Outro / CTA** | Logo mark + wordmark, badges | "Yaja — free forever. Get it on Google Play." | soft final hit, bed out |

Transitions: hard whip-pan or snap-cut between beats 3→4 (manifesto → UI) to sell the tonal joke; simple crossfades elsewhere to keep it calm per the tone.

## Colors / type (extracted from live site)

- Background: `rgb(11, 11, 12)` (`#0B0B0C`), near-black
- Primary text: `rgb(237, 237, 236)` (`#EDEDEC`), off-white
- Secondary/muted text: mid-gray (headline second line, subhead)
- Site accent (site chrome only, not app UI): `#007A72` (not heavily used on this page — page is mostly monochrome)
- Font: `Geist, Inter, system-ui, sans-serif` (display + body); `Geist Mono` available for the todo/code-style lines
- App UI accents (from real screenshots, used only inside the phone-frame shots): cyan `#4FC3F7`-ish, coral/pink for streak flame, soft purple for bars — keep these inside the screenshots, don't bleed them into the site-style scenes

## Assets

- `assets/main-screen.png` — real daily entry screen
- `assets/calendar-view.png` — calendar/consistency screen
- `assets/stats-page-top.png` — totals + streak
- `assets/stat-page-bottom.png` — languages + heatmap + monthly bars
All four are public screenshots already published on the live marketing site — no private user data, safe to feature directly.

## Privacy check

No secrets, tokens, internal URLs, or real personal data encountered or used. Journal entry content shown ("What a great day! It was so nice catching up with old friends.") is the developer's own public placeholder copy already live on ranjithj.in.
