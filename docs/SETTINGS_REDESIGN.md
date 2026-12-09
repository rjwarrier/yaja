# Settings redesign inventory

Reference: `C:\Projects\Vayana\docs\SETTINGS_REARRANGEMENT_GUIDE.md` and the connected phone's Settings home and Display & touch page.

Settings home explicitly orders purposes in `SettingsStructure`: Journaling, Personalization, Data & privacy, Help & app. Category IDs, search entry IDs, navigation routes, preference keys, storage permissions and existing action callbacks are retained. There is no settings migration.

| Purpose / category | Section | Settings and actions | Control / current value | Dependencies and reset behavior |
|---|---|---|---|---|
| Journaling / Journal experience | Entry appearance | Entry style | Choice / Cards or Flat | Existing saved enum; Cancel leaves it unchanged |
| Journaling / Journal experience | Home & calendar | Default screen; calendar density | Choices / selected screen and density | Existing saved enums |
| Journaling / Journal experience | Entry display | Checkboxes as text; day header; header statistics; timestamps | Whole-row switches and a header-mode choice | Statistics appears only for Full header; Full remains disabled on small displays; saved values retained |
| Journaling / Journal experience | Writing & tasks | Future entries; carry forward todos; truncate entries; character limit | Switches; focused slider with current count | Character limit appears only when truncation is enabled; hiding retains the saved limit |
| Journaling / Navigation & gestures | Navigation | Navigation mode; adaptive navigation | Choice and whole-row switch | Existing mode and navigation limits preserved |
| Journaling / Navigation & gestures | Navigation screens | Lookback; people & places; todos; statistics; panel labels | Whole-row switches | Optional item cap retained; statistics depends on statistics feature; panel labels appears only in panel mode |
| Journaling / Navigation & gestures | Gestures | Swipe dates; drag reorder; entry deletion selection | Whole-row switches | Existing preferences retained |
| Journaling / Review & insights | After saving | Post-write review | Whole-row switch | Existing preference retained |
| Journaling / Review & insights | People & places | Highlighting; match sensitivity | Whole-row switch; focused percentage slider | Sensitivity appears while highlighting is enabled; hiding retains saved sensitivity |
| Personalization / Appearance | Theme | System, Light, Dark, Amoled | Choice / selected theme | Existing preference retained |
| Personalization / Appearance | Colors | System/custom source; palette; intensity; background tint; preview; personal theme slots, names, hue, saturation, brightness and accent style | Dedicated panel with live previews | Custom palette, preview and personal editor keep their existing visibility rules; selections and drag releases apply color changes; theme names use Save/Cancel |
| Personalization / Appearance | Font | Family; mono weight; custom font import, replace and clear | Choice / selected family; existing font editors | Mono and custom controls appear only for the selected family; clear retains existing behavior |
| Personalization / Appearance | Display & text | Small display; UI size; UI font size; follow UI font scale; journal text size | Switches, choices and focused text-size editor | Separate journal text scale appears only when not following UI; saved scale enums unchanged |
| Personalization / Appearance | Layout | Capture button side | Existing placement control / selected side | Existing preference retained |
| Personalization / Appearance | App icon | Icon choice | Choice / selected icon followed by existing confirmation | Cancel does not change the icon; existing launcher update behavior preserved |
| Personalization / Appearance | Motion | Animation level | Choice / Full, Reduced or Off | Moved from Journal experience; same preference key |
| Personalization / Language & region | Language | App language | Current language row / language picker | Existing locale behavior and system-default option retained |
| Personalization / Language & region | Dates & calendar | First day of week; date recognition order; custom date keywords | Choices; view, add and remove keyword dialogs | Moved from Journal experience; same storage keys and keyword editor behavior |
| Data & privacy / Privacy & security | App lock | PIN lock; change PIN; biometrics; lock timeout | Whole-row toggles; PIN screens; focused timeout slider | Biometrics, PIN change and timeout appear only with PIN enabled; existing authentication flows preserved |
| Data & privacy / Privacy & security | Text privacy & transparency | Hide text; privacy dashboard | Whole-row toggle; dashboard navigation | Existing privacy dashboard and disclosure text retained |
| Data & privacy / Data & recovery | Storage | Choose folder; restore internal storage | Existing SAF picker and reset action / current folder | Existing migration progress, permissions and disabled states retained; explicit storage reset behavior unchanged |
| Data & privacy / Data & recovery | Backup | Last backup; reminder interval; restore backup; create backup | Timestamp; focused days slider; explicit actions | Zero days disables reminders; Cancel leaves interval unchanged; backup and restore callbacks unchanged |
| Data & privacy / Data & recovery | Export | Export Obsidian vault | Existing export action | Existing export behavior retained |
| Data & privacy / Data & recovery | Index | Rebuild tools | Existing dedicated maintenance page | Existing rebuild behavior retained |
| Data & privacy / Data & recovery | Import | Day One; Journalistic; Markdown folder; import information | Source rows / existing progress, cancel, result and error states | Existing import launchers, cancellation and storage target retained |
| Data & privacy / Data & recovery | Maintenance & recovery | Swipe to rebuild index; large journal safe mode; show onboarding next launch; version-history configuration page | Existing toggles and history navigation | Moved below ordinary storage and backup tasks; existing state and callbacks retained |
| Data & privacy / Advanced & integrations | Integrations | Tasker; shortcodes | Dedicated configuration pages | Existing access permissions and shortcodes retained |
| Help & app / Help & about Yaja | Support & app information | Help, guides, app log, app version, other apps, GitHub and sharing | Existing links and actions | Existing destinations and actions retained |

