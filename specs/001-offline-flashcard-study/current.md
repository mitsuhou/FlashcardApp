# FlashcardApp MVP status

**2026-12-07 · Scope v3.0 · All six phases complete.** All **39 of 39 tasks** are verified and approved.
[Implementation tasks](tasks.md)

The user approved **T039** and the final Phase 6 documentation, closing the FlashcardApp v3.0 MVP.

| Phase | ID range | Total | Verified and approved | Pending |
| --- | --- | ---: | ---: | --- |
| 1 · Project setup and shared configuration | T001–T005 | 5 | 5 | None |
| 2 · Database, repositories and shared foundations | T006–T023 | 18 | 18 | None |
| 3 · Local Profiles & Navigation | T024–T026 | 3 | 3 | None |
| 4 · Study Sets & Flashcards | T027–T033 | 7 | 7 | None |
| 5 · Graded Study & Summary | T034–T037 | 4 | 4 | None |
| 6 · Final Verification & Offline Demo | T038–T039 | 2 | 2 | None |
| **Total** | **T001–T039** | **39** | **39** | **0** |

## Post-MVP profile management

- **T040 · 2026-12-13 · Awaiting implementation approval.** Create and Rename reject
  duplicate profile display names after trimming and case-insensitive comparison.
  The forms show the error before submission, and Room transactions enforce the rule
  when writes compete. A profile can keep its name or change its capitalization.
  Debug assembly succeeded. All 29 JVM tests and all 39 instrumentation tests passed
  with zero skipped on WayDroid Android 13 (API 33). The profile entity and Room v1
  schema export match the approved baseline.
  [Implementation task](tasks.md#post-mvp-profile-management-refinement)

## Post-MVP Set Detail

- **T041 · Awaiting implementation approval.** Set Detail checks the cards it observes
  when the learner taps Study or Review. Study checks eligibility against the current local
  day. The count refreshes on tap and resume. Debug assembly, 29 JVM tests and 39
  instrumentation tests passed with zero skipped on WayDroid Android 13 (API 33).
  The device suite covered local-day refresh, both study modes and the DAO count queries.
  [Implementation task](tasks.md#post-mvp-set-detail-refinement)

## Post-MVP Graded Study

- **T042 · Awaiting implementation approval.** Graded Study uses `Closed` when the
  queue ends before a card is presented. The destination returns to Set Detail. Debug
  assembly, all 29 JVM tests and all five `StudyNavigationTest` cases passed with zero
  skipped on WayDroid Android 13 (API 33).
  [Implementation task](tasks.md#post-mvp-graded-study-state-refinement)

## Verification evidence

- **Phase 1:** the debug and test APKs built, the starter launched on API 24, and the
  manifest, dependency, theme contrast and starter tests passed.
  [Phase 1 verification](quickstart.md#phase-1-verification)
- **Phase 2 historical baseline:** 15 JVM and 22 instrumentation tests passed on
  WayDroid API 33 on 2026-11-24. The approved historical checkpoint remains intact.
  [Phase 2 foundation checkpoint](quickstart.md#phase-2-foundation-checkpoint)
- **Phase 2 v3.0 checkpoint:** four-table Room v1 export verified, debug build succeeded,
  and 15/15 JVM and 23/23 instrumentation tests passed with 0 skipped on the device suite.
  The Supervisor and user approved all 12 reopened tasks.
  [Phase 2 v3.0 checkpoint](quickstart.md#phase-2-v30-checkpoint)
- **T024:** Profile UI and themed previews compiled in the debug build. The JVM suite
  passed 15/15 tests. The user approved the UI on 2026-11-29.
- **T025:** The debug build, 15/15 JVM tests and 23/23 instrumentation tests passed on
  WayDroid Android 13. The user approved Profile ViewModel and navigation on 2026-11-29.
- **Phase 3:** The debug build and release manifest task succeeded, and 20/20 JVM and 27/27
  instrumentation tests passed with 0 skipped. The user approved T026 and the checkpoint.
  [Phase 3 verification](quickstart.md#phase-3-v30-checkpoint)
- **T027:** The debug build compiled the Set List UI and themed previews. The JVM suite passed
  20/20 tests. The user approved the UI on 2026-11-29.
- **T028:** The debug build succeeded. All 20 JVM tests passed locally and all 27
  instrumentation tests passed on WayDroid Android 13 (API 33), with 0 skipped. The existing
  Profile navigation tests now exercise the live empty Set List and profile switch isolation.
  The user approved the single ViewModel factory and live Set List on 2026-11-29.
  Populated Set List and local-day rollover Compose coverage are scheduled for T033.
- **T029:** The debug build succeeded. All 20 JVM tests and 27 instrumentation tests passed,
  with 0 skipped. On WayDroid Android 13 (API 33), the populated preview showed the saved
  review date, the empty and zero-eligible previews explained study availability, and the
  set actions menu opened a named delete confirmation that could be canceled.
  After adding Start review, the debug build and both suites passed again. Android Studio
  rendered the 130% portrait and landscape previews with all action labels visible. The
  rendered button text contrast ranged from 5.87:1 to 11.09:1 across enabled and disabled states.
  The user approved the UI with the Edit labels on 2026-11-30.
- **T030:** The debug build, 20 JVM tests and 27 existing instrumentation tests passed.
  Three temporary smoke tests on WayDroid Android 13 (API 33) verified live card rows and
  saved dates, cancellation and retry of set deletion, stale-route fallback, and eligibility
  refresh on resume after a local-day change without a database write.
  The deletion observer smoke test passed after the T030 review changes. The user approved
  T030 on 2026-12-02.
- **T031:** The debug build and all 20 JVM tests passed. All 27 existing instrumentation
  tests and two temporary Compose smoke tests passed on WayDroid Android 13 (API 33).
  The smoke tests covered field validation, draft preservation after save failure and state
  restoration, and discard and card deletion confirmations. All nine themed previews rendered
  with the Android preview tooling. The keyboard covers part of the 130% landscape capture.
  After the set and card content refactor, the debug build, 20 JVM tests, 27 existing
  instrumentation tests, and three temporary Compose smoke tests passed again. The new smoke
  test verified that typing in Front leaves Back clear of errors until Back contains invalid
  input, while Save stays disabled until both faces are valid.
  After consolidating write feedback and simplifying the confirmation state, the debug
  build, 20 JVM tests, 27 existing instrumentation tests and two temporary Compose smoke
  tests passed. The smoke tests verified progress and failure feedback for saving and
  deleting, draft preservation, Back during writes, and restoration of each card dialog.
  All nine themed previews rendered again. The user approved T031 on 2026-12-03.
- **T032:** The debug build and all 20 JVM tests passed. All 27 existing instrumentation
  tests and four temporary editor navigation tests passed on WayDroid Android 13 (API 33).
  The editor tests verified creation and editing for sets and cards, discard and confirmed
  card deletion, the return destination for each form, stale and foreign route fallback,
  profile selector fallback, retry after an initial read failure, and draft preservation
  after a failed write.
  Editing card text preserved its saved review date.
  After the route and status revisions, the debug build, 20 JVM tests, 27 existing
  instrumentation tests and three temporary Compose tests passed. The tests verified all
  four editor modes, exact parent returns, stale-route fallback, Discard without an extra
  Room read, and loading and read retry. Both new previews rendered on Navy, with
  17.34:1 contrast for status text and 8.98:1 for action labels.
  After aligning the editor with Profile, Set List and Set Detail, the debug build,
  20 JVM tests, 27 existing instrumentation tests and five temporary Compose tests passed.
  The tests covered direct save results, draft preservation, cancellation and parent fallback.
  All eleven previews rendered through the screen entry point.
  After switching to four required Long path routes and aligning the loading and error layout,
  the debug build, 20 JVM tests, 27 existing instrumentation tests and five temporary Compose
  tests passed. The editor checks verified the IDs delivered by each route, the back-stack
  fallback, stale-route handling and the loading indicator and retry.
  The final profile-switch check verified that the Editor uses the newly selected profile with
  the same active NavGraph instance. The user approved T032 on 2026-12-05.
- **T033:** The debug APK and release manifest task succeeded. All 20 JVM tests and 30
  instrumentation tests passed, with zero skipped. The three new Compose tests covered
  owned sets and stale routes, invalid input and draft restoration with save and return,
  and next-day eligibility refresh with the saved schedule and review counts preserved.
  The user approved T033 and closed Phase 4 on 2026-12-06.
  [Phase 4 verification](quickstart.md#phase-4-v30-checkpoint)
- **T034:** The Graded Study UI for both modes and eight themed previews compiled in the
  debug build. All 20 JVM tests passed with zero skipped. The specified foreground and
  background color pairs range from 5.39:1 to 17.34:1. The user approved the Graded Study UI.
- **T035:** The study ViewModel reads its mode from the route arguments and loads its queue
  on initialization. The offline debug build passed, along with 20 JVM tests and all 30
  existing instrumentation tests on WayDroid Android 13 (API 33). Five temporary checks
  also passed with zero skipped. They verified frozen slots, read-only review, save rollback
  and retry, empty starts, immediate review results, and recovery from summary read failures.
  The temporary sources were removed. The user approved T035.
- **T036 UI:** The stateless Review Summary and its rated, zero-rating and landscape
  previews compiled. The offline debug build, all 20 JVM tests and 32 instrumentation
  tests passed on WayDroid Android 13 (API 33), with zero skipped. The two temporary
  Compose checks verified the totals, optional recall percentage and Done callback.
  The user approved the Review Summary UI.
- **T036 wiring:** Both study actions use the owned Set Detail and return to it from the
  shared summary. The offline debug build, all 20 JVM tests and 36 instrumentation tests
  passed on WayDroid Android 13 (API 33), with zero skipped. Six temporary Compose checks
  covered the exact return route, Back during saving, future-only read-only review,
  simulated state restoration, zero-rating exit, eligibility recheck, queue read failure,
  and foreign route fallback. The temporary sources were removed. After the final wiring
  review, the debug build, 20 JVM tests and 30 existing instrumentation tests passed again.
  The user approved T036.
- **T037:** The offline debug build passed. All 24 JVM and 35 instrumentation tests passed,
  with zero skipped, on the JVM and WayDroid Android 13 (API 33), respectively. Four new
  ViewModel tests and five new Compose tests cover both modes, rollback and retry,
  read-only review, empty entry and summary return. The user approved T037 and the Phase 5 checkpoint on 2026-12-07. [Phase 5 verification](quickstart.md#phase-5-v30-checkpoint)

- **T038:** Offline debug assembly and the release manifest task succeeded. XML reports
  confirmed 24/24 JVM tests and 35/35 instrumentation tests passed, with zero skipped,
  failures or errors. All device checks ran on WayDroid x86_64, Android 13 (API 33),
  model `WayDroid_x86_64_Device`, serial `192.168.240.112:5555`, build `TQ3A.230901.001`.
  The four-table Room v1 export matched the model. The release manifest and both backup
  rule files passed inspection. Gradle retains minSdk 24 and core library desugaring 2.1.5.
  JVM tests verified the November 24 → November 27 schedule and WayDroid tests verified
  Room persistence after reopen. The user waived the live API 24 calendar smoke.
  The user approved T038 and authorized T039.
  [T038 verification](quickstart.md#t038-final-verification)

- **T039:** The offline walkthrough passed on WayDroid Android 13 (API 33). A cold
  restart preserved both December 8 review dates and the third card’s eligibility.
  All four orientation and font-scale combinations preserved the editor draft and
  revealed card. Sampled controls were at least 58 × 48 dp, with a minimum measured
  text contrast of 5.60:1. The user approved T039 and closed Phase 6 on 2026-12-07.
  [SC-01–SC-06 results and measurements](quickstart.md#t039-offline-walkthrough-and-phase-6-checkpoint)

Follow the approved screen pattern for future wiring. Declare the sealed UI state alongside
its screen and use the same state-based entry point for previews and live content. Map write
results in the ViewModel and handle return navigation in the corresponding NavHost destination.
