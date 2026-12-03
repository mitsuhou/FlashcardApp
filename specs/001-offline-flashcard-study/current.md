# FlashcardApp MVP status

**2026-12-03 · Scope v3.0 · Phase 4 in progress.** The tracker shows **30 of 39 tasks
verified and approved**. The 9 remaining tasks are T031–T039 in Phases 4–6.
[Implementation tasks](tasks.md)

The user approved **T030**, the live Set Detail route and ViewModel. **T031**, the shared
Set/Card Editor UI and themed previews, is implemented and awaits user approval.

| Phase | ID range | Total | Verified and approved | Pending |
| --- | --- | ---: | ---: | --- |
| 1 · Project setup and shared configuration | T001–T005 | 5 | 5 | None |
| 2 · Database, repositories and shared foundations | T006–T023 | 18 | 18 | None |
| 3 · Local Profiles & Navigation | T024–T026 | 3 | 3 | None |
| 4 · Study Sets & Flashcards | T027–T033 | 7 | 4 | T031–T033 (3) |
| 5 · Graded Study & Summary | T034–T037 | 4 | 0 | T034–T037 (4) |
| 6 · Final Verification & Offline Demo | T038–T039 | 2 | 0 | T038–T039 (2) |
| **Total** | **T001–T039** | **39** | **30** | **9** |

## Evidence and remaining work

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
  All nine themed previews rendered again.