The redesign adds no global or category reset action. Existing reset/clear actions remain in their original flows. Focused choice and numeric editors use Save and Cancel; drafts use saveable state. Settings search retains the typed query and recent destinations, and uses stable entry IDs to open the appropriate category and bring common rows or their section into view. Hidden dependent settings remain controlled by their parent preference.

Visual contract: 12 dp page inset, 20 dp outer row corners, 3 dp inner corners, 2 dp row gaps, 24 dp above group headings, category-only colored icon circles, text-only section headings aligned with row text at 16 dp, current values below choice titles, and full-row switch semantics. Short choice sets use inline pills; editor rows show their current value and a trailing chevron.

Validation: debug APK and instrumentation APK built successfully; all 141 JVM unit tests passed; four device UI checks passed (choice Save/Cancel, whole-row switch semantics, category reachability, and 320 dp layout with 1.3× text scale). Synthetic previews avoid reading or changing personal journal content.


## Full settings audit — 8 December 2026

The follow-up audit fixes missing search coverage and directs version-history, Tasker, app-log and shortcode searches to their configuration pages. Appearance now groups related controls together; redundant layouts were removed. Version-history, Tasker and app-log controls use the same accessible switches and focused numeric editors. History settings have a single primary home.

Pending storage and app-icon confirmations, shortcode edits and keyword drafts survive recreation. Hidden dependent values are retained. Numeric editors constrain draft values to their supported range and save only on confirmation. Storage-changing actions and new imports are disabled during an active import or storage migration. Storage labels and backup timestamps follow the app language and locale.

Connected-row paths are cached and tap feedback is clipped to each row's corners. Large text and narrow layouts were checked in synthetic 320 dp pages at 1.3× font scale. Help and Shortcodes show Back when opened from settings, while retaining drawer navigation when opened as primary destinations.

Validation: debug and instrumentation APK builds passed; **142 JVM tests and 21 device tests passed**. Device checks cover every primary settings category, secondary configuration controls, actual preference round trips in an isolated namespace, navigation limits, conditional controls, import busy states, complex search destinations, Save/Cancel, and saved-state restoration. Screenshots were inspected for Appearance, journaling, navigation, privacy, language, data, secondary controls, help and the color panel.

