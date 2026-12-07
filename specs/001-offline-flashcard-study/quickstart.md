# Quickstart — FlashcardApp v3.0 validation

The three dated records below preserve the original Phase 1 and Phase 2 results verbatim.
Their counts, schema and task references describe what was verified at the time.
Current tasks and pending checks begin at [Prepare and build](#prepare-and-build).

## Phase 1 verification

**Passed on 2026-11-22 (T001–T005).** The debug starter and instrumentation APK built with Gradle 9.5.0, daemon JDK 25.0.2, AGP 9.3.3, the Kotlin Compose plugin 2.2.10 and Java 11 bytecode. The app uses minSdk 24 and compile/target SDK 37.

| Check | Observed result |
| --- | --- |
| Dependencies | Inspected debug, JVM-test, instrumentation-test, KSP processor and desugaring classpaths with `:app:dependencies`. Navigation Compose 2.10.2, Lifecycle Compose 2.11.0, Room runtime/compiler 2.8.5, KSP 2.3.14, DataStore Preferences 1.3.0, coroutines Android/test 1.10.2 and desugaring 2.1.5 resolved. The final report had zero failed entries. |
| Compose and Room setup | Compose BOM 2026.02.01 applies to the app, debug tooling and instrumentation. The debug test host and Compose UI test library resolved to 1.11.2. KSP ran, and Room’s schema copy reported `NO-SOURCE`. T013 verifies the first generated schema when the database exists. |
| Release privacy | The merged release manifest sets `allowBackup=false` and references both rule files. Legacy backup, cloud backup and device transfer each exclude the database domain and the `files/datastore` directory. Its sole requested permission was the app-private dynamic-receiver permission. |
| Dark theme | Foreground/background contrast measured 5.87:1 for white on indigo, 17.34:1 for primary text on navy, and 10.41:1, 6.65:1 and 4.52:1 for primary, secondary and muted text on the card surface. Remembered and Forgot on the grade-action surface measured 5.60:1 and 6.78:1. All exceed 4.5:1. T048 measures the rendered controls. |
| Build and tests | `:app:assembleDebug`, `:app:assembleDebugAndroidTest`, `:app:testDebugUnitTest` and `:app:processReleaseMainManifest` succeeded. One starter JVM test passed. The debug and test APKs installed on an AOSP x86_64 Android 7.0 emulator (API 24, image revision 8), and the starter instrumentation test passed (1/1). |
| Starter launch | ADB reported API 24. Launching `com.example.flashcardapp/.MainActivity` with `am start -W` returned `Status: ok`. A subsequent `dumpsys activity activities` check showed MainActivity resumed. |

After verification, the temporary API 24 emulator shut down. Its virtual device directory, extracted system image and downloaded archive were removed.

## T013 database verification

On 2026-11-23, `./gradlew --offline :app:assembleDebug :app:testDebugUnitTest` built the debug APK and all 15 JVM tests passed. KSP generated the database and all three DAO implementations. The [exported v1 schema](../../app/schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json) matches the approved five tables, keys, indexes, nullability and defaults.

A host SQLite check using the exported SQL rejected a cross-profile group link and a duplicate session/card grade. Reopening the test file preserved its card and review. The database builder uses Room's default migration policy. This first schema establishes the baseline for future migration tests.

## Phase 2 foundation checkpoint

On 2026-11-24, the debug app and instrumentation APKs built offline. All 15 JVM tests and all 22 instrumentation tests passed on the checkpoint run. The device suites ran on WayDroid x86_64, Android 13 (API 33), with zero skipped tests.

- KSP generated the database and three DAO implementations. The exported v1 schema contains five tables and uses `(sessionId, cardId)` as the review log primary key.
- The merged debug manifest names `FlashcardApplication`. The activity wiring test resolved its container through the default ViewModel creation extras.
- Seven library tests, seven profile-selection tests and four queue tests passed. They cover ownership, cascades, restored selection, queue order and local-date eligibility.
- Both grade transaction tests passed. A forced failure during the schedule update rolled back the new log and preserved the previous grade. After retry, a conflicting repeat and file reopen, the session held one Remembered and one Forgot, with one of three cards still eligible that day. Concurrent conflicting submissions for one new card produced one log and one matching schedule update.

The checkpoint passed. T023 was approved, completing Phase 2 (T006–T023).

## Prepare and build

Use SDK Platform 37, Build Tools 36.0.0, Platform Tools and the repository's Gradle 9.5.0
wrapper with JDK 25. The app targets Java 11 bytecode and supports API 24. Use a disposable
phone emulator or development device for the pre-release schema reset and deletion checks.
Before running v3.0, use a clean development installation so it starts with the new
four-table Room v1 schema.

```sh
adb devices -l
adb shell getprop ro.build.version.sdk
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:processReleaseMainManifest --offline
./gradlew :app:connectedDebugAndroidTest --offline
```

For T038, use only the connected WayDroid Android 13 (API 33) target reported as `device`.
Count test cases, skips, failures and errors in the XML under `app/build/test-results/testDebugUnitTest/`
and `app/build/outputs/androidTest-results/connected/debug/`.
Inspect the four-table v1 JSON and merged manifest for release backup exclusions and
unnecessary network or shared-storage permissions. Verify minSdk 24 and core library desugaring in the build configuration. Use the existing
JVM rules for the November 24 rating and WayDroid Room tests for persistence after reopen.
The user waived the live API 24 calendar smoke. The Phase 1 API 24 starter launch is historical evidence.

## Phase checkpoints

| Phase | Evidence to record |
| --- | --- |
| 1 · T001–T005 | Approved historical starter build, tests, manifest and API 24 launch above. |
| 2 · T006–T023 | Four-table Room export, application/container wiring and focused JVM/Room suites. Check profile isolation, cascades, persisted selection, required set scope and atomic grade durability. |
| 3 · T024–T026 | Profile UI, validated selection into the Set List route, recovery and Back after switching. |
| 4 · T027–T033 | Owned Set List and Set Detail, the shared editor, validation and count refresh on a new local day. |
| 5 · T034–T037 | Single-set study, answer reveal, save/retry, summary totals and return to Set Detail. |
| 6 · T038–T039 | Debug build and suite results, merged manifest, desugaring configuration and WayDroid API 33 calendar coverage, plus the offline demo and accessibility observations. |

Record the relevant checks at each checkpoint and obtain approval before starting the next phase.

## Automated acceptance matrix

Use fixed local dates in tests and two profiles when checking isolation. Cover detailed
edge cases at the rules and storage boundaries and keep Compose checks representative.

| Level | Representative evidence | Tasks and coverage |
| --- | --- | --- |
| JVM rules and validation | Check all Remembered intervals and cap, Forgot, overdue and calendar boundaries, and zero/rounded summaries. Check blank, exact and over-limit set names and card faces, and trim or clear the set description. | T006–T007 · SC-02–SC-04 · NFR-06, NFR-08 |
| Room and DataStore | With separate profiles and identically named sets, try stale IDs and complete a started write after switching. Reopen files and verify selection recovery and exactly scoped profile/set/card cascades. Verify saved descriptions and schedule/history preservation on edits. | T020–T021 · SC-01, SC-02, SC-05 · NFR-02 |
| Room study | Seed multiple sets and profiles and check target-set counts, empty queue, date/ID ordering, future and forgotten cards, and eligibility on a new local day. Verify wrong-set and wrong-profile reads/writes, including zero summary contribution. Force a rollback, retry and submit competing grades. Reopen and verify the committed result. | T022–T023 · SC-03, SC-04 · NFR-02, NFR-08 |
| Profile and library UI | Exercise profile creation or switching and Back isolation, one invalid editor input, save/return and a count refresh without a database write. Check actual scope when live Set List is connected. | T026, T033 · SC-01–SC-03 · NFR-03, NFR-08 |
| Study ViewModel and Compose | Check answer reveal, frozen positions and skip, no grade triggered by recomposition, Exit/Back blocked during save, failure/retry, empty entry and Summary → Set Detail. Use a committed summary and a zero-grade case. | T037 · SC-03, SC-04 · NFR-03, NFR-08 |

## Offline course demo

Install the debug app on a clean disposable device. Enable airplane mode and turn off Wi-Fi
before first launch. Keep the app offline for the walkthrough and restart.

1. **Profiles and editing.** Create and select A. Its Set List opens directly. Create a
   set and three text cards. Edit one of them. Check a blank required field in the editor.
   Create and select B. Check that its Set List and Back do not expose A's data. Reselect A.
2. **Study and summary.** Open A's set. Reveal and rate one card Remembered and one Forgot.
   Confirm exit before rating the third. Verify 2 reviewed, 1 remembered, 1 forgot and 50%.
   Select Done. The same Set Detail opens with both saved next review dates and one eligible
   card. If both new cards were rated on the same local day, both are due tomorrow.
3. **Interruption and restart.** Start the remaining card and reveal it. Stop and relaunch
   the process before rating. Verify A restores to Set List, its set still has three cards
   and two saved next dates, and the third card is still eligible. Start a fresh queue and
   confirm exit before grading. Check that the summary has zero reviews and no percentage.
4. **Deletion.** Create a second disposable set with a card. Cancel deletion once and
   verify the set remains. Confirm deletion of that set and verify the original set remains.
   The Room suite verifies removal of the deleted cards and their logs.
5. **Accessibility and rotation.** Spot-check the editor, study and summary controls in
   portrait and landscape at both 100% and 130% font scale. Verify labels, both text-and-symbol
   ratings, scrolling, no clipping, 48 × 48 dp touch targets and rendered contrast of at
   least 4.5:1 for normal text and 3:1 for large text. Rotate with a draft and after answer
   reveal, then verify draft, card position, visible face and available controls. Complete
   the create → reveal → grade → Done path on the demo device.

Use the test suite for fixed dates, failure injection, duplicate commits and storage-level
cascades. The demo uses the actual device day. See the [UI acceptance](../../docs/6-ui-design/ui-description.md#9-accessibility-and-verification).

## v3.0 verification record

### Phase 2 v3.0 checkpoint

**Passed and approved on 2026-11-28.** Revalidation covered T006, T009, T011–T013,
T016–T018 and T020–T023. Phase 2 (T006–T023) is complete.

| Check | Result |
| --- | --- |
| Room v1 export | Four tables: `profiles`, `study_sets`, `flashcards` and `review_logs`. The exported schema matches the data model, with `identityHash = f4090c945947e676cea4597750c8defe`. |
| Debug build | `./gradlew :app:assembleDebug :app:testDebugUnitTest` succeeded and KSP regenerated the schema. |
| JVM unit tests | 15/15 passed, 0 skipped. |
| Instrumentation tests | `./gradlew :app:connectedDebugAndroidTest` succeeded on WayDroid x86_64, Android 13 (API 33). 23/23 passed, 0 skipped. |

### Phase 3 v3.0 checkpoint

**Passed and approved on 2026-11-29.** The user approved T026, closed Phase 3 (T024–T026)
and approved starting Phase 4 with T027.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:processReleaseMainManifest :app:connectedDebugAndroidTest --offline
```

| Check | Result |
| --- | --- |
| Build | The debug APK built and `processReleaseMainManifest` succeeded. |
| JVM unit tests | 20/20 passed, 0 skipped. Five [ProfileViewModel tests](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt) cover loading, read retry and restoration, explicit selection after creation, retry of the same ID after a selection failure, rename feedback and one-survivor recovery. |
| Instrumentation tests | 27/27 passed, 0 skipped on WayDroid x86_64, Android 13 (API 33). Four [Compose navigation tests](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt) verify first-run creation and selection, retry into the saved profile, explicit choice after deleting the active profile, and Back leaving the foreground after a switch with the previous stack cleared. |

### Phase 4 v3.0 checkpoint

**Verification passed on 2026-12-05.** The user approved T033 and the Phase 4
checkpoint on 2026-12-06, closing T027–T033.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:processReleaseMainManifest :app:connectedDebugAndroidTest --offline
```

| Check | Result |
| --- | --- |
| Build and release manifest | The debug APK built. The merged release manifest sets `allowBackup="false"` and declares no network or shared-storage permissions. |
| JVM unit tests | 20/20 passed with zero skipped. The existing validation and review rule tests cover the detailed boundaries. |
| Instrumentation tests | 30/30 passed with zero skipped on WayDroid x86_64, Android 13 (API 33). This includes the approved Phase 2 Room and DataStore tests. |
| Owned library and routes | The populated Set List showed only the active profile's set. A foreign Set Detail and stale or foreign Editor destinations returned to the active profile's list. |
| Editor validation and draft | A blank card face disabled Save. An injected write failure preserved the edited faces, which survived simulated Compose state restoration. The next save updated Room and returned to the originating Set Detail. |
| Local-day refresh | A future card showed zero eligible before the date change. With a test-process time-zone change and activity resume, Set Detail and Set List showed one eligible. The saved card, due date and seeded review counts stayed the same. |

[Phase 4 Compose tests](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt)

### Phase 5 v3.0 checkpoint

**Verification passed on 2026-12-06.** The user approved T037 and the Phase 5 checkpoint on
2026-12-07, closing T034–T037 and authorizing Phase 6 to begin with T038 only.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:connectedDebugAndroidTest --offline
```

| Check | Result |
| --- | --- |
| Debug build | The debug APK built successfully. |
| JVM tests | 24/24 passed with zero skipped. Four [study ViewModel tests](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt) cover frozen slots, skipped and later cards, reveal gating, read-only ratings, save failure and same-session retry, and empty queues. |
| Instrumentation tests | 35/35 passed with zero skipped on WayDroid x86_64, Android 13 (API 33). The run included the approved Phase 2 Room and DataStore tests and five new [study navigation tests](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt). |
| Start study | Simulated Compose state restoration kept the revealed card and triggered no grade. A held save blocked ratings, Exit and Back. A forced schedule-update failure rolled back the log and schedule. Retry and a second rating produced 50% recall, and Done returned to the originating Set Detail with the ungraded card still eligible. |
| Start review | Eligible and future cards appeared in creation-time and ID order. The summary used session ratings. The cards and all review log rows matched their original values after Done. A future-only set let the learner start Review and finish with zero ratings and no recall percentage. |
| Empty entry | An empty set offered Add card. A local-day change that made a card ineligible kept Start study on Set Detail with an explanation. |

### T038 final verification

**Verified on 2026-12-07. The user approved T038 and authorized T039.** The sole connected target was
`192.168.240.112:5555`, model `WayDroid_x86_64_Device`, product `lineage_waydroid_x86_64`,
Android 13 (API 33), build `TQ3A.230901.001`. ADB reported state `device` and SDK `33`.

| Check | Observed result |
| --- | --- |
| Offline build | Both Gradle commands in Prepare and build succeeded. Debug assembly and release manifest processing were up to date. The JVM suite was also explicitly rerun with the task option `--rerun`. |
| XML test reports | The five JVM XML files contained 24 passing cases. The connected XML contained 35 passing cases on WayDroid. Both suite totals and individual cases showed 0 skipped, 0 failures and 0 errors. |
| Room v1 export | The fields, nullability, keys and indexes matched the data model. `profiles`, `study_sets` and `flashcards` use autoincrement integer IDs. The three parent relationships cascade on deletion. `review_logs` uses primary key `(sessionId, cardId)`. The four secondary indexes cover `ownerId`, `(setId, createdAt, id)`, `(setId, dueDay, id)` and `cardId`. New cards default to stage 0 and a null due day (implicit SQLite default). |
| Merged release manifest | `allowBackup="false"`, `fullBackupContent="@xml/backup_rules"` and `dataExtractionRules="@xml/data_extraction_rules"`. Legacy backup, cloud backup and device transfer each exclude the database domain and the DataStore directory. The sole requested permission is the app’s signature-protected dynamic-receiver permission. No network or shared-storage permissions were requested. |
| API configuration | `app/build.gradle.kts` sets `minSdk = 24`, enables core library desugaring and uses `libs.desugar.jdk.libs`. The version catalog resolves that alias to `com.android.tools:desugar_jdk_libs:2.1.5`. |
| Calendar rules on JVM | `ReviewRulesTest` verified that remembering an overdue stage-1 card on November 24 advances it to stage 2 due November 27. |
| Device coverage | `ReviewQueueTest` checked local-day eligibility across zones and preserved the stored due day. `GradeCommitTest` retried a rolled-back grade, closed and reopened the database, and verified the saved stage 1, November 25 due date and session counts. `StudyNavigationTest` checked grading through the UI, rollback/retry and preservation of schedules in read-only review. |

The user waived the live API 24 calendar smoke. The only API 24 runtime evidence cited here
is the historical Phase 1 starter launch. No defects surfaced in the authorized T038 checks.

### T039 offline walkthrough and Phase 6 checkpoint

**2026-12-07 · WayDroid x86_64, Android 13 (API 33), `192.168.240.112:5555`.**
The package was absent before installation. ADB installed the debug APK and launched
MainActivity with airplane mode enabled and Wi-Fi disabled. The device clock was on
December 7 (UTC+07:00). WayDroid retained its virtual Ethernet connection for ADB.
The app has no Internet permission. A TCP socket check under the app UID returned
`Operation not permitted`.

| Criterion | Walkthrough observations and supporting tests |
| --- | --- |
| SC-01 · Offline ownership | Alpha created `Languages` and three cards. Selecting Beta opened an empty Set List. System Back left the app. Bringing it forward again showed Beta’s empty list. Reselecting Alpha restored its set. After a force-stop and cold launch, the app opened Alpha’s Set List with three cards. The approved navigation and Room suites cover stale and foreign IDs. |
| SC-02 · Editing | With only Front filled, tapping Save kept the editor open. Filling Back allowed Save. Editing `One` to `OneUpdated` updated the row and the study front. A disposable set saved with a one-character name, then with an 80-character name. Its card saved with a one-character front and a 2,000-character back. The T038 validation and Room suites cover over-limit inputs, clearing a blank description, and preserved schedules and logs after edits. |
| SC-03 · Scheduling | On December 7, Start study presented three eligible cards. After one Remembered and one Forgot rating, both rows displayed `Next review: Dec 8, 2026`. Start study then presented only the third card. T038’s rules, queue and navigation tests cover fixed-date intervals, stage cap, queue order and read-only review of future cards. |
| SC-04 · Grades and restart | Exiting before rating card 3 showed 2 reviewed, 1 remembered, 1 forgot and 50% recall. Done returned to `Languages` with 1 of 3 ready. After revealing the remaining card, a force-stop terminated the process. A cold launch with a new PID restored both saved dates and the single eligible card. Exiting a fresh queue before grading showed three zero counts and omitted Recall. T038 covered rollback, retry, competing submissions and read-only review. |
| SC-05 · Deletion | Canceling the disposable set’s named deletion returned to its detail with its card present. Confirming deletion removed the set from Alpha’s list. `Languages` retained its three cards and one eligible card. The T038 Room suite verified card, set and profile cascades, including review history and unrelated records. |
| SC-06 · Accessibility and rotation | The editor, revealed study card and rated summary were inspected in all four combinations below. Unsaved Front and Back text survived rotation. The revealed answer, card 1 of 3, rated count 0 and enabled ratings also survived. The 2,000-character answer wrapped and scrolled inside the card at 130% in landscape. A swipe moved the visible text from line0 to line49, with both labeled ratings still available. |

**Measurements.** The device reported 240 dpi (1.5 pixels per dp). Screenshots and
accessibility trees covered portrait (1080 × 1920 px) and landscape (1920 × 1080 px)
at 100% and 130% font scale. Target sizes use the clickable parent bounds. Contrast uses
relative luminance from foreground glyph pixels and their rendered background. All sampled
action labels were fully visible.

| Screen | Touch targets across the four configurations | Rendered text contrast |
| --- | --- | --- |
| Card editor | Save 608 × 48 dp. Cancel at least 68 × 48 dp. Each field was 608 dp wide and at least 112 dp high. | Save 5.87:1, Cancel 8.98:1, field text 17.34:1. |
| Revealed study card | Flip and Exit at least 58 × 48 dp. Each rating was 300 × 48 dp in portrait and 197.3 × 48 dp in landscape. | ✓ Remembered 5.60:1, ✕ Forgot 6.78:1, Flip and Exit 8.98:1, answer 10.41:1. |
| Rated summary | Done 608 × 48 dp. The counts, recall percentage and action were visible in all four configurations. | Done 5.87:1, result labels 6.65:1, values 10.41:1. |

The approved T038 checkpoint supplied 24 passing JVM tests and 35 passing WayDroid tests,
with zero skipped. T039 added the live walkthrough. T039 and the Phase 6 checkpoint await
user approval.
