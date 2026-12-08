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
| Personalization / Appearance | Colors | System/custom source; palette; intensity; background tint; preview; personal theme slots, names, hue, saturation, brightness and accent style | Dedicated panel with live previews | Custom palette, preview and personal editor keep their existing visibility rules; edits keep existing live-save behavior |
| Personalization / Appearance | Font | Family; mono weight; custom font import, replace and clear | Choice / selected family; existing font editors | Mono and custom controls appear only for the selected family; clear retains existing behavior |
| Personalization / Appearance | Display & text | Small display; UI size; UI font size; follow UI font scale; journal text size | Switches, choices and existing text preview editor | Separate journal text scale appears only when not following UI; saved scale enums unchanged |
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
| Data & privacy / Data & recovery | Maintenance & recovery | Swipe to rebuild index; large journal safe mode; show onboarding next launch; version history and history enable switch | Existing toggles and history page | Moved below ordinary storage and backup tasks; existing state and callbacks retained |
| Data & privacy / Advanced & integrations | Integrations | Tasker; shortcodes | Dedicated configuration pages | Existing access permissions and shortcodes retained |
| Help & app / Help & about Yaja | Support & app information | Help, guides, app log, app version, other apps, GitHub and sharing | Existing links and actions | Existing destinations and actions retained |

The redesign adds no global or category reset action. Existing reset/clear actions remain in their original flows. Focused choice and numeric editors use Save and Cancel; drafts use saveable state. Settings search retains the typed query and recent destinations, and uses stable entry IDs to open the appropriate category and bring common rows or their section into view. Hidden dependent settings remain controlled by their parent preference.

Visual contract: 12 dp page inset, 20 dp outer row corners, 3 dp inner corners, 2 dp row gaps, 24 dp between group headings, category-only colored icon circles, text-only section headings, current values below choice titles, and full-row switch semantics.

Validation: debug APK and instrumentation APK built successfully; all 141 JVM unit tests passed; four device UI checks passed (choice Save/Cancel, whole-row switch semantics, category reachability, and 320 dp layout with 1.3× text scale). Synthetic previews avoid reading or changing personal journal content.