The audit did not run import, restore, storage migration, biometric enrollment or external Tasker execution against the user's data. Those flows retain their existing implementations; action dispatch, dependencies, persistence, and the existing import/parser and backup codec tests were checked. Test PINs and preferences used a separate namespace and were removed after the run.


## Appearance consolidation

Appearance now has three connected groups instead of five: **Style** (theme, colors and app icon), **Text & display** (font, text scales, compact layout and interface size), and **Layout & motion** (capture-button placement and animations). App icon and motion no longer create standalone sections. Conditional font controls remain beside their parent setting.

The Colors panel also places color source, intensity and background tint in one connected list. Intensity and tint now use inline segmented choices; palette previews and personal theme tools remain available. Preference keys, search identifiers and destinations are unchanged.

Consolidation validation: debug and instrumentation builds passed, all 142 JVM tests passed, and both targeted Appearance device checks passed, including font sizing, capture-button placement, animation selection, color-panel search, and tint saving. The updated layout was visually inspected on the connected phone.


## Settings update optimization

Choice, numeric and theme-name editors close without dispatching a write when their value is unchanged. Numeric saves snap to the declared step grid using double-precision arithmetic, preventing fractional rounding from truncating an integer setting to the previous value. Cancel still leaves the saved preference untouched.

Personal color sliders keep drag values locally and commit once when released. Personal theme names use a saveable draft with Save/Cancel rather than writing on each keystroke. Each theme slot has its own editor identity.

Settings search reuses the localized registry until its context or language changes. Rows only allocate a bring-into-view requester and scrolling effect when they match the active search target.

Validation: debug and instrumentation APKs built successfully; **146 JVM tests and 24 device checks passed**. Added checks cover unchanged-save counts, exact integer slider values, deferred color writes, and text-draft restoration and cancellation. The final build is installed on the connected phone.


## App icon previews

The App icon selector now uses an adaptive, scrollable grid of artwork previews with small labels and a highlighted draft selection. Each preview uses the existing launcher foreground and background. The closed Appearance row also previews the current icon.

Save forwards a changed selection to the existing icon-change confirmation; Cancel leaves the icon unchanged, and saving the current icon causes no update. Grid entries use stable icon IDs and radio-selection semantics.

Validation: debug and instrumentation builds and all 146 JVM tests passed. Two targeted phone checks passed, covering preview visibility, selected state, cancellation, scrolling to the final icon, saving, unchanged saves, and the surrounding Appearance controls. The picker screenshot was visually inspected, and the build is installed on the phone.


## YATA-style visual choices — 9 December 2026

Reviewed YATA's open Appearance screen, its `SegmentedControl.kt`, and the 8 December settings commits `9bf6608` and `535e3c0`. Yaja now uses a similar pill track with a sliding selected surface for theme mode, font family, capture-button position, animation level, color source, color intensity and background tint.

These short choice sets apply immediately on tap and skip unchanged selections. Font labels preview their actual typefaces. Existing storage keys, enum values, search targets, the three Appearance groups and app-icon preview grid remain unchanged. Text/display-size lists and detailed numeric controls keep their focused editors and Save/Cancel behavior.

The shared control measures translated labels, respects text scaling and right-to-left layout, and scrolls when options cannot fit without clipping. Selected choices are brought into view, use radio-selection semantics and retain a minimum 48 dp touch height. The indicator honors the user's animation preference. Layout is derived from current constraints rather than retaining item positions from global callbacks.

Validation: debug and instrumentation builds passed, along with **146 JVM tests and 27 device checks**. Coverage includes immediate selection, unchanged-selection write counts, dependent font controls, color-panel search, narrow layouts, enlarged text, RTL visibility and preference persistence. Appearance screenshots from the isolated test screen were visually inspected. The build is installed on the connected phone; opening the normal app requires its existing biometric unlock.

### Journal experience choices

Entry style (Cards / Flat) and Default screen (Home / Today) now reuse the same inline pill selector. Tapping an option applies it immediately, and tapping the selected option skips the update. Existing preference values and search targets remain unchanged.

Validation: debug and instrumentation builds passed, and all six targeted device checks passed, covering both directions of selection, journal dependencies, preference persistence and narrow-screen layout. The updated build is installed on the connected phone.

### Navigation mode

Navigation & gestures now uses the same inline pill selector for Navigation mode (Floating / Panel), applying changes on tap. Existing navigation limits, panel-label visibility, preference values and search targets are preserved.

Validation: debug and instrumentation builds passed. Both targeted device checks passed, covering mode switching in both directions, panel-label visibility, navigation limits and preference persistence. The narrow-screen screenshot was visually inspected, and the build is installed on the connected phone.

### Short choice lists throughout settings

The remaining plain choice lists with two to four options now use the same inline pill selector: Calendar density (Comfortable / Compact / Dense), Day header (Full / Compact / Hidden), First day of week (Sunday / Monday), and Date order (Auto / DD/MM / MM/DD). Selection applies immediately and skips unchanged values. Existing search targets and stored values are preserved.

The shared selector supports disabled options, including dimmed labels and disabled radio semantics. Full day headers remain unavailable in Small display mode, which continues to display the effective Compact selection without overwriting the saved preference. Lists with five size options retain focused choice dialogs. Theme slots and accent-style cards retain their existing visual previews; switches, numeric editors and action rows keep their current controls.

Validation: debug and instrumentation builds passed, and all **27 device checks passed**. Checks cover the new selections, date-keyword draft restoration, journal dependencies, disabled day-header choices, narrow-screen layout, existing Appearance controls, search and persistence. Date and Small display screenshots were visually inspected. The updated build is installed on the connected phone.

## Overall settings polish — 9 December 2026

Reviewed the settings home, Journal experience, Navigation & gestures, Review & insights, Appearance and Colors, Language & region, Privacy & security, Data & recovery, Advanced & integrations, Help, and their shared secondary controls.

Action rows, focused choice editors, numeric editors and the Colors configuration entry now share one row presentation: a 64 dp minimum height, consistent horizontal inset, a compact supporting value, a 2 dp title-to-summary gap and a trailing chevron. The same row adapts its vertical padding for Small display mode. Disabled action summaries and chevrons dim along with their titles. App-icon summaries and root category descriptions follow the same text spacing, while switches use the theme's supporting-text typography.

Group headings now align with row text. Removed stacked section spacers around Navigation and Gestures, redundant Help headings and extra footer gaps. Advanced integrations has a consistent top inset. Import uses the shared heading typography and a full 48 dp information-button touch target.

Existing preferences, inline selection behavior, confirmation dialogs, search anchors, import busy states and dependent controls are preserved. This pass changes presentation and reuses shared components; it adds no preference migration or new settings.

Validation: debug and instrumentation builds passed, along with **146 JVM tests and 27 device checks** across the settings categories and secondary controls. Reviewed screenshots of settings home, data controls, privacy and secondary preferences, including narrow layouts with enlarged text. The final build is installed on the connected phone. Checks use isolated test state and preference namespaces, avoiding changes to personal journal data; destructive import, restore and storage-migration flows were not executed.

## Home shortcut

The Home dashboard has a Settings gear immediately after Search at the top right. Both actions have 48 dp touch targets; the title stays on one line on narrow screens. The gear opens the existing Settings destination and preserves Home in the back stack, so Back returns to Home.

Search and Settings share one capsule matching Vayana's `VayanaTopBarActions`: a circular shape, `surfaceContainerLow` fill and a 1 dp `outlineVariant` border. The capsule retains separate button actions and accessibility labels.

Validation: the debug build passed and is installed on the connected phone. The normal app currently requires its existing biometric unlock, so the shortcut was not tapped in the live app during this check.
