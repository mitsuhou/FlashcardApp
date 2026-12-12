# FlashcardApp — Phân tích mã nguồn phục vụ bảo vệ đồ án

Tài liệu mô tả dự án Android tại trạng thái workspace được khảo sát. Các liên kết `#L…` dẫn đến dòng của snapshot mã nguồn, nên vị trí có thể dịch chuyển sau khi file được sửa. Mục 5 dùng đường dẫn tính từ thư mục gốc repository. Mục 11 có chỉ mục kiểm tra tên hàm và kiểu dữ liệu.

## Mục lục

1. [Tổng quan ứng dụng](#1-tổng-quan-ứng-dụng)
2. [Cấu trúc project và danh mục file](#2-cấu-trúc-project-và-danh-mục-file)
3. [Cấu hình build, manifest và resources](#3-cấu-hình-build-manifest-và-resources)
4. [Workflow từ thao tác đến dữ liệu](#4-workflow-từ-thao-tác-đến-dữ-liệu)
5. [Deep Dive từng file](#5-deep-dive-từng-file)
6. [Nghiệp vụ Study và Review](#muc-6)
7. [Cơ sở dữ liệu Room](#muc-7)
8. [Đối chiếu Android Basics with Compose](#8-đối-chiếu-android-basics-with-compose)
9. [Quyết định thiết kế](#9-quyết-định-thiết-kế)
10. [Hạn chế và vấn đề kỹ thuật](#10-hạn-chế-và-vấn-đề-kỹ-thuật)
11. [Coverage Checklist](#11-coverage-checklist)

## 1. Tổng quan ứng dụng

FlashcardApp giúp người học tạo bộ thẻ hai mặt và tự đánh giá khả năng nhớ trên một thiết bị Android. Mỗi profile là một không gian dữ liệu cục bộ. Ứng dụng dùng SQLite qua Room để lưu thư viện và điểm của Start study, Preferences DataStore để nhớ ID profile đã chọn, và UI Compose để điều khiển các luồng. Manifest nguồn không khai báo quyền Internet. Gradle vẫn có thể cần mạng để tải công cụ và dependency khi build.

| Hạng mục | Hành vi có trong build hiện tại | Căn cứ |
| --- | --- | --- |
| Profile | Tạo, chọn, đổi tên, xóa có xác nhận. Lần mở sau khôi phục lựa chọn nếu ID còn tồn tại. Tạo profile và chọn profile là hai thao tác. | [ProfileScreen.kt](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt), [ProfileRepository.kt](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt) |
| Thư viện | Danh sách bộ của profile, số thẻ và số thẻ đủ điều kiện. Chi tiết có tên, mô tả, danh sách mặt trước, ngày ôn đã lưu nếu có. Tạo, sửa, xóa bộ và thẻ văn bản. | [LibraryDao.kt](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt), [EditorViewModel.kt](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt) |
| Start study | Phiên trong một bộ, lấy thẻ chưa có lịch hoặc đến hạn, lật và tự đánh giá, lưu log và lịch, hiển thị tổng kết phiên. | [GradedStudyViewModel.kt](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt), [ReviewDao.kt](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt) |
| Start review | Dùng cùng màn hình và nút đánh giá với Study, duyệt mọi thẻ của bộ kể cả thẻ có lịch tương lai. Kết quả phiên nằm trong ViewModel. | [GradedStudyViewModel.kt](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L171) |
| Ngoài bản hiện tại | Calendar hoạt động, streak và thống kê theo ngày, ôn toàn profile, lịch sử phiên trên UI, đăng nhập/máy chủ/đồng bộ, AI, nhắc lịch, CSV. `ReviewLog.reviewedAt` là dữ liệu sự kiện, chưa có pipeline UI để tính các thống kê đó. | [Overview](../1-Overview.md), [FlashcardNavHost.kt](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt), [FlashcardDatabase.kt](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt) |

**Những thay đổi có bằng chứng.** [Constitution](../../.specify/memory/constitution.md) ghi giảm scope từ baseline cũ, chấp thuận thay schema phát triển bằng bốn bảng v1, rồi bổ sung chế độ Start review chỉ đọc vào scope. [Plan](../../specs/001-offline-flashcard-study/plan.md) mô tả khởi động phiên theo queue từ ReviewRepository. Code hiện tại tách kiểm tra số lượng ở Set Detail bằng LibraryRepository và đọc snapshot ID ở study destination bằng ReviewRepository, vì hai bước có thể diễn ra khác thời điểm. Sơ đồ giao diện cũ có thể khác giao diện hiện hành. Lịch sử commit `8183926` xác nhận thao tác lật đã chuyển từ nút riêng sang tap trực tiếp vào thẻ, kèm cập nhật test và resource. Commit `1d013a2` đổi launcher icon. Các kết quả Phase 6 trong `current.md` là bằng chứng lịch sử, có trước hai thay đổi đó. [Trạng thái SDD](../../specs/001-offline-flashcard-study/current.md), [Giao diện Study hiện tại](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L256)

### Các layer và hướng dữ liệu

- **UI và điều hướng.** `ui/navigation` quyết định route và back stack. Screen nhận UI state và callback; draft, menu và hộp thoại có thể giữ state giao diện trong Compose. ViewModel xử lý event và phát state, chủ yếu dùng `StateFlow`. Summary lấy số liệu từ ViewModel của phiên.
- **Data.** Repository điều phối truy cập Room và DataStore, chuẩn hóa chuỗi, chuyển kiểu ngày và công bố API theo nghiệp vụ. `data/local` chứa Entity, DAO, lớp RoomDatabase và kiểu projection. Việc xác thực ownership và giao dịch rating được thể hiện trong truy vấn và transaction, tại nơi dữ liệu được truy cập.
- **Các quy tắc Kotlin thuần.** `domain` gồm hai file quy tắc. Các hàm này được UI và data gọi trực tiếp; project dùng chung một module `:app`.
- **Khởi tạo dependency.** `FlashcardApplication` sở hữu `AppContainer` theo process. Activity dựng composition. Factory lấy repository từ container và cung cấp SavedStateHandle khi ViewModel cần route arguments.

```mermaid
flowchart LR
    OS["Android OS"] --> App["FlashcardApplication"]
    OS --> Activity["MainActivity"]
    App --> DI["AppContainer"]
    Activity --> Nav["FlashcardNavHost"]
    Nav --> Factory["AppViewModelFactory"]
    Factory --> DI
    Nav --> Screen["Screen Compose"]
    Screen -->|"callback sự kiện"| VM["Screen ViewModel"]
    VM -->|"UI State qua StateFlow"| Nav
    VM -->|"ID và thao tác"| Repo["Profile / Library / Review Repository"]
    Repo -->|"Flow hoặc kết quả suspend"| VM
    Repo --> Dao["DAO"]
    Dao --> DB[("SQLite qua Room")]
    Repo --> Pref[("Preferences DataStore")]
    Screen --> Rules["Quy tắc Kotlin"]
    VM --> Rules
    Repo --> Rules
    Dao --> Rules
```

Đây là MVVM theo cách tổ chức của project, kết hợp Unidirectional Data Flow ở đường sự kiện/state, State Hoisting cho các Screen, Repository Pattern và manual DI. Ví dụ, một nút Save chỉ phát callback. ViewModel chuyển `Busy` rồi gọi repository. Khi Room ghi xong, các màn hình quan sát dữ liệu nhận emission mới và Compose hiển thị lại. Flow dùng cho quan sát, `suspend` dùng cho thao tác bất đồng bộ một lần. Phiên học giữ queue, vị trí và mặt thẻ trong bộ nhớ ViewModel; Room giữ bản ghi đã commit. Các repository hiện là class cụ thể. DAO được truyền vào qua constructor; kiểm thử có thể đưa implementation DAO thử nghiệm vào repository.

## 2. Cấu trúc project và danh mục file

```text
FlashcardApp/
├── AGENTS.md, .gitignore
├── build.gradle.kts, settings.gradle.kts, gradle.properties
├── gradlew, gradlew.bat
├── gradle/
│   ├── libs.versions.toml, gradle-daemon-jvm.properties
│   └── wrapper/                      properties và JAR của Gradle Wrapper
├── app/
│   ├── build.gradle.kts, .gitignore
│   ├── schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml, keepRules/rules.keep, ic_launcher-playstore.png
│       │   ├── java/com/example/flashcardapp/
│       │   │   ├── AppContainer.kt, AppViewModelFactory.kt, FlashcardApplication.kt, MainActivity.kt
│       │   │   ├── data/             LibraryRepository, ProfileRepository, ReviewRepository
│       │   │   │   └── local/        Flashcard, Profile, StudySet, ReviewLog, FlashcardDatabase,
│       │   │   │                    LibraryDao, ProfileDao, ReviewDao
│       │   │   ├── domain/           LibraryValidation, ReviewRules
│       │   │   └── ui/
│       │   │       ├── library/      Editor, SetDetail, SetList: Screen và ViewModel
│       │   │       ├── navigation/   FlashcardNavHost
│       │   │       ├── profile/      ProfileScreen, ProfileViewModel
│       │   │       ├── study/        GradedStudyScreen, GradedStudyViewModel, ReviewSummaryScreen
│       │   │       └── theme/        Color, Theme, Type
│       │   └── res/                 values, xml, drawable, mipmap-anydpi-v26,
│       │                            mipmap-mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi
│       ├── test/java/com/example/flashcardapp/
│       │   ├── ExampleUnitTest.kt
│       │   ├── domain/               LibraryValidationTest, ReviewRulesTest
│       │   └── ui/{profile,study}/   ProfileViewModelTest, GradedStudyViewModelTest
│       └── androidTest/java/com/example/flashcardapp/
│           ├── AppContainerTest.kt, ExampleInstrumentedTest.kt
│           ├── data/                 GradeCommitTest, LibraryIntegrityTest, ProfileSelectionTest, ReviewQueueTest
│           └── ui/{library,profile,study}/
│                                      LibraryNavigationTest, ProfileNavigationTest, StudyNavigationTest
├── docs/                             yêu cầu, business rules, UI design, defense
├── specs/001-offline-flashcard-study/  spec, plan, research, data-model, tasks, current, quickstart, checklists
├── presentation/                     script Python, requirements, outline, speaker notes, slide và assets
└── .specify/memory/constitution.md    nguyên tắc SDD
```

| Package hoặc thư mục | Trách nhiệm và hướng phụ thuộc |
| --- | --- |
| `com.example.flashcardapp` | Điểm vào do manifest gọi, manual DI và factory. Root biết Android, Room/DataStore, repository và ViewModel. UI gọi factory làm mặc định. |
| `data` | Điểm vào truy cập dữ liệu của ViewModel. Dùng `data.local`, domain và DataStore; test sử dụng cùng logic. |
| `data.local` | Nơi Room sinh implementation cho database/DAO; Entity ánh xạ bảng. Repository gọi DAO; một số Entity/projection được ViewModel và UI nhận trực tiếp. `ReviewDao` dùng hàm lịch trong domain. |
| `domain` | Quy tắc nhập văn bản, lịch và tỷ lệ nhớ viết bằng Kotlin/JDK. Được UI, repository, DAO và JVM test dùng. |
| `ui.profile` | Hiển thị, quản lý profile và phát profile active. Dùng ProfileRepository và domain, NavHost lấy state cho toàn graph. |
| `ui.library` | Danh sách bộ, chi tiết và Editor. Dùng LibraryRepository, projections, quy tắc kiểm tra, theme và `StudyMode`. NavHost gọi các màn hình từ route tương ứng. |
| `ui.study` | Hiển thị thẻ, điều phối phiên, tổng kết. Dùng ReviewRepository, domain, SessionCounts và theme. NavHost gọi Study và Summary tại cùng destination. |
| `ui.navigation` | Ghép các package UI, Factory, lifecycle và Navigation Compose. MainActivity và Compose tests dùng NavHost. |
| `ui.theme` | Color scheme và typography Compose dùng bởi Activity và Preview; phụ thuộc Compose Material 3. |
| `res/values`, `res/xml`, `res/drawable`, `res/mipmap*`, `keepRules` | String, theme Android, quy tắc sao lưu, đồ họa/icon theo API/mật độ và hook R8; manifest, Compose UI, Android resource compiler và AGP dùng theo từng file. |
| `app/src/test` | JUnit chạy trên máy build, kiểm tra domain và ViewModel bằng DAO giả, coroutine test hoặc DataStore thử nghiệm. |
| `app/src/androidTest` | AndroidJUnitRunner chạy trên thiết bị. `data` kiểm tra Room/DataStore, `ui` kiểm tra điều hướng/render qua Compose semantics, package gốc kiểm tra wiring và context app. |
| `gradle`, `gradle/wrapper`, `app/schemas` | Khóa phiên bản, bootstrap Gradle/toolchain và snapshot cấu trúc SQLite để kiểm chứng schema; tooling build dùng chúng. |
| `docs`, `specs`, `.specify/memory` | Tài liệu sản phẩm, quy tắc, quyết định, chứng cứ thực hiện và kiểm thử. Dùng làm ngữ cảnh để so với runtime. |
| `presentation` | Tư liệu bảo vệ hiện có trong workspace. Phần mã và yêu cầu Python phục vụ dựng PowerPoint, xem mục 5.47. |

**Phạm vi loại trừ.** Thư mục `app/build`, `build`, `.gradle`, `.kotlin`, `.idea`, `.git`, `local.properties` chứa sản phẩm sinh tự động, cache, metadata hoặc đường dẫn máy. `.agents`, `.codex`, `.aws` và phần tooling/template cài đặt riêng trong `.specify` thuộc môi trường làm việc. JAR Wrapper, PNG, WEBP, PPTX và ảnh thiết kế là binary; vai trò resource được nêu nhưng nội dung binary nằm ngoài phân tích. Các lớp Room/KSP, lớp `R`, merged manifest và report build là đầu ra. Ngoại lệ có chủ đích là schema Room `1.json` và file tiêu chí daemon JVM vì hai file này được lưu trong repository và cần cho giải thích schema/toolchain. Các tài liệu yêu cầu và thiết kế được đọc để đối chiếu, danh mục ký hiệu chỉ tính source và cấu hình nằm trong phạm vi.

### Danh mục file

Tên ở cột đầu liên kết tới mục phân tích hoặc file. Đường dẫn tính từ gốc project của mỗi file Kotlin cũng có ở mục 5. Các dòng test ghi đối tượng được kiểm tra và dependency trực tiếp.

| File | Vai trò | Được sử dụng bởi | Phụ thuộc vào | Giải thích chi tiết |
| --- | --- | --- | --- | --- |
| [`FlashcardApplication.kt`](#file-1) | Application cấp process | Manifest, factory | Application, Room, Preferences DataStore | Container lazy được dựng ở lần đọc đầu tiên. |
| [`AppContainer.kt`](#file-2) | Ghép dependency local | FlashcardApplication, factory, test | FlashcardDatabase, DataStore, ba repository | Lấy ba DAO từ một database. |
| [`MainActivity.kt`](#file-3) | Launcher và gốc UI | Android OS theo manifest | ComponentActivity, Compose, theme, NavHost | Bật edge-to-edge rồi đặt content. |
| [`AppViewModelFactory.kt`](#file-4) | Factory ViewModel dùng chung | FlashcardNavHost | CreationExtras, SavedStateHandle, AppContainer | Chọn repository và route arguments theo kiểu VM. |
| [`FlashcardNavHost.kt`](#file-5) | Graph, owner guard, back stack | MainActivity, Compose test | Navigation Compose, lifecycle, factory, screens, VM | Điều phối navigation do state/callback ở một host. |
| [`ProfileRepository.kt`](#file-6) | Profile CRUD và selection | ProfileViewModel, AppContainer | ProfileDao, DataStore, LibraryValidation | Room giữ profile, Preferences giữ ID đã xác minh. |
| [`LibraryRepository.kt`](#file-7) | Scope và validation thư viện | Set List, Set Detail, Editor VM | LibraryDao, Entity/projection, LibraryValidation | Trim/validate và trả Flow hoặc kết quả ghi. |
| [`ReviewRepository.kt`](#file-8) | API phiên theo set | GradedStudyViewModel, test | ReviewDao, ReviewRules, java.time | Chuyển timestamp, ngày lịch và đọc lại eligibility. |
| [`FlashcardDatabase.kt`](#file-9) | Database singleton | FlashcardApplication, test | Room, bốn Entity, ba DAO | Room v1; ba accessor trừu tượng và builder dùng applicationContext. |
| [`Profile.kt`](#file-10) | Entity người học | ProfileDao, Room, ProfileRepository | Room annotations | Khóa tự tăng, tên và thời điểm tạo. |
| [`StudySet.kt`](#file-11) | Entity bộ thẻ | LibraryDao, Room, LibraryRepository | Profile, Room annotations | Chủ sở hữu theo FK; mô tả tùy chọn. |
| [`Flashcard.kt`](#file-12) | Entity thẻ | LibraryDao, ReviewDao, Room, Study VM | StudySet, Room annotations | Hai mặt, ngày tạo, stage và dueDay. |
| [`ReviewLog.kt`](#file-13) | Entity điểm Study | Room, ReviewDao qua SQL | Flashcard, ReviewGrade, Room annotations | PK phiên/thẻ và timestamp; cascade theo thẻ. |
| [`ProfileDao.kt`](#file-14) | SQL profile | ProfileRepository, Room, test | Profile, Room, Flow | Quan sát danh sách, đọc ID và ghi/xóa. |
| [`LibraryDao.kt`](#file-15) | SQL set/card và projection | LibraryRepository, Room, test | StudySet, Room, Flow | Owner filter và đếm bằng JOIN/aggregate. |
| [`ReviewDao.kt`](#file-16) | SQL queue/log, transaction | ReviewRepository, Room, test | Flashcard, ReviewRules, Room, Flow | Kiểm sở hữu, chống lặp và cập nhật lịch cùng log. |
| [`LibraryValidation.kt`](#file-17) | Kiểm tra và chuẩn hóa text | Forms, repositories, JVM test | Kotlin String | Chính sách trim, giới hạn và mô tả rỗng. |
| [`ReviewRules.kt`](#file-18) | Lịch và recall thuần | ReviewDao/Repository, Set Detail VM, Summary, test | LocalDate, Kotlin Math | Eligibility, ladder và làm tròn qua roundToInt. |
| [`ProfileScreen.kt`](#file-19) | Render/quản lý profile | NavHost, Preview | Compose, Material 3, strings, LibraryValidation | Danh sách và draft, xác nhận và phản hồi lỗi. |
| [`SetListScreen.kt`](#file-20) | Render danh sách bộ | NavHost, Preview | Compose, SetWithCounts, strings | Hiển thị chủ, số thẻ và callback mở route. |
| [`SetDetailScreen.kt`](#file-21) | Render bộ và thao tác | NavHost, Preview | Compose, LocalDate, StudyMode, strings | Hiển thị thẻ/lịch, Start và menu xóa/sửa. |
| [`EditorScreen.kt`](#file-22) | Form tạo/sửa bộ hoặc thẻ | EditorDestination, Preview | Compose, LibraryValidation, strings | Nháp saveable, lỗi nhập, xác nhận discard/delete. |
| [`GradedStudyScreen.kt`](#file-23) | Render thẻ, chấm và Exit | GradedStudyDestination, Preview | Compose, ReviewGrade, SessionCounts, strings | Tap card, khóa controls đang ghi, dialog Exit. |
| [`ReviewSummaryScreen.kt`](#file-24) | Render số liệu phiên | GradedStudyDestination, Preview | Compose, SessionCounts, recallRatePercent | Số reviewed và tỷ lệ khi xác định. |
| [`Color.kt`](#file-25) | Hằng màu Compose | Theme, các Screen | Compose Color | Light foreground và dark surfaces, màu đánh giá. |
| [`Theme.kt`](#file-26) | Material3 color scheme | Activity, Compose Preview | Color.kt, Type.kt, Compose Material3 | Bao content trong theme dùng palette cố định. |
| [`Type.kt`](#file-27) | Typography Compose | FlashcardAppTheme | Compose Typography, TextStyle và font | Cấu hình bodyLarge, còn lại mặc định. |
| [`ProfileViewModel.kt`](#file-28) | State và write profile | Factory, host, JVM test | ProfileRepository, Profile UI types, coroutine | Ghép danh sách/ID, khóa ghi và phát phản hồi. |
| [`SetListViewModel.kt`](#file-29) | State danh sách bộ | Factory, NavHost | LibraryRepository, Lifecycle, Flow, LocalDate | Loading/Ready/Error và refresh khi subscribe lại. |
| [`SetDetailViewModel.kt`](#file-30) | State chi tiết, xóa và mở phiên | Factory, NavHost | LibraryRepository, StudyMode, Flow | Combine data, ngày, deletion, study-start state. |
| [`EditorViewModel.kt`](#file-31) | Khởi tạo/ghi form | Factory, EditorDestination | LibraryRepository, validation, SavedStateHandle | Bốn biến thể route dùng cùng API save/delete. |
| [`GradedStudyViewModel.kt`](#file-32) | Vòng đời Study/Review | Factory, GradedStudyDestination, JVM test | ReviewRepository, UUID, LocalDate, Flow | Freeze IDs, lật, chấm, retry và tổng kết. |
| [`ExampleUnitTest.kt`](#file-33) | Smoke JVM mẫu | JUnit | JUnit assert | Xác minh phép cộng demo. |
| [`LibraryValidationTest.kt`](#file-34) | Test giới hạn và trim | JUnit | LibraryValidation | Bao phủ profile, set, mô tả/mặt thẻ. |
| [`ReviewRulesTest.kt`](#file-35) | Test lịch và recall | JUnit | ReviewRules, LocalDate | Bao phủ due, ladder, reset, góc lịch và tỷ lệ. |
| [`ProfileViewModelTest.kt`](#file-36) | Test hành vi Profile VM | JUnit | Coroutine test, ProfileRepository, fake DAO, DataStore | Kiểm selection, đọc/ghi, retry và lỗi. |
| [`GradedStudyViewModelTest.kt`](#file-37) | Test hành vi phiên | JUnit | Coroutine test, fake DAO qua repository, SavedStateHandle | Kiểm freeze slot, lỗi chấm, review read-only và empty. |
| [`ExampleInstrumentedTest.kt`](#file-38) | Smoke Android mẫu | AndroidJUnitRunner | AndroidX test, app context | Xác minh package runtime. |
| [`AppContainerTest.kt`](#file-39) | Smoke dependency | AndroidJUnitRunner | Application, container, repository | Xác minh wiring với context ứng dụng. |
| [`GradeCommitTest.kt`](#file-40) | Tích hợp transaction Study | AndroidJUnitRunner | Room, ReviewRepository/DAO, SQLite trigger | Kiểm key trùng, concurrency và rollback. |
| [`LibraryIntegrityTest.kt`](#file-41) | Tích hợp thư viện/cascade | AndroidJUnitRunner | Room, repositories, DAO | Kiểm CRUD, ownership, bảo toàn lịch và xóa dây chuyền. |
| [`ProfileSelectionTest.kt`](#file-42) | Tích hợp profile-selection | AndroidJUnitRunner | Room, DataStore, ProfileRepository | Kiểm lựa chọn bền, mất ID và ghi tại scope. |
| [`ReviewQueueTest.kt`](#file-43) | Tích hợp queue/schedule | AndroidJUnitRunner | Room, ReviewRepository, LocalDate | Kiểm thứ tự, hạn, scope và totals. |
| [`LibraryNavigationTest.kt`](#file-44) | UI test thư viện/editor | Compose JUnit4 | NavHost, Room, DataStore, ngày và lifecycle thử nghiệm | Kiểm ownership, draft và resume đổi ngày. |
| [`ProfileNavigationTest.kt`](#file-45) | UI test selector và chuyển owner | Compose JUnit4 | NavHost, Room, DataStore | Kiểm đổi profile, restore selection và back stack. |
| [`StudyNavigationTest.kt`](#file-46) | UI test Study/Review/tổng kết | Compose JUnit4 | NavHost, Room, DataStore, gate/trigger | Kiểm tương tác thật, retry, read-only và exit. |
| [`settings.gradle.kts`](../../settings.gradle.kts) | Settings Gradle | Gradle | Plugin resolution, module discovery | Google, Maven Central, Plugin Portal, Foojay, :app. |
| [`build.gradle.kts`](../../build.gradle.kts) | Plugin root | Gradle | Version Catalog | Bốn alias apply false. |
| [`app/build.gradle.kts`](../../app/build.gradle.kts) | Build module Android | AGP, Room, KSP, Compose | Catalog, SDK, desugar | SDK 24/37, test runner, dependency và schema directory. |
| [`gradle/libs.versions.toml`](../../gradle/libs.versions.toml) | Version Catalog | Gradle Kotlin DSL | Plugin/dependency tọa độ Maven | Pin phiên bản và alias; BOM cho Compose. |
| [`gradle.properties`](../../gradle.properties) | Tùy chọn Gradle | Gradle daemon | Java và Gradle | Heap, UTF-8, configuration cache, style. |
| [`gradle/gradle-daemon-jvm.properties`](../../gradle/gradle-daemon-jvm.properties) | Tiêu chí JDK daemon | Gradle và Foojay | JDK 25, URL theo nền tảng | Metadata toolchain dùng khi dựng project. |
| [`gradle/wrapper/gradle-wrapper.properties`](../../gradle/wrapper/gradle-wrapper.properties) | Gradle distribution | Wrapper JAR | Gradle distribution service | Gradle 9.5.0, hash, timeout và đường cache. |
| [`gradlew`](../../gradlew) | Launcher POSIX | Developer và CI | Shell, Java, Wrapper JAR | Tìm đường dẫn project rồi chuyển arguments sang JVM. |
| [`gradlew.bat`](../../gradlew.bat) | Launcher Windows | Developer và CI | cmd, Java, Wrapper JAR | Tương đương cho Windows và chuyển exit code. |
| [`.gitignore`](../../.gitignore) | Bộ lọc root | Git | Git ignore patterns | Loại output và metadata theo pattern. |
| [`app/.gitignore`](../../app/.gitignore) | Bộ lọc module | Git | Git ignore patterns | Loại app/build. |
| [`app/src/main/keepRules/rules.keep`](../../app/src/main/keepRules/rules.keep) | Vị trí keep rules | AGP/R8 | Cú pháp R8 | Template toàn comment ở build hiện tại. |
| [`app/src/main/AndroidManifest.xml`](../../app/src/main/AndroidManifest.xml) | Điểm vào Android | OS, manifest merger | Application, Activity, styles, icons, backup XML | Launcher, privacy/backup flags, allow RTL và adjustResize. |
| [`app/src/main/res/values/strings.xml`](../../app/src/main/res/values/strings.xml) | Chuỗi mặc định | Compose, manifest | Android Resources | Label, validation, dialog, plurals và format. |
| [`app/src/main/res/values/colors.xml`](../../app/src/main/res/values/colors.xml) | Màu XML template | Resource compiler | Android Resources | Bảy màu; Compose dùng palette Kotlin. |
| [`app/src/main/res/values/themes.xml`](../../app/src/main/res/values/themes.xml) | Window theme | Manifest | Android framework style | Material Light NoActionBar. |
| [`app/src/main/res/xml/backup_rules.xml`](../../app/src/main/res/xml/backup_rules.xml) | Legacy backup rules | Manifest/Android backup | Database, file datastore path | Exclude cả hai kho người dùng. |
| [`app/src/main/res/xml/data_extraction_rules.xml`](../../app/src/main/res/xml/data_extraction_rules.xml) | Extraction rules | Manifest/Android backup | Cloud và transfer domains | Exclude cả hai kho trong cả hai nhánh. |
| [`app/src/main/res/drawable/ic_launcher_background.xml`](../../app/src/main/res/drawable/ic_launcher_background.xml) | Nền biểu tượng | Adaptive icon | Vector drawable | Nền màu và grid 108 dp. |
| [`app/src/main/res/drawable/ic_launcher_foreground.xml`](../../app/src/main/res/drawable/ic_launcher_foreground.xml) | Vector foreground template | Resource compiler | Vector và gradient | Adaptive XML hiện dùng mipmap foreground. |
| [`app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`](../../app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml) | Adaptive icon | Manifest/launcher API 26+ | Drawable nền, mipmap foreground | Fore/mono cùng mipmap foreground. |
| [`app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`](../../app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml) | Adaptive round icon | Manifest/launcher API 26+ | Drawable nền, mipmap foreground | Cùng cấu hình layers với adaptive thường. |
| [`app/schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json`](../../app/schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json) | Schema v1 xuất ra | Room schema tooling và tài liệu | Entity, export Room/KSP | DDL, identity hash, indices, FK và các trường. |
| [`presentation/generate_presentation.py`](../../presentation/generate_presentation.py) | Dựng slide bảo vệ | Developer chạy Python | python-pptx, Pillow, assets và captions | Tool bên ngoài APK, phân tích ở mục 5.47. |
| [`presentation/requirements.txt`](../../presentation/requirements.txt) | Dependency script slide | pip/môi trường Python | python-pptx, Pillow | Cài các thư viện công cụ trình chiếu. |

## 3. Cấu hình build, manifest và resources

### Toolchain và cách build

- [settings.gradle.kts](../../settings.gradle.kts#L1) cấu hình ba nguồn plugin, lọc Google Maven theo nhóm Android/Google/AndroidX và dùng plugin Foojay resolver 1.0.0. Dependency của module tra Google Maven và Maven Central. `FAIL_ON_PROJECT_REPOS` buộc khai báo repository tập trung. `include(":app")` tạo graph một module.
- [build.gradle.kts](../../build.gradle.kts#L2) đăng ký alias AGP, Compose Compiler, Room và KSP với `apply false`; [app/build.gradle.kts](../../app/build.gradle.kts#L1) áp dụng bốn plugin. AGP 9.3.3 cung cấp Kotlin tích hợp theo quyết định toolchain. `namespace` xác định package của lớp Android sinh như `R`; `applicationId` là ID bản cài, cả hai là `com.example.flashcardapp`.
- Android compile/target SDK 37, minSdk 24, app version code 1 và name 1.0. Java source/target 11 và core library desugaring giúp dùng phần API `java.time` được hỗ trợ trên Android cũ. JDK 25 là tiêu chí **daemon Gradle**, khác với target của app. Release tắt optimization. Compose build feature bật. KSP chạy compiler Room, Room plugin xuất schema vào `app/schemas`. Runner device test là `androidx.test.runner.AndroidJUnitRunner`. [Cấu hình module](../../app/build.gradle.kts#L8), [Daemon JVM](../../gradle/gradle-daemon-jvm.properties#L12)
- [Version Catalog](../../gradle/libs.versions.toml) gom `[versions]`, `[libraries]` và `[plugins]`. Pin trực tiếp là AGP 9.3.3, Kotlin Compose plugin 2.2.10, KSP 2.3.14, Room 2.8.5, Navigation 2.10.2, Lifecycle 2.11.0, DataStore 1.3.0, coroutines 1.10.2, desugar 2.1.5, Activity Compose 1.13.0 và Core KTX 1.19.1. Compose BOM 2026.02.01 điều phối phiên bản Compose UI, Graphics, Material 3, tooling và Compose UI test. JUnit 4.13.2 chạy test JVM; AndroidX JUnit 1.3.0 và Espresso 3.7.0 thuộc test thiết bị. `ksp` là cấu hình bộ xử lý, `testImplementation` và `androidTestImplementation` tách hai source set, `debugImplementation` cung cấp UI tooling và test manifest cho debug.
- [gradle.properties](../../gradle.properties) cấp tối đa 2 GiB heap cho daemon, đặt UTF-8 và bật configuration cache. `kotlin.code.style=official` ghi lựa chọn style. Parallel mode chỉ có ở comment. [gradle-daemon-jvm.properties](../../gradle/gradle-daemon-jvm.properties) lưu JDK 25 và URL theo OS/kiến trúc từ Foojay.
- [gradlew](../../gradlew#L67) xác định `APP_HOME`, xử lý symlink/OS, chọn Java từ `JAVA_HOME` hoặc PATH, gom JVM options bằng `xargs` và exec Wrapper JAR với arguments của người gọi. [gradlew.bat](../../gradlew.bat#L25) dùng quy trình tương tự trên Windows qua batch label và bảo toàn exit code. Hai launcher dùng JVM mặc định Xmx/Xms 64 MiB cho Wrapper. [Wrapper properties](../../gradle/wrapper/gradle-wrapper.properties) pin Gradle 9.5.0 binary distribution, checksum SHA-256, timeout 10 s, kiểm tra URL và cache ở `GRADLE_USER_HOME/wrapper/dists`. JAR là binary bootstrap.
- [rules.keep](../../app/src/main/keepRules/rules.keep) chỉ chứa comment và ví dụ WebView bị comment. [Ignore gốc](../../.gitignore) và [ignore module](../../app/.gitignore) điều khiển Git (build outputs, metadata, file máy); Gradle không lấy cấu hình build từ chúng.

### Manifest và Android resources

- `<application android:name=".FlashcardApplication">` đăng ký Application custom. `.MainActivity` có `MAIN` + `LAUNCHER` và `exported=true` để launcher mở. `adjustResize` là cấu hình cửa sổ khi bàn phím xuất hiện; Compose Editor còn xử lý phần inset/scroll. App label, icon, round icon, hỗ trợ RTL và window theme được tham chiếu ngay tại manifest. Mã nguồn hiện có một Activity launcher. [AndroidManifest.xml](../../app/src/main/AndroidManifest.xml#L4)
- Backup bị tắt bằng `allowBackup=false`. File cho backup kiểu cũ loại toàn bộ domain database và `file/datastore`; file cho Android mới khai báo cùng quy tắc cho cloud backup và device transfer. Đây là cấu hình trong APK; kiểm chứng trên phiên bản/thiết bị cụ thể được ghi riêng trong quickstart lịch sử. [backup_rules.xml](../../app/src/main/res/xml/backup_rules.xml), [data_extraction_rules.xml](../../app/src/main/res/xml/data_extraction_rules.xml)
- `themes.xml` đặt window theme Android kế thừa `android:Theme.Material.Light.NoActionBar`; thanh tiêu đề do Compose dựng. Color scheme Compose dùng `ui/theme/Color.kt` và `Theme.kt`. Bảy mục màu template trong `colors.xml` hiện không có tham chiếu ở source app. [themes.xml](../../app/src/main/res/values/themes.xml), [colors.xml](../../app/src/main/res/values/colors.xml)
- `strings.xml` cung cấp label, hint, validation, trạng thái đọc/ghi, Retry, dialog và mô tả hành động cho sáu màn hình. Nhóm `profile_*`, `set_list_*`, `set_detail_*`, `editor_*`, `graded_study_*`, `review_summary_*` map tới từng màn hình tương ứng. `set_list_card_counts` dùng cùng lúc số tổng làm `quantity` và hai tham số format tổng/đủ điều kiện. `%1$s` nhận tên hoặc ngày đã định dạng, `%1$d` là số nguyên và `%%` render dấu %. Locale có thể ảnh hưởng format do Android và `DateTimeFormatter` thực hiện. Resource mặc định viết tiếng Anh. [strings.xml](../../app/src/main/res/values/strings.xml)
- Hai adaptive icon XML trong `mipmap-anydpi-v26` dùng cùng `drawable/ic_launcher_background` và `mipmap/ic_launcher_foreground` cho foreground/monochrome. Background là vector màu và lưới. Vector foreground template trong `drawable` tồn tại riêng; XML adaptive hiện trỏ đến resource cùng basename thuộc loại `mipmap`. Các thư mục `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}` là các biến thể bitmap theo mật độ cho `ic_launcher`, `ic_launcher_round`, `ic_launcher_foreground`. `app/src/main/ic_launcher-playstore.png` là asset ngoài thư mục `res`; manifest trỏ đến mipmap. [Adaptive icon](../../app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml), [Round adaptive icon](../../app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml), [Vector nền](../../app/src/main/res/drawable/ic_launcher_background.xml), [Vector foreground](../../app/src/main/res/drawable/ic_launcher_foreground.xml)
- `app/schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json` là bản export version 1 do Room tạo, mô tả setup SQL, fields, keys, indices và identity hash. Lớp `FlashcardDatabase` và annotations trên Entity/DAO quyết định runtime, schema export cho người đọc đối chiếu DDL và phục vụ công cụ schema. [Schema v1](../../app/schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json)

## 4. Workflow từ thao tác đến dữ liệu

### 4.1 Khởi động, tạo/chọn hồ sơ và chuyển profile

```mermaid
sequenceDiagram
    actor User as Người học
    participant OS as Android OS
    participant App as FlashcardApplication
    participant Nav as MainActivity và NavHost
    participant VM as ProfileViewModel
    participant Repo as ProfileRepository
    participant DAO as ProfileDao và Room
    participant DS as Preferences DataStore
    User->>OS: Mở icon launcher
    OS->>App: Tạo Application và gọi lifecycle
    OS->>Nav: MainActivity.onCreate
    Nav->>App: Factory truy cập container lần đầu
    App->>App: Khởi tạo lazy Room, DataStore và AppContainer
    App-->>Nav: Container giữ ProfileRepository
    Nav->>VM: Factory cấp ProfileRepository
    VM->>Repo: observeProfiles và selectedProfileId
    Repo->>DAO: observeProfiles
    Repo->>DS: data
    Repo-->>VM: profile còn hợp lệ và danh sách
    VM-->>Nav: ProfileUiState.Ready
    alt Có profile hợp lệ
        Nav->>Nav: Mở Set List đúng ID
    else Chưa có lựa chọn hợp lệ
        Nav-->>User: ProfileScreen
        User->>Nav: Create profile
        Nav->>VM: createProfile(displayName)
        VM->>Repo: createProfile
        Repo->>DAO: insertProfile
        DAO-->>VM: Flow danh sách mới qua repository
        User->>Nav: Select
        Nav->>VM: selectProfile(id)
        VM->>Repo: selectProfile(id)
        Repo->>DAO: getProfile(id)
        Repo->>DS: edit selected_profile_id
        DS-->>VM: Flow ID mới qua repository
        Nav->>Nav: Xóa stack cũ và mở Set List
    end
```

Android tạo `FlashcardApplication`, sử dụng lifecycle Application mặc định. Container là `by lazy`: lần ProfileViewModel được factory tạo, factory đọc container từ Application và mới lắp database qua `FlashcardDatabase.getDatabase`, DataStore và các repository. `MainActivity.onCreate` bật edge-to-edge rồi mở `FlashcardAppTheme { FlashcardNavHost() }`. ProfileViewModel ở scope của host, còn các VM màn hình bên trong destination có scope theo entry. Route đầu là `profiles`. ProfileViewModel gộp danh sách và ID được repository xác thực. `Ready` có active profile làm `LaunchedEffect` đối chiếu với entry hiện tại và tái tạo stack tới `set_list/{profileId}`. `Loading` trì hoãn đối chiếu cho tới khi có dữ liệu. Lỗi đọc đưa về `Error`; Retry chạy quan sát mới. Khi state mất active profile, effect có thể bỏ stack đang thuộc profile và đưa về selector.

Trong `ProfileScreen`, `ProfileList` giữ bản nháp và mục đang xác nhận. Create gọi `createProfile`; **Room** chèn tên đã trim và timestamp. Sau emission Room, hàng mới xuất hiện với trạng thái `Created`; DataStore chưa chọn tự động. Select gọi `selectProfile`; repository kiểm tra ID với `getProfile` trước khi ghi preference, Flow chạy lại và NavHost mở danh sách. Nếu đang quản lý profile từ Set List và chọn lại đúng profile ở entry trước, host pop màn quản lý. Tên trống bị chặn ở UI/repository. Lỗi chọn cho `SelectionFailed`, lỗi ghi còn lại cho `Failed`. Busy được biểu diễn bằng `ProfileWriteStatus.Saving`. Rename dùng callback `renameProfile(id, name)` và DAO `renameProfile`; Delete sau khi xác nhận gọi `deleteProfile(id)` và cascade tài nguyên thuộc profile, sau đó dọn ID chọn nếu trùng. Lỗi DataStore ở bước hai có thể hiển thị lỗi sau khi Room đã xóa. [Profile UI](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt), [Profile VM](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt), [Profile Repository](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt), [NavHost](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L54)

### 4.2 Mở thư viện và chỉnh sửa bộ/thẻ

```mermaid
sequenceDiagram
    actor User as Người học
    participant UI as Set List, Set Detail, EditorScreen
    participant Nav as FlashcardNavHost
    participant VM as EditorViewModel
    participant Repo as LibraryRepository
    participant Room as LibraryDao và Room
    User->>UI: Create set, Edit, Add card hoặc Edit card
    UI->>Nav: Callback mở route với Long IDs
    Nav->>VM: Factory và SavedStateHandle
    VM->>Repo: observeInitialForm nếu cần dữ liệu
    Repo->>Room: observeSet hoặc observeCard đã lọc owner
    VM-->>UI: Ready(initialForm)
    User->>UI: Nhập dữ liệu rồi Save
    UI->>VM: save(draft)
    VM-->>UI: Ready(Busy)
    VM->>Repo: create hoặc update theo route
    Repo->>Room: Thao tác đã validate và giới hạn scope
    alt Ghi thành công
        Room-->>VM: ID hoặc số dòng qua repository
        VM-->>Nav: Finished
        Nav->>UI: Pop về màn cha
        Room-->>UI: Room Flow qua ViewModel màn cha
    else Không còn bản ghi hợp lệ
        VM-->>Nav: Unavailable
        Nav->>UI: Set List hiện hành
    else Exception từ tầng lưu trữ
        VM-->>UI: Ready(Failed), draft còn trong Compose
    end
```

| Thao tác và nơi nhận | Callback, ViewModel, state | Đọc/ghi và cách UI nhận | Lỗi và đường ra |
| --- | --- | --- | --- |
| Chọn profile hoặc quay về **Set List** | NavHost lấy `SetListViewModel`; `Loading → Ready(sets)`; SetListScreen render rỗng hoặc hàng/đếm. | `LibraryRepository.observeSets → LibraryDao.observeSets` dùng `LEFT JOIN`, tổng và eligible theo owner/ngày. Room Flow qua `stateIn`, host collect ở RESUMED. | `Error` hiện Retry, `retry()` tăng counter. Mỗi lần subscribe lại lấy ngày mới. |
| Tap hàng bộ ở `SetListScreen` | `onOpenSet(setId)` mở route. `SetDetailViewModel` gộp `observeSet`, `observeCards`, ngày, trạng thái thao tác. | Hai Room Flow đi qua LibraryRepository/LibraryDao. `Ready` chuyển `dueDay` sang `LocalDate`, đếm điều kiện tại VM. | `Unavailable` nếu bộ không tồn tại/khác chủ; host quay Set List. Lỗi đọc hiện Retry. |
| Create set ở Set List | `onCreateSet` mở `create_set/profileId`; `EditorViewModel` cấp `EditorForm.Set()`; `save` đổi `Ready(Busy)`. | `saveDraft → LibraryRepository.createSet → insertSet` sau chuẩn hóa tên/mô tả. ID dương dẫn đến `Finished`, Set List được subscribe lại. | Input lỗi bị chặn. Exception thành `Failed` và giữ draft. |
| Edit set trong menu Set Detail | `onEditSet` mở `edit_set/profileId/setId`; editor đọc `observeSet`, Save dùng cùng event. | `updateSet` sửa tên/mô tả theo owner/set ID; thành công pop về Set Detail để thấy Flow mới. | Số dòng 0 dẫn `Unavailable`; exception giữ draft và hiện lỗi. |
| Delete set sau xác nhận | `SetDetailScreen.onDeleteSet → SetDetailViewModel.deleteSet`; `Deleting` khóa thao tác cạnh tranh với start. | `LibraryRepository.deleteSet → LibraryDao.deleteSet`; FK xóa card/log. `observeSet` phát null, `Unavailable` khiến host quay Set List. | Số dòng khác 1 hoặc exception thành `Failed`, người dùng có thể xác nhận lại. |
| Add card ở Set Detail | `onAddCard` mở `create_card/profileId/cardSetId`; Editor chỉ cấp form trống nếu bộ hợp lệ; Save gọi `saveDraft`. | `createCard → insertCard` chèn vào đúng bộ, stage 0 và chưa có due date. Room cập nhật danh sách và đếm; thành công quay Set Detail. | Nếu bộ thiếu khi mở, VM phát Unavailable. Nếu bộ biến mất trước insert, subquery trả NULL và ràng buộc SQLite có thể làm lệnh ném lỗi. UI giữ draft khi nhận Failed. |
| Edit ở hàng card | `onEditCard(cardId)` mở `edit_card/profileId/cardSetId/cardId`; Editor lấy hai mặt qua `observeCard`. | `updateCardText` chỉ sửa `front/back`; stage, dueDay và log giữ nguyên. `Finished` quay lại cha. | Hàng thiếu/sai scope dẫn về Set List. Lỗi lưu giữ nội dung đã nhập. |
| Delete card ở Editor | `CardEditorContent` xác nhận rồi gọi `onDeleteCard → deleteCard()`; VM đòi đủ ID và đang Ready. | Repository/DAO xóa hàng có owner/set/card khớp, log con cascade. `Finished` quay Set Detail, danh sách và số đếm thay đổi. | Kết quả 0 thành `Unavailable`; exception thành `Failed`. |
| Cancel hoặc Back ở Editor | `EditorScreen` và form xử lý dialog discard nếu draft đổi; `onCancel` gọi route return. | Không có thao tác ghi. Draft thuộc Compose; parent tự cập nhật từ Flow khi quay lại. | Busy chặn hành động form. Khi thiếu entry cha, host mở Set List tương ứng. |

Mã nguồn xuyên suốt. [Set List VM](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt), [Set Detail VM](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt), [Editor VM](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt), [LibraryRepository](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt), [LibraryDao](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt)

### 4.3 Bắt đầu Study hoặc Review, lật, chấm và xem tổng kết

```mermaid
sequenceDiagram
    actor User as Người học
    participant Detail as Set Detail và ViewModel
    participant Nav as NavHost
    participant UI as GradedStudyScreen
    participant VM as GradedStudyViewModel
    participant Repo as ReviewRepository
    participant DAO as ReviewDao và Room
    User->>Detail: Start study hoặc Start review
    Detail->>Detail: prepareStudy và đọc count từ LibraryDao qua repo
    Detail-->>Nav: StudyStartState.Ready(mode)
    Nav->>VM: Route profileId, setId, mode
    VM->>Repo: Lấy snapshot IDs và đọc card theo mode
    Repo->>DAO: getEligibleCardIds hoặc getAllCardIds, getCard
    VM-->>UI: Ready với mặt trước
    User->>UI: Tap thẻ
    UI->>VM: flip
    VM-->>UI: Mặt sau, answerRevealed=true
    User->>UI: Remembered hoặc Forgot
    UI->>VM: rate
    alt Study
        VM-->>UI: Ready(Saving)
        VM->>Repo: submitGrade
        Repo->>DAO: Transaction log và lịch
        alt Exception
            VM-->>UI: Ready(Failed), giữ mặt và grade để Retry
        else Transaction trả về
            VM->>VM: Cập nhật vị trí, counted nếu committed
        end
    else Review
        VM->>VM: Tăng counter trong bộ nhớ
    end
    User->>UI: Hoàn tất hoặc xác nhận Exit
    VM-->>Nav: Finished(SessionCounts) nếu có phiên
    Nav-->>User: ReviewSummaryScreen
    User->>Nav: Done hoặc Back
    Nav->>Detail: Quay về đúng profile và set
```

| Bước | Sự kiện đến UI state và dữ liệu | Các nhánh thất bại |
| --- | --- | --- |
| Start study | `SetDetailHeader → onStartStudy → prepareStudy(StudyMode.Study)`; đọc `LibraryDao.observeSetCounts(...).first()`, kiểm tra `eligibleCount`. `Checking → Ready(mode)`; host consume rồi điều hướng. Study VM đọc IDs bằng `ReviewRepository.getEligibleCardIds`, mỗi slot gọi `getEligibleCard`, ngày tính theo lần đọc. | `Empty` hoặc `Error` tại Set Detail. Tới destination mà queue không còn thẻ sẽ `Empty` và trở về Detail. Exception khi đọc thẻ cho `GradedStudyUiState.Error` + Retry. |
| Start review | `onStartReview → prepareStudy(StudyMode.Review)` dùng `cardCount`. VM lấy `getAllCardIds`, đọc `getCard` đúng scope, bao gồm thẻ chưa đến hạn. | Cùng cơ chế lỗi đọc. Thẻ đã mất khỏi bộ khi tới lượt được bỏ qua ở cả hai mode. |
| Lật | `StudyCard.onClick → flip()`. Đổi `cardText`, `face`, `answerRevealed` bằng bản sao state. Từ mặt sau lật về trước vẫn nhớ đã hé đáp án. StateFlow → lifecycle collector → Compose. | Chặn nếu state chưa Ready, đang Saving hoặc thiếu current card. Không có đọc/ghi Room lúc lật. |
| Chấm, cập nhật tiến trình, đặt lịch | `RatingButton → rate(ReviewGrade)`. ViewModel kiểm tra đã lật. Study gọi `submitStudyGrade → ReviewRepository.submitGrade → ReviewDao.submitGrade`, lấy thời điểm địa phương, áp dụng `nextReviewSchedule` và commit log/lịch. Tăng `ratedCount` khi DAO trả true. Review gọi `recordReviewGrade`, tăng chỉ số đếm và vị trí trong bộ nhớ. `loadNextState` đưa `Loading → Ready` thẻ tiếp. | Transaction rollback khi có lỗi; state quay về thẻ đang hé với `Failed`, Retry gọi lại grade đã lưu trong VM. DAO trả false cho thẻ không còn hợp lệ thì tiến vị trí và không tăng số đã chấm. Lần mở/resume Set Detail sẽ đọc ngày mới và thấy lịch đã commit. |
| Hoàn tất hoặc thoát sớm | Hết queue sau khi từng có thẻ thì `loadSummary`. Exit/Back ở Ready mở dialog, Confirm gọi `finishSession`. Study đọc `getSessionCounts` từ log đã commit; Review lấy counter bộ nhớ. `Finished(counts)` đổi composable ngay trong cùng route. | Back/Exit bị chặn khi Saving. Nếu chưa có current card, Exit cho `Closed` và quay về Detail. Lỗi đọc Summary cho Error; Retry đọc lại, Exit từ lỗi khi đang finishing đóng phiên. |
| Hiển thị kết quả, Done | `ReviewSummaryScreen` nhận `SessionCounts`; UI cộng hai loại và gọi `recallRatePercent`, ẩn Recall khi chưa có điểm. Done/Back gọi `returnToSetDetail`, pop đúng entry gốc hoặc mở Detail đúng cặp ID. | Nếu entry đã đổi, callback return bỏ qua. Nếu bộ ở route return đã mất, Set Detail xử lý unavailable và quay về Set List. |
| Ngày hoạt động và streak | Hiện có timestamp sự kiện rating, lịch từng thẻ, đồng hồ địa phương tại truy vấn/chấm. Những chức năng theo dõi ngày hoạt động, streak và ngày bắt đầu học của profile không có Composable, ViewModel, truy vấn tổng hợp hoặc bảng chuyên biệt. | Không có workflow hay lỗi dành riêng cho các chức năng này. |

Mã nguồn xuyên suốt. [Study UI](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt), [Study VM](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt), [Review rules](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt), [ReviewDao](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt), [Summary](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt)

### 4.4 Điều hướng và xử lý lỗi xuyên suốt

`FlashcardNavHost` là nơi duy nhất khai báo routes. `profileId` đi qua mọi route thư viện/học, `setId` cho Detail, sửa set và phiên, `cardSetId` và `cardId` cho Editor thẻ, `mode` là tên enum. `NavType.LongType` giúp parse ID; kiểm tra active profile ở host và predicate owner ở DAO kiểm tra hai điều kiện độc lập. `createSavedStateHandle()` nhận arguments từ entry để VM giữ scope bất biến cho mỗi thao tác. `launchSingleTop` ở các callback mở màn hạn chế trùng destination đầu stack. Lúc đổi profile, inclusive pop tới graph ID loại state của entry cũ. Khi kết thúc phiên, Summary dùng chung entry để giữ counts đến Done. [FlashcardNavHost.kt](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt), [AppViewModelFactory.kt](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt)

Các trạng thái đọc lỗi, dữ liệu không còn hợp lệ và lỗi ghi có tác dụng khác nhau. Đọc lỗi thường có Retry. Route stale/foreign dẫn về màn còn hợp lệ. Lỗi ghi có thể giữ draft hoặc thẻ đang lật. Các khối catch trong coroutine ghi ném lại `CancellationException` để lifecycle có thể hủy công việc; Flow `catch` xử lý lỗi upstream. Exceptions thông thường được chuyển thành feedback cục bộ. User thao tác lại từ UI; Room/DataStore là nơi xác nhận dữ liệu bền sau ghi. [EditorViewModel.kt](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L114), [GradedStudyViewModel.kt](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L114)

## 5. Deep Dive từng file

Các mục về Kotlin liệt kê cả hàm thành viên, hàm top-level, hàm cục bộ và Preview do tác giả khai báo. Hàm expression body có thể suy luận kiểu; hàm block body thiếu `return` có kiểu `Unit`. Các lambda truyền cho Compose, Gradle hoặc Flow được giải thích tại đoạn dùng chúng.

<a id="file-1"></a>

### 5.1 `FlashcardApplication.kt`

[app/src/main/java/com/example/flashcardapp/FlashcardApplication.kt](../../app/src/main/java/com/example/flashcardapp/FlashcardApplication.kt#L8)

#### 5.1.1 Mục đích

Điểm sở hữu dependency ở cấp process. Bỏ lớp này đòi hỏi sửa tên Application trong manifest và cách factory lấy container.

#### 5.1.2 Liên hệ

Android tạo `FlashcardApplication` theo manifest. `AppViewModelFactory` lấy nó từ `CreationExtras`, rồi chạm vào `container`. Container nhận cùng một Room database và Preferences DataStore.

#### 5.1.3 Import quan trọng

`android.app.Application` đại diện vòng đời ứng dụng trong process. `preferencesDataStore` tạo property delegate gắn kho Preferences với `Context`; đây là khai báo extension property nên dùng được với chính Application là một `Context`.

#### 5.1.4 Kiểu và thuộc tính

`class FlashcardApplication : Application()` là lớp public với constructor mặc định. `private val Context.profileDataStore` chỉ nhìn thấy trong file, đặt tên kho `profile_preferences`. `val container: AppContainer` là property public suy ra kiểu từ lambda, khởi tạo lần đầu đọc. Nó giữ các dependency qua những lần Activity đổi cấu hình miễn là process còn sống.

#### 5.1.5 Hàm

File không khai báo hàm. Lambda của `lazy` (dòng 11–13) gọi `FlashcardDatabase.getDatabase(this)`, lấy `profileDataStore`, trả `AppContainer`. Việc khởi tạo có thể ném lỗi lên nơi yêu cầu dependency. File không ghi dữ liệu nghiệp vụ ở bước này.

#### 5.1.6 Dễ nhầm

`val ... by lazy` trì hoãn lắp dependency tới lúc truy cập đầu tiên. Với `val` khởi tạo trực tiếp, Android sẽ thực hiện bước lắp ghép sớm hơn khi tạo Application. Tính bền của dữ liệu đến từ file Room và DataStore chứ không từ biến `container` trong RAM.

<a id="file-2"></a>

### 5.2 `AppContainer.kt`

[app/src/main/java/com/example/flashcardapp/AppContainer.kt](../../app/src/main/java/com/example/flashcardapp/AppContainer.kt#L10)

#### 5.2.1 Mục đích

Lắp ráp ba repository tại một chỗ. Bỏ lớp này buộc Application hoặc factory đảm nhận việc ghép DAO và DataStore.

#### 5.2.2 Liên hệ

Application gọi constructor. Factory lấy repository tương ứng cho từng ViewModel. `AppContainerTest` kiểm tra wiring ở cấp ứng dụng.

#### 5.2.3 Import quan trọng

`DataStore<Preferences>` xác định kho key-value với kiểu khóa của Preferences. `FlashcardDatabase` là cổng lấy DAO Room.

#### 5.2.4 Kiểu và thuộc tính

`class AppContainer(database: FlashcardDatabase, dataStore: DataStore<Preferences>)` là lớp concrete public. Hai tham số constructor được dùng khi khởi tạo, không khai báo thành property. Ba `val` public được tạo trực tiếp: `profileRepository` từ `profileDao()` và DataStore, `libraryRepository` từ `libraryDao()`, `reviewRepository` từ `reviewDao()`.

#### 5.2.5 Hàm

File không khai báo hàm ngoài constructor. Ba initializer gọi DAO accessor, tạo repository và giữ chúng trong container. Không chạy truy vấn nghiệp vụ hay bắt lỗi tại đây.

#### 5.2.6 Dễ nhầm

Manual DI nghĩa là constructor nhận dependency đã được chọn từ bên ngoài. Container dùng class concrete, trong khi sample Inventory và Mars Photos có interface container. Test ở biên thấp hơn vẫn có thể truyền DAO giả vào constructor repository.

<a id="file-3"></a>

### 5.3 `MainActivity.kt`

[app/src/main/java/com/example/flashcardapp/MainActivity.kt](../../app/src/main/java/com/example/flashcardapp/MainActivity.kt#L10)

#### 5.3.1 Mục đích

Cung cấp Activity launcher và gắn cây Compose vào cửa sổ. Bỏ lớp khiến launcher trong manifest không còn đích hợp lệ.

#### 5.3.2 Liên hệ

Android gọi lifecycle qua khai báo launcher trong manifest. Activity chuyển sang `FlashcardAppTheme` và `FlashcardNavHost`; route và factory mới quyết định ViewModel nào được tạo.

#### 5.3.3 Import quan trọng

`ComponentActivity` hỗ trợ lifecycle và saved state. Extension `setContent` nhận lambda composable. `enableEdgeToEdge` bật bố cục đến mép màn hình; các composable xử lý padding/inset tương ứng.

#### 5.3.4 Kiểu và thuộc tính

`class MainActivity : ComponentActivity()` public với constructor mặc định và không có field riêng.

#### 5.3.5 Hàm

- Dòng 11 — `override fun onCreate(savedInstanceState: Bundle?)` trả `Unit`. Android gọi lúc dựng Activity mới, truyền nullable Bundle cho trạng thái khôi phục. Hàm gọi `super.onCreate(savedInstanceState)`, bật edge-to-edge, rồi `setContent` bọc NavHost trong theme. Side effect là cấu hình window và cài UI. Lỗi khởi động ở tầng này đi theo cơ chế hệ thống vì hàm không có `try/catch`.

#### 5.3.6 Dễ nhầm

Chạy lại `onCreate` sau xoay máy tạo lại cây Compose cho Activity. Repository thuộc Application. Khả năng giữ ViewModel phụ thuộc scope owner của ViewModel, và khả năng khôi phục từng draft phụ thuộc mã state cụ thể.

<a id="file-4"></a>

### 5.4 `AppViewModelFactory.kt`

Đường dẫn `app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt`. [Mở mã](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt)

#### 5.4.1 Mục đích

Điểm tạo năm ViewModel của ứng dụng theo Lifecycle Factory. Bỏ file cần thay factory ở NavHost và cung cấp constructor dependencies ở từng entry.

#### 5.4.2 Mối liên hệ

`FlashcardNavHost` mặc định truyền `AppViewModelFactory.Factory` cho `viewModel`; test có thể truyền factory riêng. Factory lấy cùng container từ Application. Profile dùng ProfileRepository, Set List/Detail/Editor dùng LibraryRepository, Study dùng ReviewRepository. Bốn VM có route dùng SavedStateHandle, Profile không cần handle.

#### 5.4.3 Import quan trọng

`viewModelFactory` dựng factory qua DSL; `initializer` đăng ký lambda tạo một kiểu ViewModel khi provider yêu cầu. `CreationExtras` mang thông tin từ owner, `APPLICATION_KEY` lấy Application, `createSavedStateHandle` dùng extras để cấp state holder có route arguments.

#### 5.4.4 Kiểu và thuộc tính

`object AppViewModelFactory` là singleton Kotlin, public, sở hữu `val Factory: ViewModelProvider.Factory` ở dòng 16. Tạo object factory một lần; số VM thực tế phụ thuộc scope và số entry, không phụ thuộc số lần recomposition.

#### 5.4.5 Hàm

- `internal fun CreationExtras.flashcardApplication(): FlashcardApplication` ([47](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L47)). Extension có receiver `CreationExtras`, không nhận tham số tường minh. Năm initializer gọi hàm để lấy Application theo key, ép kiểu và trả đối tượng đã tồn tại. Không ghi state. Nếu extras thiếu key hoặc Application khác kiểu, phép cast thất bại. Mặc định manifest và owner cung cấp đúng Application.
- Các lambda `initializer` ([17–43](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L17)) lần lượt gọi constructor `ProfileViewModel`, `SetListViewModel`, `SetDetailViewModel`, `EditorViewModel`, `GradedStudyViewModel`. Mỗi lần khởi tạo route VM, handle lấy argument của entry tương ứng.

#### 5.4.6 Đoạn dễ nhầm

```kotlin
        initializer {
            GradedStudyViewModel(
                savedStateHandle = createSavedStateHandle(),
                reviewRepository = flashcardApplication().container.reviewRepository
            )
        }
```

Handle có khả năng lưu state, nhưng Study VM hiện chỉ **đọc** profile/set/mode từ handle. Việc queue sống qua xoay màn hình dựa vào ViewModel scope. Tách factory theo màn hình là lựa chọn khả thi, đổi lại lặp logic lấy Application và phụ thuộc. Tham số factory ở host đủ cho việc thay wiring trong kiểm thử.

<a id="file-5"></a>

### 5.5 `FlashcardNavHost.kt`

Đường dẫn `app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt`. [Mở mã](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt)

#### 5.5.1 Mục đích

Ghép các màn hình, chọn owner của content, xử lý back stack và chuyển state đặc biệt thành navigation. Bỏ file làm Activity mất graph và các callback giữa màn hình.

#### 5.5.2 Mối liên hệ

`MainActivity` gọi host dưới theme. Host đọc ProfileViewModel ngang toàn graph, lấy các VM còn lại trong destination, truyền state và reference/lambda đến Screen. Screen phát event, repository/DAO hoạt động qua VM. Compose navigation tests có thể truyền controller/factory. `ReviewSummaryScreen` là một nhánh render, không phải destination riêng.

#### 5.5.3 Import quan trọng

`rememberNavController`, `NavHost`, `composable` tạo graph và giữ controller qua recomposition; `currentBackStackEntryAsState` làm thay đổi entry được Compose quan sát. `NavType` và `navArgument` khai báo dạng đối số. `viewModel()` tìm ViewModelStoreOwner từ composition; `collectAsStateWithLifecycle` bridge StateFlow sang Compose State. `LaunchedEffect` có key để chạy điều hướng ngoài body render; `BackHandler` xử lý nút Back ở Summary.

#### 5.5.4 Kiểu và hằng

Không khai báo class. Các `private const val` dòng 44–52 đặt tám route thực tế (`PROFILES_ROUTE`, `SET_LIST_ROUTE`, `SET_DETAIL_ROUTE`, `CREATE_SET_ROUTE`, `EDIT_SET_ROUTE`, `CREATE_CARD_ROUTE`, `EDIT_CARD_ROUTE`, `GRADED_STUDY_ROUTE`) và một template `SET_DETAIL_DESTINATION`. Template chi tiết dùng lại cho đăng ký đích và so sánh entry gốc. Tên tham số route xuất phát từ ViewModel library/study.

#### 5.5.5 Hàm

- `@Composable fun FlashcardNavHost(modifier: Modifier = Modifier, navController: NavHostController = rememberNavController(), viewModelFactory: ViewModelProvider.Factory = AppViewModelFactory.Factory): Unit` ([54](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L54)). Activity dùng cả ba mặc định; test có thể đưa controller/factory để điều khiển graph và data. `modifier` áp dụng cho NavHost. Hàm observe profile và entry, tự hòa giải stack ở đoạn dưới. Route profiles nối Retry/Create/Rename/Delete với VM, Select có nhánh pop khi người dùng chọn lại owner hiện tại. Set List đọc profile name từ `Ready.profiles`, cấp list VM sau khi khớp ID, mở profiles/create/detail bằng `launchSingleTop`. Set Detail kiểm tra đủ route IDs, collect ở RESUMED, định nghĩa callback quay list theo entry hiện tại, xử lý `Unavailable` và consume tín hiệu `StudyStartState.Ready` trước khi mở phiên. Các callback Edit/Add/Delete đi đúng route hoặc VM. Bốn route editor có typed Long, cùng ủy quyền `EditorDestination`; route study nhận thêm String mode và gọi `GradedStudyDestination`.
- `@Composable private fun GradedStudyDestination(entry: NavBackStackEntry, profileUiState: ProfileUiState, navController: NavHostController, viewModelFactory: ViewModelProvider.Factory): Unit` ([294](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L294)). Nhận entry giữ arguments, snapshot profile active, controller để pop/navigate và provider tạo VM. Guard thiếu profile/set hoặc profile khác owner thì return. Mode ngoài `StudyMode.entries` dùng effect quay Detail trước khi tạo VM. Khi VM phát Empty/Closed, effect quay lại; Finished render Summary với Back/Done; các state còn lại đưa `mode, uiState, ::flip, ::rate, ::retry, ::finishSession` vào Study Screen.
- `fun returnToSetDetail(): Unit` ([305](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L305)). Hàm local capture `entry`, controller, profileId, setId. Được gọi khi mode sai, Empty/Closed, Done hoặc Back ở Summary. Nếu entry hiện tại khác thì bỏ qua. Xác minh previous entry bằng template route **và** hai ID. Chỉ pop khi đúng màn gốc; thiếu hoặc pop thất bại thì navigate explicit route, pop entry Study inclusive. Đây là side effect trên stack; dữ liệu Room giữ nguyên.
- `@Composable private fun EditorDestination(entry: NavBackStackEntry, profileUiState: ProfileUiState, navController: NavHostController, viewModelFactory: ViewModelProvider.Factory): Unit` ([346](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L346)). Vai trò bốn tham số giống Study destination. Guard owner rồi lấy VM/collect; `Unavailable` dọn graph và về list đúng owner; `Finished` pop về cha (hoặc về list nếu không pop được); state còn lại đưa Retry/Save/Cancel/Delete vào EditorScreen. Return chỉ chạy khi entry hiện tại vẫn đúng. Callback Cancel dùng stack có sẵn, không đọc Room.

#### 5.5.6 Đoạn dễ nhầm

```kotlin
    LaunchedEffect(currentEntry, activeProfileId, loading) {
        val entry = currentEntry ?: return@LaunchedEffect
        if (loading) return@LaunchedEffect

        // While managing profiles, the previous entry still belongs to the active profile.
        val ownedEntry = if (entry.destination.route == PROFILES_ROUTE) {
            navController.previousBackStackEntry
        } else {
            entry
        }
        val stackProfileId = ownedEntry?.arguments?.getLong(PROFILE_ID_ARG)
        if (stackProfileId != activeProfileId) {
            val route = if (activeProfileId == null) PROFILES_ROUTE else "$SET_LIST_ROUTE/$activeProfileId"
            navController.navigate(route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
```

Dùng entry trước khi đang quản lý profile giúp giữ đường Back tới thư viện đúng chủ. Guard Loading giữ stack đã restore cho đến lúc đọc xong. Xóa stack ở đây loại UI và state holder của chủ cũ. Nếu bỏ guard ownership ở destination, nội dung cũ có thể được compose trong khoảng trước effect. Nếu bỏ cleanup, Back có thể đưa về các màn cũ. Chỉ gọi `navigate` ở callback/effect giúp tránh thực thi ngay trong recomposition. Dồn route string, rollback stack và xử lý state về một file làm luồng tham chiếu được, nhưng trùng lặp khai báo ID, so sánh entry và fallback. Có thể cân nhắc helper nhỏ hoặc typed routes nếu graph lớn hơn, đi kèm đầy đủ test về SavedStateHandle, profile switch và màn cha.

<a id="file-6"></a>

### 5.6 `ProfileRepository.kt`

[app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L15)

#### 5.6.1 Mục đích

Quản lý hồ sơ Room cùng ID hồ sơ đang chọn. Nếu bỏ, ViewModel phải tự phối hợp hai kho và chịu trách nhiệm lọc ID mồ côi.

#### 5.6.2 Liên hệ

`AppContainer` truyền `ProfileDao` và một `DataStore<Preferences>`. `ProfileViewModel` dùng toàn bộ API public. DAO trả `Profile` và số hàng ghi, DataStore lưu ID `Long`; Repository xuất `Flow<Long?>` đã kiểm tra với dữ liệu Room.

#### 5.6.3 Import quan trọng

`edit` cập nhật Preferences theo một thao tác DataStore, `longPreferencesKey` tạo khóa typed. `combine` ghép giá trị mới nhất từ hai Flow sau khi cả hai đã phát; `distinctUntilChanged` bỏ các lần phát liên tiếp cùng ID. Hai hàm domain dùng lại quy tắc chuẩn hóa tên.

#### 5.6.4 Kiểu và thuộc tính

`class ProfileRepository(private val profileDao: ProfileDao, private val dataStore: DataStore<Preferences>)` là class public có dependency private. `private companion object` chứa một khóa `SELECTED_PROFILE_ID` dùng chung. `selectedProfileId` public chỉ phát nullable ID để biểu đạt có hoặc chưa có hồ sơ hợp lệ.

#### 5.6.5 Hàm

Trong các hàm dưới đây, caller runtime là `ProfileViewModel`; `profileId` là khóa chính, `displayName` là dữ liệu nhập. Lỗi từ DAO/DataStore đi lên ViewModel. Unit test và instrumentation test có thể gọi lớp trực tiếp.

| Dòng và chữ ký | Điều kiện, xử lý và kết quả |
|---|---|
| 30 `fun observeProfiles(): Flow<List<Profile>>` | Ủy quyền `ProfileDao.observeProfiles()`; khi collect, nhận danh sách theo tên và ID, có thể rỗng. |
| 32 `suspend fun selectProfile(profileId: Long)` | Trong `dataStore.edit`, đọc `getProfile`; `requireNotNull` ném `IllegalArgumentException` nếu ID thiếu, giữ Preferences của lần edit đó. Nếu hợp lệ thì đặt khóa, kết quả `Unit`. |
| 39 `suspend fun createProfile(displayName: String): Long` | Validate/trim, đóng gói `createdAt = System.currentTimeMillis()`, gọi `insertProfile`, trả ID Room sinh. ID lựa chọn không đổi do lời gọi này. |
| 47 `suspend fun renameProfile(profileId: Long, displayName: String): Boolean` | Validate trước khi `renameProfile` tại DAO, trả `true` nếu đúng một hàng. ID thiếu cho `false`; tên trắng ném lỗi. |
| 50 `suspend fun deleteProfile(profileId: Long): Boolean` | `deleteProfile` ở DAO trước, sau đó thực hiện `edit`, xóa khóa nếu bằng ID yêu cầu. Trả việc Room có xóa đúng một hàng hay không; bước edit vẫn chạy khi DAO trả 0. |
| 60 `private fun validatedName(displayName: String): String` | `require(isValidProfileName(...))` cho tên trắng lỗi rồi `trimField` để lưu tên chuẩn; dùng trong create/rename. |

#### 5.6.6 Dễ nhầm

```kotlin
val selectedProfileId: Flow<Long?> =
    combine(dataStore.data, profileDao.observeProfiles()) { preferences, profiles ->
        val savedId = preferences[SELECTED_PROFILE_ID]
        profiles.find { it.id == savedId }?.id
    }.distinctUntilChanged()
```

Dòng 24–28 kiểm tra dữ liệu thực tại lúc phát, ngoài lượt kiểm tra khi chọn. Với Preferences ID 3 và Room còn ID 4, kết quả là `null`, nhưng property này không tự dọn khóa 3. Nếu chỉ đọc Preferences, navigation có thể khôi phục một ID đã biến mất. Trong `deleteProfile`, Room commit trước Preferences edit; nếu edit thất bại, profile và cascade vẫn có thể đã bị xóa dù UI nhận trạng thái Failed. DataStore tuần tự hóa edit trong kho của nó. Hai kho có phạm vi commit riêng.

<a id="file-7"></a>

### 5.7 `LibraryRepository.kt`

[app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L14)

#### 5.7.1 Mục đích

Biên dữ liệu CRUD cho bộ và thẻ. Bỏ lớp sẽ đẩy validation, chuẩn hóa và diễn giải số hàng cập nhật vào caller.

#### 5.7.2 Liên hệ

Container tiêm DAO. `SetListViewModel` đọc danh sách bộ. `SetDetailViewModel` đọc bộ/thẻ, kiểm tra số lượng trước khi học và xóa bộ. `EditorViewModel` đọc dữ liệu ban đầu rồi tạo, sửa, xóa. Repository trả entity, projection hoặc ID/kết quả ghi.

#### 5.7.3 Import quan trọng

`Flow` biểu diễn truy vấn Room quan sát được. `SetWithCounts`, `LibraryCard` là projection do DAO trả. Hàm từ `domain` chia sẻ quy tắc với UI và bảo vệ dữ liệu ở nơi ghi.

#### 5.7.4 Kiểu và thuộc tính

`class LibraryRepository(private val libraryDao: LibraryDao)` public có một dependency private. Việc giữ DAO trong lớp concrete cho phép kiểm thử bằng DAO in-memory hoặc DAO giả tùy suite.

#### 5.7.5 Hàm

`profileId` chọn chủ sở hữu, `setId` nhận diện bộ, `cardId` nhận diện thẻ, `today` là epoch day, `name/description/front/back` là văn bản thô. Các hàm đọc ủy quyền cho phương thức DAO cùng tên. Các hàm ghi là `suspend`, lỗi constraint/validation/SQLite truyền lên caller. SQL và phạm vi tải được ghi ở mục 7.

| Dòng và chữ ký | Caller, hành vi và trường hợp biên |
|---|---|
| 15 `fun observeSets(profileId: Long, today: Long): Flow<List<SetWithCounts>>` | Set List collect các bộ thuộc chủ sở hữu, có thể rỗng. Ngày là tham số cố định của lần tạo Flow. |
| 18 `fun observeSetCounts(profileId: Long, setId: Long, today: Long): Flow<SetWithCounts?>` | Set Detail dùng `.first()` khi chuẩn bị vào phiên. Bộ sai chủ hoặc đã xóa cho `null`. |
| 21 `fun observeSet(profileId: Long, setId: Long): Flow<StudySet?>` | Set Detail và Editor nhận bản ghi đang sống; bộ thiếu/sai chủ cho `null`. |
| 24 `suspend fun createSet(profileId: Long, name: String, description: String): Long` | Editor gọi; dựng `StudySet` với tên/mô tả đã validate rồi `insertSet`; FK từ owner lên profile chặn ID không có. |
| 33 `suspend fun updateSet(profileId: Long, setId: Long, name: String, description: String): Boolean` | Editor gọi; validate cả hai field, cập nhật cột tên và mô tả. So `== 1` để trả thành công; sai phạm vi cho `false`. |
| 42 `suspend fun deleteSet(profileId: Long, setId: Long): Boolean` | Set Detail gọi sau xác nhận; `deleteSet` đúng chủ, trả `true` nếu xóa một bộ. Cascade xóa thẻ và log. |
| 45 `fun observeCards(profileId: Long, setId: Long): Flow<List<LibraryCard>>` | Set Detail nhận danh sách thẻ theo thứ tự tạo, có thể rỗng. |
| 48 `fun observeCard(profileId: Long, setId: Long, cardId: Long): Flow<LibraryCard?>` | Editor khi sửa thẻ; nhận bản ghi scope chính xác hoặc `null`. |
| 51 `suspend fun createCard(profileId: Long, setId: Long, front: String, back: String): Long` | Editor gọi; validate hai mặt, thêm timestamp millis rồi `insertCard`, trả row ID. Sai chủ hoặc bộ thiếu làm lệnh insert lỗi. |
| 56 `suspend fun updateCardText(profileId: Long, setId: Long, cardId: Long, front: String, back: String): Boolean` | Editor gọi; validate hai mặt rồi chỉ cập nhật `front/back`; trả `false` khi hàng không còn hoặc sai scope. |
| 66 `suspend fun deleteCard(profileId: Long, setId: Long, cardId: Long): Boolean` | Editor sau xác nhận; DAO xóa đúng scope, trả `true` nếu một hàng và cascade log thẻ. |
| 69 `private fun validatedName(name: String): String` | Create/update set gọi. `require(isValidSetName(name))` trước khi trim, ném lỗi với dữ liệu sai. |
| 74 `private fun validatedDescription(description: String): String?` | Create/update set gọi. `require(isValidDescription(description))`, rồi `normalizeDescription` trả `null` nếu trắng. |
| 79 `private fun validatedFace(face: String): String` | Create/update card gọi hai lần; `require(isValidCardFace(face))`, rồi trim; lỗi một mặt ngăn lời gọi ghi. |

#### 5.7.6 Dễ nhầm

Hàm validate có cả ở đường hiển thị và ở biên ghi. UI cần phản hồi tức thời; Repository kiểm lại cho các caller khác. Gom thao tác nhập một phần vào việc ghi toàn entity sẽ mở thêm nguy cơ ghi đè `stage/dueDay` khi lịch vừa được cập nhật. DAO hiện chỉ thay hai cột văn bản.

<a id="file-8"></a>

### 5.8 `ReviewRepository.kt`

[app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L13)

#### 5.8.1 Mục đích

Giữ biên đọc queue/thẻ, ghi grade và truy vấn tổng kết. Bỏ lớp sẽ dồn chuyển đổi ngày/giờ và gọi DAO vào ViewModel.

#### 5.8.2 Liên hệ

Container tiêm `ReviewDao`. `GradedStudyViewModel` đọc queue, đọc từng thẻ, ghi Study và lấy tổng kết. `observeReviewCounts` có call site trong test; Set List và Set Detail dùng đường Library.

#### 5.8.3 Import quan trọng

`LocalDate` là ngày lịch không kèm múi giờ. `ZonedDateTime` mang cả ngày giờ và múi giờ; cùng giá trị cho phép rút hai biểu diễn đúng mục đích. `ReviewGrade` và `isEligibleForReview` thuộc rule domain.

#### 5.8.4 Kiểu và thuộc tính

`class ReviewRepository(private val reviewDao: ReviewDao)` public, dùng dependency private. Kết quả đọc slot là `Flashcard?`; nullable biểu diễn thẻ thiếu hoặc, với lời gọi Study, không còn đủ điều kiện.

#### 5.8.5 Hàm

`profileId, setId, cardId` tạo scope truy vấn. `sessionId` nhận diện phiên, `grade` là đánh giá, `today` là ngày tính điều kiện. Lỗi đọc/ghi từ DAO đi lên caller.

| Dòng và chữ ký | Caller và hành vi |
|---|---|
| 14 `fun observeReviewCounts(profileId: Long, setId: Long, today: LocalDate): Flow<ReviewCounts>` | Test collect query số thẻ mới và đến hạn. Chuyển `today.toEpochDay()` trước khi gọi DAO; scope không có hàng cho hai số 0. |
| 18 `suspend fun getEligibleCardIds(profileId: Long, setId: Long, today: LocalDate): List<Long>` | Study khi dựng queue gọi DAO với epoch day; trả ID đã sắp theo rule đủ điều kiện, có thể rỗng. |
| 21 `suspend fun getAllCardIds(profileId: Long, setId: Long): List<Long>` | Review đọc toàn bộ ID thuộc bộ, gồm thẻ tương lai. |
| 24 `suspend fun getCard(profileId: Long, setId: Long, cardId: Long): Flashcard?` | Review đọc một slot hiện hành; DAO trả entity còn thuộc scope hoặc `null`. |
| 27 `suspend fun getEligibleCard(profileId: Long, setId: Long, cardId: Long, today: LocalDate): Flashcard?` | Study đọc một slot; `getCard` thiếu thì return sớm; đưa `dueDay` về `LocalDate?` rồi chỉ trả entity nếu còn đủ điều kiện. |
| 41 `suspend fun submitGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long, grade: ReviewGrade, reviewedAt: ZonedDateTime = ZonedDateTime.now()): Boolean` | Study gửi thao tác người dùng vào transaction. Chuyển `reviewedAt.toInstant().toEpochMilli()` cho log và `reviewedAt.toLocalDate()` tính lịch. `true` bao gồm đã ghi từ trước cùng khóa; `false` khi thẻ không khả dụng. Exception lưu trữ đi lên caller. |
| 58 `suspend fun getSessionCounts(profileId: Long, setId: Long, sessionId: String): SessionCounts` | Study khi kết thúc đọc tổng từ log đã commit của profile/bộ/phiên. Không có log thì trả hai số 0. |

#### 5.8.6 Dễ nhầm

Hai bước kiểm eligibility ở lần đọc slot và ở transaction có mục đích khác nhau. Bước đọc phù hợp cho UI và bỏ qua slot stale; trong lúc người dùng suy nghĩ, thẻ có thể đã bị chấm hoặc xóa nên transaction kiểm lại. Suy ra ngày lịch từ millis bằng cách chia 86.400.000 sẽ cho ranh ngày UTC, sai so với local day ở nhiều múi giờ.

<a id="file-9"></a>

### 5.9 `FlashcardDatabase.kt`

[app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L8)

#### 5.9.1 Mục đích

Khai báo schema và điểm mở Room dùng chung. Bỏ file làm mất khai báo generation, database builder và accessors DAO.

#### 5.9.2 Liên hệ

Application gọi `getDatabase`, Container gọi ba accessors. Instrumentation tests dùng cả builder in-memory và builder file theo mục đích test. Room compile schema từ bốn Entity. JSON export v1 ở `app/schemas/` cung cấp bằng chứng DDL.

#### 5.9.3 Import quan trọng

`@Database` kích hoạt Room/KSP tạo implementation; `Room.databaseBuilder` mở database file; `Context.applicationContext` dùng context đời process.

#### 5.9.4 Kiểu và thuộc tính

`abstract class FlashcardDatabase : RoomDatabase()` khai báo bốn Entity, `version = 1`, `exportSchema = true`. Companion chứa `@Volatile private var instance: FlashcardDatabase? = null` và factory public. `@Volatile` giúp một thread thấy instance do thread khác công bố, `synchronized` giới hạn vùng tạo.

#### 5.9.5 Hàm

| Dòng và chữ ký | Caller và hành vi |
|---|---|
| 14 `abstract fun profileDao(): ProfileDao` | Container/tests yêu cầu accessor; Room hiện thực thao tác bảng profile. |
| 15 `abstract fun libraryDao(): LibraryDao` | Container/tests yêu cầu truy vấn library. |
| 16 `abstract fun reviewDao(): ReviewDao` | Container/tests yêu cầu truy vấn và transaction chấm. |
| 22 `fun getDatabase(context: Context): FlashcardDatabase` | Application truyền context. Trả cache nếu có; nếu cần, tạo instance dùng file `flashcard_database` và giữ cache. Không có catch hay migration đăng ký trong builder. |

#### 5.9.6 Dễ nhầm

```kotlin
return instance ?: synchronized(this) {
    instance ?: Room.databaseBuilder(
        context.applicationContext,
        FlashcardDatabase::class.java,
        "flashcard_database"
    ).build().also { instance = it }
}
```

Dòng 23–29 có hai kiểm tra. Thread thứ hai có thể chờ khóa trong lúc thread thứ nhất tạo xong, nên kiểm tra trong khóa tránh mở một instance thừa. Dùng một kiểm tra bên trong vùng khóa vẫn có thể đơn giản và đúng, với chi phí khóa mỗi lần gọi; bỏ riêng kiểm tra bên trong là một thay đổi có ảnh hưởng concurrency. `.also` đặt cache rồi trả chính instance được tạo. Singleton giới hạn trong process; nâng version sau phát hành cần kế hoạch migration phù hợp với dữ liệu cần giữ.

<a id="file-10"></a>

### 5.10 `Profile.kt`

[app/src/main/java/com/example/flashcardapp/data/local/Profile.kt](../../app/src/main/java/com/example/flashcardapp/data/local/Profile.kt#L6)

#### 5.10.1 Mục đích

Một hồ sơ cục bộ, gốc quan hệ sở hữu. Bỏ khai báo sẽ phá bảng `profiles`, FK trong `StudySet` và truy vấn profile.

#### 5.10.2 Liên hệ

Room ánh xạ `ProfileDao` vào entity, `ProfileRepository` tạo và đọc, ViewModel đưa ID/tên sang `ProfileRow`.

#### 5.10.3 Import quan trọng

`@Entity(tableName = "profiles")` đặt tên bảng; `@PrimaryKey(autoGenerate = true)` kích hoạt sinh khóa chính.

#### 5.10.4 Kiểu và thuộc tính

`data class Profile(val id: Long = 0, val displayName: String, val createdAt: Long)` public, các property immutable. `id` mặc định 0 để insert entity mới nhận khóa thật, `displayName` lưu tên đã trim qua Repository, `createdAt` là thời điểm epoch millis. Data class biểu diễn một hàng với equality theo giá trị. Bảng không có unique trên tên.

#### 5.10.5 Hàm

File không khai báo hàm. Constructor, `copy`, equality và các component function là thành viên được Kotlin cung cấp theo data class.

#### 5.10.6 Dễ nhầm

`createdAt` là lúc tạo hồ sơ và ngày sở hữu dữ liệu có thể đến sau. Query danh sách sắp theo `displayName, id`; timestamp này không quyết định thứ tự và không tham gia tính streak.

<a id="file-11"></a>

### 5.11 `StudySet.kt`

[app/src/main/java/com/example/flashcardapp/data/local/StudySet.kt](../../app/src/main/java/com/example/flashcardapp/data/local/StudySet.kt#L8)

#### 5.11.1 Mục đích

Một bộ thẻ dưới quyền một hồ sơ. Bỏ entity sẽ làm đứt quan hệ từ profile đến thẻ.

#### 5.11.2 Liên hệ

`LibraryRepository.createSet` dựng entity, `LibraryDao` ghi/đọc và liên kết với thẻ; `ReviewDao` dùng bảng này để kiểm tra quyền sở hữu ở mỗi query.

#### 5.11.3 Import quan trọng

`ForeignKey` mô tả `ownerId → Profile.id` và `CASCADE`; `Index` tạo index thường trên `ownerId`.

#### 5.11.4 Kiểu và thuộc tính

`data class StudySet(val id: Long = 0, val ownerId: Long, val name: String, val description: String? = null)` public, property immutable. `ownerId` bắt buộc, `name` bắt buộc ở schema; chiều dài do validation Kotlin. `description` nullable cho mô tả trống đã chuẩn hóa.

#### 5.11.5 Hàm

File không khai báo hàm. Data class cung cấp constructor và hành vi equality/copy tự sinh.

#### 5.11.6 Dễ nhầm

`CASCADE` xóa bộ khi hồ sơ cha bị xóa. Xóa bộ không xóa hồ sơ. Số thẻ và số đến hạn là projection tính khi đọc, không phải cột bộ.

<a id="file-12"></a>

### 5.12 `Flashcard.kt`

[app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt](../../app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt#L9)

#### 5.12.1 Mục đích

Biểu diễn một thẻ và lịch hiện hành. Bỏ entity làm mất bảng `flashcards` và FK đích của log.

#### 5.12.2 Liên hệ

`LibraryDao` tạo, sửa chữ, xóa và chiếu một số cột. `ReviewDao` đọc entity đầy đủ và cập nhật lịch. Thẻ tham chiếu `StudySet`, và `ReviewLog` tham chiếu thẻ.

#### 5.12.3 Import quan trọng

`@ColumnInfo(defaultValue = "0")` thêm default SQL cho `stage`; `@Index` khai báo hai index bắt đầu bằng `setId`, `ForeignKey` thực thi cascade theo bộ.

#### 5.12.4 Kiểu và thuộc tính

`data class Flashcard(val id: Long = 0, val setId: Long, val front: String, val back: String, val createdAt: Long, val stage: Int = 0, val dueDay: Long? = null)` public. `front/back` là văn bản hai mặt; timestamp millis hỗ trợ thứ tự tạo. `stage` là bậc nhỏ dùng để chọn interval; `dueDay` nullable lưu epoch day, `null` biểu thị thẻ mới trong các query. Index `(setId, createdAt, id)` và `(setId, dueDay, id)` phục vụ hai cách đọc theo bộ.

#### 5.12.5 Hàm

File không khai báo hàm. Data class cung cấp các thành viên theo giá trị.

#### 5.12.6 Dễ nhầm

SQL `insertCard` bỏ cả cột `stage` lẫn `dueDay`. Default Kotlin chỉ áp dụng khi gọi constructor; default SQL tạo `stage=0` trong insert đó, cột nullable nhận `NULL`. `stage=0` tự nó không định nghĩa thẻ mới: Forgot cũng đưa stage về 0 nhưng gán ngày mai.

<a id="file-13"></a>

### 5.13 `ReviewLog.kt`

[app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt#L8)

#### 5.13.1 Mục đích

Một grade đã commit của một thẻ trong một phiên Study. Bỏ entity làm mất cả dữ liệu tổng kết Study và ràng buộc chống trùng cấp SQLite.

#### 5.13.2 Liên hệ

`ReviewDao` chèn và tổng hợp bằng SQL, `FlashcardDatabase` đăng ký entity. FK truy về thẻ, rồi từ thẻ đến bộ và chủ sở hữu. Summary tiêu thụ `SessionCounts` do query tạo.

#### 5.13.3 Import quan trọng

`@Entity` nhận `primaryKeys` để ghép nhiều cột. `@Index` thêm index theo `cardId`. `ReviewGrade` là enum mà Room ánh xạ bằng tên text theo schema.

#### 5.13.4 Kiểu và thuộc tính

`data class ReviewLog(val sessionId: String, val cardId: Long, val grade: ReviewGrade, val reviewedAt: Long)` public. `sessionId` là chuỗi UUID khi được tạo bởi ViewModel, `cardId` là FK không-null, `grade` hữu hạn và `reviewedAt` là epoch millis. Khóa ghép `(sessionId, cardId)` duy nhất theo cặp. Có thể dùng cùng cardId ở hai phiên khác nhau.

#### 5.13.5 Hàm

File không khai báo hàm. DAO ghi bằng `@Query INSERT` với tham số riêng, nên đường ghi chính không cần dựng `ReviewLog` trước.

#### 5.13.6 Dễ nhầm

FK cascade khiến log mất cùng thẻ. Log là lịch sử của các thẻ còn tồn tại và dùng cho tổng kết theo phiên. Schema không dành bảng riêng cho thông tin bắt đầu/kết thúc phiên.

<a id="file-14"></a>

### 5.14 `ProfileDao.kt`

[app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L8)

#### 5.14.1 Mục đích

Định nghĩa hợp đồng query và ghi hồ sơ ở Room. Bỏ file làm mất accessor của database và API mà ProfileRepository gọi.

#### 5.14.2 Liên hệ

Room hiện thực interface, `ProfileRepository` gọi qua dependency đã tiêm. Đầu vào là ID, tên mới hoặc entity đầy đủ. Đầu ra là Flow, entity nullable, ID hoặc số hàng.

#### 5.14.3 Import quan trọng

`@Dao` đánh dấu hợp đồng, `@Query` gắn SQL và bind `:thamSo`, `@Insert` sinh câu chèn từ entity, `Flow` phục vụ quan sát thay đổi bảng.

#### 5.14.4 Kiểu và thuộc tính

`interface ProfileDao` public, không constructor/field nghiệp vụ. Room cung cấp implementation ở build.

#### 5.14.5 Hàm

Các caller là `ProfileRepository` và test. Lỗi Room đi lên caller. Xem SQL đầy đủ ở mục 7.

| Dòng và chữ ký | Luồng xử lý, tác động |
|---|---|
| 11 `fun observeProfiles(): Flow<List<Profile>>` | Đọc hồ sơ theo tên rồi ID. Phát list rỗng khi chưa có, phát lại theo invalidation. |
| 14 `suspend fun getProfile(profileId: Long): Profile?` | Đọc theo khóa chính một lần; `null` khi ID thiếu. Dùng ở bước chọn. |
| 17 `suspend fun insertProfile(profile: Profile): Long` | Chèn entity đã chuẩn hóa, nhận row ID sinh bởi Room/SQLite; lỗi constraint truyền lên. |
| 20 `suspend fun renameProfile(profileId: Long, displayName: String): Int` | Đổi cột tên của ID, giữ timestamp; số hàng 0/1. |
| 23 `suspend fun deleteProfile(profileId: Long): Int` | Xóa đúng ID, cascade qua các bảng con; trả 0/1. |

#### 5.14.6 Dễ nhầm

SQL update trả số hàng chạm đến, Repository chuyển sang `Boolean`. DAO nhận một string có thể là chuỗi trắng, vì `TEXT NOT NULL` và validation tên là hai lớp ràng buộc khác nhau.

<a id="file-15"></a>

### 5.15 `LibraryDao.kt`

[app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L8)

#### 5.15.1 Mục đích

Query CRUD bộ và thẻ với phạm vi profile. Bỏ file làm mất lọc quyền sở hữu, projection đếm, và đường ghi đúng bộ.

#### 5.15.2 Liên hệ

`FlashcardDatabase.libraryDao()` cung cấp implementation. `LibraryRepository` gọi và đưa dữ liệu đến Set List, Set Detail, Editor. Hai projection độc lập với schema bảng.

#### 5.15.3 Import quan trọng

`@Dao`, `@Insert` và `@Query` gắn interface với Room. SQL nhiều dòng nằm trong raw string Kotlin `"""`; bind tham số tham chiếu tên tham số hàm.

#### 5.15.4 Kiểu và thuộc tính

`data class SetWithCounts(val id: Long, val name: String, val cardCount: Int, val eligibleCount: Int)` chứa ID, tên, tổng số và số đủ điều kiện. `data class LibraryCard(val id: Long, val front: String, val back: String, val dueDay: Long?)` chứa dữ liệu thẻ cần ở thư viện. Cả hai đều là public projection immutable do Room dựng từ cột/alias trùng tên. `interface LibraryDao` public, không constructor/field nghiệp vụ.

#### 5.15.5 Hàm

Caller trực tiếp ở sản phẩm là `LibraryRepository`. `profileId` scope chủ sở hữu, `setId/cardId` khóa bản ghi, `today` epoch day. `set` là entity hoàn chỉnh; text truyền từ repository đã chuẩn hóa; `createdAt` là millis. SQL ở mục 7 chi tiết về JOIN và phân nhánh. Exception Room đi qua Repository lên ViewModel.

| Dòng và chữ ký | Luồng xử lý, tác động và edge case |
|---|---|
| 28 `fun observeSets(profileId: Long, today: Long): Flow<List<SetWithCounts>>` | LEFT JOIN, đếm thẻ tổng và đủ điều kiện, nhóm một hàng mỗi bộ, sắp theo tên/ID. Bộ rỗng vẫn ở danh sách với hai số 0. Profile thiếu cho list rỗng. |
| 38 `fun observeSetCounts(profileId: Long, setId: Long, today: Long): Flow<SetWithCounts?>` | Áp dụng cùng phép đếm cho một bộ cụ thể, kết quả `null` khi bộ thiếu/sai scope. |
| 41 `fun observeSet(profileId: Long, setId: Long): Flow<StudySet?>` | Đọc cột đầy đủ của bộ theo cả chủ và ID; scope sai cho `null`. |
| 44 `suspend fun insertSet(set: StudySet): Long` | Room sinh insert, FK yêu cầu chủ sở hữu tồn tại; trả ID mới. |
| 50 `suspend fun updateSet(profileId: Long, setId: Long, name: String, description: String?): Int` | Cập nhật tên và mô tả của đúng bộ/chủ. Trả 0/1 và cho phép bỏ mô tả bằng `null`. |
| 53 `suspend fun deleteSet(profileId: Long, setId: Long): Int` | Xóa bộ đúng chủ, số hàng 0/1, cascade qua card và log. |
| 61 `fun observeCards(profileId: Long, setId: Long): Flow<List<LibraryCard>>` | JOIN từ thẻ đến bộ kiểm tra chủ, projection bốn cột, sắp theo `createdAt,id`. Không có thẻ trả list rỗng. |
| 68 `fun observeCard(profileId: Long, setId: Long, cardId: Long): Flow<LibraryCard?>` | Tương tự nhưng chọn một ID; sai bộ/chủ hoặc thiếu thẻ cho `null`. |
| 75 `suspend fun insertCard(profileId: Long, setId: Long, front: String, back: String, createdAt: Long): Long` | Chèn thẻ, lấy setId qua scalar subquery. Scope sai cho `NULL` rồi bị `NOT NULL` từ chối. Trả row ID; dùng SQL default lịch. |
| 81 `suspend fun updateCardText(profileId: Long, setId: Long, cardId: Long, front: String, back: String): Int` | Kiểm tra scope trong điều kiện ghi và đổi đúng hai cột. Sai bộ/chủ cho 0, lịch giữ nguyên. |
| 87 `suspend fun deleteCard(profileId: Long, setId: Long, cardId: Long): Int` | Xóa đúng thẻ trong bộ thuộc profile; sai scope cho 0, thành công xóa log con. |

#### 5.15.6 Dễ nhầm

Dòng 19–27 đếm `c.id` để hàng ảo từ `LEFT JOIN` của bộ rỗng không tính thành 1 dù `c.dueDay IS NULL`. Dòng 71–74 đặt kiểm tra chủ và insert chung một statement. Tách thành hai câu có thể dễ đọc trong Kotlin nhưng mở khoảng thời gian giữa kiểm tra và ghi nếu thiếu transaction. Các câu `UPDATE/DELETE` dùng so sánh `setId = NULL` khi không có bộ hợp lệ, nên không khớp hàng nào.

<a id="file-16"></a>

### 5.16 `ReviewDao.kt`

[app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L12)

#### 5.16.1 Mục đích

Đọc queue Study/Review, kiểm tra scope ở mọi bước, commit grade và lịch cùng nhau, tính tổng kết Study. Bỏ DAO làm mất đường dữ liệu của cả hai chế độ.

#### 5.16.2 Liên hệ

Database cung cấp, `ReviewRepository` gọi, DAO dùng SQL trên bộ/thẻ/log và rule thuần Kotlin. Test gọi trực tiếp một số hàm thấp hơn để dựng dữ liệu kiểm thử.

#### 5.16.3 Import quan trọng

`@Transaction` bao quanh method có thân hàm để Room thực hiện thứ tự thao tác trong một transaction. `LocalDate` xử lý ngày lịch, còn `ReviewGrade`, `isEligibleForReview`, `nextReviewSchedule` cung cấp quy tắc domain.

#### 5.16.4 Kiểu và thuộc tính

`data class ReviewCounts(val newCount: Int, val dueCount: Int)` là projection phân tách thẻ mới và thẻ có ngày đến hạn. `data class SessionCounts(val remembered: Int, val forgot: Int)` là projection tổng kết Study và cũng được ViewModel dựng trong Review. Hai DTO public có constructor từ các cột aggregate hoặc bộ đếm RAM. `interface ReviewDao` public, các phương thức query public và một method Kotlin có thân.

#### 5.16.5 Hàm

`profileId/setId/cardId` là phạm vi; `sessionId` là định danh phiên. `today/dueDay` kiểu `Long` là epoch day, `reviewedAt` là epoch millis, `reviewDate` là ngày lịch tại lúc đánh giá. SQL ở mục 7.

| Dòng và chữ ký | Caller, luồng thực thi và edge case |
|---|---|
| 25 `fun observeReviewCounts(profileId: Long, setId: Long, today: Long): Flow<ReviewCounts>` | Repository/test lấy hai số qua aggregate. Thẻ ngày tương lai không thuộc nhóm nào; bộ thiếu cho 0/0. |
| 35 `suspend fun getEligibleCardIds(profileId: Long, setId: Long, today: Long): List<Long>` | Repository đọc queue Study một lần, lọc ngày, xếp thẻ đến hạn trước thẻ mới. Có thể rỗng. |
| 43 `suspend fun getAllCardIds(profileId: Long, setId: Long): List<Long>` | Repository đọc queue Review, lấy tất cả ID của bộ theo `createdAt,id`. |
| 50 `suspend fun getCard(profileId: Long, setId: Long, cardId: Long): Flashcard?` | Repository và transaction đọc một thẻ còn thuộc phạm vi; sai chủ/bộ hay xóa rồi cho `null`. |
| 60 `suspend fun getSessionCounts(profileId: Long, setId: Long, sessionId: String): SessionCounts` | Repository đọc tổng log còn tồn tại theo scope; đếm theo từng enum, 0/0 nếu chưa có. |
| 71 `suspend fun hasGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long): Boolean` | `submitGrade` kiểm tra trùng qua `EXISTS`; cả scope thẻ và cặp phiên/thẻ phải khớp. |
| 82 `suspend fun insertGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long, grade: ReviewGrade, reviewedAt: Long)` | `submitGrade` chèn log, trả `Unit`. Query tìm cardId trong phạm vi. Sai scope ném lỗi cột bắt buộc, khóa ghép trùng ném lỗi constraint. |
| 97 `suspend fun updateSchedule(profileId: Long, setId: Long, cardId: Long, stage: Int, dueDay: Long): Int` | `submitGrade` cập nhật hai cột lịch trong scope; trả số hàng. Hàm thấp này không tự validate bậc/ngày. |
| 100 `suspend fun submitGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long, grade: ReviewGrade, reviewedAt: Long, reviewDate: LocalDate): Boolean` | Repository gọi khi Study chấm. Đọc thẻ, kiểm trùng, kiểm hạn, tính lịch, chèn và cập nhật trong một transaction. `true` khi có grade của khóa, `false` khi thẻ không tồn tại trong scope hoặc chưa đến hạn. Exception làm rollback và truyền lên caller. |

Trích phần thân `submitGrade`, dòng 109–120.

```kotlin
val card = getCard(profileId, setId, cardId) ?: return false
if (hasGrade(profileId, setId, sessionId, cardId)) return true

val dueDay = card.dueDay
val dueDate = if (dueDay == null) null else LocalDate.ofEpochDay(dueDay)
if (!isEligibleForReview(dueDate, reviewDate)) return false

val schedule = nextReviewSchedule(card.stage, grade, reviewDate)
insertGrade(profileId, setId, sessionId, cardId, grade, reviewedAt)
val updated = updateSchedule(profileId, setId, cardId, schedule.stage, schedule.dueDate.toEpochDay())
check(updated == 1) { "Could not update the graded card's schedule." }
return true
```

1. Elvis return nếu không có thẻ đúng scope thì bỏ qua trước mọi mutation.
2. Kiểm tra đã commit đứng trước kiểm hạn. Sau commit, thẻ thường đã có hạn tương lai. Retry cùng khóa vẫn trả thành công vì grade cũ có hiệu lực.
3. Đưa nullable epoch day về nullable ngày lịch. Rule nhận `null` là mới. Nếu thẻ future tại lúc đánh giá thì không ghi.
4. Tính lịch trước insert. `require` trong rule bảo vệ stage nằm trong khoảng; lỗi stage không hợp lệ nổi lên như lỗi thao tác.
5. Chèn log và cập nhật đúng hàng. `check` ném `IllegalStateException` khi số hàng bất thường, để SQLite rollback phần chèn trong cùng transaction.

#### 5.16.6 Dễ nhầm

Khóa ghép đảm bảo SQLite không ghi hai log cùng cặp. Transaction đảm bảo log và lịch commit cùng nhau, còn `hasGrade` làm retry thuận lợi. Bỏ transaction có thể giữ một log trong khi lịch chưa tiến. Bỏ kiểm tra trùng mà giữ khóa thì retry có thể bị báo lỗi hoặc không đủ hạn. Dùng một biểu thức update/insert khác chỉ tương đương nếu vẫn giữ phạm vi, thứ tự kiểm tra, tính nguyên tử và ngữ nghĩa first-wins. Các helper ghi thấp hơn của DAO vẫn public và có thể bị dùng sai nếu caller mới đi vòng `submitGrade`.

<a id="file-17"></a>

### 5.17 `LibraryValidation.kt`

[app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L3)

#### 5.17.1 Mục đích

Đặt quy tắc text thuần Kotlin dùng chung. Bỏ file đòi hỏi thay toàn bộ call site hoặc chấp nhận lệch giữa button validation và dữ liệu ghi.

#### 5.17.2 Liên hệ

`ProfileScreen`, `EditorScreen`, `ProfileRepository`, `LibraryRepository` và `LibraryValidationTest` dùng một hoặc nhiều hàm. Đầu vào string thô, đầu ra bool/string/string nullable.

#### 5.17.3 Import quan trọng

Không có import. `trim`, `ifEmpty`, toán tử `in` và các kiểu dữ liệu thuộc Kotlin chuẩn.

#### 5.17.4 Kiểu và thuộc tính

Không liên kết thành class; các hàm top-level public. Ba hằng `private const val` giới hạn set name 80, description 500, mỗi card face 2000.

#### 5.17.5 Hàm

Mọi hàm bên dưới thực hiện đồng bộ, deterministic, không đọc/ghi kho; đầu vào `value` là `String` không-null.

| Dòng và chữ ký | Caller, bước xử lý, case biên |
|---|---|
| 7 `fun trimField(value: String): String` | Repository và validation gọi. `trim()` bỏ whitespace hai đầu, giữ whitespace giữa. Chuỗi toàn whitespace thành rỗng. |
| 9 `fun isValidProfileName(value: String): Boolean` | Profile UI và Repository. Tên hợp lệ nếu sau trim còn ký tự. Không đặt trần ở hàm này. |
| 11 `fun isValidSetName(value: String): Boolean` | Editor và LibraryRepository. Độ dài sau trim từ 1 đến 80, kể cả hai biên. |
| 14 `fun isValidDescription(value: String): Boolean` | Editor và Repository. Tối đa 500 sau trim; rỗng hợp lệ do optional. |
| 17 `fun normalizeDescription(value: String): String?` | LibraryRepository dùng sau validation. Trả chuỗi sau trim, hoặc `null` qua `ifEmpty`. |
| 19 `fun isValidCardFace(value: String): Boolean` | Editor và Repository áp dụng cho từng mặt độc lập. Độ dài 1 đến 2000 sau trim. |

#### 5.17.6 Dễ nhầm

`normalizeDescription` chỉ chuẩn hóa; caller có trách nhiệm validate độ dài. `String.length` đếm đơn vị UTF-16 trên Android, nên emoji kết hợp có thể chiếm nhiều đơn vị dù mắt nhìn như một ký tự. Dùng một nơi định nghĩa rule giữ UI và data nhất quán; bỏ validation lúc ghi khiến một caller khác có thể lưu tên trắng qua DB.

<a id="file-18"></a>

### 5.18 `ReviewRules.kt`

[app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L6)

#### 5.18.1 Mục đích

Định nghĩa thuật toán lịch cố định, điều kiện thẻ và công thức recall. Nếu bỏ file, logic hiển thị/ghi lịch và tổng kết mất quy tắc chung.

#### 5.18.2 Liên hệ

`ReviewDao` kiểm hạn và tính lịch; `ReviewRepository` và `SetDetailViewModel` cũng dùng điều kiện ngày. `GradedStudyViewModel/Screen` truyền `ReviewGrade`; `ReviewSummaryScreen` gọi `recallRatePercent`. Các rule có JVM tests.

#### 5.18.3 Import quan trọng

`java.time.LocalDate` tính ngày lịch kể cả đổi tháng/năm. `kotlin.math.roundToInt` làm tròn phần trăm thành số nguyên.

#### 5.18.4 Kiểu và thuộc tính

`enum class ReviewGrade` public với `REMEMBERED` và `FORGOT`; tập giá trị đóng và tên lưu trong Room. `data class ReviewSchedule(val stage: Int, val dueDate: LocalDate)` trả hai kết quả như một giá trị. `private val rememberedIntervals` là `List<Long>` theo thứ tự stage; `LocalDate.plusDays` nhận `Long`.

#### 5.18.5 Hàm

- Dòng 15 — `fun isEligibleForReview(dueDate: LocalDate?, today: LocalDate): Boolean`. Trả `true` nếu ngày đến hạn trống hoặc không sau hôm nay, `false` nếu future. Trong `dueDate == null || dueDate <= today`, toán hạng phải chỉ được tính khi ngày không-null. Không có mutation. SQL queue dùng điều kiện tương đương ở epoch day.
- Dòng 18 — `fun nextReviewSchedule(currentStage: Int, grade: ReviewGrade, reviewDate: LocalDate): ReviewSchedule`. `ReviewDao.submitGrade` gọi sau kiểm scope và hạn. `require` ném lỗi nếu stage không thuộc 0–6. Forgot trả bậc 0 và ngày mai. Remembered tăng một, chặn ở 6, dùng chỉ mục `nextStage - 1` để lấy ngày chờ. Tính từ ngày đánh giá thực tế và trả lịch mới, chưa ghi DB.
- Dòng 29 — `fun recallRatePercent(remembered: Int, forgot: Int): Int?`. Summary gọi với số đếm theo loại. `require` chặn số âm. Ép `remembered.toLong()` trước phép cộng giảm nguy cơ tràn nếu hai đầu vào `Int` lớn. `reviewed == 0L` trả `null`; trường hợp có điểm trả `(100.0 * remembered / reviewed).roundToInt()`. Không sửa state; zero grade khác 0% của ít nhất một Forgot.

#### 5.18.6 Dễ nhầm

```kotlin
require(currentStage in 0..rememberedIntervals.size)
if (grade == ReviewGrade.FORGOT) {
    return ReviewSchedule(stage = 0, dueDate = reviewDate.plusDays(1))
}

val nextStage = (currentStage + 1).coerceAtMost(rememberedIntervals.size)
val daysUntilReview = rememberedIntervals[nextStage - 1]
return ReviewSchedule(stage = nextStage, dueDate = reviewDate.plusDays(daysUntilReview))
```

Bậc 0 có nghĩa trước lần Remembered tiếp theo sẽ dùng interval 1 ngày. Bậc 6 tiếp tục nhận 60 ngày khi nhớ. Nếu bỏ `coerceAtMost`, lần nhớ ở stage 6 tạo chỉ số ngoài danh sách; nếu dùng `currentStage` thay `nextStage - 1`, riêng lúc đã đạt trần cũng lỗi index. `plusDays` xử lý chuyển tháng/năm theo calendar. Bảng mức ít mã và dễ test, giới hạn của nó là không học tham số riêng của từng người hoặc ước lượng xác suất quên.

<a id="file-19"></a>

### 5.19 `ProfileScreen.kt`

[app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt)

#### 5.19.1 Mục đích

Màn hình chọn và quản lý hồ sơ cục bộ. Bỏ file sẽ mất UI khởi đầu, model hiển thị hồ sơ và kiểu trạng thái mà ViewModel và NavHost dùng.

#### 5.19.2 Quan hệ

`FlashcardNavHost` truyền trạng thái của `ProfileViewModel`, nối Retry, Create, Rename và Delete trực tiếp sang ViewModel. Select đi qua lambda của NavHost để xử lý riêng trường hợp người dùng chọn lại hồ sơ đang active. `LibraryValidation.kt` cung cấp kiểm tra tên, `strings.xml` cung cấp nhãn và `FlashcardAppTheme` bọc fixture Preview.

#### 5.19.3 Import quan trọng

`rememberSaveable` giữ dữ liệu có thể lưu trong saved instance state, `mutableStateOf` khiến Compose theo dõi thay đổi qua delegated property `by`. `LaunchedEffect` phản ứng với kết quả ghi do ViewModel cung cấp. `imePadding` dùng inset bàn phím và `consumeWindowInsets(innerPadding)` đánh dấu phần inset đã áp dụng bởi Scaffold. `@StringRes` cho phép tooling phân biệt ID chuỗi với số nguyên tùy ý.

#### 5.19.4 Kiểu và thuộc tính

- `ProfileRow(id: Long, displayName: String)` (dòng 43) là data class công khai, mỗi hàng chứa khóa để chọn/sửa/xóa và tên để vẽ.
- `ProfileUiState` (45) là sealed interface công khai. `Loading` và `Error` là singleton. `Ready(profiles: List<ProfileRow>, activeProfileId: Long? = null, writeStatus: ProfileWriteStatus = Idle)` giữ snapshot danh sách, ID có thể chưa được chọn và kết quả action. Danh sách có thể rỗng mà vẫn là một lần đọc thành công.
- `ProfileWriteStatus(@get:StringRes val message: Int?)` (55) là enum công khai gồm `Idle(null)`, `Saving`, `Created`, `Renamed`, `Deleted`, `Failed`, `SelectionFailed`. Mỗi trạng thái có thông báo cố định nếu cần. Annotation hướng vào getter, UI dùng `stringResource` để đọc thông báo.

#### 5.19.5 Hàm

Các hàm dưới đây là composable trả `Unit`. Hàm preview tạo dữ liệu mẫu và dùng callback rỗng.

- Dòng 66, `fun ProfileScreen(uiState: ProfileUiState, onRetry: () -> Unit, onSelectProfile: (Long) -> Unit, onCreateProfile: (String) -> Unit, onRenameProfile: (Long, String) -> Unit, onDeleteProfile: (Long) -> Unit, modifier: Modifier = Modifier)`. NavHost và preview truyền snapshot, hành động theo ID/tên, và modifier từ caller. Scaffold vẽ tiêu đề, nhường không gian bàn phím rồi chuyển `Loading/Error` vào `ProfileReadStatus` và `Ready` vào `ProfileList`. UI nhận lỗi dưới dạng state.
- Dòng 104, `private fun ProfileReadStatus(onRetry: (() -> Unit)? = null)`. Màn hình gọi khi đọc chưa xong hoặc thất bại. Callback null làm tín hiệu để vẽ spinner. Khi có callback, hiển thị lỗi và Retry. Column cuộn được khi chiều cao nhỏ.
- Dòng 124, `private fun ProfileList(uiState: ProfileUiState.Ready, onSelectProfile: (Long) -> Unit, onCreateProfile: (String) -> Unit, onRenameProfile: (Long, String) -> Unit, onDeleteProfile: (Long) -> Unit)`. Chỉ chạy với snapshot đã đọc. Tạo cờ mở form, ID đổi tên, draft tên, cờ đã submit và ID xác nhận xóa bằng `rememberSaveable`. Tìm profile đang đổi tên theo ID. Danh sách rỗng luôn hiện form tạo. Các thao tác quản lý bị khóa khi đang ghi hoặc đang sửa tên. Hồ sơ đang chọn hiện nhãn Active profile. `LazyColumn.items` chọn khóa bằng ID. Bấm Create khởi tạo draft rỗng, bấm Rename sao chép tên hiện tại, bấm Select gọi callback với ID. Xóa mở dialog khi ID còn tồn tại và thao tác ghi đã rảnh. Xác nhận xóa dọn ID dialog rồi chuyển ID qua callback. Trạng thái lỗi ghi hiện thông báo, còn draft được giữ để sửa hoặc gửi lại.
- Dòng 277, `private fun ProfileNameForm(name: String, onNameChange: (String) -> Unit, @StringRes submitLabel: Int, onSubmit: () -> Unit, onCancel: (() -> Unit)?, enabled: Boolean)`. Cả create và rename gọi cùng form. Tên và thay đổi theo từng ký tự do caller giữ, submit label thay theo thao tác. `isValidProfileName` chỉ bật submit khi chuỗi sau trim có ít nhất một ký tự. Trạng thái nút là feedback duy nhất dành riêng cho tên không hợp lệ. Cancel chỉ hiện nếu có callback, nên khi chưa có profile thì form tạo đầu tiên không có Cancel.
- Dòng 316, `private fun ProfileTextButton(@StringRes label: Int, onClick: () -> Unit, enabled: Boolean = true)`. Wrapper cho các nút hành động nhẹ và nút dialog. Hàm lấy nhãn từ resource, dùng màu chữ `secondary` và chuyển trạng thái enabled.
- Dòng 333, `private fun DeleteProfileDialog(profileName: String, onConfirm: () -> Unit, onCancel: () -> Unit)`. `ProfileList` cấp tên và hành động. `AlertDialog` nêu hậu quả với các bộ, thẻ, lịch sử, nội dung dài cuộn được. Dismiss hoặc Cancel chạy `onCancel`. Nút Delete chạy `onConfirm`. Hàm chỉ vẽ UI và gọi callback.

| Dòng | Chữ ký Preview và helper | Dữ liệu hoặc tình huống |
|---|---|---|
| 357 | `private fun ProfileLoadingPreview()` | Truyền `Loading` qua `ProfilePreview`. |
| 363 | `private fun ProfileEmptyPreview()` | `Ready(emptyList())`, form tạo profile đầu. |
| 370 | `private fun ProfileListPreview()` | Linh và Minh, active ID 1. Có cấu hình ngang 130%. |
| 381 | `private fun ProfileReadErrorPreview()` | `Error` và giao diện Retry. |
| 387 | `private fun ProfileSavingPreview()` | Danh sách rỗng, `Saving`, kiểm tra form bị khóa. |
| 393 | `private fun ProfileSelectionRetryPreview()` | Một hồ sơ và `SelectionFailed`. |
| 404 | `private fun ProfileDeletePreview()` | Tự bọc theme rồi gọi dialog tên Linh. |
| 411 | `private fun ProfilePreview(uiState: ProfileUiState)` | Dùng cùng `ProfileScreen` với snapshot tham số trong theme. |

#### 5.19.6 Đoạn cần giải thích

Dòng 142–157 dùng một lambda cục bộ để thống nhất thao tác xóa draft và chỉ xử lý kết quả cho lần submit còn theo dõi.

```kotlin
val clearNameForm = {
    nameDraft = ""
    creatingProfile = false
    renamingProfileId = null
    submittedName = false
}

LaunchedEffect(uiState.writeStatus) {
    if (submittedName) {
        when (uiState.writeStatus) {
            ProfileWriteStatus.Created, ProfileWriteStatus.Renamed -> clearNameForm()
            ProfileWriteStatus.Failed -> submittedName = false
            else -> Unit
        }
    }
}
```

Nếu gọi `clearNameForm` ngay sau event submit, lỗi ghi làm mất dữ liệu nhập và khả năng thử lại nhanh. Nếu bỏ effect, thao tác thành công vẫn để form đang sửa mở. Cờ `submittedName` hạn chế việc một thông báo tồn tại sẵn làm dọn form mới. Cách này dựa vào các lần chuyển trạng thái của ViewModel. Form và ID dialog là dữ liệu phục hồi UI, còn profile thật và lựa chọn active do tầng dữ liệu quản lý. Mẫu `rememberSaveable` cho dialog tương ứng với `ItemDetailsBody` trong Inventory.

<a id="file-20"></a>

### 5.20 `SetListScreen.kt`

[app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt)

#### 5.20.1 Mục đích

Hiển thị danh sách bộ thẻ thuộc profile đang mở và các số tổng hợp. Nếu bỏ file, route danh sách và `SetListViewModel` mất UI và contract state.

#### 5.20.2 Quan hệ

`FlashcardNavHost` xác thực profile, thu `SetListViewModel.uiState` khi RESUMED và truyền tên từ `ProfileUiState.Ready`. Nút profile mở route quản lý, Create mở editor tạo set, chạm bộ mở Set Detail, Retry gọi ViewModel. Kiểu hàng `SetWithCounts` là projection từ `LibraryDao.kt`. UI sử dụng số liệu đã tính từ tầng dữ liệu.

#### 5.20.3 Import quan trọng

`LazyColumn` và `items` hỗ trợ danh sách dựng theo vùng nhìn, định danh theo ID. `pluralStringResource` tách số chọn biến thể ngữ pháp khỏi các tham số định dạng. `TopAppBar` được dùng trong phạm vi opt-in Material3 của file này.

#### 5.20.4 Kiểu và thuộc tính

`SetListUiState` (39) là sealed interface công khai gồm singleton `Loading`, `Error` và data class `Ready(val sets: List<SetWithCounts>)`. Một `Ready` có danh sách trống vẫn cho biết đã đọc thành công. Việc dùng trực tiếp projection giữ ít lớp chuyển đổi, đồng thời tạo phụ thuộc từ UI tới kiểu trả về của DAO.

#### 5.20.5 Hàm

- Dòng 47, `fun SetListScreen(profileName: String, uiState: SetListUiState, onManageProfiles: () -> Unit, onCreateSet: () -> Unit, onOpenSet: (Long) -> Unit, onRetry: () -> Unit, modifier: Modifier = Modifier)`. Composable trả `Unit`. App bar lấy tên profile tham số, giới hạn độ rộng 168 dp, ellipsis một dòng. Nút Create nằm ở item đầu của `LazyColumn` nên vẫn hiện khi Loading hoặc Error. `when` hiển thị spinner, lỗi với Retry, thông báo danh sách rỗng hoặc hàng theo ID. ID hàng đi vào callback mở set. Chỉ đọc state truyền vào và gửi event.
- Dòng 147, `private fun SetListCard(set: SetWithCounts, onClick: () -> Unit)`. Composable trả `Unit`, `SetListScreen` gọi từng hàng Ready. `OutlinedCard` bấm toàn bộ bề mặt, hiện tên set và `cardCount`/ `eligibleCount` trên CardSurface. Số thẻ là quantity và cũng là đối số format thứ nhất. Số đủ điều kiện là đối số thứ hai.

| Dòng | Chữ ký Preview và helper | Dữ liệu hoặc tình huống |
|---|---|---|
| 181 | `private fun SetListLoadingPreview()` | Truyền `Loading` vào helper. |
| 187 | `private fun SetListEmptyPreview()` | `Ready(emptyList())`. |
| 193 | `private fun SetListErrorPreview()` | `Error` và nút Retry. |
| 200 | `private fun SetListPopulatedPreview()` | Ba bộ giả với 12/4, 1/1, 0/0 tổng/đủ điều kiện. Có cấu hình ngang 130%. |
| 213 | `private fun SetListPreview(uiState: SetListUiState)` | Gọi màn hình trong theme với profile Linh và callback rỗng. |

#### 5.20.6 Đoạn cần giải thích

```kotlin
items(items = uiState.sets, key = { it.id }) { set ->
    SetListCard(set = set, onClick = { onOpenSet(set.id) })
}
```

Dòng 136–138 truyền hàm chờ click. Recomposition có thể dựng lambda mới mà chưa điều hướng. `key` giữ danh tính hàng khi thứ tự thay đổi, giúp Compose theo dõi item ổn định hơn khóa theo vị trí. Tên profile rút gọn trên màn hình nhỏ và các số đếm thể hiện snapshot do ViewModel đưa xuống.

<a id="file-21"></a>

### 5.21 `SetDetailScreen.kt`

[app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt)

#### 5.21.1 Mục đích

Hiển thị set, thẻ và lịch đã lưu, mở editor và kiểm tra khả năng bắt đầu một phiên. Bỏ file làm mất màn hình chi tiết, contract đọc/xóa và trạng thái chuẩn bị phiên.

#### 5.21.2 Quan hệ

`SetDetailViewModel` cung cấp metadata, các hàng thẻ và trạng thái action. `FlashcardNavHost` map Back, Add/Edit vào route, `onRetry` và `onDeleteSet` vào ViewModel. Start Study hoặc Review gọi `prepareStudy(mode)`. Route theo dõi `StudyStartState.Ready` để điều hướng. `Unavailable` được xử lý ở route, chẳng hạn set vừa bị xóa hoặc ID hết hiệu lực.

#### 5.21.3 Import quan trọng

`DropdownMenu` tạo menu hành động, `rememberSaveable` giữ cờ menu/dialog và `DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)` hiển thị `LocalDate` theo locale mặc định dùng bởi formatter. `StudyMode` liên kết action của màn hình thư viện với contract của phiên học trong package `ui.study`.

#### 5.21.4 Kiểu và thuộc tính

- `SetDetailCardRow(id: Long, front: String, nextReviewDate: LocalDate? = null)` (54), data class công khai mang ID, nội dung mặt trước và ngày hiển thị có thể vắng.
- `SetDeletionStatus` (56), enum công khai `Idle`, `Deleting`, `Failed`. Thành công được phản ánh qua quan sát set thành `Unavailable`.
- `StudyStartState` (58), sealed interface công khai có singleton `Idle`, `Checking`, `Empty`, `Error` và `Ready(val mode: StudyMode)`. Chỉ Ready cần payload để chọn route.
- `SetDetailUiState` (66), sealed interface công khai có singleton `Loading`, `Error`, `Unavailable` và `Ready(setName: String, description: String?, eligibleCount: Int, cards: List<SetDetailCardRow>, deletionStatus: SetDeletionStatus = Idle, studyStart: StudyStartState = Idle)`. Xóa và chuẩn bị phiên là hai chiều trạng thái đặt cạnh snapshot bộ.

#### 5.21.5 Hàm

- Dòng 82, `fun SetDetailScreen(uiState: SetDetailUiState, onBack: () -> Unit, onRetry: () -> Unit, onAddCard: () -> Unit, onEditSet: () -> Unit, onEditCard: (Long) -> Unit, onDeleteSet: () -> Unit, onStartStudy: () -> Unit, onStartReview: () -> Unit, modifier: Modifier = Modifier)`. Composable trả `Unit`. Back gọi route callback. Retry chỉ nằm trong Error. Ready hiện một header và hàng thẻ theo ID. Hàng thẻ gọi editor với ID thẻ, còn Add/Edit set/Study/Review chuyển action theo set của route. Nội dung căn giữa với tối đa 720 dp, `LazyColumn` để cuộn. Cờ dialog chỉ bật từ menu và có điều kiện `details != null && showDeleteConfirmation && actionsEnabled`. Confirm đóng dialog trước khi yêu cầu ViewModel xóa. Loading hiện cảnh báo tiến trình và Unavailable không thêm item.
- Dòng 203, `private fun SetDetailActions(onEditSet: () -> Unit, onShowDeleteConfirmation: () -> Unit)`. Composable trả `Unit`. Menu giữ `expanded` saveable, đóng khi dismiss hoặc khi chọn. Edit gọi ngay callback điều hướng. Delete yêu cầu mở xác nhận tại composable cha.
- Dòng 232, `private fun SetDetailHeader(details: SetDetailUiState.Ready, actionsEnabled: Boolean, onAddCard: () -> Unit, onStartStudy: () -> Unit, onStartReview: () -> Unit)`. Composable trả `Unit`. Dùng `cards.size` làm tổng, hiện mô tả nếu có. Study cần `eligibleCount > 0`, Review cần `cardCount > 0`, Add chỉ cần quyền thao tác của UI. `if/else if` ưu tiên báo bộ trống, rồi không có thẻ đủ điều kiện, rồi phiên báo Empty khi snapshot còn có thẻ đủ điều kiện. Hai `when` sau hiển thị đang kiểm tra/lỗi bắt đầu và đang xóa/lỗi xóa. Sau lỗi, người dùng có thể bấm lại action.
- Dòng 309, `private fun SetDetailCard(card: SetDetailCardRow, enabled: Boolean, onClick: () -> Unit)`. Composable trả `Unit`. Render mặt trước tối đa 3 dòng, ellipsis, nhãn Edit với màu theo khả dụng. Chỉ vẽ dòng Next review nếu `nextReviewDate` khác null, định dạng ngày có sẵn. Callback phát khi chạm hàng đang enabled.
- Dòng 360, `private fun DeleteSetDialog(setName: String, onCancel: () -> Unit, onConfirm: () -> Unit)`. Composable trả `Unit`. Người gọi cấp tên set và hàm xử lý. AlertDialog giải thích xóa set kéo theo thẻ và lịch sử, nội dung cuộn được, dismiss dùng luồng Cancel. Nút cuối chỉ chuyển event xác nhận.

| Dòng | Chữ ký Preview và helper | Dữ liệu hoặc tình huống |
|---|---|---|
| 389 | `private fun SetDetailLoadingPreview()` | Gọi helper với `Loading`. |
| 395 | `private fun SetDetailErrorPreview()` | `Error`. |
| 401 | `private fun SetDetailEmptyPreview()` | Bộ Compose layouts, không mô tả, không thẻ, 130%. |
| 414 | `private fun SetDetailNoEligiblePreview()` | Một thẻ có ngày đã lưu nhưng 0 eligible, 130%. |
| 433 | `private fun SetDetailPopulatedPreview()` | Dùng fixture 2 thẻ, 1 eligible. |
| 439 | `private fun SetDetailLandscapePreview()` | Cùng fixture ở 640 × 360 dp, 130%. |
| 445 | `private fun SetDetailDeletingPreview()` | `copy` fixture với `Deleting`. |
| 451 | `private fun SetDetailDeleteFailedPreview()` | `copy` fixture với `Failed`. |
| 457 | `private fun DeleteSetDialogPreview()` | Bọc theme và vẽ dialog có tên. |
| 478 | `private fun SetDetailPreview(uiState: SetDetailUiState)` | Bọc theme, chuyển snapshot vào màn hình, toàn bộ callback rỗng. |

`private val populatedSetDetailPreviewState` ở 463 cấp tên, mô tả và dữ liệu mẫu gồm một thẻ có ngày 2026-12-04 và một thẻ chưa có ngày.

#### 5.21.6 Đoạn cần giải thích

```kotlin
val details = uiState as? SetDetailUiState.Ready
val actionsEnabled = details != null &&
    details.deletionStatus != SetDeletionStatus.Deleting &&
    details.studyStart != StudyStartState.Checking &&
    details.studyStart !is StudyStartState.Ready
```

Dòng 95–99 dùng safe cast nên có thể xử lý Loading hoặc Error mà không ép kiểu gây lỗi. Các điều kiện giữ nút đóng trong khoảng xóa, kiểm tra hoặc đã sẵn sàng đi route. Nếu chỉ khóa tại lúc ghi, người dùng có thể khởi tạo action khác hoặc bấm thêm lần nữa trong khoảng chuẩn bị. Guard UI giúp trải nghiệm, guard ViewModel và kiểm tra scope của repository vẫn cần vì event có thể đến trước lần recomposition. Back trên app bar vẫn hoạt động khi đang xóa hoặc kiểm tra. Màn hình thích ứng bằng giới hạn chiều rộng, bố trí nút và cuộn, còn tiêu chí đủ điều kiện thực tế được xác minh khi chuẩn bị phiên.

<a id="file-22"></a>

### 5.22 `EditorScreen.kt`

[app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt)

#### 5.22.1 Mục đích

Một điểm vào Compose phục vụ tạo/sửa set và tạo/sửa thẻ, kèm xác nhận bỏ draft và xóa thẻ. Bỏ file sẽ mất form cho cả bốn route và kiểu `EditorForm` dùng chung cho ViewModel.

#### 5.22.2 Quan hệ

`EditorDestination` trong NavHost thu trạng thái ViewModel, chuyển `onRetry`, `onSave`, `onDeleteCard` sang ViewModel, và `onCancel` sang hành động quay về. `EditorViewModel` cung cấp snapshot ban đầu và trạng thái ghi, kiểm tra lại draft. `LibraryValidation.kt` dùng chung các quy tắc với form. Theme và resource cung cấp style, nhãn và thông báo.

#### 5.22.3 Import quan trọng

`BackHandler` đồng nhất nút Back hệ thống với Cancel của form và chặn hành động đi lui khi Busy. `rememberSaveable(initialSet.id)` hoặc `rememberSaveable(initialCard.id)` khởi tạo draft từ bản đọc ban đầu và dùng ID làm input để reset khi mục thay đổi trong composition. `@Composable () -> Unit` dùng như slot để truyền phần field vào layout chung.

#### 5.22.4 Kiểu và thuộc tính

- `EditorForm` (48) là sealed interface công khai có `val id: Long?`. `Set(name: String = "", description: String = "", id: Long? = null)` và `Card(front: String = "", back: String = "", id: Long? = null)` là data class bất biến, dùng `copy` tạo draft gửi đi, trường chung `id` nullable thể hiện tạo mới. Mô tả form là String rỗng khi thiếu, khác với thuộc tính nullable trong entity.
- `EditorWriteStatus(@get:StringRes val message: Int?)` (64) là enum công khai gồm `Idle(null)`, `Busy` và `Failed`. Save và Delete dùng chung chỉ báo.
- `EditorUiState` (70) là sealed interface công khai có singleton `Loading`, `Error`, `Unavailable`, `Finished`. Data class `Ready(initialForm: EditorForm, writeStatus: EditorWriteStatus = Idle)` giữ bản đọc gốc và tình trạng ghi để form local so sánh và render.

#### 5.22.5 Hàm

Tất cả hàm trong file là composable trả `Unit`.

- Dòng 82, `fun EditorScreen(uiState: EditorUiState, onRetry: () -> Unit, onSave: (EditorForm) -> Unit, onCancel: () -> Unit, onDeleteCard: () -> Unit, modifier: Modifier = Modifier)`. Điểm vào của destination và preview. Loading/Error gọi `EditorLoadStatus` với cờ failed, Ready dùng `when` theo subtype để chuyển callback tương ứng tới nội dung Set hoặc Card. Compiler có thể xác minh tất cả biến thể sealed. Finished/Unavailable rẽ sang Unit vì NavHost quản lý quay về.
- Dòng 119, `private fun EditorLoadStatus(failed: Boolean, onRetry: () -> Unit, onCancel: () -> Unit, modifier: Modifier)`. Render riêng trạng thái tải biểu mẫu, Cancel qua nút và Back. Khi failed có thông báo và Retry, còn loading dùng spinner và nhãn. Phần nội dung cuộn được. Callback retry chỉ hiện lúc lỗi đọc.
- Dòng 164, `private fun SetEditorContent(initialSet: EditorForm.Set, onSave: (EditorForm.Set) -> Unit, onCancel: () -> Unit, modifier: Modifier, writeStatus: EditorWriteStatus)`. Ready với subtype Set gọi hàm này. Hai draft tên/mô tả và cờ discard được saveable theo ID. ID có sẵn đặt tiêu đề Edit, so sánh từng draft với giá trị gốc để biết đã thay đổi. Hai hàm domain xác định giá trị hợp lệ. `EditorFormLayout` nhận nút Save gọi `initialSet.copy(name = nameDraft, description = descriptionDraft)`, giữ ID để VM đối chiếu. Cancel với draft thay đổi mở dialog, không đổi thì gọi ngay `onCancel`. Trường tên một dòng, mô tả nhiều dòng. Busy khóa nhập, Failed giữ draft và layout hiển thị lỗi. Dialog dùng tên gốc nếu đang sửa, dùng draft nếu đang tạo, xác nhận đóng và quay về.
- Dòng 236, `private fun CardEditorContent(initialCard: EditorForm.Card, onSave: (EditorForm.Card) -> Unit, onCancel: () -> Unit, onDeleteCard: () -> Unit, modifier: Modifier, writeStatus: EditorWriteStatus)`. Ready với subtype Card gọi hàm này. Khởi tạo draft hai mặt và hai cờ dialog theo ID, chỉ cho Save khi cả hai mặt hợp lệ, chuyển draft mới qua `copy`. Cả hai mặt dùng trường nhiều dòng, kiểm tra và báo lỗi riêng. Cancel với thay đổi đóng cờ delete rồi bật discard. Nút Delete chỉ có ở chế độ sửa, đóng cờ discard rồi bật delete. Confirm discard quay về, confirm delete gọi ViewModel. Dialog xóa ghi mặt trước gốc kể cả khi draft đã sửa. Luồng Delete áp dụng lên thẻ đang tồn tại, draft đang sửa chưa được Save.
- Dòng 329, `private fun EditorFormLayout(@StringRes title: Int, writeStatus: EditorWriteStatus, canSave: Boolean, onSave: () -> Unit, onCancel: () -> Unit, modifier: Modifier, onDeleteCard: (() -> Unit)? = null, formFields: @Composable () -> Unit)`. Hai form dùng chung Scaffold, app bar Cancel và chiều rộng tối đa 640 dp. Gọi slot field, hiển thị message theo status, dựng Save enabled khi rảnh và dữ liệu hợp lệ. Nếu callback xóa tồn tại thì dựng nút Delete Card. `imePadding` và column cuộn phục vụ bàn phím. `BackHandler` luôn được cài trong form, lambda chỉ gọi Cancel khi rảnh.
- Dòng 407, `private fun EditorDiscardDialog(name: String, @StringRes unnamedMessage: Int, onDismiss: () -> Unit, onConfirm: () -> Unit)`. Được gọi cho draft có thay đổi. `trimField` lấy tên có nội dung, dùng template có tên nếu chuỗi sau trim khác rỗng, nếu rỗng lấy fallback tương ứng set/thẻ. Chuyển hai callback vào `EditorConfirmDialog` với nhãn Keep editing và Discard.
- Dòng 430, `private fun EditorTextField(value: String, onValueChange: (String) -> Unit, @StringRes label: Int, @StringRes error: Int?, enabled: Boolean, singleLine: Boolean = false)`. Hai nội dung form truyền toàn bộ dữ liệu. `OutlinedTextField` dùng event nhập, đổi border và supporting text theo ID lỗi, dùng 1 dòng hoặc 3–5 dòng như cấu hình. Draft được cập nhật ở caller, trong file này field chỉ gọi callback.
- Dòng 462, `private fun EditorConfirmDialog(@StringRes title: Int, message: String, @StringRes dismissLabel: Int, @StringRes confirmLabel: Int, onDismiss: () -> Unit, onConfirm: () -> Unit)`. Vẽ dialog chung với title, nội dung cuộn, hai nút và màu theme. Được gọi cho discard, delete và Preview. Dismiss gửi hành động hủy. Confirm gửi hàm xử lý tại caller.

| Dòng | Chữ ký Preview và helper | Dữ liệu hoặc tình huống |
|---|---|---|
| 489 | `private fun EditorLoadingPreview()` | `Loading`. |
| 495 | `private fun EditorReadErrorPreview()` | `Error` với thiết lập 130%. |
| 501 | `private fun EditorCreateSetPreview()` | `EditorForm.Set()` trống. |
| 507 | `private fun EditorEditSetPreview()` | Set Compose layouts ID 1 và có mô tả. |
| 518 | `private fun EditorInvalidSetPreview()` | Tên toàn khoảng trắng và mô tả vượt giới hạn, 130%. |
| 525 | `private fun EditorCreateCardPreview()` | `EditorForm.Card()` trống. |
| 531 | `private fun EditorEditCardPreview()` | `previewCard`, thiết lập ngang 130%. |
| 537 | `private fun EditorSavingPreview()` | Form Set “Study notes” ở `Busy`. |
| 548 | `private fun EditorSaveFailedPreview()` | `previewCard` ở `Failed`. |
| 554 | `private fun EditorDiscardPreview()` | Form Set với slot dialog xác nhận bỏ chỉnh sửa. |
| 569 | `private fun EditorDeletePreview()` | Form Card với slot dialog xóa có nội dung mẫu. |
| 589 | `private fun EditorPreview(uiState: EditorUiState, dialog: @Composable () -> Unit = {})` | Gọi màn hình chính trong theme với callback rỗng và vẽ dialog slot nếu được truyền. |

`private val previewCard` (582) là fixture ID 2, hỏi về state hoisting và đáp về chuyển state lên caller.

#### 5.22.6 Đoạn cần giải thích

```kotlin
var frontDraft by rememberSaveable(initialCard.id) { mutableStateOf(initialCard.front) }
var backDraft by rememberSaveable(initialCard.id) { mutableStateOf(initialCard.back) }
var showDiscardDialog by rememberSaveable(initialCard.id) { mutableStateOf(false) }
var showDeleteDialog by rememberSaveable(initialCard.id) { mutableStateOf(false) }

val isBusy = writeStatus == EditorWriteStatus.Busy
val isEditingExisting = initialCard.id != null
val hasChanges = frontDraft != initialCard.front || backDraft != initialCard.back
val isFrontValid = isValidCardFace(frontDraft)
val isBackValid = isValidCardFace(backDraft)
```

Dòng 244–253 giữ nguyên văn đầu vào trong draft, kiểm tra hợp lệ bằng quy tắc domain. So sánh để báo discard là so sánh chuỗi thô. Ví dụ thêm một dấu cách ở cuối có thể mở xác nhận khi Cancel, dù repository sẽ trim khi Save. Dòng 282–296 chỉ báo lỗi một mặt nếu mặt đó khác dữ liệu ban đầu hoặc có ký tự, nên khi tạo thẻ và mới gõ mặt trước thì mặt sau ban đầu trống chưa báo đỏ. Cả hai mặt vẫn phải hợp lệ mới bật nút Save. Nếu đổi sang chỉ kiểm tra sau submit, UI phải có cách cho submit và gọi validation, cũng phải giữ kiểm tra tại ViewModel/data layer.

```kotlin
BackHandler {
    if (!isBusy) {
        onCancel()
    }
}
```

Dòng 345–349 giữ callback Back đang hoạt động ngay cả khi Busy để chặn việc Android chuyển về trong lúc ghi. `BackHandler(enabled = !isBusy)` có thể bỏ chặn trong khoảng Busy và để back dispatcher chạy hành vi phía dưới. Cờ discard/delete bảo vệ tính nhất quán hiển thị, còn tính toàn vẹn của lệnh lưu phụ thuộc tầng dữ liệu. Save dựa trên validity, nên form sửa hợp lệ có thể gửi lại dù chưa đổi nội dung.

<a id="file-23"></a>

### 5.23 `GradedStudyScreen.kt`

[app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt)

#### 5.23.1 Mục đích

UI chung cho phiên Study có lịch và Review chỉ đếm trong phiên. Bỏ file sẽ mất thao tác lật, đánh giá, xác nhận thoát và kiểu trạng thái phiên mà ViewModel/NavHost cần.

#### 5.23.2 Quan hệ

`GradedStudyDestination` chuyển `mode`, `GradedStudyUiState`, `flip`, `rate`, `retry`, `finishSession` từ `GradedStudyViewModel`. Destination thay UI bằng summary khi Finished và quay về Set Detail khi Empty/Closed. `ReviewGrade` là enum từ domain, `SessionCounts` là kiểu số liệu dùng cho Finished. UI lấy ba màu nút đánh giá từ `Color.kt`.

#### 5.23.3 Import quan trọng

`BoxWithConstraints` cung cấp chiều rộng/cao khả dụng, `Dp` biểu diễn kích thước giao diện. `BackHandler` nhận Back hệ thống. `key` đặt danh tính mới cho subtree cuộn theo cặp vị trí và mặt thẻ. `ButtonColors` cho phép truyền cấu hình màu từ màn hình xuống phần Retry. `rememberSaveable` giữ cờ dialog thoát.

#### 5.23.4 Kiểu và thuộc tính

- `StudyMode` (56) là enum công khai `Study`/ `Review`. UI chọn tiêu đề theo mode, ViewModel dùng mode chọn hành vi nghiệp vụ.
- `StudyCardFace` (58) là enum công khai `Front`/ `Back`, thể hiện mặt đang vẽ.
- `StudyGradeStatus` (60) là enum công khai `Idle`, `Saving`, `Failed`, kiểm soát hành động và feedback.
- `GradedStudyUiState` (62) là sealed interface công khai. `Loading`, `Error`, `Empty`, `Closed` là singleton. `Finished(counts: SessionCounts)` có payload để vẽ summary. `Ready(cardText: String, face: StudyCardFace, position: Int, queueSize: Int, ratedCount: Int, answerRevealed: Boolean, gradeStatus: StudyGradeStatus = Idle)` biểu diễn văn bản mặt đang thấy, slot hiển thị 1-based, kích cỡ hàng ban đầu, số đã chấm và trạng thái. `answerRevealed` là đã từng lật xem đáp án cho thẻ này, độc lập với mặt đang hiển thị.

#### 5.23.5 Hàm

Các hàm đều trả `Unit`. Trừ `requestExit` là hàm cục bộ, các hàm đều là composable.

- Dòng 81, `fun GradedStudyScreen(mode: StudyMode, uiState: GradedStudyUiState, onFlip: () -> Unit, onGrade: (ReviewGrade) -> Unit, onRetry: () -> Unit, onExit: () -> Unit, modifier: Modifier = Modifier)`. NavHost truyền các action ViewModel, Preview truyền callback rỗng. Tính trạng thái saving từ Ready, chọn tiêu đề theo mode, nối Back và nút Exit với cùng hàm cục bộ. Scaffold vẽ trong chiều rộng tối đa 640 dp, nội dung cuộn. Sau khi trừ inset, đặt landscape khi rộng hơn cao và rộng ít nhất 480 dp. Chiều cao card là 46% chiều cao vùng khả dụng trong landscape, chặn trong 112–224 dp, hoặc 62% trong bố cục còn lại với 168–400 dp. Loading dùng `StudyProgress`, Error có Retry và Ready dùng `GradedStudyContent`. Empty/Closed/Finished thuộc xử lý của destination. Dialog chỉ hiện khi đã yêu cầu, còn Ready và rảnh. Confirm đóng rồi gọi `onExit`.
- Dòng 97, `fun requestExit()` cục bộ. `BackHandler` và nút Exit dùng `::requestExit`. Early return khi saving, Ready mở xác nhận, state khác gọi `onExit` ngay. Closure đọc state/callback của lần compose hiện tại. Việc tổng hợp kết quả hoặc quay về nằm ở ViewModel/NavHost.
- Dòng 187, `private fun GradedStudyContent(uiState: GradedStudyUiState.Ready, landscape: Boolean, cardHeight: Dp, textButtonColors: ButtonColors, onFlip: () -> Unit, onGrade: (ReviewGrade) -> Unit, onRetry: () -> Unit)`. Màn hình gọi khi có thẻ. Format vị trí từ slot/kích thước queue và vẽ số Rated. Vị trí nằm phía trên nút ở portrait, hoặc ở giữa hai nút ở landscape. Gọi `StudyCard` với chiều cao và trạng thái saving, sau đó dựng nút với hai grade cố định chỉ enabled sau reveal và lúc rảnh. Idle không hiện status, Saving hiện spinner, Failed hiện lời nhắc Retry. Các event chỉ phát khi bấm, kể cả trong quá trình recompose.
- Dòng 256, `private fun StudyCard(uiState: GradedStudyUiState.Ready, height: Dp, saving: Boolean, onFlip: () -> Unit)`. Hiển thị nhãn mặt, chỉ dẫn Tap to flip và nội dung `cardText`. Toàn thẻ gọi flip khi rảnh. Vùng văn bản cuộn trong chiều cao cố định. Đặt `key(uiState.position, uiState.face)` quanh vùng cuộn để đổi card hoặc mặt thì scroll state khởi tạo lại, thay đổi grade status cùng mặt thì giữ vị trí cuộn.
- Dòng 317, `private fun RatingButton(grade: ReviewGrade, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier)`. `GradedStudyContent` dựng hai nút có weight ở Row. Hàm chọn nhãn và accent xanh/cam theo grade, dùng GradeActionSurface khi enabled và màu theme riêng khi disabled. `heightIn(min = 48.dp)` đặt chiều cao tối thiểu, văn bản căn giữa và có biểu tượng trong string resource.
- Dòng 348, `private fun StudyProgress(@StringRes message: Int)`. Dùng cho spinner tải thẻ và ghi grade. Row ghép indicator 24 dp màu secondary và nội dung của message resource. Hàm đọc ID tài nguyên, không điều khiển job.
- Dòng 362, `private fun ExitStudyDialog(onDismiss: () -> Unit, onConfirm: () -> Unit)`. AlertDialog có thông điệp còn thẻ chưa chấm, Continue/Exit, cùng thao tác dismiss với Keep going. Nội dung cuộn được. Hàm chuyển action, ViewModel quyết định summary sau confirm.

| Dòng | Chữ ký Preview và helper | Dữ liệu hoặc tình huống |
|---|---|---|
| 391 | `private fun StudyFrontPreview()` | `previewFront`, chưa reveal. |
| 397 | `private fun StudyBackPreview()` | `previewBack`, đã reveal, 130%. |
| 403 | `private fun ReviewLandscapePreview()` | Mode Review, đang ở mặt trước sau khi đã thấy mặt sau, ngang 130%. |
| 409 | `private fun StudySavingPreview()` | Bản sao mặt sau với `Saving`. |
| 415 | `private fun StudySaveFailedPreview()` | Bản sao mặt sau với `Failed`, hiện Retry. |
| 421 | `private fun StudyExitPreview()` | Mặt sau với slot dialog xác nhận thoát. |
| 429 | `private fun StudyLoadingPreview()` | `Loading`. |
| 435 | `private fun StudyLoadFailedPreview()` | `Error`. |
| 455 | `private fun GradedStudyPreview(uiState: GradedStudyUiState, mode: StudyMode = StudyMode.Study, dialog: @Composable () -> Unit = {})` | Màn hình thật trong theme với dữ liệu giả, callback rỗng và slot dialog. |

Hai fixture file-private là `previewFront` (439), slot 3/8 đã đánh giá 1 thẻ, và `previewBack` (448), bản sao thay nội dung, mặt và cờ đã reveal.

#### 5.23.6 Đoạn cần giải thích

```kotlin
val saving = uiState.gradeStatus == StudyGradeStatus.Saving
val canRate = uiState.answerRevealed && !saving
```

Dòng 199–200 khóa hành động bằng cờ reveal, không phụ thuộc mặt hiện tại. Sau khi lật sang Back rồi lật về Front, nút vẫn enabled vì ViewModel chỉ đặt `answerRevealed = true` lúc lật sang Back và giữ giá trị khi quay về. Nếu dùng `face == Back`, UI sẽ thắt điều kiện chấm khác hành vi hiện hành. Nếu bỏ kiểm tra `saving`, người dùng vẫn có thể bấm action trong lúc write và nhận phản hồi UI khó hiểu dù ViewModel cũng tự guard. Khi `Failed`, nút Retry gửi grade đã lỗi trong ViewModel, còn hai nút grade cũng khả dụng nếu đã reveal. Người học có thể chọn grade mới thay vì Retry.

```kotlin
key(uiState.position, uiState.face) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = uiState.cardText,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
    }
}
```

Dòng 297–311 định danh cả slot và mặt để tránh mở mặt mới tại offset cuộn của mặt trước đó. Trade-off là lật lại sẽ bắt đầu ở một vị trí cuộn mới, kể cả khi người học muốn tiếp tục đọc từ offset trước. Lưu riêng scroll state từng mặt là cách có hành vi khác và thêm state. `showExitConfirmation` là UI state saveable, còn queue, vị trí và reveal do ViewModel giữ qua thay đổi cấu hình.

<a id="file-24"></a>

### 5.24 `ReviewSummaryScreen.kt`

[app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt)

#### 5.24.1 Mục đích

Hiển thị kết quả của phiên Study hoặc Review ngay tại destination phiên học khi state Finished. Bỏ file làm mất màn hình tổng kết và nút Done.

#### 5.24.2 Quan hệ

`GradedStudyDestination` cấp `Finished.counts` và callback trả đúng Set Detail, đồng thời xử lý Back hệ thống. UI dùng `SessionCounts` trong `ReviewDao.kt` và `recallRatePercent` trong `ReviewRules.kt`. Tên màn hình là Review summary cho cả hai chế độ.

#### 5.24.3 Import quan trọng

`SessionCounts` dùng chung cho dữ liệu truy vấn Study và số liệu Review trong RAM. `recallRatePercent` gom phép tính và quy tắc không có mẫu số. `stringResource` định dạng số và dấu phần trăm theo template resource.

#### 5.24.4 Kiểu và thuộc tính

File khai báo các composable. `counts` là input snapshot, `reviewed` và `recall` là giá trị dẫn xuất cục bộ. Theme được cấp từ caller hoặc Preview.

#### 5.24.5 Hàm

- Dòng 37, `fun ReviewSummaryScreen(counts: SessionCounts, onDone: () -> Unit, modifier: Modifier = Modifier)`. Composable trả `Unit`. Từ hai số đếm tạo tổng bằng `Long` và lấy recall nullable. Scaffold có app bar, column cuộn tối đa 640 dp và Card chứa ba hàng luôn xuất hiện. Chỉ thêm hàng Recall nếu phép tính có kết quả. Done rộng toàn bộ với chiều cao tối thiểu 48 dp và gửi callback. UI chỉ trình bày một snapshot đã có kết quả, xử lý lỗi đọc session nằm trước state Finished.
- Dòng 112, `private fun SummaryRow(label: String, value: String)`. Composable trả `Unit` do màn hình tổng kết gọi. Hai chuỗi đã định dạng được vẽ trong Row, label có weight để nhường chỗ cho giá trị nhấn đậm.
- Dòng 135, `private fun RatedReviewSummaryPreview()`. Bọc theme, vẽ `SessionCounts(remembered = 1, forgot = 1)` với Done rỗng. Hai annotation dựng portrait và landscape 130%. Kết quả 2 lượt và 50%.
- Dòng 143, `private fun ZeroRatingReviewSummaryPreview()`. Bọc theme, vẽ số liệu 0/0. Ba con số đều 0 và hàng Recall vắng.

#### 5.24.6 Đoạn cần giải thích

```kotlin
val reviewed = counts.remembered.toLong() + counts.forgot
val recall = recallRatePercent(remembered = counts.remembered, forgot = counts.forgot)
```

Dòng 42–43 nâng kiểu trước khi cộng để tránh overflow của phép cộng hai `Int`. Biến nullable `recall` dùng nhánh dòng 93–98 để bỏ hẳn hàng Recall khi không có phép chia hợp lệ. Hiển thị 0% trong trường hợp này sẽ đánh đồng với việc có câu trả lời và quên hết. `Reviewed` cộng các lượt được đánh giá, nên một lượt thoát giữa chừng chỉ phản ánh số đã hoàn thành.

<a id="file-25"></a>

### 5.25 `Color.kt`

[app/src/main/java/com/example/flashcardapp/ui/theme/Color.kt](../../app/src/main/java/com/example/flashcardapp/ui/theme/Color.kt)

#### 5.25.1 Mục đích

Tập trung bảng màu Compose để theme và nút chấm dùng cùng bộ màu đã duyệt. Bỏ file sẽ làm các khai báo màu trong theme và nút đánh giá không biên dịch.

#### 5.25.2 Quan hệ

`Theme.kt` dùng `Navy`, `CardSurface`, `Outline`, `Indigo`, `Lavender`, `PrimaryText`, `SecondaryText`, `MutedText`, `GradeActionSurface`. `GradedStudyScreen.kt` dùng `Remembered`, `Forgot` và `GradeActionSurface`.

#### 5.25.3 Import quan trọng

`androidx.compose.ui.graphics.Color` biểu diễn màu cho Compose. Các literal dùng ARGB 8 bit mỗi kênh với alpha `FF`.

#### 5.25.4 Khai báo

| Dòng | Thuộc tính `val` | ARGB | Vai trò |
|---|---|---|---|
| 5 | `internal Navy` | `FF0D0D2F` | Nền và surface chính. |
| 6 | `internal CardSurface` | `FF303A54` | Mặt card và các container phụ. |
| 7 | `internal Outline` | `FF343E57` | Outline variant. |
| 8 | `internal Indigo` | `FF454BF5` | Primary, nền nút chính. |
| 9 | `internal Lavender` | `FFA5ADFF` | Secondary, chữ action trên mặt tối. |
| 10 | `internal PrimaryText` | `FFF5F5FC` | Chữ trên nền/surface chính. |
| 11 | `internal SecondaryText` | `FFC3C6D6` | Chữ trên surface variant. |
| 12 | `internal MutedText` | `FF9BA4B9` | Role outline. |
| 14 | `Remembered` | `FF20B88A` | Chữ nút Remembered. |
| 15 | `Forgot` | `FFFF9A60` | Chữ nút Forgot. |
| 16 | `GradeActionSurface` | `FF242A40` | Nền nút đánh giá và secondary container. |

Tám thuộc tính `internal` khả dụng trong module. Ba thuộc tính còn lại mặc định public. File chứa các giá trị top-level, không định nghĩa kiểu riêng.

#### 5.25.5 Hàm

File chỉ khởi tạo các `val` thông qua `Color(...)` của thư viện. Các giá trị được khai báo bằng kiểu Compose thay cho `const val` nguyên thủy.

#### 5.25.6 Đoạn cần giải thích

Cặp foreground/background quyết định tương phản. Dùng Indigo làm foreground trên Navy đổi khác cặp Indigo/White của nút chính. Các action nhẹ truyền Lavender qua `MaterialTheme.colorScheme.secondary`. Các nút grading có glyph và chữ đọc được ngoài khác biệt màu sắc.

<a id="file-26"></a>

### 5.26 `Theme.kt`

[app/src/main/java/com/example/flashcardapp/ui/theme/Theme.kt](../../app/src/main/java/com/example/flashcardapp/ui/theme/Theme.kt)

#### 5.26.1 Mục đích

Nối palette với các role Material 3 và typography. Bỏ file sẽ làm mất theme dùng tại `MainActivity` và các Preview.

#### 5.26.2 Quan hệ

Đọc màu từ `Color.kt` và typography từ `Type.kt`. Activity và Preview truyền composable con thông qua slot, con đọc role từ `MaterialTheme`.

#### 5.26.3 Import quan trọng

`darkColorScheme` tạo scheme tối từ các role được override. `MaterialTheme` cung cấp ColorScheme và Typography cho subtree. `Color.White` làm `onPrimary`.

#### 5.26.4 Khai báo

`private val FlashcardColors` (8) là một scheme dùng lại trong file. `primary/onPrimary` là Indigo/White, `primaryContainer/onPrimaryContainer` là CardSurface/PrimaryText, `secondary/onSecondary` là Lavender/Navy, `secondaryContainer/onSecondaryContainer` là GradeActionSurface/Lavender. `background` và `surface` là Navy, hai màu `onBackground`/`onSurface` là PrimaryText, `surfaceVariant`/`onSurfaceVariant` là CardSurface/SecondaryText, `surfaceContainer` là CardSurface, `outline`/`outlineVariant` là MutedText/Outline. Role khác lấy mặc định của `darkColorScheme`. File không có class hoặc interface riêng.

#### 5.26.5 Hàm

Dòng 29, `fun FlashcardAppTheme(content: @Composable () -> Unit)` là composable công khai trả `Unit`. Được gọi từ cây UI Activity và Preview, truyền `FlashcardColors`, `Typography` và nội dung vào `MaterialTheme`. Mỗi composable con nhận style thống nhất theo role.

#### 5.26.6 Đoạn cần giải thích

Scheme Compose tối cố định ưu tiên tính nhất quán của các cặp màu. Mẫu Woof dùng cùng API MaterialTheme và còn khai báo chọn light/dark, dynamic color và thay đổi status bar. Ở FlashcardApp, theme XML tham gia lúc Android mở Activity, theme Compose tham gia lúc nội dung Compose dựng UI. Hai điểm áp dụng thuộc hai tầng khác nhau.

<a id="file-27"></a>

### 5.27 `Type.kt`

[app/src/main/java/com/example/flashcardapp/ui/theme/Type.kt](../../app/src/main/java/com/example/flashcardapp/ui/theme/Type.kt)

#### 5.27.1 Mục đích

Cung cấp typography cho theme và khả năng đặt style ứng dụng tại một chỗ. Bỏ file sẽ làm `Theme.kt` mất đối tượng typography tùy chỉnh.

#### 5.27.2 Quan hệ

`FlashcardAppTheme` truyền thuộc tính `Typography` tới MaterialTheme. Các composable như `SummaryRow` lấy `bodyLarge` qua `MaterialTheme.typography`.

#### 5.27.3 Import quan trọng

`Typography` của Material 3 chứa các `TextStyle`. `FontFamily.Default` dùng font mặc định, `FontWeight.Normal` dùng độ đậm thường, `sp` là đơn vị chữ có font scaling.

#### 5.27.4 Khai báo

`val Typography` (10) là thuộc tính public top-level, kiểu do biểu thức khởi tạo suy ra. `bodyLarge` dùng 16 sp, line height 24 sp, letter spacing 0.5 sp và font mặc định. `titleLarge` và `labelSmall` xuất hiện dưới dạng comment minh họa, nên runtime dùng giá trị mặc định từ Material3 cho chúng.

#### 5.27.5 Hàm

File khởi tạo `Typography(...)` và `TextStyle(...)` từ thư viện, không định nghĩa hàm riêng.

#### 5.27.6 Đoạn cần giải thích

Tên `Typography` bên trái là giá trị theme của app, cùng tên với kiểu/constructor Material3 được gọi bên phải. Các số theo `sp` cho phép Android thay đổi cỡ chữ. Chiều rộng tối đa, vùng scroll và các Preview 130% của màn hình giúp quan sát tác động của font scale trong layout.

<a id="file-28"></a>

### 5.28 `ProfileViewModel.kt`

Đường dẫn `app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt`. [Mở mã](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt)

#### 5.28.1 Mục đích

Chuyển danh sách Profile và lựa chọn bền thành UI state, điều phối các thao tác quản lý. Bỏ VM làm host mất nguồn active profile và callback CRUD.

#### 5.28.2 Mối liên hệ

Factory cấp `ProfileRepository`; root NavHost collect `uiState` rồi truyền đến `ProfileScreen` và kiểm tra quyền hiển thị các route. DAO và DataStore ở sau repository. JVM test khởi tạo trực tiếp với DAO giả/DataStore test.

#### 5.28.3 Import quan trọng

`viewModelScope.launch` nối vòng đời công việc với VM; `combine` tính state khi một trong hai Flow có giá trị mới, sau khi cả hai phát lượt đầu; `catch` chuyển lỗi upstream thành Error. `MutableStateFlow` giữ state cập nhật được và `asStateFlow` cấp giao diện đọc.

#### 5.28.4 Kiểu và thuộc tính

`class ProfileViewModel(private val profileRepository: ProfileRepository) : ViewModel()` là public. `_uiState` private bắt đầu Loading, `uiState` public read-only. `writeStatus` private mặc định Idle giữ kết quả/lifecycle ghi qua các emission. `init` gọi `observeProfiles()`; các kiểu UI ở ProfileScreen.kt.

#### 5.28.5 Hàm

| Dòng và chữ ký | Luồng, side effect và nhánh lỗi |
| --- | --- |
| [26](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L26) `fun retry(): Unit` | ProfileScreen truyền qua host. Chỉ gọi `observeProfiles` từ Error; lần chạm lúc Loading/Ready không tạo collector. |
| [32](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L32) `private fun observeProfiles(): Unit` | Được init/retry gọi. Reset write status nếu chưa Saving, phát Loading, launch combine. Map Entity thành ProfileRow và tìm ID trong rows. `catch` đặt Error; collect đặt Ready với writeStatus mới nhất. State thay đổi, đọc dữ liệu qua Flow, không ghi. |
| [55](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L55) `fun selectProfile(profileId: Long): Unit` | ID từ callback Select, `startWrite` từ chối nếu chưa Ready/bận. Repository xác minh và edit preference, thành công đặt Idle; Flow xác nhận active mới. Exception thành SelectionFailed. |
| [69](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L69) `fun createProfile(displayName: String): Unit` | Tên do UI nhập. Sau guard, gọi repository chèn Room và đặt Created. ID trả về không được dùng để tự chọn. Exception thành Failed. |
| [83](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L83) `fun renameProfile(profileId: Long, displayName: String): Unit` | ID dòng và tên mới từ form. Sau guard, repository update; Boolean được ánh xạ Renamed/Failed. Exception dùng cùng Failed. |
| [97](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L97) `fun deleteProfile(profileId: Long): Unit` | ID đã xác nhận ở UI. Sau guard, gọi cascade và cleanup preference qua repository; Boolean cho Deleted/Failed. Exception dẫn Failed. |
| [111](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L111) `private fun startWrite(): Boolean` | Bốn event ghi dùng. Kiểm tra state Ready, không Saving, sau đó đặt Saving đồng bộ trước khi launch; true cho phép ghi. |
| [119](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L119) `private fun updateWriteStatus(status: ProfileWriteStatus): Unit` | Tham số là nhãn vòng ghi. Xử lý event ghi và guard dùng. Luôn cập nhật trường private; khi snapshot Ready copy để phát sang UI. |

Các hàm ghi ném lại `CancellationException` và ánh xạ các `Exception` còn lại sang feedback. Hàm viết `Unit` có nghĩa event bắt đầu công việc. UI đọc kết quả qua StateFlow.

#### 5.28.6 Đoạn dễ nhầm

```kotlin
            combine(
                profileRepository.observeProfiles(),
                profileRepository.selectedProfileId
            ) { profiles, selectedProfileId ->
                val rows = profiles.map { profile ->
                    ProfileRow(id = profile.id, displayName = profile.displayName)
                }
                val activeProfileId = rows.find { it.id == selectedProfileId }?.id
                ProfileUiState.Ready(profiles = rows, activeProfileId = activeProfileId)
            }.catch {
                _uiState.value = ProfileUiState.Error
            }.collect { ready ->
                _uiState.value = ready.copy(writeStatus = writeStatus)
            }
```

Repo cũng kiểm tra ID có trong Room. VM xác thực lại với danh sách nó sắp phát, tránh công bố ID vắng mặt trong snapshot UI. Hai Flow có thể cập nhật lệch thời điểm; một giá trị null ngắn hạn vẫn khả dĩ. `copy(writeStatus = writeStatus)` giữ feedback khi Room/DataStore phát lại. Nếu bỏ guard trước khi launch, thao tác lặp có thể vào cùng lúc; đặt Saving ngay tại event giúp UI và VM cùng khóa. Có thể tinh gọn số quan sát bằng một Flow tổng hợp ở repository nếu giữ chính xác hành vi đối với lỗi và dữ liệu lệch thời điểm.

<a id="file-29"></a>

### 5.29 `SetListViewModel.kt`

Đường dẫn `app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt`. [Mở mã](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt)

#### 5.29.1 Mục đích

Đọc danh sách bộ theo profile và ngày địa phương. Nếu bỏ, Set List thiếu bộ/count và hành vi Retry.

#### 5.29.2 Mối liên hệ

Factory cấp handle và LibraryRepository. NavHost chỉ tạo VM khi profile route trùng active profile, collect khi RESUMED. Repository gọi LibraryDao để lấy projection `SetWithCounts`.

#### 5.29.3 Import quan trọng

`SavedStateHandle` đọc Long route. `Flow`, `flow`, `map`, `emitAll` dựng quan sát lạnh. `stateIn` giữ state dùng chung trong scope. `LocalDate` chuyển sang epoch day đưa vào SQL.

#### 5.29.4 Kiểu và thuộc tính

`internal const val PROFILE_ID_ARG = "profileId"` chia sẻ key cho NavHost và các VM có owner. `class SetListViewModel(savedStateHandle: SavedStateHandle, libraryRepository: LibraryRepository) : ViewModel()` public. `profileId` private Long lấy qua `checkNotNull` để fail sớm nếu thiếu argument; `retryCount` là MutableStateFlow Int private. `uiState` là StateFlow public. Repository constructor parameter được capture trong pipeline.

#### 5.29.5 Hàm

- `fun retry(): Unit` ([45](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L45)). UI gọi qua NavHost. Nếu state Error tăng counter, khiến điều kiện `first` bên dưới đúng và thử đăng ký query lại. Các state khác bỏ qua. Không ghi database.

#### 5.29.6 Đoạn dễ nhầm

```kotlin
        while (true) {
            val attempt = retryCount.value
            emit(SetListUiState.Loading)
            val today = LocalDate.now().toEpochDay()
            val sets: Flow<SetListUiState> = libraryRepository.observeSets(profileId, today)
                .map { SetListUiState.Ready(it) }
            emitAll(sets.catch { emit(SetListUiState.Error) })
            retryCount.first { it != attempt }
        }
```

`emitAll` suspend ở Flow Room khi khỏe. Sau lỗi upstream, `catch` emit Error rồi kết thúc nhánh; `first` chờ số lần thử đổi. Nếu user nhấn Retry rất sớm, counter dạng state vẫn có giá trị mới khi bắt đầu chờ. `SharingStarted.WhileSubscribed(replayExpirationMillis = 0)` dừng upstream và trả cache về Loading khi hết subscriber; host RESUMED để đọc ngày mới khi quay lại. Bỏ lấy ngày trong subscription sẽ làm count giữ ngày cũ khi quay lại. Đang mở xuyên nửa đêm sẽ không đổi ngày chỉ vì đồng hồ chạy. [Pipeline và stateIn](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L28)

<a id="file-30"></a>

### 5.30 `SetDetailViewModel.kt`

Đường dẫn `app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt`. [Mở mã](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt)

#### 5.30.1 Mục đích

Kết hợp dữ liệu bộ, thẻ và ngày; điều phối xóa và preflight phiên. Bỏ file làm Detail không còn quan sát scope đúng và kiểm tra điều kiện bắt đầu.

#### 5.30.2 Mối liên hệ

Factory cấp LibraryRepository và handle chứa profile/set. NavHost truyền `uiState` vào SetDetailScreen hoặc dùng Unavailable/Ready(mode) để đổi màn. Repository gọi LibraryDao, domain xác định thẻ đến hạn.

#### 5.30.3 Import quan trọng

`combine` gộp ba nguồn; `first` lấy một kết quả truy vấn rồi ngừng collection; `stateIn`/Lifecycle RESUMED phối hợp như Set List. `LocalDate.ofEpochDay` đổi lịch đã lưu sang kiểu UI dùng để hiển thị.

#### 5.30.4 Kiểu và thuộc tính

`internal const val SET_ID_ARG = "setId"`. `class SetDetailViewModel(savedStateHandle: SavedStateHandle, private val libraryRepository: LibraryRepository) : ViewModel()` public. ID và các Flow `retryCount`, `deletionStatus`, `studyStart`, `localDay`, `details` private. `localDay` là Flow để recompute cả khi Room chưa viết gì. `uiState` public chỉ đọc, merge status thao tác vào Ready; Loading/Error/Unavailable giữ dạng singleton.

#### 5.30.5 Hàm

- `fun retry(): Unit` ([84](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L84)). UI gọi khi đọc lỗi. Tăng counter để đường `details` thoát chờ và observe lại; input không có, không ghi dữ liệu.
- `fun prepareStudy(mode: StudyMode): Unit` ([90](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L90)). Mode do hai callback Start chọn. Chỉ chạy nếu UI Ready, không xóa, không có preflight đang Checking hoặc Ready. Đặt Checking trước launch, cập nhật ngày, lấy snapshot count qua `observeSetCounts(...).first()`, chọn eligibleCount hoặc cardCount. Count null/0 thành Empty; dương phát Ready(mode). Exception thành Error, cancellation ném lại.
- `fun consumeStudyStart(): Unit` ([114](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L114)). NavHost gọi trước khi navigate. Chỉ chuyển Ready thành Idle; không đổi state lỗi/rỗng; giúp event đã dùng không kích hoạt lại khi trở về.
- `fun deleteSet(): Unit` ([120](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L120)). Callback sau xác nhận. Guard Ready và loại thao tác delete/start đang xử lý; đặt Deleting rồi gọi `libraryRepository.deleteSet(profileId,setId)`. Thành công đợi Room emit bộ null, khi đó route tự về list. False/exception đặt Failed, cancellation ném lại. FK xóa dây chuyền.

#### 5.30.6 Đoạn dễ nhầm

```kotlin
                val counts = libraryRepository.observeSetCounts(profileId, setId, today.toEpochDay()).first()
                val available = when (mode) {
                    StudyMode.Study -> counts?.eligibleCount ?: 0
                    StudyMode.Review -> counts?.cardCount ?: 0
                }
                studyStart.value = if (available > 0) StudyStartState.Ready(mode) else StudyStartState.Empty
```

Preflight dùng ngày đúng lúc click, tính lại độc lập với list rows có thể cũ. `details` ở dòng 36–69 refresh ngày mỗi subscription và reset phản hồi Empty/Error của lần start trước; combine set/cards/day đưa `Unavailable` nếu set null, map hàng và `rows.count` nếu có set. Lỗi query cho Error và chờ Retry. Fetch count riêng có một truy vấn thêm nhưng giúp kiểm tra sau khi dữ liệu hoặc ngày đã đổi. Count và queue cách nhau một khoảng, nên VM phiên tiếp tục kiểm tra. Hai query Flow cho set và cards có thể phát lệch nhau khi Room invalidate, một snapshot UI ngắn hạn có thể phản ánh chúng ở thời điểm khác nhau.

<a id="file-31"></a>

### 5.31 `EditorViewModel.kt`

Đường dẫn `app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt`. [Mở mã](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt)

#### 5.31.1 Mục đích

Dùng một VM cho bốn route tạo/sửa. Kiểm tra scope và form, điều phối read/write/delete. Bỏ VM làm Editor chỉ còn các form nhận callback, không có cách load/ghi thật.

#### 5.31.2 Mối liên hệ

Factory cấp handle và LibraryRepository. `EditorDestination` collect state, tự return khi Finished/Unavailable. Form ở EditorScreen giữ draft, truyền `EditorForm` cho Save. Repository và DAO phân biệt update/insert/delete theo ID.

#### 5.31.3 Import quan trọng

`SavedStateHandle` cung cấp khóa route; `flowOf` cấp form đơn giản cho Create Set; `map` đổi projection thành form. `catch` và `viewModelScope.launch` quản lý lỗi đọc/ghi. Hàm validation dùng chung với UI và repository.

#### 5.31.4 Kiểu và thuộc tính

`internal const val CARD_SET_ID_ARG = "cardSetId"`, `CARD_ID_ARG = "cardId"`. `class EditorViewModel(savedStateHandle: SavedStateHandle, private val libraryRepository: LibraryRepository) : ViewModel()` public. `profileId: Long` bắt buộc. `editingSetId`, `cardSetId`, `cardId` là Long? private, null giúp chọn mode. `_uiState` mutable private, `uiState` StateFlow public. `init` gọi loadForm, giá trị đầu Loading. Kiểu `EditorForm`, `EditorUiState`, `EditorWriteStatus` nằm ở file Screen.

#### 5.31.5 Hàm

| Dòng và chữ ký | Luồng, state, lỗi và side effect |
| --- | --- |
| [38](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L38) `fun retry(): Unit` | Chỉ Retry lỗi đọc khi `EditorUiState.Error`; gọi `loadForm`. Lưu lỗi cho phép thao tác Save/Delete lại từ form. |
| [44](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L44) `private fun loadForm(): Unit` | Init/retry, đặt Loading rồi collect `observeInitialForm`. Form đầu tiên null → Unavailable; có → Ready. Sau Ready chỉ phản ứng với dữ liệu biến mất khi không Busy, giữ nguyên form ban đầu nếu có emission khác. Lỗi upstream khi Loading → Error; sau Ready catch kết thúc observe mà không đổi state. |
| [71](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L71) `private fun observeInitialForm(): Flow<EditorForm?>` | `loadForm` gọi. Có editingSetId tải set và map mô tả nullable sang rỗng. Có cardSetId+cardId tải card, lấy hai mặt và id. Có cardSetId riêng quan sát bộ để mở form Card rỗng nếu còn hợp lệ. Còn lại `flowOf(EditorForm.Set())`. Null biểu thị thiếu/sai owner, exception giao cho caller. |
| [114](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L114) `fun save(draft: EditorForm): Unit` | Form truyền draft, guard Ready/không Busy/đúng loại và hợp lệ. Đặt Busy, `saveDraft` true → Finished, false → Unavailable, exception → Ready(Failed) từ bản sao snapshot trước ghi. Cancellation ném lại. |
| [136](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L136) `fun deleteCard(): Unit` | Chỉ từ Editor thẻ đã tồn tại, guard Ready, không Busy và có đủ cardSetId/cardId. Gọi LibraryRepository.deleteCard. Thành công Finished, false Unavailable, lỗi Failed. FK xóa logs của thẻ. |
| [158](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L158) `private fun isValidForm(draft: EditorForm, initialForm: EditorForm): Boolean` | `save` gọi. Khi draft là Set, yêu cầu initialForm cùng loại, name/description hợp lệ; Card đòi cùng loại và hai mặt hợp lệ. Không tác dụng phụ. ID dùng khi ghi lấy từ route. |
| [171](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L171) `private suspend fun saveDraft(draft: EditorForm): Boolean` | Chỉ gọi sau guard. Set chọn create nếu editingSetId null, update nếu có. Card lấy parent bằng `checkNotNull(cardSetId)`, chọn create nếu cardId null, update text nếu có. Insert > 0 hoặc Boolean update là thành công; invalid argument/storage lỗi đi lên save. |

#### 5.31.6 Đoạn dễ nhầm

```kotlin
                    is EditorUiState.Ready -> {
                        if (form == null && state.writeStatus != EditorWriteStatus.Busy) {
                            _uiState.value = EditorUiState.Unavailable
                        }
                    }
```

Quan sát sau khi mở form cho phép thoát khi mục bị xóa, còn Busy tránh xử lý null do chính lệnh Delete trước khi VM kết thúc. Nếu thay Ready theo từng emission, bản nháp đang sửa có thể mất hoặc bị tái khởi tạo tùy key Compose. Nếu bỏ quan sát và chỉ đọc một lần, UI đơn giản hơn nhưng giữ route stale đến lúc ghi. Mặt trái của cách hiện tại là lỗi stream sau Ready không hiện lỗi đọc và UI không hợp nhất edit đồng thời. [Collector](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L44)

<a id="file-32"></a>

### 5.32 `GradedStudyViewModel.kt`

Đường dẫn `app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt`. [Mở mã](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt)

#### 5.32.1 Mục đích

Giữ một phiên Study hoặc Review: freeze ID, recheck từng slot, lật, nhận grade, xử lý lỗi, tạo tổng kết. Bỏ VM làm màn hình mất trình tự và cơ chế ghi/counter của hai mode.

#### 5.32.2 Mối liên hệ

Factory cấp handle và ReviewRepository. `GradedStudyDestination` kiểm tra owner/mode rồi collect và render UI. Repository dùng ReviewDao, domain xác định lịch và eligibility. Study tests cấp handle/DAO thử nghiệm.

#### 5.32.3 Import quan trọng

`SavedStateHandle` đọc arguments, `UUID` sinh ID phiên, `ZonedDateTime` chụp timestamp lẫn local date trước write, `LocalDate` cho ngày khi đọc thẻ. `viewModelScope`/StateFlow cung cấp đường bất đồng bộ và UI state. Cancellation phải lan lên scope.

#### 5.32.4 Kiểu và thuộc tính

`internal const val STUDY_MODE_ARG = "mode"`. `class GradedStudyViewModel(savedStateHandle: SavedStateHandle, private val reviewRepository: ReviewRepository) : ViewModel()` public. Private `profileId/setId: Long` bất biến; public `mode: StudyMode` parse bằng `valueOf`; private `sessionId: String` UUID mới mỗi VM. `_uiState` private mutable và public `uiState` chỉ đọc khởi đầu Loading. `frozenCardIds: List<Long>?` null khi chưa lấy queue; `cardIndex` slot zero-based; `currentCard: Flashcard?` thẻ gần nhất được render; `ratedCount`, `rememberedInReview` là đếm, `failedGrade: ReviewGrade?` dùng retry, `finishing` khóa đường đọc card sau khi kết thúc. Các biến phiên private, sống qua xoay nếu VM giữ lại nhưng không serialize sang handle. `init` tải state đầu.

#### 5.32.5 Hàm

| Dòng và chữ ký | Luồng, điều kiện, tác dụng phụ và ngoại lệ |
| --- | --- |
| [47](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L47) `fun flip(): Unit` | UI tap Card. Guard Ready/không Saving/currentCard. Front → Back cập nhật text, face, answerRevealed; Back → Front giữ reveal đã có. Không đọc/ghi DB. |
| [61](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L61) `fun rate(grade: ReviewGrade): Unit` | Nút Remembered/Forgot hoặc Retry truyền enum. Chặn nếu chưa lật, Loading/khác Ready, Saving hoặc mất currentCard. Review gọi `recordReviewGrade`; Study gửi snapshot Ready + card.id sang `submitStudyGrade`. |
| [73](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L73) `fun retry(): Unit` | Ở Error đọc lại card hoặc summary theo `finishing`. Ở Ready Failed và có `failedGrade` gọi `rate` với grade cũ. State khác bỏ qua. |
| [86](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L86) `fun finishSession(): Unit` | Exit/Back hoặc Confirm qua Screen. Đang Saving bỏ qua. Đang finishing mà Error thì Closed, state khác bỏ qua. Chưa từng có currentCard → đánh dấu finishing và Closed. Còn lại gọi `loadSummary`, bảo toàn grade đã ghi. |
| [103](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L103) `private fun recordReviewGrade(grade: ReviewGrade): Unit` | Review mode. Remembered tăng counter riêng, cả hai tăng rated/slot. Nếu đúng cuối queue gọi summary tức thì, còn lại tải thẻ. Không có DB write. |
| [114](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L114) `private fun submitStudyGrade(state: GradedStudyUiState.Ready, cardId: Long, grade: ReviewGrade): Unit` | Study mode. State là snapshot để phục hồi, cardId chọn record, grade quyết định lịch. Chụp thời điểm và đặt Saving đồng bộ. Coroutine gọi repo với profile/set/session/card. Exception lưu grade retry và giữ Ready(Failed); cancellation ném lại. Trả true tăng rated; cả true/false tiến slot, tải state tiếp. |
| [142](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L142) `private fun loadNextState(): Unit` | Init/retry/sau chấm gọi. Đặt Loading, launch `findNextCard`, kiểm tra `finishing` sau suspend. Có thẻ: lưu currentCard và Ready với Front, position=cardIndex+1, queueSize snapshot, reveal false. Null và chưa có thẻ → Empty, hết sau khi từng có → loadSummary. Exception hiện Error nếu chưa kết thúc. |
| [171](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L171) `private fun loadSummary(): Unit` | Từ cuối phiên, Exit hoặc Retry summary. Đặt finishing. Review cho Finished ngay với remembered và rated minus remembered. Study đặt Loading rồi đọc `getSessionCounts(profileId,setId,sessionId)`; thành Finished hoặc Error nếu lỗi và luôn ném lại cancellation. |
| [196](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L196) `private suspend fun findNextCard(): Flashcard?` | Loader gọi. Lần đầu lấy ID theo mode/scope và freeze; mỗi slot đọc card đúng cặp IDs, Study recheck đến hạn. Nếu đã kết thúc hoặc hết slots trả null; thẻ null thì tăng index trong vòng lặp. Exception dữ liệu đi lên caller. |

#### 5.32.6 Đoạn dễ nhầm

```kotlin
        val cardIds = frozenCardIds ?: when (mode) {
            StudyMode.Study -> reviewRepository.getEligibleCardIds(profileId, setId, LocalDate.now())
            StudyMode.Review -> reviewRepository.getAllCardIds(profileId, setId)
        }
        frozenCardIds = cardIds

        while (!finishing && cardIndex < cardIds.size) {
            val cardId = cardIds[cardIndex]
            val card = when (mode) {
                StudyMode.Study -> reviewRepository.getEligibleCard(profileId, setId, cardId, LocalDate.now())
                StudyMode.Review -> reviewRepository.getCard(profileId, setId, cardId)
            }
            if (finishing) return null
            if (card != null) return card
            cardIndex++
        }
```

Freeze ID khoảng đầu phiên duy trì thứ tự và số slot gốc. Đọc lại từng record tôn trọng việc xóa hoặc thay lịch trong lúc học. `finishing` trước và sau suspend ngăn mở lại card sau Exit. Nếu tải trước toàn Entity, số query ít hơn nhưng nội dung và quyền/eligibility có thể cũ. Có thể nêu bất biến khi trình bày `cardIndex` là vị trí duyệt, `ratedCount` là số chấm được chấp nhận, hai số có thể khác do skip.

```kotlin
                failedGrade = grade
                _uiState.value = state.copy(gradeStatus = StudyGradeStatus.Failed)
                return@launch
            }

            failedGrade = null
            if (committed) ratedCount++
            cardIndex++
            loadNextState()
```

`return@launch` thoát coroutine hiện tại để tránh đi tiếp khi lưu lỗi. Saving được đặt trước launch để lượt tap kế tiếp gặp guard ngay. Lớp Room bảo vệ key trùng ở mức dữ liệu, nhờ đó Retry một grade đã commit không áp dụng ladder lần hai. Nếu DAO trả false (thẻ thay đổi/xóa hoặc không eligible), vị trí vẫn tiến. Retry tạo `ZonedDateTime.now()` mới. Rating đã commit trước process death còn trong Room, nhưng UUID, queue, reveal và số Review mất khi VM bị tạo lại.

<a id="file-33"></a>

### 5.33 `ExampleUnitTest.kt`

**Đường dẫn** [app/src/test/java/com/example/flashcardapp/ExampleUnitTest.kt](../../app/src/test/java/com/example/flashcardapp/ExampleUnitTest.kt)

**5.33.1 Mục đích.** Smoke test mẫu của source set `test`, chạy bằng JVM trên máy phát triển. Bỏ file sẽ mất một phép kiểm tra JUnit tối thiểu.

**5.33.2 Liên hệ.** Gradle đưa phương thức có `@Test` vào suite JVM. Toàn bộ dữ liệu là số nguyên viết sẵn.

**5.33.3 Import.** `org.junit.Test` đánh dấu ca kiểm thử, `org.junit.Assert.*` cung cấp `assertEquals`.

**5.33.4 Kiểu.** Lớp công khai `ExampleUnitTest` có constructor mặc định, không có thuộc tính.

**5.33.5 Hàm.** L14 `fun addition_isCorrect(): Unit` do JUnit gọi, lấy `2 + 2` làm giá trị thực tế và so với `4`. Assert sai làm ca kiểm thử thất bại.

**5.33.6 Điểm dễ nhầm.** Kết quả xanh ở đây chỉ kiểm tra cấu hình JUnit cơ bản. Nó không đưa ra bằng chứng về ViewModel, Compose hoặc Room.

<a id="file-34"></a>

### 5.34 `LibraryValidationTest.kt`

**Đường dẫn** [app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt)

**5.34.1 Mục đích.** Giữ hợp đồng validation khi thay đổi form hoặc repository. Bỏ file làm mất kiểm tra tự động ở các ngưỡng độ dài và quy tắc chuẩn hóa.

**5.34.2 Liên hệ.** JUnit chạy từng ca, gọi trực tiếp hàm top-level cùng package trong `LibraryValidation.kt`. Dữ liệu vào là `String`, giá trị được đối chiếu là `Boolean`, `String` hoặc `null`.

**5.34.3 Import.** `assertFalse` và `assertTrue` đối chiếu điều kiện, `assertNull` kiểm tra kết quả chuẩn hóa, `assertEquals` so nội dung chính xác.

**5.34.4 Kiểu.** Lớp công khai `LibraryValidationTest` có constructor mặc định, không giữ fixture giữa các ca.

**5.34.5 Hàm.** Các hàm sau do JUnit gọi độc lập, không nhận tham số và trả `Unit`. Assert sai là kết quả kiểm thử thất bại.

| Dòng và chữ ký | Dữ liệu và điều kiện được kiểm tra |
|---|---|
| L11 `fun trimField_preservesSpacesAndLineBreaksInsideText()` | Gọi `trimField` với tab, khoảng trắng và xuống dòng. Kỳ vọng giữ hai dấu cách và xuống dòng bên trong, dọn ký tự trắng ở hai đầu. |
| L16 `fun profileName_requiresTextAndHasNoSpecifiedMaximum()` | `isValidProfileName` từ chối rỗng và chỉ whitespace, chấp nhận `" A "` lẫn chuỗi 2.001 ký tự. |
| L24 `fun setNames_acceptOneThroughEightyCharactersAfterTrimming()` | `isValidSetName` kiểm tra rỗng, chỉ whitespace, 1, 80 có đệm và 81 ký tự. |
| L33 `fun description_blankIsValidAndStoredAsNull()` | Với rỗng và whitespace, `isValidDescription` là `true` và `normalizeDescription` trả `null`. |
| L41 `fun description_checksFiveHundredCharacterLimitAfterTrimming()` | Tạo 500 chữ `a` có tab/xuống dòng bao quanh. Validation chấp nhận và normalize trả chuỗi 500, thêm `!` thì bị từ chối. |
| L51 `fun cardFaces_acceptOneThroughTwoThousandCharactersAfterTrimming()` | `isValidCardFace` kiểm tra rỗng, whitespace, 1, 2.000 có đệm và 2.001 ký tự. |
| L60 `fun identicalNamesAndCardTextCanBeUsedAgain()` | Dùng `all` trên hai chuỗi `Biology` trùng nhau và hai chuỗi `Cell` trùng nhau. Cả hai lần validation đều hợp lệ. |

**5.34.6 Điểm dễ nhầm.** Tên ca “StoredAsNull” mô tả giá trị sẽ đưa vào tầng lưu trữ. Bằng chứng lưu field xuống Room và đọc lại nằm ở `LibraryIntegrityTest.descriptionsAreTrimmedOnCreateAndEditAndClearedOnBlank`. Ca trùng tên xác nhận validator thuần chấp nhận input giống nhau.

<a id="file-35"></a>

### 5.35 `ReviewRulesTest.kt`

**Đường dẫn** [app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt)

**5.35.1 Mục đích.** Xác minh lịch và tỷ lệ ghi nhớ với ngày được cung cấp. Bỏ file sẽ mất phép kiểm tra bậc tối đa, ngày nhuận, giới hạn ngày và DST trên JVM.

**5.35.2 Liên hệ.** JUnit gọi test, test gọi `isEligibleForReview`, `nextReviewSchedule` và `recallRatePercent` của `ReviewRules.kt`. Toàn bộ fixture nằm trong mỗi hàm và được chọn trước.

**5.35.3 Import.** `java.time.LocalDate` biểu diễn ngày, `Instant` là một thời điểm, `ZoneId` đổi thời điểm sang lịch ở múi giờ cụ thể. JUnit so sánh dự kiến và thực tế.

**5.35.4 Kiểu.** `ReviewRulesTest` là lớp công khai không có tham số constructor hay thuộc tính.

**5.35.5 Hàm.** Mỗi hàm JUnit không có tham số, trả `Unit`, không ghi dữ liệu.

| Dòng và chữ ký | Dữ liệu và kết quả |
|---|---|
| L14 `fun eligibility_includesNewDueAndOverdueCards()` | Với 24/11/2026, `null`, 23/11 và 24/11 đủ điều kiện, 25/11 chưa đủ điều kiện. |
| L24 `fun remembered_advancesThroughSixIntervalsAndStaysAtStageSix()` | Lặp stage 0..6, so stage ra `[1, 2, 3, 4, 5, 6, 6]` và khoảng ngày `[1, 3, 7, 14, 30, 60, 60]` tính từ 01/01/2026. |
| L37 `fun forgot_fromEveryStageResetsToZeroAndBecomesEligibleTomorrow()` | Với mọi stage 0..6, trả 0 và hạn 01/01/2027 từ ngày 31/12/2026. Thẻ chỉ đủ điều kiện khi sang ngày hẹn. |
| L51 `fun lateReview_schedulesFromActualReviewDate()` | Hạn cũ 22/11, chấm Remembered ngày 24/11 ở stage 1. Kỳ vọng stage 2 và hạn 27/11. |
| L62 `fun schedule_countsLeapDayAndCrossesMonthEnd()` | Remembered ngày 28/02/2024 cho hạn 29/02, Remembered tiếp ở stage 1 vào 29/02 cho hạn 03/03. |
| L72 `fun eligibility_usesSuppliedLocalDayAcrossDaylightSavingChange()` | Hạn 11/03/2024, cùng `2024-03-11T03:30:00Z` ra 10/03 ở New York và 11/03 ở UTC. So eligibility `false` và `true`. |
| L84 `fun recallRate_omitsEmptySessionsAndRoundsCommittedGrades()` | `(0,0) → null`, `(0,1) → 0`, `(1,2) → 33`, `(1,1) → 50`, `(2,1) → 67`, `(1,0) → 100`. |

**5.35.6 Điểm dễ nhầm.** Ca DST chuyển `Instant` sang `LocalDate` bên ngoài rule. Phần đang kiểm tra là phép so ngày được truyền vào. API 24 và hoạt động desugaring trên thiết bị nằm ngoài fixture JVM này.

<a id="file-36"></a>

### 5.36 `ProfileViewModelTest.kt`

**Đường dẫn** [app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt)

**5.36.1 Mục đích.** Xác minh state của ViewModel khi nghiệp vụ hồ sơ đổi trạng thái hoặc repository báo lỗi. Bỏ file làm mất phép kiểm tra các bước trung gian như `Loading`, `Saving` và giữ lựa chọn khi ghi lỗi.

**5.36.2 Liên hệ.** Lớp test khởi tạo `ProfileViewModel` và `ProfileRepository` thật, cấp `FakeProfileDao` và `FakePreferencesDataStore`. Test đọc `uiState.value`; các fake phát state trong RAM và đưa lỗi vào đúng lượt.

**5.36.3 Import.** `Dispatchers.setMain/resetMain` và `StandardTestDispatcher` thay main dispatcher, `runTest` tạo scope kiểm thử, `runCurrent` thực thi tác vụ đang xếp lịch tại thời điểm hiện tại. `MutableStateFlow`, `flow` và `emitAll` giúp dựng nguồn dữ liệu quan sát được.

**5.36.4 Kiểu.** Lớp công khai `ProfileViewModelTest` có `@OptIn(ExperimentalCoroutinesApi::class)`, giữ `dataStore`, `repository` và ViewModel `lateinit`. `FakeProfileDao` và `FakePreferencesDataStore` là class `private` cấp file với constructor mặc định, triển khai hợp đồng thật để dùng cùng repository. Fake DAO giữ `profiles` và bộ đếm `nextId`; fake store giữ `preferences` và hai cờ Boolean `failNextRead`, `failNextWrite`. `data` là Flow tạo lại hành vi khi mỗi collector subscribe.

**5.36.5 Hàm.** Các ca JUnit không nhận tham số và trả `Unit` trên JVM. `runCurrent` được đặt sau action để các assert tách được trạng thái ngay khi gọi và trạng thái sau coroutine.

| Dòng và chữ ký | Cách thực thi và kỳ vọng |
|---|---|
| L36 `fun setUp(): Unit` | `@Before` cài dispatcher thử nghiệm trước khi tạo ViewModel. |
| L41 `fun tearDown(): Unit` | `@After` hủy `viewModelScope` nếu `::viewModel.isInitialized`, rồi khôi phục dispatcher Main để tránh ảnh hưởng ca khác. |
| L49 `fun startsLoadingThenShowsCreationForAnEmptyList()` | Tạo ViewModel → `Loading`; chạy scheduler → `Ready(emptyList())`. |
| L59 `fun retryAfterReadFailureRestoresTheSavedProfile()` | Tạo và chọn Linh, cho lần đọc đầu ném lỗi → `Error`; `retry()` đưa về `Loading` rồi `Ready` với đúng ID. |
| L78 `fun creationRequiresExplicitSelectionAndFailedSelectionRetriesTheSameId()` | `createProfile("  Linh  ")` phát `Saving` rồi `Created` và tên đã trim, active vẫn `null`. Lần chọn đầu bị ép lỗi → `SelectionFailed`; chọn lại cùng ID → active ID được ghi. |
| L106 `fun renameFailureKeepsTheNameAndRetryPublishesRenamed()` | Đổi Linh sang whitespace → `Saving` rồi `Failed`, tên cũ còn. Gọi đổi sang An → `Renamed` với tên mới, ID active giữ nguyên. |
| L130 `fun deletingTheActiveProfileLeavesOneSurvivorUnselected()` | Tạo Linh và Minh, chọn Linh, gọi xóa → `Saving` rồi `Deleted`; chỉ còn Minh và active `null`. Chọn Minh tường minh mới đổi active. |
| L149 `private fun readyState(): ProfileUiState.Ready` | Helper ép kiểu `viewModel.uiState.value`, test sẽ lỗi ngay nếu state sai nhánh. |
| L157 `override fun observeProfiles(): Flow<List<Profile>>` | Fake DAO đưa `profiles` cho repository quan sát. |
| L159 `override suspend fun getProfile(profileId: Long): Profile?` | Tìm đúng ID trong StateFlow hiện tại, vắng thì `null`. |
| L162 `override suspend fun insertProfile(profile: Profile): Long` | Lấy và tăng `nextId`, copy đối số với ID mới, phát list mới và trả ID. |
| L168 `override suspend fun renameProfile(profileId: Long, displayName: String): Int` | Trả 0 sớm nếu ID thiếu, nếu có thì thay đúng phần tử bằng `copy` và trả 1. |
| L176 `override suspend fun deleteProfile(profileId: Long): Int` | Lọc bỏ ID, cập nhật Flow và trả chênh lệch kích thước, tức 0 hoặc 1 trong fixture. |
| L196 `override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences` | Lần ghi được đánh dấu lỗi: tắt cờ, ném `IOException` trước khi chạy `transform`. Lần bình thường áp `transform` lên prefs cũ, gán giá trị mới để phát và trả nó. |

**5.36.6 Điểm dễ nhầm.** Khi đọc, L188–194 bật lại khả năng lấy dữ liệu sau lỗi chủ ý bằng cách đặt cờ về `false` trước khi ném. `emitAll(preferences)` chuyển tiếp trạng thái RAM trong các lần subscribe sau. Nếu fake luôn ném, phép kiểm tra Retry mất ý nghĩa hồi phục. Fake thao tác tuần tự trong scheduler thử nghiệm, nên bằng chứng về commit DataStore và dọn race có ở test trên Android.

```kotlin
    override val data: Flow<Preferences> = flow {
        if (failNextRead) {
            failNextRead = false
            throw IOException("Test read failure")
        }
        emitAll(preferences)
    }
```

<a id="file-37"></a>

### 5.37 `GradedStudyViewModelTest.kt`

**Đường dẫn** [app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt)

**5.37.1 Mục đích.** Theo dõi logic phiên Study/Review ở ViewModel. Bỏ file sẽ mất kiểm tra thứ tự cố định, chặn hành động khi đang lưu và retry cùng lượt chấm trên JVM.

**5.37.2 Liên hệ.** Tạo `SavedStateHandle` giống dữ liệu route, dựng `GradedStudyViewModel(ReviewRepository(FakeReviewDao))`, gọi action và đọc UI state. Fake nhận lời gọi thay DAO trên thiết bị; rollback thật được kiểm chứng ở `GradeCommitTest` và `StudyNavigationTest`.

**5.37.3 Import.** `SavedStateHandle` chứa đối số đã chọn; `CompletableDeferred<Unit>` cho phép test giữ coroutine chấm ở trạng thái chờ; thư viện `kotlinx.coroutines.test` điều khiển các thời điểm chạy.

**5.37.4 Kiểu.** Lớp công khai `GradedStudyViewModelTest` giữ fake DAO và ViewModel `lateinit`. Hai constant `private` cấp file là `PROFILE_ID = 7L` và `SET_ID = 12L`. `GradeAttempt(sessionId: String, cardId: Long, grade: ReviewGrade)` là data class `private` giúp so hai lần gọi theo giá trị. `FakeReviewDao` là class `private` giữ `cards` theo `Long`, `eligibleIds`, `allIds`, bộ đếm `queueReads` chỉ set nội bộ, `summary`, `attempts`, `summarySessions`, cờ `failNextGrade` và gate tùy chọn `releaseGrade`.

**5.37.5 Hàm.** Các ca test `runTest` không nhận tham số và trả `Unit` trên JVM. `@Before`/ `@After` chạy riêng từng ca.

| Dòng và chữ ký | Cách thực thi và kỳ vọng |
|---|---|
| L41 `fun setUp(): Unit` | Cài Main dispatcher thử. |
| L46 `fun tearDown(): Unit` | Hủy scope nếu ViewModel đã khởi tạo, reset Main. |
| L52 `fun frozenStudyQueueSkipsMissingCardAndKeepsItsOriginalSlot()` | Study bắt đầu từ `[1,2,3]`. Sau khi xóa 2 và thêm 4, chấm thẻ 1 rồi thấy thẻ 3 ở slot 3/3, mặt Front chưa lộ. Kết thúc sau chấm thẻ 3, DAO chỉ đọc queue một lần và nhận đúng hai ID 1, 3. |
| L86 `fun reviewRequiresRevealAndCountsBothRatingsInMemory()` | Review chứa cả thẻ có hạn `LocalDate.MAX`. Chấm trước khi lật bị bỏ qua; lật sau rồi về trước vẫn giữ `answerRevealed`. Chấm hai thẻ cho `Finished(1,1)`; `attempts` và `summarySessions` rỗng. |
| L119 `fun failedStudyGradeKeepsTheAnswerAndRetryUsesTheSameSession()` | Giữ lượt Remembered đầu ở `Saving`, thử Forgot, flip và finish trong lúc chờ. Mọi action đó giữ nguyên state, một attempt và không đọc summary. Thả gate để fake ném lỗi → `Failed` giữ đáp án. Retry → `Finished`; cả hai `GradeAttempt` giống nhau về grading, card và session ID, summary lấy đúng session. |
| L154 `fun emptyQueueDoesNotReadSummaryOrSubmitGrade()` | Study mặc định có queue trống. `Loading` → `Empty`, không thêm `attempts` hay `summarySessions`. |
| L164 `private fun openSession(mode: StudyMode): Unit` | Dựng ViewModel mới với ba route argument, mode dùng `mode.name`. |
| L173 `private fun ready(): GradedStudyUiState.Ready` | Ép kiểu state hiện tại, sai nhánh làm ca lỗi. |
| L175 `private fun card(id: Long): Flashcard` | Factory test dùng ID làm `createdAt`, đặt front/back dự đoán được và chọn `SET_ID` cố định. |
| L194 `override suspend fun getEligibleCardIds(profileId: Long, setId: Long, today: Long): List<Long>` | Kiểm tra scope và tăng `queueReads`, trả fixture `eligibleIds`. Tham số `today` truyền đúng giao diện; danh sách do test cung cấp. |
| L200 `override suspend fun getAllCardIds(profileId: Long, setId: Long): List<Long>` | Kiểm tra scope tương tự, trả fixture `allIds` cho Review. |
| L206 `override suspend fun getCard(profileId: Long, setId: Long, cardId: Long): Flashcard?` | Kiểm tra scope, tra thẻ theo ID, trả `null` nếu đã bị xóa khỏi map. |
| L211 `override suspend fun submitGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long, grade: ReviewGrade, reviewedAt: Long, reviewDate: LocalDate): Boolean` | Xác thực scope, ghi lại khóa lượt chấm và grade, chờ gate nếu có. Đặt lại cờ và ném lỗi giả một lần hoặc trả `true`. `reviewedAt`/ `reviewDate` không được lưu trong fixture. |
| L230 `override suspend fun getSessionCounts(profileId: Long, setId: Long, sessionId: String): SessionCounts` | Xác thực scope, lưu session ID đã đọc, trả `summary` được chuẩn bị sẵn. |
| L236 `private fun assertScope(profileId: Long, setId: Long): Unit` | So các ID đầu vào với hằng số của file. |
| L241 `override fun observeReviewCounts(profileId: Long, setId: Long, today: Long): Flow<ReviewCounts>` | Ném `error` nếu bị gọi. Phiên phải dùng hàng đợi một lần thay vì quan sát counts. |
| L244 `override suspend fun hasGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long): Boolean` | Ném `error` nếu test đi qua phương thức nội bộ dùng trong transaction thật. |
| L247 `override suspend fun insertGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long, grade: ReviewGrade, reviewedAt: Long): Unit` | Ném `error` nếu bị gọi trực tiếp vì test chỉ giả lập điểm vào `submitGrade`. |
| L251 `override suspend fun updateSchedule(profileId: Long, setId: Long, cardId: Long, stage: Int, dueDay: Long): Int` | Cùng hợp đồng test, phát hiện caller cố ghi lịch trực tiếp bằng lỗi tức thời. |

**5.37.6 Điểm dễ nhầm.** Gate được tạo chưa hoàn thành rồi hoàn thành chủ động. Vì `CompletableDeferred` giữ kết quả đã hoàn thành, lượt Retry đi tiếp ngay ở `await()`; cờ `failNextGrade` chỉ ảnh hưởng lượt đầu. Nếu bỏ gate, ca test có thể bỏ lỡ khoảng thời gian `Saving` mà thao tác chồng phải bị chặn. Cơ chế này kiểm tra ViewModel giữ trạng thái đang ghi, chưa đo được thời gian I/O hay transaction thực tế. Đoạn L220–227:

```kotlin
        assertScope(profileId, setId)
        attempts.add(GradeAttempt(sessionId = sessionId, cardId = cardId, grade = grade))
        releaseGrade?.await()
        if (failNextGrade) {
            failNextGrade = false
            throw IOException("Test grade failure")
        }
        return true
```

<a id="file-38"></a>

### 5.38 `ExampleInstrumentedTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/ExampleInstrumentedTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/ExampleInstrumentedTest.kt)

**5.38.1 Mục đích.** Smoke test để xác nhận instrumentation đang trỏ vào đúng app. Bỏ file sẽ mất phép kiểm package tối thiểu của mẫu Android Studio.

**5.38.2 Liên hệ.** Runner Android khởi chạy test APK và cấp target context của app APK. Không cần tạo ViewModel hay data giả.

**5.38.3 Import.** `InstrumentationRegistry` lấy instrumentation hiện tại; `AndroidJUnit4` là JUnit runner của lớp.

**5.38.4 Kiểu.** Lớp công khai `ExampleInstrumentedTest` có constructor mặc định, dùng annotation `@RunWith(AndroidJUnit4::class)`.

**5.38.5 Hàm.** L19 `fun useAppContext(): Unit` lấy `InstrumentationRegistry.getInstrumentation().targetContext` và so `packageName` với `com.example.flashcardapp`. Sai application ID hoặc lấy nhầm test context sẽ trượt assert.

**5.38.6 Điểm dễ nhầm.** Target context chỉ app được test. Bộ kiểm thử có context riêng, nên lựa chọn context ảnh hưởng trực tiếp tên package.

<a id="file-39"></a>

### 5.39 `AppContainerTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/AppContainerTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/AppContainerTest.kt)

**5.39.1 Mục đích.** Kiểm tra Android thật đưa đúng Application vào creation extras của ViewModel. Bỏ file sẽ mất smoke test nối Manifest, Activity và manual DI.

**5.39.2 Liên hệ.** `MainActivity`, `FlashcardApplication`, `AppContainer` và extension `flashcardApplication` trong `AppViewModelFactory.kt` cùng tham gia. Không dựng factory giả.

**5.39.3 Import.** `ActivityScenario` mở Activity thật và thao tác trên thread Activity qua `onActivity`; `assertSame` so tham chiếu JVM.

**5.39.4 Kiểu.** `AppContainerTest` là lớp công khai với constructor mặc định và `@RunWith(AndroidJUnit4::class)`.

**5.39.5 Hàm.** L12 `fun activityCreationExtrasProvideTheApplicationContainer(): Unit` mở `ActivityScenario.launch(MainActivity::class.java)`, lấy application bằng ép kiểu và lấy application từ `activity.defaultViewModelCreationExtras.flashcardApplication()`. So hai `container` cùng instance, rồi `use` đóng scenario. Ép kiểu, thiếu extra hoặc sai tham chiếu đều làm ca lỗi.

**5.39.6 Điểm dễ nhầm.** Đây là kiểm tra đường truy cập cùng container. Các luồng ghi Room và xử lý sự kiện UI nằm ở bộ test khác.

<a id="file-40"></a>

### 5.40 `GradeCommitTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt)

**5.40.1 Mục đích.** Kiểm tra tính nguyên tử, chống chấm trùng và phạm vi truy cập ở SQLite thật. Bỏ file sẽ mất phép kiểm rollback sau ghi log và tranh chấp giữa hai mức chấm cho một khóa.

**5.40.2 Liên hệ.** AndroidJUnit4 chạy case với `FlashcardDatabase` trên file tạm. `LibraryRepository` tạo fixture, `ReviewRepository` gọi `ReviewDao.submitGrade`, raw SQLite tạo trigger thất bại có kiểm soát.

**5.40.3 Import.** `Room.databaseBuilder` mở DB theo tên; `SQLiteConstraintException` bắt lỗi do `RAISE(ABORT)`; `async` tạo hai coroutine cạnh tranh, `runBlocking` cho phép JUnit chờ hết suspend call.

**5.40.4 Kiểu.** `GradeCommitTest` là lớp công khai với constructor mặc định. Các field private gồm app `context`, `databaseName` duy nhất bằng UUID, `reviewedAt` cố định 24/11/2026 12:00 +07:00, `today` suy ra từ đó, `db`/ `review` lateinit và ba ID fixture dạng `Long`.

**5.40.5 Hàm.**

| Dòng và chữ ký | Thực thi và kết quả |
|---|---|
| L37 `private fun openDatabase(): Unit` | Mở file theo tên hiện tại và dựng repository với DAO từ DB đó; dùng lúc setup và reopen. |
| L43 `fun setUp()` | `@Before` dùng `runBlocking` tạo profile A, set Greetings, thẻ Hello/Xin chào; lưu các ID vào fixture. |
| L52 `fun tearDown(): Unit` | `@After` đóng DB và xóa file thử. |
| L57 `private suspend fun grade(card: Long, rating: ReviewGrade): Boolean` | Gọi repository với `card`, `rating`, thời điểm cố định cùng owner/set và khóa session `"session"`. |
| L61 `fun failedScheduleUpdateRollsBackAndRetrySurvivesReopen()` | Seed một Forgot và một thẻ chưa chấm, snapshot queue và thẻ gốc. Trigger ép update lịch thất bại sau insert log. So thẻ và queue y nguyên, counts `(0,1)`. Bỏ trigger, Remembered thành công, gửi Forgot trùng khóa, reopen. Kỳ vọng counts `(1,1)`; stage/hạn phản ánh Remembered; chỉ còn `outstanding` hôm nay, hôm sau cả ba đủ điều kiện. |
| L99 `fun competingGradesCommitOneLogAndOneScheduleUpdate()` | Trigger cấm lần update thứ hai khi `OLD.dueDay IS NOT NULL`. Gửi Remembered và Forgot cùng khóa bằng hai `async`, cả hai trả `true`. Kỳ vọng tổng log 1, stage khớp grade thắng, hạn ngày mai cho cả hai khả năng. Test không giả định thứ tự coroutine. |
| L120 `fun gradesAndSessionCountsRequireTheMatchingProfileAndSet()` | Thử đúng card nhưng sai set hoặc owner cả trước lẫn sau commit hợp lệ, nhận `false` và counts sai scope bằng 0. Seed khác card ở set khác cùng session ID, counts ở hai set vẫn tách `(1,0)` và `(0,1)`. |

Các hàm test `= runBlocking` ở đây có kết quả `Unit` vì biểu thức cuối là assertion hoặc gán.

**5.40.6 Điểm dễ nhầm.** L70–74 bảo đảm lỗi xảy ra khi log của đúng card đã nhìn thấy trong transaction. Nếu bỏ điều kiện `EXISTS`, test có thể thành công dù code update trước insert, làm yếu bằng chứng về rollback phần ghi đầu. Trigger chỉ thuộc DB test.

```kotlin
        sqlite.execSQL("""
            CREATE TRIGGER fail_schedule BEFORE UPDATE OF stage, dueDay ON flashcards
            WHEN EXISTS (SELECT 1 FROM review_logs WHERE sessionId = 'session' AND cardId = NEW.id)
            BEGIN SELECT RAISE(ABORT, 'test schedule failure'); END
        """)
```

<a id="file-41"></a>

### 5.41 `LibraryIntegrityTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt)

**5.41.1 Mục đích.** Kiểm tra quyền sở hữu, mô tả, sửa nội dung, cascade và dữ liệu bền vững sau mở lại DB. Bỏ file sẽ mất phép kiểm xóa ở cấp sub-tree và giữ dữ liệu ngoài phạm vi thao tác.

**5.41.2 Liên hệ.** Test dùng DB thật, `ProfileDao` để tạo owner, `LibraryRepository` tạo/tìm/sửa/xóa set/card, `ReviewRepository` seed grade, `ReviewDao` đọc card. Quan sát repository bằng `Flow.first()` và đối chiếu thêm raw table.

**5.41.3 Import.** `ApplicationProvider` cấp `Context`; Room mở file DB cô lập với UUID; `SQLiteConstraintException` biểu diễn vi phạm FK/câu lệnh; `Cursor.use` đóng kết quả query an toàn.

**5.41.4 Kiểu.** `LibraryIntegrityTest` có constructor mặc định, các field private `context`, `databaseName`, `reviewedAt`, `today` (epoch day), `db`, `library` và hai fixture `a`, `b`. Data class lồng `private LibraryIds(val profile: Long, val set: Long, val card: Long)` nhóm ID của một nhánh quan hệ.

**5.41.5 Hàm.**

| Dòng và chữ ký | Thực thi và kết quả |
|---|---|
| L39 `private fun openDatabase(): Unit` | Khởi tạo DB theo tên và repository từ library DAO. |
| L44 `private fun reopenDatabase(): Unit` | Đóng DB rồi mở cùng file qua `openDatabase()`. |
| L50 `fun setUp()` | `@Before` mở DB và gọi `createLibrary("A")`, `createLibrary("B")` trong `runBlocking`. |
| L57 `fun tearDown(): Unit` | `@After` đóng DB, xóa file fixture. |
| L62 `private suspend fun createLibrary(name: String): LibraryIds` | Tạo profile từ `name`, set Greetings, gọi `createReviewedCard`, gói ba ID. |
| L69 `private suspend fun createReviewedCard(profile: Long, set: Long): Long` | Tạo Hello và Xin chào thuộc cặp ID, chấm Remembered với session chứa profile ID, kiểm success và trả card ID. |
| L77 `private fun storedCardIds(): List<Long>` | Đọc mọi ID trực tiếp từ `flashcards`, tăng dần, đóng cursor. |
| L82 `private fun storedLogs(): List<ReviewLog>` | Đọc bốn cột log sắp theo card/session. Dùng `ReviewGrade.valueOf` ánh xạ tên enum và trả list; tên không hợp lệ làm test lỗi. |
| L95 `fun matchingNamesAcrossProfiles_doNotAllowForeignReadsOrWrites()` | Hai profile có dữ liệu cùng tên. Danh sách đối chiếu từng owner, chi tiết/set counts/card foreign trả `null`, sửa/xóa đích foreign trả `false`, thêm card foreign ném lỗi constraint. Tên, front và ID thật vẫn nguyên. |
| L119 `fun setRequiresAnExistingOwnerAndCardEditsRequireTheCorrectSet()` | Tạo set với owner 0 vấp FK; tạo set khác cùng owner rồi dùng sai set để đọc/sửa/xóa thẻ, nhận `null`/ `false`; thẻ gốc vẫn Hello. |
| L134 `fun descriptionsAreTrimmedOnCreateAndEditAndClearedOnBlank()` | Tạo mô tả 500 ký tự có khoảng trắng biên, reopen xác minh trim. Sửa thành `edited set`, thử 501 ký tự báo `IllegalArgumentException` và giữ giá trị trước, sửa whitespace rồi reopen thấy SQL null. |
| L152 `fun editingSetAndCardPreservesSchedulesAndHistoryAfterReopen()` | Chụp set/thẻ và log của A/B, sửa tên/mô tả set A và hai mặt thẻ A, reopen rồi so bằng `copy` đúng field được phép thay. Thẻ B và logs giữ đúng dữ liệu cũ. |
| L171 `fun deleteCardRemovesOnlyItsHistory()` | Tạo card anh em đã chấm trong cùng set, xóa card A gốc, reopen. Quan sát set còn sibling; kiểm raw rows thấy sibling và B, chỉ log của card gốc biến mất. |
| L182 `fun deleteSetRemovesOnlyItsCardsAndHistory()` | Tạo set anh em và thẻ đã chấm, xóa set A gốc, reopen. Chỉ giữ set anh em theo owner A, card/log của B và set anh em vẫn còn. |
| L194 `fun deleteProfileRemovesItsLibraryAndPreservesTheOtherProfile()` | Xóa A trực tiếp qua `ProfileDao`, reopen, xác minh không còn set của A, profile/set/card B giống trước, raw chỉ còn card/log B. |

**5.41.6 Điểm dễ nhầm.** Truy vấn join theo owner có thể che mất hàng mồ côi nếu cascade bị sai. `storedCardIds` và `storedLogs` đọc bảng trực tiếp vì vậy sẽ bắt được lỗi mà kết quả UI rỗng chưa đủ chứng minh. Bỏ raw query sẽ làm bằng chứng cascade yếu hơn, còn chỉ dùng raw query sẽ bỏ phần kiểm hợp đồng Repository. Test dùng SQL biết sẵn schema, nên đổi tên bảng/cột đòi cập nhật fixture.

<a id="file-42"></a>

### 5.42 `ProfileSelectionTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt)

**5.42.1 Mục đích.** Kiểm tra lựa chọn hồ sơ bền vững, stale ID, xung đột dọn selection và việc ghi thư viện đang chờ khi người dùng đổi profile. Bỏ file sẽ mất các bài đối chiếu giữa hai nguồn lưu trữ thật.

**5.42.2 Liên hệ.** `ProfileRepository` dùng `ProfileDao` (Room) và `DataStore<Preferences>`. `LibraryRepository` được thêm vào ca đang ghi set. JUnit gọi các ca Android và file tạm được đóng/mở lại để so state đọc từ đĩa.

**5.42.3 Import.** `PreferenceDataStoreFactory` dựng store ở file do test cung cấp; `Job.cancelAndJoin` đợi file release trước khi tạo store mới; `CompletableDeferred` và `withTimeout` phối hợp thứ tự event; `emitAll` chuyển tiếp Flow từ store thật.

**5.42.4 Kiểu.** Lớp công khai `ProfileSelectionTest` giữ `context`, UUID `name`, `preferencesFile`, `db`, `storeJob`, `store`, `profiles`. Dùng bốn object expression cục bộ với `by` để forward hành vi bình thường, thay đúng một điểm quan sát hoặc lỗi.

**5.42.5 Hàm.**

| Dòng và chữ ký | Thực thi và kết quả |
|---|---|
| L48 `fun openStorage(): Unit` | `@Before` mở Room theo tên UUID, tạo `Job`, scope IO, DataStore ở cache và repository. Cũng được gọi lúc reopen. |
| L58 `private suspend fun closeStorage(): Unit` | Hủy và đợi job DataStore, đóng DB. |
| L63 `private suspend fun reopenStorage(): Unit` | Đóng hai nguồn bằng `closeStorage()`, mở lại bằng `openStorage()` với cùng tên/file. |
| L69 `fun tearDown(): Unit` | `@After` chờ đóng rồi xóa cả DB và prefs. |
| L76 `private fun repositoryWithOneFailedWrite(): ProfileRepository` | Trả repository dùng DAO thật và object DataStore delegate với `failNext` ban đầu `true`. |
| L79 `override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences` | Vẫn gọi update của store thật. Tính prefs mới từ transform, lần đầu đặt cờ `false` và ném lỗi trước khi return để update không commit; lượt sau trả prefs mới. |
| L93 `fun explicitSelectionRestoresAfterReopeningBothFiles()` | Tạo A/B, chọn B, reopen và assert `selectedProfileId.first() == b`. |
| L102 `fun deletionRequiresExplicitSelectionEvenWithOneSurvivor()` | Bắt đầu store rỗng, tạo A thấy selection vẫn null, tạo B, chọn rồi xóa A. Reopen thấy prefs rỗng và B chưa active. Chọn B mới có B, xóa B và reopen thấy lại rỗng. |
| L126 `fun interruptedCleanupLeavesAStaleIdThatCannotBeRestored()` | Chọn A, ép lỗi update prefs trong lúc xóa A. Sau reopen, prefs còn ID cũ nhưng `selectedProfileId` trả null vì Room đã xóa A, B có thể được chọn. |
| L144 `fun deletionCleanupPreservesANewerSelection()` | Dùng DAO delegate vừa xóa A xong thì chọn B. Sau cả quá trình cleanup/reopen, B vẫn active. |
| L150 `override suspend fun deleteProfile(profileId: Long): Int` | Override cục bộ gọi DAO thật xóa ID, xen vào `profiles.selectProfile(b)`, trả số row gốc để repository chạy tiếp cleanup. |
| L162 `fun readFailureReachesCallerAndRecollectionRestoresSelection()` | Seed A và chọn A. Object store cục bộ override `data: Flow<Preferences>`; lần collect đầu ném `IOException` sau khi tắt cờ, lần tiếp theo `emitAll(store.data)`. So lỗi từ `first()` rồi đọc lại đúng A trên cùng Flow. |
| L182 `fun failedSelectionRetriesTheCreatedIdWithoutDuplicatingTheProfile()` | A vẫn active sau khi tạo B và chặn ghi selection lần đầu. Retry chọn ID B đã tạo, reopen thấy B và chính xác hai profile. |
| L198 `fun inFlightWriteKeepsItsOriginalOwnerAfterSwitch()` | A, B đều có set tên Shared. Chụp ID origin A, khởi chạy cập nhật set A rồi giữ DAO ở gate. Đổi lựa chọn sang B, B không đọc/sửa được set A. Nhả gate và chờ ghi A thành công, set B vẫn Shared. |
| L209 `override suspend fun updateSet(profileId: Long, setId: Long, name: String, description: String?): Int` | Override cục bộ báo đã tới điểm ghi qua `started.complete(Unit)`, chờ `resume.await()`, sau đó truyền nguyên tham số đã nhận tới DAO thật và trả số row. |

**5.42.6 Điểm dễ nhầm.** Phép thử ở L206–224 đặt event đổi profile giữa thời điểm action bắt đầu và thời điểm gọi SQL. Nếu thay bằng độ trễ thời gian tuỳ ý, thứ tự có thể dao động theo tốc độ máy. Hai gate ghi rõ thứ tự cần kiểm. Test xác minh repository tiếp tục dùng ID đã nhận ở lớp gọi; lifecycle và back stack thực tế có ca chứng minh riêng.

```kotlin
        val origin = requireNotNull(profiles.selectedProfileId.first())
        val write = async { LibraryRepository(pausedDao).updateSet(origin, setA, "Edited by A", "") }
        withTimeout(10_000) { started.await() }
        profiles.selectProfile(b)
        val active = requireNotNull(profiles.selectedProfileId.first())
        assertEquals(b, active)
        assertNull(library.observeSet(active, setA).first())
        assertFalse(library.updateSet(active, setA, "Edited by B", ""))
        resume.complete(Unit)
        assertTrue(write.await())
```

<a id="file-43"></a>

### 5.43 `ReviewQueueTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt)

**5.43.1 Mục đích.** Kiểm tra thứ tự, lọc đúng set/profile, counts và thay đổi eligibility theo ngày. Bỏ file sẽ mất bằng chứng SQLite cho các trạng thái queue.

**5.43.2 Liên hệ.** Dựng `FlashcardDatabase` in-memory của Room, seed qua `ProfileDao` và `LibraryDao`, dùng `LibraryRepository` và `ReviewRepository` để so các projection và danh sách.

**5.43.3 Import.** `Room.inMemoryDatabaseBuilder` tạo DB ngắn hạn trên thiết bị, `Flow.first` chụp emission đầu, `Instant`/`ZoneId`/`ZoneOffset` tạo case nhiều múi giờ.

**5.43.4 Kiểu.** Lớp công khai `ReviewQueueTest` với constructor mặc định, giữ `today = 24/11/2026`, DB và hai repository `lateinit`, `owner`, `setId` dạng Long.

**5.43.5 Hàm.**

| Dòng và chữ ký | Thực thi và kết quả |
|---|---|
| L36 `fun setUp()` | Khởi tạo DB và các repository, insert A, tạo Vocabulary. `runBlocking` đợi chuẩn bị fixture xong. |
| L46 `fun tearDown(): Unit` | Đóng Room in-memory. |
| L49 `private suspend fun addCard(createdAt: Long, set: Long = setId): Long` | Insert trực tiếp fixture Front/Back theo owner và set; mốc `createdAt` tường minh tạo tie có thể lặp. |
| L52 `private suspend fun grade(card: Long, rating: ReviewGrade, on: LocalDate, set: Long = setId): Unit` | Lấy đầu ngày `on` ở UTC, chấm trong session `fixture` và assert thành công. |
| L57 `private suspend fun assertQueue(day: LocalDate, set: Long, counts: ReviewCounts, expected: List<Long>): Unit` | So cả `observeReviewCounts(owner,set,day).first()` và `getEligibleCardIds(owner,set,day)`. |
| L63 `fun setQueuesOrderDueAndNewCardsAndExcludeOtherSetsAndFutureCards()` | Tạo hai set cùng owner, set rỗng và set của B. Seed thẻ quá hạn, hai thẻ cùng hạn, hai thẻ mới cùng `createdAt`, một thẻ tương lai. So queue A `[overdue,dueFirst,dueSecond,newFirst,newSecond]`, count mới/đã hẹn `(2,3)`; set thứ hai `[siblingDue,olderNew]`, rỗng/foreign cho `(0,0)`. So thêm `SetWithCounts` với tổng thẻ 6, đủ điều kiện 5 và check card sai scope/tương lai trả null. |
| L101 `fun forgottenCardBecomesDueTomorrowWithoutAWriteOrAChangeToItsSavedDate()` | Chấm Forgot ngày 24, stage 0, hạn 25. Cùng card, query ngày 24/25 cho 0/1 eligible. Row đã lưu giữ nguyên sau các lần đọc. |
| L119 `fun sameInstantInTwoZonesChangesEligibilityAndPreservesTheStoredDueDay()` | Cùng thời điểm 24/11 18:00Z cho ngày 24 ở Los Angeles và ngày 25 ở Việt Nam. Thẻ hạn 25 chỉ vào queue Việt Nam, `dueDay` vẫn là ngày 25 đã lưu. |
| L133 `fun snapshotKeepsOriginalSlotsWhenCardsDisappearOrBecomeIneligible()` | Chụp `[deleted,forgotten,remaining]`; xóa một, chấm Forgot một, thêm arrival. Snapshot vẫn cũ. Đọc lại từng slot trả `null,null,remaining`; queue mới chứa `[remaining,arrival]`. |

**5.43.6 Điểm dễ nhầm.** Snapshot là giá trị `List<Long>` đọc một lần. Một lần query sau mutation trả list mới. Đồng thời `getEligibleCard` kiểm lại từng row, cho phép giữ slot gốc và bỏ mục không còn hợp lệ. Kiểm thử này không cần xem lifecycle Compose để xác minh phần dữ liệu.

<a id="file-44"></a>

### 5.44 `LibraryNavigationTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt)

**5.44.1 Mục đích.** Xác minh bộ thẻ trong UI, đường về an toàn khi route cũ/sai owner, draft Editor và refresh theo ngày. Bỏ file sẽ mất kiểm tra tích hợp giữa các màn library, ViewModel và database khi tương tác.

**5.44.2 Liên hệ.** `ComponentActivity` của Compose rule chứa `FlashcardNavHost` thật, theme thật và test factory cấp Profile, SetList, SetDetail, Editor ViewModel. Test cấp Room in-memory, Preferences DataStore tạm và DAO delegate nếu cần lỗi. UI thao tác bằng semantics tree, dữ liệu đối chiếu thêm từ repository/DAO.

**5.44.3 Import.** `StateRestorationTester` mô phỏng đi qua lưu/khôi phục state của composition; `hasSetTextAction` chọn field có action đặt text; `Lifecycle.State` ép Activity pause/resume; `TimeZone` đổi default timezone của tiến trình test. `getQuantityString` đọc plural đúng số lượng.

**5.44.4 Kiểu.** Lớp công khai `LibraryNavigationTest` có rule `composeTestRule`, giữ controller, DB, repositories, file prefs, `storeScope` IO và list ViewModel để teardown. Object expression cục bộ `LibraryDao by dao` giữ Boolean `failNextSave`.

**5.44.5 Hàm.**

| Dòng và chữ ký | Thực thi và kết quả |
|---|---|
| L76 `fun openStorage(): Unit` | `@Before` tạo DB in-memory và DataStore trong cache với tên UUID; dựng profile/library repository. |
| L89 `fun closeStorage(): Unit` | `@After` lấy snapshot ViewModel qua `runOnIdle`, đợi hủy từng scope và store scope, đóng DB, xóa prefs. |
| L102 `fun populatedListShowsOnlyOwnedSetsAndStaleRoutesReturnToThatList(): Unit` | Seed một set có thẻ ở owner active và set của owner khác. Assert chỉ hiện set hợp lệ, count `(1,1)`. Điều hướng bằng ba route sai (foreign set ở owner active, ID 0, và route owner khác); mỗi lần về SetList active với back stack sạch. Bấm set hợp lệ rồi thấy card và set ID đúng. |
| L138 `fun invalidCardCannotSaveAndDraftSurvivesAFailedWriteAndRestoration(): Unit` | Mở thẻ Stored trong Editor. Đổi Front thành whitespace thấy validation và Save tắt. Điền Draft front/back, Save bật, lượt đầu được ép lỗi và DB giữ nội dung cũ. Mô phỏng restore của Compose thấy cả hai draft, Save lại thành công, route trở về đúng SetDetail và DB có nội dung mới. |
| L148 `override suspend fun updateCardText(profileId: Long, setId: Long, cardId: Long, front: String, back: String): Int` | Override trên object `LibraryDao by dao` dùng riêng ca draft. Lượt đầu đổi `failNextSave` thành false rồi ném `IOException`; sau đó forward các ID và text vào DAO thật, trả số row. |
| L194 `fun countsRefreshOnResumeOnTheNextLocalDayWithoutChangingSavedReview(): Unit` | Lấy `Instant.now`, chọn hai offset cách 24 giờ, né biên UTC gần trưa bằng offset 10. Ở zone đầu seed thẻ hạn ngày mai rồi xác minh Start study tắt và Review bật. Chuyển Activity về `CREATED`, đổi zone, resume; giữ label hạn nhưng counts thành `(1,1)` ở Detail lẫn List. So row và counts của session seed y nguyên, `finally` khôi phục zone. |
| L249 `private fun createActiveProfile(): Long` | Tạo và chọn Active owner bằng repository, trả ID. |
| L255 `private fun showNavHost(repository: LibraryRepository = library, restoration: StateRestorationTester = StateRestorationTester(composeTestRule)): Unit` | Factory test lấy profile repo mặc định và library repo có thể truyền khác, tạo các ViewModel cùng `createSavedStateHandle`. Mount theme/nav với `restoration.setContent`. |
| L273 `private fun <T : ViewModel> track(viewModel: T): T` | Ghi nhận model để cleanup, trả cùng instance với type cụ thể. |
| L278 `private fun assertSetDetail(setId: Long): Unit` | Chạy khi idle, assert template route và đối số `SET_ID_ARG`. |
| L285 `private fun waitForRoute(route: String): Unit` | Chờ tối đa 10 giây để route đúng, đọc controller trên main thread. |
| L291 `private fun waitForText(value: String): Unit` | Chờ node có text mong đợi được hiển thị, tối đa 10 giây. |
| L297 `private fun firstField(): SemanticsNodeInteraction` | Lấy node đầu tiên trong tập node có `hasSetTextAction()` để sửa mặt trước. |
| L299 `private fun cardCounts(total: Int, eligible: Int): String` | Dùng `total` để chọn plural và cả `total`, `eligible` để format. |
| L302 `private fun text(@StringRes id: Int): SemanticsNodeInteraction` | Tìm node theo string đã resolve từ resource ID. |
| L304 `private fun string(@StringRes id: Int, vararg args: Any): String` | Resolve text của Activity và truyền đối số định dạng qua toán tử spread `*`. |

**5.44.6 Điểm dễ nhầm.** Bước sau ở L230–234 điều khiển lifecycle và đổi đồng hồ của tiến trình bằng timezone giả lập. Nếu chỉ đổi timezone trong khi đang foreground, ca test sẽ không kiểm được hợp đồng làm mới ở `RESUMED`. Do timezone mặc định dùng chung trong tiến trình, giữ `finally` để tránh làm nhiễu các ca ngày khác.

```kotlin
            val scenario = composeTestRule.activityRule.scenario
            scenario.moveToState(Lifecycle.State.CREATED)
            TimeZone.setDefault(after)
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertEquals(dueDate, LocalDate.now())
```

<a id="file-45"></a>

### 5.45 `ProfileNavigationTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt)

**5.45.1 Mục đích.** Kiểm tra chọn profile theo hành động thật, đọc lỗi rồi thử lại, đổi hồ sơ dọn back stack và xóa active. Bỏ file sẽ mất xác minh hành vi điều hướng từ UI Profile tới Set List.

**5.45.2 Liên hệ.** Dùng `Room` in-memory, Preferences DataStore tạm và `ProfileRepository` thật. `showNavHost` cấp test factory có `ProfileViewModel` và `SetListViewModel` thật cho graph. Compose test tương tác qua resource text và properties của semantics node.

**5.45.3 Import.** `createAndroidComposeRule` cấp test activity; `hasAnyAncestor(isDialog())` phân biệt Delete trong hộp thoại với Delete trên row. `onBackPressedDispatcher` và `Lifecycle.State.STARTED` kiểm tra Back trên Activity.

**5.45.4 Kiểu.** Lớp công khai `ProfileNavigationTest` giữ rule, controller, profile ViewModel, DB, DataStore, file cache, repository, scope IO. Object `DataStore<Preferences> by dataStore` trong ca lỗi đọc thay getter `data` bằng Flow test với cờ private.

**5.45.5 Hàm.**

| Dòng và chữ ký | Thực thi và kết quả |
|---|---|
| L71 `fun openStorage(): Unit` | Tạo DB thử và Preferences store ở cache, cấp repository. |
| L83 `fun closeStorage(): Unit` | Hủy scope Profile ViewModel nếu đã tạo, đợi hủy store scope, đóng DB, xóa prefs. |
| L93 `fun firstRunCreationWaitsForExplicitSelection(): Unit` | Chờ empty, nút Create tắt khi trống. Nhập Linh, bấm Create, thấy xác nhận và lời nhắc chọn; SetList chưa xuất hiện. Bấm Select rồi đọc ID thực từ repository và assert List tương ứng. |
| L112 `fun retryAfterReadErrorOpensTheSavedProfilesSetList(): Unit` | Seed/chọn Linh trước. Delegate DataStore có `data` ném `IOException` lần đầu, lần sau `emitAll(dataStore.data)`. Hiện Read failed, bấm Retry rồi mở List đúng profile đã lưu. |
| L139 `fun switchingProfilesClearsThePreviousStackBeforeBack(): Unit` | Chọn Minh, mở selector, chọn Linh theo thứ tự Room. Confirm tên Minh biến mất, `previousBackStackEntry == null`, gọi Back và chờ Activity tụt dưới `STARTED`. |
| L166 `fun deletingTheActiveProfileLeavesTheSurvivorWaitingForSelection(): Unit` | Active Linh, survivor Minh. Mở selector, xóa Linh qua hộp thoại có nội dung đúng tên. Sau delete chỉ hiện Minh, chưa active và chưa vào List; bấm Select mới vào Set List Minh. |
| L194 `private fun showNavHost(profileRepository: ProfileRepository = repository): Unit` | Tạo LibraryRepository từ DB thử, tạo factory test `ProfileViewModel` được giữ để cleanup và `SetListViewModel(createSavedStateHandle(), ...)`; cấp controller/theme/nav. |
| L218 `private fun assertSetList(name: String, profileId: Long): Unit` | Chờ empty list dự kiến rồi assert tiêu đề, nhãn, tên active và ID lấy từ route argument `profileId`. |
| L228 `private fun waitForText(value: String): Unit` | Chờ 10 giây để có semantics node khớp text; kiểm tra tồn tại trước assert hiển thị ở từng ca. |
| L234 `private fun string(@StringRes id: Int, vararg args: Any): String` | Resolve resource và giá trị định dạng do caller đưa. |
| L237 `private fun text(@StringRes id: Int): SemanticsNodeInteraction` | Tìm node bằng resource text. |

**5.45.6 Điểm dễ nhầm.** `assertSetList` dùng dấu mốc empty vì fixture của file không tạo set, nên không phù hợp để tái dùng trực tiếp cho fixture có set. Ca đổi profile chọn `onFirst()` theo order tên Linh/Minh được SQL cung cấp; thay tên hoặc collation có thể đổi row cần chọn. `assertNull(previousBackStackEntry)` kết hợp kiểm tra Activity sau Back giúp phân biệt stack đã dọn với việc chỉ giấu tên profile cũ trên UI.

<a id="file-46"></a>

### 5.46 `StudyNavigationTest.kt`

**Đường dẫn** [app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt)

**5.46.1 Mục đích.** Kiểm tra điểm vào Study/Review từ Detail, thao tác trên thẻ, bảo vệ trong lúc ghi, tổng kết và quay về đúng set. Bỏ file sẽ mất bằng chứng giao diện kết hợp transaction và state phiên.

**5.46.2 Liên hệ.** Test factory trong `openDetail` cấp Profile, Set List, Detail, Editor và Study ViewModel thật với `SavedStateHandle`. Factory có thể nhận `ReviewRepository` bao quanh DAO kiểm soát được. UI là `FlashcardNavHost` thật, cùng theme và string resources với app. Room in-memory và DataStore tạm tránh tác động lên dữ liệu người học.

**5.46.3 Import.** `performTouchInput { click() }` mô phỏng tap vào vùng lật; matcher `hasAnyAncestor(isDialog())` nhắm nút Exit trong dialog. `StateRestorationTester` chạy lưu/khôi phục Compose state giả lập. `CompletableDeferred` giữ lần lưu đang chạy; Room raw SQLite ép lỗi update lịch.

**5.46.4 Kiểu.** `StudyNavigationTest` là lớp công khai mặc định, giữ Compose rule `compose`, các field private cho controller, DB, ba repository, file prefs, IO scope, list model, `originalTimeZone` và cặp ID. `StoredReview(sessionId: String, cardId: Long, grade: String, reviewedAt: Long)` là data class `private` cấp file, cho phép so raw SQLite rows theo giá trị. DAO delegate cục bộ override riêng `submitGrade`.

**5.46.5 Hàm.**

| Dòng và chữ ký | Thực thi và kết quả |
|---|---|
| L84 `fun openStorage()` | Tạo Room in-memory, DataStore file tạm, ba repository và fixture Learner đã chọn với set Study set. |
| L98 `fun closeStorage(): Unit` | Chụp list model khi idle, hủy và đợi scope model/store, khôi phục timezone, đóng DB, xóa file. |
| L110 `fun studySavesOnlyAfterRatingAndRetriesARolledBackGrade(): Unit` | Seed 3 thẻ thứ tự tường minh, vào Study và confirm nút chấm tắt trước lật. Lật rồi restore thấy Back và chưa ghi. Bấm Remembered, gate giữ `Saving` để test Exit/Flip/Remembered/Forgot disabled và Back không mở dialog. Thả gate kích hoạt trigger làm transaction rollback, đáp án và card giữ nguyên, logs rỗng. Bỏ trigger, retry → thẻ 2, chấm Forgot, sang thẻ 3 rồi Exit → Summary có 2 rated, 1 mỗi grade, Recall 50%. Done về đúng set, log cùng session, stage 1/0 và hạn +1 ngày, thẻ 3 còn đủ điều kiện. |
| L119 `override suspend fun submitGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long, grade: ReviewGrade, reviewedAt: Long, reviewDate: LocalDate): Boolean` | Override của `ReviewDao by dao` chỉ báo `saving.complete(Unit)` và chờ `allowSave.await()` khi ID là thẻ đầu. Sau đó forward nguyên ID, grade, timestamp và ngày tới transaction Room thật. |
| L206 `fun reviewUsesCreationAndIdOrderAndPreservesSchedulesAndLogs(): Unit` | Seed ba thẻ có hai thẻ trùng createdAt, chấm seed để thẻ đầu của Review có hạn tương lai. Bắt đầu Review → đúng thứ tự createdAt, ID: Future, Same creation time, Created last. Chấm 2 Remembered + 1 Forgot → 67%, Done về gốc, rows và logs sau giống trước. |
| L243 `fun futureOnlySetSupportsReviewAndDoneFromAZeroRatingSummary(): Unit` | Set chỉ có thẻ hạn +3 ngày, Study tắt và Review bật. Back, xác nhận Exit khi chưa chấm, kiểm ba số 0, ẩn Recall, Done về gốc và logs rỗng. |
| L266 `fun emptySetKeepsBothStartsDisabledAndOffersAddCard(): Unit` | Set không card: cả hai Start disabled, nhãn empty hiển thị, Add card enabled, vẫn ở Detail. |
| L276 `fun startStudyRechecksEligibilityBeforeLeavingSetDetail(): Unit` | Seed card đúng hạn theo GMT+14, Study ban đầu bật. Đổi GMT-12 để hôm nay sớm hơn hạn rồi bấm. Kỳ vọng giữ nguyên Detail, hiện lời giải thích chưa đến hạn, Study tắt và Review vẫn bật. |
| L293 `private fun openDetail(repository: ReviewRepository = reviews, restoration: StateRestorationTester = StateRestorationTester(compose)): Unit` | Dựng factory và mount graph; chờ List, bấm Study set, chờ nút Review và xác minh route Detail. |
| L317 `private fun <T : ViewModel> track(model: T): T` | Ghi nhận và trả cùng model để cleanup. |
| L322 `private fun addCard(front: String, back: String, createdAt: Long): Long` | Insert fixture bằng Room DAO, dùng profile/set của test, trả ID. |
| L326 `private fun reviewLogs(): List<StoredReview>` | Query trực tiếp bốn cột review logs, sắp theo session/card, build object cho từng row và đóng cursor. |
| L343 `private fun localDay(reviewedAt: Long): LocalDate` | Đổi epoch ms về ngày ở timezone thiết bị để so với `dueDay` của card. |
| L346 `private fun assertOrigin(): Unit` | Chờ route Set Detail rồi đối chiếu cả profile ID và set ID. |
| L355 `private fun assertMode(mode: StudyMode): Unit` | Chờ route Study rồi đối chiếu string argument với `mode.name`. |
| L362 `private fun waitForRoute(route: String): Unit` | Chờ tới 10 giây, đọc route hiện tại khi Compose idle. |
| L368 `private fun waitForText(value: String): Unit` | Chờ tới 10 giây để semantics node hiển thị. |
| L372 `private fun node(@StringRes id: Int, vararg args: Any): SemanticsNodeInteraction` | Tìm node bằng chuỗi resource đã format. |
| L374 `private fun string(@StringRes id: Int, vararg args: Any): String` | Resolve Android resource, truyền đối số bằng spread. |
| L376 `private fun revealAndRate(@StringRes rating: Int): Unit` | Tap vùng Flip rồi click nút tương ứng với resource grade. |
| L381 `private fun confirmExit(): Unit` | Chờ tiêu đề dialog, tìm action Exit có ancestor dialog rồi click. |
| L386 `private fun pressBack(): Unit` | Qua scenario chạy trên Activity rồi gọi Back dispatcher. |

**5.46.6 Điểm dễ nhầm.** Có hai lớp kiểm tra trong ca L110. Gate chủ động kéo dài `Saving` để UI test quan sát trong khi Room chưa nhận ghi; trigger L131–135 gây lỗi thật ở lúc đổi `stage`/ `dueDay` sau khi log đã được insert. Bỏ gate sẽ làm cửa sổ assert bị phụ thuộc tốc độ máy, bỏ trigger sẽ mất bằng chứng rollback. Mô phỏng lưu/khôi phục ở đây xác minh hành vi của fixture `StateRestorationTester`. Khôi phục một tiến trình app bị hệ điều hành dừng là kịch bản rộng hơn cần phép thử riêng.

```kotlin
                if (cardId == first) {
                    saving.complete(Unit)
                    allowSave.await()
                }
                return dao.submitGrade(profileId, setId, sessionId, cardId, grade, reviewedAt, reviewDate)
```

#### Cơ cấu và giới hạn của bằng chứng kiểm thử

Có 24 ca `@Test` JVM trong 5 file và 35 ca Android trong 9 file. Nhóm Android gồm 21 ca tích hợp dữ liệu, 2 smoke test và 12 ca Compose Navigation. T038 ghi nhận 24/24 và 35/35 pass, zero skipped/fail/error trên WayDroid Android 13 (API 33). Những con số này là kết quả lịch sử của checkpoint, còn các mục trên là đối chiếu trực tiếp với nguồn hiện tại. Smoke test lịch live ở API 24 được miễn tại T038. [T038 trong quickstart](../../specs/001-offline-flashcard-study/quickstart.md#t038-final-verification)

Bộ test hiện tại có ca chuyên biệt cho Profile và Graded Study ViewModel. Set List, Set Detail và Editor được kiểm qua luồng Compose với dữ liệu thử. Các phép kiểm UI thao tác qua semantics, hỗ trợ xác minh trạng thái và callback nhưng chỉ đo được những hành vi đã assert. Ví dụ, test restore không thay thế việc chạy process death, còn test màn hình được hiển thị không thay thế số đo contrast, kích thước vùng bấm hay khảo sát TalkBack. Dữ liệu đã đo thủ công ở T039 là bằng chứng với thiết bị và trường hợp đã ghi nhận. [T039 trong quickstart](../../specs/001-offline-flashcard-study/quickstart.md#t039-offline-walkthrough-and-phase-6-checkpoint)

Liên hệ mẫu cục bộ của khóa học: `MarsViewModelTest.marsViewModel_getMarsPhotos_verifyMarsUiStateSuccess` tiêm repository giả và gọi `runTest`; FlashcardApp giữ repository thật và giả ở các DAO/DataStore để cover lỗi/chọn lại. `CupcakeScreenNavigationTest.setupCupcakeNavHost` dựng graph bằng `TestNavHostController` rồi kiểm action Compose; các `showNavHost`/ `openDetail` tại đây dùng `rememberNavController` và state/dữ liệu thực để kiểm nhiều bước cùng nhau. Các mẫu được đọc ở `basic-android-kotlin-compose-training-mars-photos/app/src/test/java/com/example/marsphotos/fake/MarsViewModelTest.kt` và `basic-android-kotlin-compose-training-cupcake/app/src/androidTest/java/com/example/cupcake/test/CupcakeScreenNavigationTest.kt` trong `/home/mitsuhou/AndroidStudioProjects`.

<a id="file-47"></a>

### 5.47 `generate_presentation.py`

**Đường dẫn** [presentation/generate_presentation.py](../../presentation/generate_presentation.py). **Cấu hình liên quan** [presentation/requirements.txt](../../presentation/requirements.txt).

**5.47.1 Mục đích.** Script Python phụ trợ sinh bản trình chiếu bảo vệ 21 slide tỉ lệ 16:9. APK và kiểm thử Android chạy độc lập với script. Bỏ script sẽ mất công cụ tái tạo deck từ hình ảnh và nội dung đã mã hóa, còn dự án Android vẫn có thể build theo Gradle. `presentation/` có mặt trong workspace và đang ở trạng thái untracked tại thời điểm khảo sát.

**5.47.2 Liên hệ.** Script dùng thư mục của chính file làm gốc, đọc ảnh phía dưới `assets/` và `assets/screenshots/`, ghi `FlashcardApp_Presentation.pptx` cùng thư mục. `outline.md` và `speaker-notes.md` là tài liệu thuyết trình hỗ trợ con người. Notes được nhúng vào PowerPoint từ dictionary nội bộ `SPEAKER_NOTES`, đoạn Kotlin để minh họa cũng là string nội bộ. Chỉnh các file Markdown hoặc Kotlin trong app sẽ không tự động đồng bộ các string này.

**5.47.3 Import và cấu hình.** `pathlib.Path` dựng đường dẫn độc lập thư mục chạy lệnh. Pillow `Image.open` lấy chiều ảnh, Pygments `KotlinLexer`/ `Token` tách và phân loại Kotlin, còn `python-pptx` tạo slides, text runs, bảng, shape và chèn ảnh. `qn`/ `OxmlElement` viết XML của slide cho một số tính năng định dạng. `Inches` và `Pt` chuyển đơn vị vị trí và typography. `requirements.txt` khai báo lower bounds `python-pptx>=1.0.0`, `Pillow>=10.0.0`, `Pygments>=2.17.0`; không có lock phiên bản nên cùng script có thể chạy với các bản khác nhau. Đây là dependency của máy tạo slide.

**5.47.4 Kiểu và trạng thái.** File không khai báo class. Biến cấp module L27–73 gồm path `BASE_DIR`, `ASSETS_DIR`, `SHOTS_DIR`, `OUTPUT_PPTX`; cụm `RGBColor` cho nền/viền/chữ/grade; tên font `FONT_SANS` và `FONT_MONO`; kích thước `SLIDE_W`, `SLIDE_H`; `TOTAL_SLIDES` và `KOTLIN_LEXER`. Dictionary notes dùng số slide làm khóa với nội dung thuyết minh tiếng Việt, được `new_slide` lookup khi tạo trang.

**5.47.5 Hàm helper.** Python suy kiểu động, nên cột mô tả ghi kiểu giá trị trả về thực tế. Tham số `left`, `top`, `width`, `height` và các tọa độ dùng inch; cỡ chữ/độ dày dạng pt trừ khi tên tham số ghi EMU. Các helper dựng slide thay đổi trực tiếp đối tượng `slide`, kể cả khi trả về shape để caller tùy biến tiếp. Ngoài xử lý cục bộ được ghi rõ, lỗi của thư viện và hệ thống file sẽ nổi lên caller.

| Dòng và chữ ký | Input, xử lý, caller và kết quả |
|---|---|
| L236 `set_shape_radius(shape, radius_ratio=0.08)` | `add_rect` gọi khi hình bo góc, ghi adjustment đầu tiên nếu có. Bắt `Exception` để bỏ qua shape/định dạng không hỗ trợ, trả `None`. |
| L245 `disable_shadow(shape)` | `add_rect`, `add_code_block` và cover dùng để thay `a:effectLst` bằng danh sách rỗng, trực tiếp mutate XML shape, trả `None`. |
| L254 `add_arrow_head(connector, end=True, start=False)` | `add_connector` gửi đường nối và hai cờ. Lấy/tạo node `a:ln`, gắn `a:tailEnd` hoặc `a:headEnd` với triangle cỡ trung, trả `None`. |
| L273 `set_cell_margins(cell, left=0.08, right=0.08, top=0.05, bottom=0.05)` | `add_table` dùng cho header/body, chuyển bốn lề từ inch thành giá trị PowerPoint, trả `None`. |
| L280 `set_cell_border(cell, color_hex="343E57", width_emu=9525)` | `add_table` truyền cell, màu hex và độ dày EMU. Lặp bốn cạnh, xóa node cũ, dựng `a:lnL/R/T/B` có solid fill sRGB, rồi append, trả `None`. |
| L302 `new_slide(prs, slide_num)` | Các slide builder truyền `Presentation` và số trang. Thêm blank layout 6, tô Navy, tra notes và gắn nếu có; trả `Slide`. |
| L316 `add_rect(slide, left, top, width, height, fill=SURFACE_DARK, border=BORDER, border_pt=1.0, rounded=True, radius=0.06)` | Builder và các helper gọi để thêm hình chữ nhật. Chọn loại theo `rounded`, áp radius, fill/line hoặc trong suốt nếu màu `None`, tắt shadow và trả shape. |
| L336 `add_text(slide, text, left, top, width, height, size=13, color=TEXT_PRIMARY, bold=False, italic=False, font=FONT_SANS, align=PP_ALIGN.LEFT, valign=MSO_ANCHOR.TOP, line_spacing=1.18)` | Tạo textbox được wrap, set margin/vertical align, tách text theo newline, tạo paragraph/run và gắn font cùng thuộc tính định dạng. Các builder và helper tái sử dụng, trả textbox. |
| L362 `add_bullets(slide, items, left, top, width, height, size=12.5, color=TEXT_PRIMARY, bullet_color=LAVENDER, space_after=6, line_spacing=1.18)` | Builder truyền list `str` hoặc tuple `(lead, body)`. Thêm run dấu ▸, với tuple đặt prefix đậm và nội dung màu thường. Trả textbox. |
| L408 `add_pill(slide, text, left, top, width, height=0.30, fill=INDIGO, color=WHITE, size=10, bold=True, border=None)` | Gọi `add_rect` với radius 0,45, thêm text căn giữa theo hai chiều và tắt wrap; trả shape chứa chữ. |
| L430 `add_card(slide, left, top, width, height, fill=SURFACE_DARK, border=BORDER, accent_top=None, accent_left=None, radius=0.06)` | Tạo rect chính và thêm dải accent theo hai tham số tùy chọn; trả rect chính để caller dùng tiếp. |
| L443 `add_slide_chrome(slide, section, title, subtitle, slide_num)` | Dùng ở slide 2 đến 21. Vẽ header/footer, ghi tên phần, title, subtitle nếu có và số trang. Ưu tiên icon sạch rồi fallback icon thường nếu tồn tại, trả `None`. |
| L477 `add_connector(slide, x1, y1, x2, y2, color=LAVENDER, width_pt=1.8, arrow_end=True, arrow_start=False, dashed=False)` | Slide có sơ đồ truyền đầu/cuối, màu, nét đứt và cờ mũi tên. Tạo đường thẳng, định dạng, gọi `add_arrow_head` và trả connector. |
| L490 `add_phone_mockup(slide, img_path, left, top, height, caption=None, caption_sub=None)` | Các slide có screenshot truyền ảnh và chiều cao khung. Mở ảnh bằng Pillow, tính width từ aspect ratio, vẽ bezel/speaker, chèn ảnh và caption nếu có. Trả `frame_w` dạng số. Thiếu ảnh bắt buộc sẽ ném lỗi. |
| L527 `_token_color(ttype)` | `add_code_block` gọi để map Pygments token sang `RGBColor`, có fallback `TEXT_PRIMARY`. Các nhánh thử token group theo thứ tự, nên `Token.Keyword.Type` đã khớp nhánh Keyword trước khi có thể chọn CYAN. |
| L547 `add_code_block(slide, filename, code, left, top, width, height, font_size=10.0)` | Vẽ card và title chứa file name, tách mỗi dòng của string Kotlin, dùng lexer, bỏ newline lexer thêm, thêm run với màu/font/độ đậm phù hợp. Trả `None`, chữ vẫn chỉnh được trong deck. |
| L609 `add_table(slide, headers, rows, left, top, width, height, col_widths=None, header_size=11.5, cell_size=11.0, col_aligns=None)` | Tạo bảng với header và rows, tùy chọn độ rộng/căn lề theo cột. Gọi hai helper cell, tô xen kẽ body; tuple `(text, color, bold, font)` cho kiểu riêng. Trả table graphic frame. |
| L668 `add_diagram_node(slide, left, top, width, height, title, subtitle=None, fill=SURFACE_CARD, border=INDIGO, title_color=TEXT_PRIMARY, title_size=12, sub_size=10.0, border_pt=1.5)` | Các sơ đồ dùng để tạo khối bo góc, căn giữa title, thêm paragraph subtitle nếu có và trả shape. |

Mỗi builder sau được gọi trong `main` đúng một lần theo thứ tự, nhận `prs` là presentation chung, tạo và vẽ một slide bằng các helper, trả `None`.

| Dòng và chữ ký | Nội dung được dựng |
|---|---|
| L706 `build_slide_01_cover(prs)` | Cover với icon dự phòng, title, stack kỹ thuật, thống kê và ảnh mặt sau thẻ `06_study_back.png`. |
| L784 `build_slide_02_context(prs)` | Hai cột vấn đề ôn tập và cách tiếp cận offline/profile/active recall. |
| L825 `build_slide_03_goals(prs)` | Lặp ba thẻ đối tượng, ý tưởng, mục tiêu, rồi hàng năm số liệu. |
| L896 `build_slide_04_features(prs)` | Layout 3 × 2 cho sáu nhóm tính năng triển khai. |
| L963 `build_slide_05_user_flow(prs)` | Sơ đồ Profile → List → Detail → Study → Summary với nhánh Editor, quay về và đổi profile. |
| L1052 `build_slide_06_profiles_sets(prs)` | Hai ảnh `01_profiles.png`, `02_set_list.png` cùng mô tả profile và counts. |
| L1095 `build_slide_07_detail_editor(prs)` | Hai ảnh Detail và Editor, giải thích hai nút bắt đầu, lịch và validator. |
| L1136 `build_slide_08_study_summary(prs)` | Ba ảnh mặt trước, mặt sau, tổng kết; bố trí hướng đọc với connector. |
| L1180 `build_slide_09_spaced_repetition(prs)` | Vẽ thang stage và đường reset, ví dụ 22/11 → 24/11 → 27/11, chèn string minh họa rules. |
| L1252 `build_slide_10_tech_stack(prs)` | Các thông số build và bảng dependency được ghi tĩnh. |
| L1334 `build_slide_11_architecture(prs)` | Vẽ sơ đồ UI/data/domain/DI và cây package dưới dạng textbox monospace. |
| L1432 `build_slide_12_udf_di(prs)` | Vẽ mũi tên event, state, sơ đồ manual DI và ghi chú về lifetime state. |
| L1518 `build_slide_13_navigation(prs)` | Vẽ route chính/Editor/Study và khối Summary, kèm ghi chú back stack. |
| L1599 `build_slide_14_database(prs)` | Vẽ ERD bốn bảng, connectors cascade, nhóm ghi chú index, key và thời gian. |
| L1610 `add_erd_entity(x, y, w, h, table_name, accent, columns)` | Hàm lồng chỉ do builder 14 gọi. Bắt biến `slide` của hàm ngoài, thêm header và mỗi tuple `(badge, column, type)`. Badge PK/FK chọn màu khác. Trả `None`. |
| L1708 `build_slide_15_course_compose(prs)` | Trình bày Compose/Material/state hoisting, string code minh họa và swatch theme. |
| L1782 `build_slide_16_course_viewmodel(prs)` | Trình bày ViewModel/UDF, hai card code sealed state và `flip`. |
| L1848 `build_slide_17_course_nav_di(prs)` | So sánh Cupcake/Mars Photos, chèn string code DI và điều hướng. |
| L1918 `build_slide_18_course_room_flow(prs)` | Nêu Rules/Room/DataStore/Flow, chèn string minh họa transaction và quan sát theo ngày. |
| L1987 `build_slide_19_course_testing(prs)` | Bảng số ca theo nhóm và trích đoạn cô đọng test cạnh tranh. |
| L2063 `build_slide_20_results(prs)` | Số liệu T038/T039 ghi sẵn, bằng chứng demo, ảnh Detail sau học. |
| L2115 `build_slide_21_conclusion(prs)` | Các giới hạn, ý tưởng tương lai, banner cảm ơn và Q&A. |
| L2166 `main()` | Tạo `Presentation`, set khổ slide, dựng danh sách hai mươi mốt builder, assert đúng số lượng, gọi mỗi builder, lưu output và in đường dẫn/số slide. Trả `None`. Guard `if __name__ == "__main__"` ở L2203 chỉ chạy khi thực thi trực tiếp. |

**5.47.6 Điểm dễ nhầm.** L591–603 gọi lexer theo từng dòng, biến từng token thành native run. Cách này tạo đoạn mã còn chỉnh sửa được trong PowerPoint. Lexer theo dòng có thể mất ngữ cảnh cho literal hoặc comment nhiều dòng. Các helper XML truy cập thuộc tính nội bộ như `_element` và `_tc`, nên thay phiên bản thư viện có thể tác động tương thích. `requirements.txt` chỉ có lower bound. Deck cũng là bản chụp nội dung thủ công: ví dụ slide 9 rút gọn `nextReviewSchedule` và lược `require(currentStage in 0..rememberedIntervals.size)` thực tế. Slide 16 mô tả cả năm ViewModel dùng `MutableStateFlow` cho `uiState`, trong khi `SetListViewModel` dùng `flow { … }.stateIn(…)`, còn `SetDetailViewModel` dùng `combine(…)`. Khi bảo vệ phần triển khai, đối chiếu chữ ký và giới hạn từ Kotlin hiện hành và dùng deck làm minh họa. [ReviewRules.kt](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt) · [SetListViewModel.kt](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt) · [SetDetailViewModel.kt](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt)

```python
    assert len(builders) == TOTAL_SLIDES, f"Expected {TOTAL_SLIDES} builders, got {len(builders)}"
    for builder in builders:
        builder(prs)

    prs.save(str(OUTPUT_PPTX))
    print(f"Generated {OUTPUT_PPTX} ({len(prs.slides)} slides)")
```

Assert L2195 kiểm tra số builder, giúp đồng bộ với mẫu footer. Mỗi builder tác động lên cùng presentation; lỗi giữa vòng lặp sẽ dừng trước lệnh save. Bản deck đã tồn tại có thể bị ghi đè khi script chạy thành công.

<a id="muc-6"></a>

## 6. Nghiệp vụ Study, Review và lịch ôn

### 6.1 Điều kiện và bảng Spaced Repetition

`ReviewRules.isEligibleForReview(dueDate, today)` trả đúng cho thẻ mới `dueDate = null` hoặc thẻ có hạn `<= today`. Thẻ Forgot có thể có `stage = 0` và vẫn thuộc nhóm có ngày đến hạn. Lần chấm Study dùng ngày lịch địa phương tại thời điểm nhấn để tính hạn kế tiếp, kể cả khi thẻ đã quá hạn nhiều ngày.

| Bậc trước khi chấm | Remembered → bậc mới | Ngày chờ theo bậc mới | Forgot → bậc và ngày chờ |
|---|---:|---:|---|
| 0 | 1 | 1 | 0, 1 ngày |
| 1 | 2 | 3 | 0, 1 ngày |
| 2 | 3 | 7 | 0, 1 ngày |
| 3 | 4 | 14 | 0, 1 ngày |
| 4 | 5 | 30 | 0, 1 ngày |
| 5 | 6 | 60 | 0, 1 ngày |
| 6 | 6 | 60 | 0, 1 ngày |

Ví dụ ngày 2026-11-24, thẻ stage 1 tồn tại với hạn cũ 2026-11-20. Remembered sinh stage 2, hạn 2026-11-27. Forgot cùng ngày sinh stage 0, hạn 2026-11-25; lần nhớ ở vòng sau bắt đầu lại ở stage 1. Ngày 2026-12-31 cộng 1 ngày sinh 2027-01-01. Bậc 7 hoặc âm ném lỗi validation trước khi ghi. Các khoảng là một bảng cố định sáu bậc.

### 6.2 Hai chế độ cùng UI và khác đường ghi

| Bước | Start study, `StudyMode.Study` | Start review, `StudyMode.Review` |
|---|---|---|
| Kiểm tra khả dụng ở Set Detail | `eligibleCount > 0` | `cardCount > 0` |
| Chụp queue ở ViewModel | Thẻ đến hạn trước, theo `dueDay` rồi ID; thẻ mới sau, theo `createdAt,id` | Toàn bộ thẻ của bộ theo `createdAt,id` |
| Đọc slot hiện tại | Đọc thẻ còn đúng profile/bộ và kiểm lại ngày | Đọc thẻ còn đúng profile/bộ, gồm ngày tương lai |
| Chấm sau khi đã từng lật đáp án | Transaction log + lịch, chỉ tăng rated count nếu trả `true` | Bộ đếm RAM tăng trực tiếp; không có thao tác ghi Room |
| Tổng kết | SQL đếm log của `(profileId, setId, sessionId)` | `rememberedInReview` và `ratedCount - rememberedInReview` |
| Rời/xoay/kill process | Đã commit thì bền; vị trí phiên ở ViewModel qua đổi cấu hình thông thường, mất khi ViewModel bị tạo mới | State phiên ở RAM; khi ViewModel bị tạo mới kết quả Review cũ mất |

Ví dụ dùng ngày 2026-12-12 và ba thẻ A, B, C tạo theo thứ tự A, B, C. A chưa có hạn, B hạn 2026-12-10, C hạn 2026-12-20. Study chụp `[B, A]` và Review chụp `[A, B, C]`. Chấm C là Forgot trong Review chỉ tăng đếm Forgot của phiên Review. Ngày và stage đã lưu của C còn nguyên. Set Detail dùng `LibraryDao` cho trường hợp khởi động phiên; `ReviewRepository.observeReviewCounts` được sử dụng trong test.

### 6.3 Vòng đời, vị trí và lật thẻ

Khi `prepareStudy(mode)` hoàn tất kiểm tra ở Set Detail, NavHost tạo destination chứa profile, set và mode. `GradedStudyViewModel` sinh UUID, gọi `loadNextState()` và lưu một danh sách ID trong `frozenCardIds`. Mỗi slot gọi đọc lại đúng scope nên nội dung từ DB có thể mới hơn lúc chụp queue. Sau khi mở thẻ, hai mặt ở `currentCard` là snapshot của lần đọc đó. Nếu slot đã xóa hoặc không hợp lệ, `findNextCard()` tăng index tới slot tiếp theo. Thẻ mới thêm trong lúc học không được đưa vào danh sách đã chụp.

Ví dụ queue `[10,11,12]`, thẻ 11 bị xóa trước lượt đọc: UI đi từ vị trí 1/3 sang 3/3 và chỉ tăng rated khi có đánh giá. Trạng thái mỗi thẻ mới bắt đầu ở Front với `answerRevealed = false`. Lật Front → Back đặt cờ true. Lật trở lại Front đổi mặt và chữ, giữ cờ true. Điều kiện chấm là *đã xem đáp án ít nhất một lần* trên thẻ đó. Việc lật thẻ tự nó chỉ sửa UI State.

### 6.4 Chống ghi trùng và toàn vẹn trong một lần Study

Có ba lớp bảo vệ phối hợp theo thứ tự thực thi:

1. UI hiện nút theo trạng thái lộ đáp án, khóa thao tác trong lúc Saving. ViewModel tự kiểm `Ready`, `answerRevealed` và trạng thái Saving trước khi tiếp nhận grade; đặt Saving trước khi launch ghi.
2. Transaction DAO đọc thẻ đúng scope, kiểm `hasGrade` trước kiểm ngày, rồi mới tính và cập nhật lịch. Giữ cùng khóa phiên/thẻ khi Retry để lấy kết quả đã commit nếu có.
3. SQLite dùng PK `(sessionId,cardId)` để ngăn log trùng. `insertGrade` và `updateSchedule` nằm trong một transaction. Throwable từ câu ghi hoặc `check(updated == 1)` chặn commit toàn bộ transaction.

Ví dụ phiên `s1`, thẻ ID 10 mới ngày 2026-12-12. Remembered tạo đúng một log và lịch stage 1, ngày 2026-12-13. Gửi lại `(s1,10,FORGOT)` trả `true` vì đã có log, nhưng log vẫn Remembered và stage/ngày giữ kết quả lần đầu. `s2` chấm thẻ 10 ngay ngày 12 không đủ điều kiện sau lần commit trên, DAO trả `false` và ViewModel bỏ qua slot. Nếu SQLite làm câu `UPDATE` lỗi, log mới cũng rollback, điều mà `GradeCommitTest` kiểm chứng bằng trigger cưỡng bức lỗi.

Lỗi ghi làm UI giữ mặt thẻ, chuyển sang Failed kèm grade trong `failedGrade`; `retry()` gọi `rate` bằng grade đó. Thời điểm đánh giá là `ZonedDateTime.now()` mỗi lần gọi ghi mới, nên nếu qua nửa đêm và lần trước chưa commit, lần thành công dùng ngày mới. Nếu lần trước đã commit, branch kiểm trùng giữ kết quả trước đó.

### 6.5 Ngày phiên, thoát sớm và tổng kết

App có ba đơn vị thời gian cần phân biệt. `createdAt` của profile/thẻ và `reviewedAt` của log là epoch millis. `dueDay` là epoch day của `LocalDate`. `LocalDate.now()` được làm mới ở màn danh sách/chi tiết khi đăng ký lại theo lifecycle, ở bước chuẩn bị vào phiên, khi lấy queue Study và khi đọc từng slot Study. Ngày áp dụng ở lúc commit là `reviewedAt.toLocalDate()` của thao tác ghi. Không lưu `startedAt` của phiên và không cố định một ngày duy nhất cho toàn phiên.

Ví dụ người dùng mở phiên lúc 23:59 ngày 2026-12-12, nhớ một thẻ đang ở stage 0 lúc 00:01 ngày 2026-12-13. Lịch là 2026-12-14. Thẻ vốn chưa có trong queue chụp ngày 12 sẽ không tự vào chỉ vì nửa đêm đi qua. `reviewedAt` ở log lưu instant của thao tác; log không có cột múi giờ hay ngày địa phương gốc độc lập.

Trong `GradedStudyScreen.requestExit()`, Back hoặc Exit ở `Ready` mở xác nhận; hủy giữ phiên, xác nhận gọi `finishSession()`. Saving không tiếp nhận yêu cầu rời. Nếu đã mở ít nhất một thẻ, kết thúc sớm đọc hoặc dựng `SessionCounts` cho phần đã chấm. Khi chưa mở được thẻ hoặc gặp trạng thái đóng theo ViewModel, route quay về Set Detail mà không mở Summary. Lần đọc tổng kết Study lỗi đưa UI sang Error; Retry đọc lại totals và thao tác thoát trong trạng thái lỗi kết thúc phiên. Kết thúc tự nhiên của queue cũng đi cùng nhánh tổng kết.

Ví dụ đã chấm đúng 2 thẻ Remembered và 1 Forgot trong queue 5 rồi thoát. Summary hiển thị 2/1, tổng 3 và recall 67%. Hai slot chưa chấm không có log. Thoát sau khi đã nhìn thẻ đầu nhưng chưa chấm cho 0/0 và bỏ dòng phần trăm; 0 Remembered + 1 Forgot cho 0%. Done và Back tại Summary dùng cùng hành vi quay về đúng bộ. Đọc tổng kết trực tiếp từ log phản ánh những log còn tồn tại tại thời điểm đọc, nên một log bị cascade mất trước truy vấn sẽ không được đếm.

### 6.6 Phạm vi hồ sơ và các tính năng ngày hoạt động

DataStore chứa một ID đang chọn cho cả cài đặt, Room giữ nhiều hồ sơ. Navigation xác thực ID ở route với profile hiện hành. DAO truy vấn set/card/log luôn định phạm vi theo profile và set tương ứng, còn FK nối các bảng. Ví dụ profile 1 sở hữu set 5, card 30. Với `profileId = 2, setId = 5` truy vấn thông tin thẻ trả `null`, queue trả rỗng, update/delete trả 0 và không thay đổi card 30. Thêm thẻ vào set 5 với profile 2 dùng subquery trả NULL, SQLite từ chối do `setId NOT NULL`. Khi xóa card 30, log của nó bị cascade. Khi xóa profile 1, bộ, thẻ và log con bị xóa qua ba cấp. DataStore và Room có phạm vi commit riêng; Flow lựa chọn lọc ID không còn tồn tại.

Schema, DAO và route hiện hành không cung cấp ngày bắt đầu học lưu bền, lịch hoạt động, streak hay dashboard. Với hai grade đã ghi ở hai ngày liên tiếp, dữ liệu mới là hai log và lịch thẻ tương ứng; không có giá trị streak mà UI tính hay hiển thị. Review read-only không sinh dữ liệu mới cho mục đích này. FR-03/BR-04 (Group/Ungrouped) và FR-07/BR-09 (Free Study và preview lật ở Set Detail) được đánh dấu đã rời phạm vi v3.0; Start review hiện là ôn có chấm trong RAM. [Functional requirements](../2-Functional%20Requirements.md) · [Business rules](../4-Business-Rules.md)

<a id="muc-7"></a>

## 7. Cơ sở dữ liệu và SQL

### 7.1 ERD và schema

```mermaid
erDiagram
    PROFILES ||--o{ STUDY_SETS : owns
    STUDY_SETS ||--o{ FLASHCARDS : contains
    FLASHCARDS ||--o{ REVIEW_LOGS : records
    PROFILES {
        integer id PK
        text displayName
        integer createdAt
    }
    STUDY_SETS {
        integer id PK
        integer ownerId FK
        text name
        text description
    }
    FLASHCARDS {
        integer id PK
        integer setId FK
        text front
        text back
        integer createdAt
        integer stage
        integer dueDay
    }
    REVIEW_LOGS {
        text sessionId PK
        integer cardId PK, FK
        text grade
        integer reviewedAt
    }
```

| Bảng và Kotlin entity | Khóa và index | Ràng buộc và ánh xạ |
|---|---|---|
| `profiles` · `Profile` | `id` PK INTEGER AUTOINCREMENT; không có index phụ khai báo | `displayName` TEXT và `createdAt` INTEGER bắt buộc. Tên trùng hợp lệ theo schema. |
| `study_sets` · `StudySet` | `id` PK AUTOINCREMENT, `ownerId → profiles.id`; index thường `(ownerId)` | `ownerId` và `name` bắt buộc, `description` nullable. |
| `flashcards` · `Flashcard` | `id` PK AUTOINCREMENT, `setId → study_sets.id`; index thường `(setId,createdAt,id)`, `(setId,dueDay,id)` | `setId,front,back,createdAt,stage` bắt buộc; SQL default `stage = 0`; `dueDay` nullable. |
| `review_logs` · `ReviewLog` | PK ghép `(sessionId,cardId)`, `cardId → flashcards.id`; index thường `(cardId)` | Bốn cột bắt buộc. `grade` TEXT cho tên enum; `reviewedAt` INTEGER millis; `sessionId` TEXT. |

Tất cả ba FK dùng `ON DELETE CASCADE` và `ON UPDATE NO ACTION` theo schema xuất. Index cardId giúp tìm log theo FK, vì PK ghép bắt đầu bằng sessionId. CREATE DDL không có `CHECK` cho stage, giá trị grade hay chiều dài văn bản. Những ràng buộc này đến từ enum, domain rule và Repository trên đường chạy ứng dụng. Profile và tên bộ không có unique constraint theo text. Room giữ thêm bảng nội bộ `room_master_table` để xác thực schema; đó là hạ tầng Room. [Room schema v1](../../app/schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json)

Room/KSP sinh code triển khai database/DAO từ annotation. Entity ánh xạ `Long/Int` sang affinity INTEGER, `String` và enum grade sang TEXT, `String?/Long?` có thể nhận NULL. Alias SQL như `eligibleCount` khớp thuộc tính constructor của projection. JOIN trong DAO dựng phạm vi đọc; không cần tạo property chứa list con trên Entity. Mỗi query Flow được chạy khi collect và Room phát lại khi bảng liên quan invalidated. `suspend` dùng cho đọc một lần và ghi bất đồng bộ. Preferences `selected_profile_id` thuộc DataStore và ở ngoài ERD.

### 7.2 SQL của ProfileDao

```sql
SELECT * FROM profiles ORDER BY displayName, id
```

`observeProfiles` lấy đủ cột, sắp tên rồi khóa để thứ tự ổn định khi trùng tên. `getProfile` dùng `SELECT * FROM profiles WHERE id = :profileId`, mỗi khóa có tối đa một kết quả. `insertProfile` dùng `@Insert` do Room sinh và trả ID. `renameProfile` dùng `UPDATE profiles SET displayName = :displayName WHERE id = :profileId`; `deleteProfile` dùng `DELETE FROM profiles WHERE id = :profileId`. Hai câu mutation trả số hàng của bảng profile; cascade dọn bảng con. [ProfileDao.kt](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L8)

### 7.3 SQL của LibraryDao

```sql
SELECT s.id, s.name, COUNT(c.id) AS cardCount,
       COUNT(CASE WHEN c.dueDay IS NULL OR c.dueDay <= :today THEN c.id END) AS eligibleCount
FROM study_sets AS s
LEFT JOIN flashcards AS c ON c.setId = s.id
WHERE s.ownerId = :profileId
GROUP BY s.id
ORDER BY s.name, s.id
```

- `FROM` lấy bộ làm gốc. `LEFT JOIN` giữ một hàng cho bộ rỗng, với cột `c.* = NULL`.
- `WHERE` giữ bộ của đúng chủ trước khi tổng hợp. `GROUP BY s.id` gom tất cả thẻ của một bộ; tên phụ thuộc ID bộ.
- `COUNT(c.id)` loại `NULL` nên bộ rỗng đếm 0. `CASE WHEN … THEN c.id END` mặc định trả NULL nếu điều kiện sai; c.id cũng NULL ở hàng ảo. Nhờ vậy `COUNT` đủ điều kiện chỉ đếm thẻ thực có hạn trống hoặc đến hạn.
- `ORDER BY s.name, s.id` ổn định danh sách. `observeSetCounts` dùng cùng query, thêm `AND s.id = :setId`, bỏ ORDER BY vì tối đa một bộ.

| Hàm còn lại | SQL ở source và ý nghĩa |
|---|---|
| `observeSet` | `SELECT * FROM study_sets WHERE ownerId = :profileId AND id = :setId`. Lấy entity một bộ đúng chủ. |
| `insertSet` | Annotation `@Insert` sinh câu chèn toàn entity và trả ID. FK bảo đảm owner tồn tại. |
| `updateSet` | `UPDATE study_sets SET name = :name, description = :description WHERE ownerId = :profileId AND id = :setId`. Đổi hai trường metadata. |
| `deleteSet` | `DELETE FROM study_sets WHERE ownerId = :profileId AND id = :setId`. Xóa trong scope và kích hoạt cascade. |
| `observeCards` | `SELECT c.id, c.front, c.back, c.dueDay FROM flashcards AS c JOIN study_sets AS s ON s.id = c.setId WHERE s.ownerId = :profileId AND s.id = :setId ORDER BY c.createdAt, c.id`. JOIN truy từ thẻ đến chủ; ORDER BY dùng ID để phá hòa timestamp. |
| `observeCard` | Cùng SELECT bốn cột, FROM/JOIN và scope như `observeCards`, thêm `AND c.id = :cardId` và bỏ ORDER BY. |
| `insertCard` | `INSERT INTO flashcards (setId, front, back, createdAt) VALUES ((SELECT id FROM study_sets WHERE ownerId = :profileId AND id = :setId), :front, :back, :createdAt)`. Subquery cho đúng setId nếu bộ đúng chủ; NULL khiến insert bị từ chối. Bỏ cột lịch để SQLite dùng default. |
| `updateCardText` | `UPDATE flashcards SET front = :front, back = :back WHERE id = :cardId AND setId = (SELECT id FROM study_sets WHERE ownerId = :profileId AND id = :setId)`. Kiểm phạm vi và giữ nguyên lịch bằng cập nhật đúng cột. |
| `deleteCard` | `DELETE FROM flashcards WHERE id = :cardId AND setId = (SELECT id FROM study_sets WHERE ownerId = :profileId AND id = :setId)`. Xóa đúng thẻ; log con đi theo. |

Câu insert kết hợp kiểm sở hữu với ghi trong cùng statement. Câu update/delete dùng kết quả scalar subquery lọc set; khi không tìm thấy, `setId = NULL` cho UNKNOWN trong SQL, không thành điều kiện true. [LibraryDao.kt](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L17)

### 7.4 SQL của ReviewDao

```sql
SELECT c.id FROM flashcards AS c
JOIN study_sets AS s ON s.id = c.setId
WHERE s.ownerId = :profileId AND s.id = :setId
  AND (c.dueDay IS NULL OR c.dueDay <= :today)
ORDER BY c.dueDay IS NULL, c.dueDay,
         CASE WHEN c.dueDay IS NULL THEN c.createdAt END, c.id
```

`getEligibleCardIds` dùng JOIN và hai ID để scope. Bộ lọc lấy thẻ mới hoặc đến hạn. Biểu thức `c.dueDay IS NULL` cho 0 với ngày có giá trị, 1 với ngày thiếu, nên thẻ đã có ngày được xếp trước. Trong nhóm có hạn, `c.dueDay` là khóa tiếp theo, rồi `c.id` phá hòa vì CASE trả NULL. Trong nhóm mới, CASE cung cấp `createdAt`, rồi ID phá hòa. Index chứa `setId` hỗ trợ phạm vi nhưng ORDER BY có biểu thức; không nên khẳng định SQLite bỏ luôn thao tác sort khi chưa xem query plan. `getAllCardIds` dùng cùng SELECT/JOIN/scope, bỏ điều kiện ngày và thay ORDER BY bằng `c.createdAt, c.id`.

```sql
SELECT COUNT(CASE WHEN r.grade = 'REMEMBERED' THEN 1 END) AS remembered,
       COUNT(CASE WHEN r.grade = 'FORGOT' THEN 1 END) AS forgot
FROM review_logs AS r
JOIN flashcards AS c ON c.id = r.cardId
JOIN study_sets AS s ON s.id = c.setId
WHERE s.ownerId = :profileId AND s.id = :setId AND r.sessionId = :sessionId
```

`getSessionCounts` liên kết log → thẻ → bộ để truy chủ, giới hạn đúng phiên; mỗi CASE xét một loại grade. Aggregate không GROUP BY trả một hàng kể cả không có log, với hai count bằng 0. Truy vấn phụ thuộc log hiện có sau cascade. Nhãn grade là chuỗi tên enum Room lưu.

| Các hàm khác | SQL ở source và ý nghĩa |
|---|---|
| `observeReviewCounts` | `SELECT COUNT(CASE WHEN c.dueDay IS NULL THEN 1 END) AS newCount, COUNT(CASE WHEN c.dueDay <= :today THEN 1 END) AS dueCount FROM flashcards AS c JOIN study_sets AS s ON s.id = c.setId WHERE s.ownerId = :profileId AND s.id = :setId`. So sánh NULL với ngày không làm thẻ mới bị đếm vào due. |
| `getCard` | `SELECT c.* FROM flashcards AS c JOIN study_sets AS s ON s.id = c.setId WHERE s.ownerId = :profileId AND s.id = :setId AND c.id = :cardId`. Ánh xạ đủ cột entity, `null` nếu sai phạm vi. |
| `hasGrade` | `SELECT EXISTS (SELECT 1 FROM review_logs AS r JOIN flashcards AS c ON c.id = r.cardId JOIN study_sets AS s ON s.id = c.setId WHERE s.ownerId = :profileId AND s.id = :setId AND r.sessionId = :sessionId AND r.cardId = :cardId)`. Kiểm có log đã commit cho đúng cặp phiên/thẻ và bộ/chủ. |
| `insertGrade` | `INSERT INTO review_logs (sessionId, cardId, grade, reviewedAt) VALUES (:sessionId, (SELECT c.id FROM flashcards AS c JOIN study_sets AS s ON s.id = c.setId WHERE s.ownerId = :profileId AND s.id = :setId AND c.id = :cardId), :grade, :reviewedAt)`. Tìm cardId đúng phạm vi trong statement; NULL bị từ chối. |
| `updateSchedule` | `UPDATE flashcards SET stage = :stage, dueDay = :dueDay WHERE id = :cardId AND setId = (SELECT s.id FROM study_sets AS s WHERE s.ownerId = :profileId AND s.id = :setId)`. Chỉ sửa hai cột thuộc nghiệp vụ chấm. |
| `submitGrade` | `@Transaction` thực thi thân hàm Kotlin với các query trên. Kiểm scope, idempotency, hạn và số hàng cập nhật ở mục 5.16. |

Đặt phép kiểm và ghi lịch trong cùng transaction giúp chặn TOCTOU giữa đọc ngày và mutation. Đường sản phẩm gọi transaction từ Repository. Truy cập DAO trực tiếp là khả năng có thật bởi interface public; helper cấp thấp có thể cập nhật stage ngoài miền hoặc tạo log riêng nếu caller mới bỏ qua API nghiệp vụ. [ReviewDao.kt](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L16)

### 7.5 Giới hạn nhất quán và mở rộng

- Cascade xử lý bản ghi mồ côi trong Room theo quan hệ cha–con. DataStore thuộc kho khác. Sau xóa profile, bước dọn Preferences có thể lỗi; Flow loại ID đã vô hiệu nhưng không tự sửa file Preferences khi chỉ đọc.
- Query log sống phù hợp tổng kết ngay sau phiên. Nếu cần lịch sử tổng kết bất biến qua xóa thẻ hoặc xem lại phiên sau process death, phải thay đổi mô hình lưu cùng chính sách giữ/xóa dữ liệu.
- Room builder khai báo version 1 và không đăng ký migration. Quyết định reset bản development tiền phát hành được ghi trong research; đường nâng version tương lai cần migration giữ dữ liệu. [Research decisions](../../specs/001-offline-flashcard-study/research.md)

## 8. Đối chiếu Android Basics with Compose

Đối chiếu theo [trang khóa học Android Basics with Compose](https://developer.android.com/courses/android-basics-compose/course) và source mẫu cục bộ trong `/home/mitsuhou/AndroidStudioProjects/`. Các analog được chọn theo nhiệm vụ của mã: Cupcake cho `NavHost`, Inventory cho database/StateFlow/route arguments, Mars Photos cho container và sealed state, Dessert Release cho Preferences DataStore, Unscramble cho ViewModel và JVM tests.

| Nội dung | Áp dụng trực tiếp | Vận dụng và mở rộng trong FlashcardApp |
| --- | --- | --- |
| Kotlin fundamentals, Units 1–3 | `Profile`, `ReviewSchedule` dùng data class; `ReviewGrade` enum; `nextReviewSchedule` dùng `require`, kiểm tra khoảng, list và nhánh; `normalizeDescription` minh họa nullable. | `CreationExtras.flashcardApplication` dùng extension để bóc Application trong factory; scope kiểm soát bằng `private/internal` và constructor injection. |
| Compose và Material 3, Units 2–3 | `SetListScreen` dùng Scaffold, TopAppBar, LazyColumn; `FlashcardAppTheme` áp palette và typography; `ReviewSummaryScreen` dùng text resource và responsive modifier. Có Preview theo trạng thái. | Palette dark cố định, giới hạn chiều rộng, cuộn form/thẻ cho thiết bị và bố cục thay đổi theo kích thước thực tế; Study dùng `BoxWithConstraints`. |
| State, hoisting, recomposition, Units 2 và 4 | Form Compose phản ứng với mutable state; `EditorScreen` và `GradedStudyScreen` nhận data + callback. `ItemDetailsScreen.kt` của Inventory dùng `rememberSaveable` cho cờ xác nhận xóa; FlashcardApp dùng cho dialog và draft ở `SetEditorContent`/`CardEditorContent`. | State được chia theo tuổi thọ. `GradedStudyViewModel.flip` thay state khiến mặt thẻ recompose, còn dialog Exit lưu trong UI và grade chỉ submit từ callback event. |
| ViewModel, UDF, StateFlow, Unit 4 | Unscramble dùng `GameViewModel` và read-only StateFlow. Profile và Study dùng `MutableStateFlow` private và public `asStateFlow`. Mars Photos `MarsViewModel.kt` có sealed Loading/Error/Success và `getMarsPhotos` trong `viewModelScope`. | Enum trạng thái ghi dùng trong Ready; `collectAsStateWithLifecycle` thay cho collection trực tiếp trong các mẫu đã đọc. Profile state còn làm đầu vào bảo vệ graph. |
| Navigation Compose và Cupcake, Unit 4 | `CupcakeScreen.kt/CupcakeApp` dùng `rememberNavController`, `NavHost`, callback chuyển màn, pop stack. FlashcardApp dùng trực tiếp ở `FlashcardNavHost`. | Các entry có owner và ID bắt buộc với route string. Chuyển profile reset graph, Summary dùng same destination, `returnToSetDetail` kiểm cả route và ID khi pop. |
| Room và Inventory, Unit 6 | `ItemDao.kt`, `InventoryDatabase.getDatabase`, `OfflineItemsRepository` là mẫu Entity/DAO, Room singleton, Flow đọc và suspend ghi. FlashcardApp dùng `FlashcardDatabase.getDatabase`, `LibraryDao`, `LibraryRepository`. | Bốn bảng liên hệ, JOIN và aggregate theo owner/set, cascade, composite key và `ReviewDao.submitGrade` transaction. Schema export được lưu và không dùng fallback xóa DB. |
| Repository và manual DI, Unit 5 | Mars Photos có `MarsPhotosApplication`, `DefaultAppContainer`, `NetworkMarsPhotosRepository`, factory trong VM. Inventory có `AppViewModelProvider` lấy `createSavedStateHandle()`. | FlashcardApp dùng `FlashcardApplication.container` lazy, một factory chung, ba repository local concrete với DAO injection. Profile Repository ghép thêm DataStore, Study Repository chuyển đổi date/time. |
| Coroutines và Flow, Units 5–6 | `viewModelScope.launch` cho suspend, `HomeViewModel` Inventory dùng `stateIn(WhileSubscribed)` từ Room Flow. `SetListViewModel.uiState` dùng `map` và `stateIn`. | `SetDetailViewModel` chủ động phối hợp RESUMED, local day và trạng thái ghi; `EditorViewModel.save` và `GradedStudyViewModel.submitStudyGrade` bảo toàn cancellation; Retry điều khiển vòng Flow với counter thật. |
| Preferences DataStore, Unit 6 | `DessertReleaseApplication.kt` dùng delegated `preferencesDataStore`; `UserPreferencesRepository.saveLayoutPreference` gọi `edit`. `FlashcardApplication` và `ProfileRepository.selectProfile` dùng cùng cơ chế. | Ứng dụng lưu Long tham chiếu Room, xác minh tồn tại trước ghi và khi đọc. Thay đổi ID ảnh hưởng graph, nên lỗi đọc được đưa tới UI. |
| Android Testing, Units 2, 4, 5 | `GameViewModelTest`, `MarsViewModelTest` và `CupcakeScreenNavigationTest` minh họa JUnit, repository giả, `runTest` và kiểm thử điều hướng. Tương ứng ở `ReviewRulesTest`, `ProfileViewModelTest`, `ProfileNavigationTest`. | `GradeCommitTest` dùng trigger cưỡng bức lỗi và ghi cạnh tranh; `LibraryNavigationTest` kiểm thử thay ngày và restoration; `StudyNavigationTest` chặn coroutine trong lúc saving để xác minh Back và rollback. |

Những phần bổ sung cụ thể của đồ án là thuật toán lịch theo bậc, định danh phiên với UUID, idempotency, phối hợp transaction và FK ownership, hai nguồn sự thật với phạm vi khác nhau và xử lý ngày địa phương. Đây là các quyết định dựa trên nghiệp vụ được ghi nhận và kiểm thử, nằm ngoài phần giao diện mẫu của Inventory/Cupcake. `java.time` qua desugaring, snapshot SQL schema và test trigger là công cụ bổ sung quanh các ví dụ course. [Quyết định trong research](../../specs/001-offline-flashcard-study/research.md)

## 9. Quyết định thiết kế

| Quyết định | Căn cứ ghi trong project hoặc diễn giải kỹ thuật |
| --- | --- |
| Kotlin, Compose, Material 3 | **Ghi nhận.** Constitution yêu cầu Android native, Kotlin, Compose Material 3 và state ownership rõ. **Diễn giải.** Composable dùng dữ liệu bất biến theo snapshot nên render và preview nhiều trạng thái bằng cùng entry point. |
| ViewModel theo màn hình và UI riêng | **Ghi nhận.** Constitution III và plan yêu cầu UI phát event, VM điều phối qua Repository. **Diễn giải.** Vòng đời VM giữ công việc/phiên khi Activity cấu hình lại; callback cho phép preview/test form không cần Room. Nháp thuộc UI để giảm state phải gửi qua VM. |
| Room và Preferences | **Ghi nhận.** Constitution V định Room là nguồn bền cho nội dung, lịch, log; DataStore chỉ lưu owner đã chọn. **Diễn giải.** Lưu các bản ghi liên hệ trong SharedPreferences sẽ phải tự dựng query, FK, cascade và atomicity. DataStore phù hợp key nhỏ còn SQLite có ràng buộc và phép tổng hợp. |
| Repository, manual DI | **Ghi nhận.** Research chọn mẫu Mars/Inventory và direct DAO injection cho ba repository. **Diễn giải.** Constructor wiring tập trung là đủ cho một module và ba nguồn logic. Hilt có thể mang lại graph validation và scoped binding khi dependency graph lớn, đổi lại thêm setup; project hiện dùng factory tiêu chuẩn. |
| Flow, StateFlow, suspend | **Ghi nhận.** Constitution III dùng immutable UI state qua StateFlow. **Diễn giải.** Các query Flow phát cập nhật sau mutation để tránh lưu cache thủ công. StateFlow giữ snapshot mới nhất cho Compose. Suspend phù hợp việc đọc/ghi một lần và chạy trong scope; modifier `suspend` tự nó không chuyển dispatcher. |
| Sealed interface và enum | **Diễn giải từ mã.** Loading/Error/Unavailable/Ready có payload và ý nghĩa khác nhau, sealed bắt `when` xét các nhánh. Một enum như `StudyMode`, `StudyCardFace` hoặc `ReviewGrade` đủ khi chỉ cần tập nhãn cố định. Data class dùng cho rows/form/payload và `copy` cập nhật state. |
| Xác minh profile nhiều tầng | **Ghi nhận.** Constitution IV và research yêu cầu profile và set xuyên suốt. Host bảo vệ hiển thị, predicate SQL bảo vệ truy cập, FK bảo vệ quan hệ đã lưu. **Diễn giải.** Các lớp này giải quyết những tình huống khác nhau: route cũ, mismatch ID, xóa cha và ghi vượt phạm vi. |
| Phiên chỉ lưu phần đã chấm | **Ghi nhận.** Spec FR-12 cho phép phiên mới sau mất process, cùng FR-09 về transaction. **Diễn giải.** VM giữ context ngắn hạn; DB giữ log mốc thực tế. Cách này tránh phải dựng thực thể phiên khi chưa có tính năng resume lịch sử. |
| Mức độ trừu tượng | **Diễn giải từ mã.** Giữ ba repo và hai file domain đủ để tái sử dụng validation/lịch. Một use case cho mỗi lệnh, framework DI hoặc multi-module sẽ thêm chi phí với scope hiện tại. Khối retry Flow, bốn template Editor và các lớp trạng thái lồng nhau là chỗ nên đánh giá lại nếu số màn tăng. Biến thể hiện tại giúp thể hiện điều kiện và tái dùng cùng form, nên cần xem hành vi mất dữ liệu/lifecycle trước khi rút gọn. |

Nguồn xác nhận quyết định và phạm vi. [Constitution](../../.specify/memory/constitution.md), [Research](../../specs/001-offline-flashcard-study/research.md), [Plan](../../specs/001-offline-flashcard-study/plan.md), [Spec](../../specs/001-offline-flashcard-study/spec.md)

## 10. Hạn chế và vấn đề kỹ thuật

| Phân loại | Điều quan sát được và ảnh hưởng | Hướng nếu mở rộng |
| --- | --- | --- |
| Vấn đề xác minh qua mã | Set List/Detail làm mới ngày lúc subscribe lại. Nếu giữ cửa sổ RESUMED qua nửa đêm, số thẻ ready có thể cũ khi thời gian thay đổi mà luồng chưa khởi động lại. Preflight Study lấy ngày mới, nhưng nút đang disabled theo số cũ có thể phải quay lại màn để dùng. | Nếu cần cập nhật tức thời, thêm nguồn ngày quan sát được và test đang mở qua nửa đêm/múi giờ. [SetListViewModel](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L28), [SetDetailViewModel](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L90) |
| Vấn đề xác minh qua mã | `ProfileUiState.Error` cho active ID null và loading false. Nếu quan sát lỗi khi đang ở route sở hữu, effect có thể xóa stack như khi mất profile. Retry có thể mở lại list, nhưng vị trí và draft của route cũ đã bị dọn. | Nếu giữ stack cho lỗi tạm thời là yêu cầu, tách chính sách lỗi với chính sách mất owner và bảo đảm UI dữ liệu cũ vẫn bị che. [FlashcardNavHost](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L63) |
| Vấn đề xác minh qua mã | Error đọc của Editor chỉ hiển thị khi `Loading`. Observe lỗi sau Ready dừng upstream mà UI vẫn giữ form. Các thao tác tiếp theo vẫn có scoped SQL và feedback ghi. | Với yêu cầu đề kháng lỗi cao hơn, xử lý reconnect mà giữ draft; test biến mất của target sau Ready. [EditorViewModel](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L44) |
| Rủi ro tiềm ẩn | Xóa Profile và dọn Preferences là hai store. Nếu edit DataStore lỗi sau xóa, UI có thể báo Failed cho thao tác Room đã commit. Nếu preference cũ còn tồn tại, Flow lọc dựa vào Room. | Xác định trạng thái phản hồi partial success và cách dọn preference lần sau, cùng test fault injection hai store. [ProfileRepository](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L50) |
| Rủi ro tiềm ẩn | Set Detail combine hai Flow Room, Profile combine các phép đọc profile riêng biệt. Emit không được thiết kế như một transaction snapshot xuyên mọi source, nên có thể thấy intermediate state. | Hợp nhất query/aggregate hoặc định nghĩa snapshot ở repository nếu intermediate state gây lỗi thực tế, kiểm tra lại lifecycle và fallback. [ProfileViewModel](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L32), [SetDetailViewModel](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L36) |
| Rủi ro tiềm ẩn | Interface `ReviewDao` công khai cả helper mutation. Gọi trực tiếp từ code mới có thể bỏ transaction hoặc đưa stage ra ngoài 0..6, vì SQLite không có CHECK. Đường sản phẩm dùng `submitGrade`. | Nếu có caller mới ngoài repo, thu hẹp API và thêm constraint thông qua migration phù hợp. [ReviewDao](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L73), [ReviewRules](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L18) |
| Rủi ro tiềm ẩn | Queue đọc theo từng card, list/Detail đọc qua Flow và render tập kết quả. Dữ liệu rất lớn có thể tăng độ trễ, chưa có paging hoặc bằng chứng benchmark. Sort theo biểu thức có thể cần SQLite sort. | Đo dữ liệu mục tiêu, query plan và độ trễ trước khi thay query hoặc thêm pagination. [ReviewDao](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L27), [LibraryDao](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L17) |
| Trade-off chấp nhận | Sau process recreation, VM tạo phiên mới từ route arguments, UUID/queue/reveal/counter cũ mất. Lịch Study đã commit tồn tại; Review là bộ đếm RAM. Summary dựa log hiện còn, cascade có thể thay số trước khi đọc. | Chỉ lưu session entity/snapshot nếu sản phẩm yêu cầu resume chính xác hoặc báo cáo lịch sử. [GradedStudyViewModel](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L23), [Spec FR-12](../../specs/001-offline-flashcard-study/spec.md#L96) |
| Trade-off chấp nhận | Mã điều hướng tập trung và có các guard tương tự, chuỗi route cần giữ đồng bộ với tên argument. Cơ chế trở về cha ở Editor dùng entry trước khi có; Study xác minh route gốc và IDs. | Có thể cân nhắc chia graph theo tính năng nếu phát triển nhiều destinations; phải giữ các test stale route, active owner và exact parent. [FlashcardNavHost](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt) |
| Phạm vi kiểm thử | Test hiện có kiểm rule, ORM/transaction, ownership và hành vi Compose đại diện. Không có unit test VM riêng cho cả ba màn thư viện, smoke API 24 cho tính lịch được miễn ở T038, state-restoration fixture không mô phỏng toàn bộ process death. | Nếu tái đánh giá release, ưu tiên kiểm Date/Room API tối thiểu, process kill và giới hạn thật trên thiết bị khác. [T038](../../specs/001-offline-flashcard-study/quickstart.md#t038-final-verification), [T039](../../specs/001-offline-flashcard-study/quickstart.md#t039-offline-walkthrough-and-phase-6-checkpoint) |
| Đề xuất khi phát hành schema mới | Room v1 hiện không có migration nâng version. Điều này phù hợp với reset development đã phê duyệt. | Khi phát hành schema khác, lập migration và kiểm file database có dữ liệu người dùng. [FlashcardDatabase](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt), [Research](../../specs/001-offline-flashcard-study/research.md) |

Phiên phân tích này đối chiếu mã, schema, resource và tên ký hiệu. Các số pass WayDroid/JVM là hồ sơ đã ghi trong project; lần tạo tài liệu này không chạy lại hai suite.

## 11. Coverage Checklist

- [x] **46/46 file Kotlin Android** gồm 32 file main, 5 file JVM test và 9 file Android test. Mỗi file có mục riêng.
- [x] **177 hàm Kotlin main, 48 hàm Kotlin JVM test và 97 hàm Kotlin Android test** được đối chiếu theo khai báo, gồm Preview, hàm cục bộ, DAO abstract, helper kiểm thử và override trong object giả. Có 24 ca `@Test` JVM và 35 ca `@Test` Android.
- [x] **89 khai báo kiểu Kotlin có tên**, bao gồm các kiểu lồng nhau; thêm 2 companion object và 7 anonymous object. Bảng dưới giữ nguyên tên ký hiệu.
- [x] **1/1 file Python phụ trợ, 41 hàm** kể cả hàm lồng, đối chiếu bằng AST. File nằm trong `presentation/` của workspace, có mục riêng 5.47.
- [x] **24/24 file cấu hình, resource XML, schema hoặc launcher text** được giải thích tại mục 2–3 hoặc 5.47. Tổng cộng **71/71 file văn bản thuộc phạm vi phân tích** khi tính cả Kotlin, Python và cấu hình.
- [x] Đã kiểm danh sách file, đối chiếu khai báo ký hiệu với mục file và thử các đường dẫn tương đối. Không có hàm hoặc file nguồn trong phạm vi bị bỏ trống. Room/KSP code sinh, binary, cache và metadata thuộc nhóm đã nêu ở mục 2.

### Chỉ mục Kotlin theo file

Các cột kiểu dùng tên ngắn trong phạm vi file. Các hàm trùng tên trong test được phân biệt bằng link dòng nguồn. Dấu — biểu thị file không có khai báo thuộc cột đó.

| Mục | File đã phân tích | Class / interface / object / enum | Function và dòng nguồn |
| ---: | --- | --- | --- |
| [1](#file-1) | [`app/src/main/java/com/example/flashcardapp/FlashcardApplication.kt`](../../app/src/main/java/com/example/flashcardapp/FlashcardApplication.kt) | `FlashcardApplication` | — |
| [2](#file-2) | [`app/src/main/java/com/example/flashcardapp/AppContainer.kt`](../../app/src/main/java/com/example/flashcardapp/AppContainer.kt) | `AppContainer` | — |
| [3](#file-3) | [`app/src/main/java/com/example/flashcardapp/MainActivity.kt`](../../app/src/main/java/com/example/flashcardapp/MainActivity.kt) | `MainActivity` | [`onCreate`](../../app/src/main/java/com/example/flashcardapp/MainActivity.kt#L11) |
| [4](#file-4) | [`app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt`](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt) | `AppViewModelFactory` | [`flashcardApplication`](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L47) |
| [5](#file-5) | [`app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt`](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt) | — | [`FlashcardNavHost`](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L55), [`GradedStudyDestination`](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L294), [`returnToSetDetail`](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L305), [`EditorDestination`](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L346) |
| [6](#file-6) | [`app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt`](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt) | `ProfileRepository`, 1 companion object | [`observeProfiles`](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L30), [`selectProfile`](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L32), [`createProfile`](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L39), [`renameProfile`](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L47), [`deleteProfile`](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L50), [`validatedName`](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L60) |
| [7](#file-7) | [`app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt) | `LibraryRepository` | [`observeSets`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L15), [`observeSetCounts`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L18), [`observeSet`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L21), [`createSet`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L24), [`updateSet`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L33), [`deleteSet`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L42), [`observeCards`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L45), [`observeCard`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L48), [`createCard`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L51), [`updateCardText`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L56), [`deleteCard`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L66), [`validatedName`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L69), [`validatedDescription`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L74), [`validatedFace`](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L79) |
| [8](#file-8) | [`app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt`](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt) | `ReviewRepository` | [`observeReviewCounts`](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L14), [`getEligibleCardIds`](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L18), [`getAllCardIds`](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L21), [`getCard`](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L24), [`getEligibleCard`](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L27), [`submitGrade`](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L41), [`getSessionCounts`](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L58) |
| [9](#file-9) | [`app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt`](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt) | `FlashcardDatabase`, 1 companion object | [`profileDao`](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L14), [`libraryDao`](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L15), [`reviewDao`](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L16), [`getDatabase`](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L22) |
| [10](#file-10) | [`app/src/main/java/com/example/flashcardapp/data/local/Profile.kt`](../../app/src/main/java/com/example/flashcardapp/data/local/Profile.kt) | `Profile` | — |
| [11](#file-11) | [`app/src/main/java/com/example/flashcardapp/data/local/StudySet.kt`](../../app/src/main/java/com/example/flashcardapp/data/local/StudySet.kt) | `StudySet` | — |
| [12](#file-12) | [`app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt`](../../app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt) | `Flashcard` | — |
| [13](#file-13) | [`app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt) | `ReviewLog` | — |
| [14](#file-14) | [`app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt`](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt) | `ProfileDao` | [`observeProfiles`](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L11), [`getProfile`](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L14), [`insertProfile`](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L17), [`renameProfile`](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L20), [`deleteProfile`](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L23) |
| [15](#file-15) | [`app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt) | `SetWithCounts`, `LibraryCard`, `LibraryDao` | [`observeSets`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L28), [`observeSetCounts`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L38), [`observeSet`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L41), [`insertSet`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L44), [`updateSet`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L50), [`deleteSet`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L53), [`observeCards`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L61), [`observeCard`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L68), [`insertCard`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L75), [`updateCardText`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L81), [`deleteCard`](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L87) |
| [16](#file-16) | [`app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt) | `ReviewCounts`, `SessionCounts`, `ReviewDao` | [`observeReviewCounts`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L25), [`getEligibleCardIds`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L35), [`getAllCardIds`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L43), [`getCard`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L50), [`getSessionCounts`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L60), [`hasGrade`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L71), [`insertGrade`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L82), [`updateSchedule`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L97), [`submitGrade`](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L100) |
| [17](#file-17) | [`app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt`](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt) | — | [`trimField`](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L7), [`isValidProfileName`](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L9), [`isValidSetName`](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L11), [`isValidDescription`](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L14), [`normalizeDescription`](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L17), [`isValidCardFace`](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L19) |
| [18](#file-18) | [`app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt`](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt) | `ReviewGrade`, `ReviewSchedule` | [`isEligibleForReview`](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L15), [`nextReviewSchedule`](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L18), [`recallRatePercent`](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L29) |
| [19](#file-19) | [`app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt) | `ProfileRow`, `ProfileUiState`, `Loading`, `Error`, `Ready`, `ProfileWriteStatus` | [`ProfileScreen`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L66), [`ProfileReadStatus`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L104), [`ProfileList`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L124), [`ProfileNameForm`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L277), [`ProfileTextButton`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L316), [`DeleteProfileDialog`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L333), [`ProfileLoadingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L357), [`ProfileEmptyPreview`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L363), [`ProfileListPreview`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L370), [`ProfileReadErrorPreview`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L381), [`ProfileSavingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L387), [`ProfileSelectionRetryPreview`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L393), [`ProfileDeletePreview`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L404), [`ProfilePreview`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L411) |
| [20](#file-20) | [`app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt) | `SetListUiState`, `Loading`, `Error`, `Ready` | [`SetListScreen`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L47), [`SetListCard`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L147), [`SetListLoadingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L181), [`SetListEmptyPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L187), [`SetListErrorPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L193), [`SetListPopulatedPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L200), [`SetListPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L213) |
| [21](#file-21) | [`app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt) | `SetDetailCardRow`, `SetDeletionStatus`, `StudyStartState`, `Idle`, `Checking`, `Empty`, `Error`, `Ready`, `SetDetailUiState`, `Loading`, `Error`, `Unavailable`, `Ready` | [`SetDetailScreen`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L82), [`SetDetailActions`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L203), [`SetDetailHeader`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L232), [`SetDetailCard`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L309), [`DeleteSetDialog`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L360), [`SetDetailLoadingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L389), [`SetDetailErrorPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L395), [`SetDetailEmptyPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L401), [`SetDetailNoEligiblePreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L414), [`SetDetailPopulatedPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L433), [`SetDetailLandscapePreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L439), [`SetDetailDeletingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L445), [`SetDetailDeleteFailedPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L451), [`DeleteSetDialogPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L457), [`SetDetailPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L478) |
| [22](#file-22) | [`app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt) | `EditorForm`, `Set`, `Card`, `EditorWriteStatus`, `EditorUiState`, `Loading`, `Error`, `Unavailable`, `Finished`, `Ready` | [`EditorScreen`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L82), [`EditorLoadStatus`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L119), [`SetEditorContent`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L164), [`CardEditorContent`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L236), [`EditorFormLayout`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L329), [`EditorDiscardDialog`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L407), [`EditorTextField`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L430), [`EditorConfirmDialog`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L462), [`EditorLoadingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L489), [`EditorReadErrorPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L495), [`EditorCreateSetPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L501), [`EditorEditSetPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L507), [`EditorInvalidSetPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L518), [`EditorCreateCardPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L525), [`EditorEditCardPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L531), [`EditorSavingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L537), [`EditorSaveFailedPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L548), [`EditorDiscardPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L554), [`EditorDeletePreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L569), [`EditorPreview`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L589) |
| [23](#file-23) | [`app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt) | `StudyMode`, `StudyCardFace`, `StudyGradeStatus`, `GradedStudyUiState`, `Loading`, `Error`, `Empty`, `Closed`, `Finished`, `Ready` | [`GradedStudyScreen`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L81), [`requestExit`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L97), [`GradedStudyContent`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L187), [`StudyCard`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L256), [`RatingButton`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L317), [`StudyProgress`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L348), [`ExitStudyDialog`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L362), [`StudyFrontPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L391), [`StudyBackPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L397), [`ReviewLandscapePreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L403), [`StudySavingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L409), [`StudySaveFailedPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L415), [`StudyExitPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L421), [`StudyLoadingPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L429), [`StudyLoadFailedPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L435), [`GradedStudyPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L455) |
| [24](#file-24) | [`app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt`](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt) | — | [`ReviewSummaryScreen`](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt#L37), [`SummaryRow`](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt#L112), [`RatedReviewSummaryPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt#L135), [`ZeroRatingReviewSummaryPreview`](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt#L143) |
| [25](#file-25) | [`app/src/main/java/com/example/flashcardapp/ui/theme/Color.kt`](../../app/src/main/java/com/example/flashcardapp/ui/theme/Color.kt) | — | — |
| [26](#file-26) | [`app/src/main/java/com/example/flashcardapp/ui/theme/Theme.kt`](../../app/src/main/java/com/example/flashcardapp/ui/theme/Theme.kt) | — | [`FlashcardAppTheme`](../../app/src/main/java/com/example/flashcardapp/ui/theme/Theme.kt#L29) |
| [27](#file-27) | [`app/src/main/java/com/example/flashcardapp/ui/theme/Type.kt`](../../app/src/main/java/com/example/flashcardapp/ui/theme/Type.kt) | — | — |
| [28](#file-28) | [`app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt) | `ProfileViewModel` | [`retry`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L26), [`observeProfiles`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L32), [`selectProfile`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L55), [`createProfile`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L69), [`renameProfile`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L83), [`deleteProfile`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L97), [`startWrite`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L111), [`updateWriteStatus`](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L119) |
| [29](#file-29) | [`app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt) | `SetListViewModel` | [`retry`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L45) |
| [30](#file-30) | [`app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt) | `SetDetailViewModel` | [`retry`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L84), [`prepareStudy`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L90), [`consumeStudyStart`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L114), [`deleteSet`](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L120) |
| [31](#file-31) | [`app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt) | `EditorViewModel` | [`retry`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L38), [`loadForm`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L44), [`observeInitialForm`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L71), [`save`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L114), [`deleteCard`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L136), [`isValidForm`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L158), [`saveDraft`](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L171) |
| [32](#file-32) | [`app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt) | `GradedStudyViewModel` | [`flip`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L47), [`rate`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L61), [`retry`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L73), [`finishSession`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L86), [`recordReviewGrade`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L103), [`submitStudyGrade`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L114), [`loadNextState`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L142), [`loadSummary`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L171), [`findNextCard`](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L196) |
| [33](#file-33) | [`app/src/test/java/com/example/flashcardapp/ExampleUnitTest.kt`](../../app/src/test/java/com/example/flashcardapp/ExampleUnitTest.kt) | `ExampleUnitTest` | [`addition_isCorrect`](../../app/src/test/java/com/example/flashcardapp/ExampleUnitTest.kt#L14) |
| [34](#file-34) | [`app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt`](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt) | `LibraryValidationTest` | [`trimField_preservesSpacesAndLineBreaksInsideText`](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt#L11), [`profileName_requiresTextAndHasNoSpecifiedMaximum`](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt#L16), [`setNames_acceptOneThroughEightyCharactersAfterTrimming`](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt#L24), [`description_blankIsValidAndStoredAsNull`](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt#L33), [`description_checksFiveHundredCharacterLimitAfterTrimming`](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt#L41), [`cardFaces_acceptOneThroughTwoThousandCharactersAfterTrimming`](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt#L51), [`identicalNamesAndCardTextCanBeUsedAgain`](../../app/src/test/java/com/example/flashcardapp/domain/LibraryValidationTest.kt#L60) |
| [35](#file-35) | [`app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt`](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt) | `ReviewRulesTest` | [`eligibility_includesNewDueAndOverdueCards`](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt#L14), [`remembered_advancesThroughSixIntervalsAndStaysAtStageSix`](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt#L24), [`forgot_fromEveryStageResetsToZeroAndBecomesEligibleTomorrow`](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt#L37), [`lateReview_schedulesFromActualReviewDate`](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt#L51), [`schedule_countsLeapDayAndCrossesMonthEnd`](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt#L62), [`eligibility_usesSuppliedLocalDayAcrossDaylightSavingChange`](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt#L72), [`recallRate_omitsEmptySessionsAndRoundsCommittedGrades`](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt#L84) |
| [36](#file-36) | [`app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt) | `ProfileViewModelTest`, `FakeProfileDao`, `FakePreferencesDataStore` | [`setUp`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L36), [`tearDown`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L41), [`startsLoadingThenShowsCreationForAnEmptyList`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L49), [`retryAfterReadFailureRestoresTheSavedProfile`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L59), [`creationRequiresExplicitSelectionAndFailedSelectionRetriesTheSameId`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L78), [`renameFailureKeepsTheNameAndRetryPublishesRenamed`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L106), [`deletingTheActiveProfileLeavesOneSurvivorUnselected`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L130), [`readyState`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L149), [`observeProfiles`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L157), [`getProfile`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L159), [`insertProfile`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L162), [`renameProfile`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L168), [`deleteProfile`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L176), [`updateData`](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L196) |
| [37](#file-37) | [`app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt) | `GradedStudyViewModelTest`, `GradeAttempt`, `FakeReviewDao` | [`setUp`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L41), [`tearDown`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L46), [`frozenStudyQueueSkipsMissingCardAndKeepsItsOriginalSlot`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L52), [`reviewRequiresRevealAndCountsBothRatingsInMemory`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L86), [`failedStudyGradeKeepsTheAnswerAndRetryUsesTheSameSession`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L119), [`emptyQueueDoesNotReadSummaryOrSubmitGrade`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L154), [`openSession`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L164), [`ready`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L173), [`card`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L175), [`getEligibleCardIds`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L194), [`getAllCardIds`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L200), [`getCard`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L206), [`submitGrade`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L211), [`getSessionCounts`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L230), [`assertScope`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L236), [`observeReviewCounts`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L241), [`hasGrade`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L244), [`insertGrade`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L247), [`updateSchedule`](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L251) |
| [38](#file-38) | [`app/src/androidTest/java/com/example/flashcardapp/ExampleInstrumentedTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/ExampleInstrumentedTest.kt) | `ExampleInstrumentedTest` | [`useAppContext`](../../app/src/androidTest/java/com/example/flashcardapp/ExampleInstrumentedTest.kt#L19) |
| [39](#file-39) | [`app/src/androidTest/java/com/example/flashcardapp/AppContainerTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/AppContainerTest.kt) | `AppContainerTest` | [`activityCreationExtrasProvideTheApplicationContainer`](../../app/src/androidTest/java/com/example/flashcardapp/AppContainerTest.kt#L12) |
| [40](#file-40) | [`app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt) | `GradeCommitTest` | [`openDatabase`](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L37), [`setUp`](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L43), [`tearDown`](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L52), [`grade`](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L57), [`failedScheduleUpdateRollsBackAndRetrySurvivesReopen`](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L61), [`competingGradesCommitOneLogAndOneScheduleUpdate`](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L99), [`gradesAndSessionCountsRequireTheMatchingProfileAndSet`](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L120) |
| [41](#file-41) | [`app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt) | `LibraryIntegrityTest`, `LibraryIds` | [`openDatabase`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L39), [`reopenDatabase`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L44), [`setUp`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L50), [`tearDown`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L57), [`createLibrary`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L62), [`createReviewedCard`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L69), [`storedCardIds`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L77), [`storedLogs`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L82), [`matchingNamesAcrossProfiles_doNotAllowForeignReadsOrWrites`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L95), [`setRequiresAnExistingOwnerAndCardEditsRequireTheCorrectSet`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L119), [`descriptionsAreTrimmedOnCreateAndEditAndClearedOnBlank`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L134), [`editingSetAndCardPreservesSchedulesAndHistoryAfterReopen`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L152), [`deleteCardRemovesOnlyItsHistory`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L171), [`deleteSetRemovesOnlyItsCardsAndHistory`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L182), [`deleteProfileRemovesItsLibraryAndPreservesTheOtherProfile`](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L194) |
| [42](#file-42) | [`app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt) | `ProfileSelectionTest`, 4 anonymous object | [`openStorage`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L48), [`closeStorage`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L58), [`reopenStorage`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L63), [`tearDown`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L69), [`repositoryWithOneFailedWrite`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L76), [`updateData`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L79), [`explicitSelectionRestoresAfterReopeningBothFiles`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L93), [`deletionRequiresExplicitSelectionEvenWithOneSurvivor`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L102), [`interruptedCleanupLeavesAStaleIdThatCannotBeRestored`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L126), [`deletionCleanupPreservesANewerSelection`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L144), [`deleteProfile`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L150), [`readFailureReachesCallerAndRecollectionRestoresSelection`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L162), [`failedSelectionRetriesTheCreatedIdWithoutDuplicatingTheProfile`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L182), [`inFlightWriteKeepsItsOriginalOwnerAfterSwitch`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L198), [`updateSet`](../../app/src/androidTest/java/com/example/flashcardapp/data/ProfileSelectionTest.kt#L209) |
| [43](#file-43) | [`app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt) | `ReviewQueueTest` | [`setUp`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L36), [`tearDown`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L46), [`addCard`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L49), [`grade`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L52), [`assertQueue`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L57), [`setQueuesOrderDueAndNewCardsAndExcludeOtherSetsAndFutureCards`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L63), [`forgottenCardBecomesDueTomorrowWithoutAWriteOrAChangeToItsSavedDate`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L101), [`sameInstantInTwoZonesChangesEligibilityAndPreservesTheStoredDueDay`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L119), [`snapshotKeepsOriginalSlotsWhenCardsDisappearOrBecomeIneligible`](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L133) |
| [44](#file-44) | [`app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt) | `LibraryNavigationTest`, 1 anonymous object | [`openStorage`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L76), [`closeStorage`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L89), [`populatedListShowsOnlyOwnedSetsAndStaleRoutesReturnToThatList`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L102), [`invalidCardCannotSaveAndDraftSurvivesAFailedWriteAndRestoration`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L138), [`updateCardText`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L148), [`countsRefreshOnResumeOnTheNextLocalDayWithoutChangingSavedReview`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L194), [`createActiveProfile`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L249), [`showNavHost`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L255), [`track`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L273), [`assertSetDetail`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L278), [`waitForRoute`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L285), [`waitForText`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L291), [`firstField`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L297), [`cardCounts`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L299), [`text`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L302), [`string`](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L304) |
| [45](#file-45) | [`app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt) | `ProfileNavigationTest`, 1 anonymous object | [`openStorage`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L71), [`closeStorage`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L83), [`firstRunCreationWaitsForExplicitSelection`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L93), [`retryAfterReadErrorOpensTheSavedProfilesSetList`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L112), [`switchingProfilesClearsThePreviousStackBeforeBack`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L139), [`deletingTheActiveProfileLeavesTheSurvivorWaitingForSelection`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L166), [`showNavHost`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L194), [`assertSetList`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L218), [`waitForText`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L228), [`string`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L234), [`text`](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L237) |
| [46](#file-46) | [`app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt) | `StudyNavigationTest`, `StoredReview`, 1 anonymous object | [`openStorage`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L84), [`closeStorage`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L98), [`studySavesOnlyAfterRatingAndRetriesARolledBackGrade`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L110), [`submitGrade`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L119), [`reviewUsesCreationAndIdOrderAndPreservesSchedulesAndLogs`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L206), [`futureOnlySetSupportsReviewAndDoneFromAZeroRatingSummary`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L243), [`emptySetKeepsBothStartsDisabledAndOffersAddCard`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L266), [`startStudyRechecksEligibilityBeforeLeavingSetDetail`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L276), [`openDetail`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L293), [`track`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L317), [`addCard`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L322), [`reviewLogs`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L326), [`localDay`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L343), [`assertOrigin`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L346), [`assertMode`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L355), [`waitForRoute`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L362), [`waitForText`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L368), [`node`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L372), [`string`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L374), [`revealAndRate`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L376), [`confirmExit`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L381), [`pressBack`](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L386) |

### Chỉ mục script và cấu hình

- [Mục 5.47](#file-47), [`presentation/generate_presentation.py`](../../presentation/generate_presentation.py). Hàm Python đã giải thích và đường dẫn theo AST:

[`set_shape_radius`](../../presentation/generate_presentation.py#L236), [`disable_shadow`](../../presentation/generate_presentation.py#L245), [`add_arrow_head`](../../presentation/generate_presentation.py#L254), [`set_cell_margins`](../../presentation/generate_presentation.py#L273), [`set_cell_border`](../../presentation/generate_presentation.py#L280), [`new_slide`](../../presentation/generate_presentation.py#L302), [`add_rect`](../../presentation/generate_presentation.py#L316), [`add_text`](../../presentation/generate_presentation.py#L336), [`add_bullets`](../../presentation/generate_presentation.py#L362), [`add_pill`](../../presentation/generate_presentation.py#L408), [`add_card`](../../presentation/generate_presentation.py#L430), [`add_slide_chrome`](../../presentation/generate_presentation.py#L443), [`add_connector`](../../presentation/generate_presentation.py#L477), [`add_phone_mockup`](../../presentation/generate_presentation.py#L490), [`_token_color`](../../presentation/generate_presentation.py#L527), [`add_code_block`](../../presentation/generate_presentation.py#L547), [`add_table`](../../presentation/generate_presentation.py#L609), [`add_diagram_node`](../../presentation/generate_presentation.py#L668), [`build_slide_01_cover`](../../presentation/generate_presentation.py#L706), [`build_slide_02_context`](../../presentation/generate_presentation.py#L784), [`build_slide_03_goals`](../../presentation/generate_presentation.py#L825), [`build_slide_04_features`](../../presentation/generate_presentation.py#L896), [`build_slide_05_user_flow`](../../presentation/generate_presentation.py#L963), [`build_slide_06_profiles_sets`](../../presentation/generate_presentation.py#L1052), [`build_slide_07_detail_editor`](../../presentation/generate_presentation.py#L1095), [`build_slide_08_study_summary`](../../presentation/generate_presentation.py#L1136), [`build_slide_09_spaced_repetition`](../../presentation/generate_presentation.py#L1180), [`build_slide_10_tech_stack`](../../presentation/generate_presentation.py#L1252), [`build_slide_11_architecture`](../../presentation/generate_presentation.py#L1334), [`build_slide_12_udf_di`](../../presentation/generate_presentation.py#L1432), [`build_slide_13_navigation`](../../presentation/generate_presentation.py#L1518), [`build_slide_14_database`](../../presentation/generate_presentation.py#L1599), [`add_erd_entity`](../../presentation/generate_presentation.py#L1610), [`build_slide_15_course_compose`](../../presentation/generate_presentation.py#L1708), [`build_slide_16_course_viewmodel`](../../presentation/generate_presentation.py#L1782), [`build_slide_17_course_nav_di`](../../presentation/generate_presentation.py#L1848), [`build_slide_18_course_room_flow`](../../presentation/generate_presentation.py#L1918), [`build_slide_19_course_testing`](../../presentation/generate_presentation.py#L1987), [`build_slide_20_results`](../../presentation/generate_presentation.py#L2063), [`build_slide_21_conclusion`](../../presentation/generate_presentation.py#L2115), [`main`](../../presentation/generate_presentation.py#L2166).

24 file bổ sung đã phân tích. Các mục 2 và 3 có vai trò, dependency và luồng sử dụng; mục 5.47 phân tích requirements của script.

- [`settings.gradle.kts`](../../settings.gradle.kts)
- [`build.gradle.kts`](../../build.gradle.kts)
- [`app/build.gradle.kts`](../../app/build.gradle.kts)
- [`gradle/libs.versions.toml`](../../gradle/libs.versions.toml)
- [`gradle.properties`](../../gradle.properties)
- [`gradle/gradle-daemon-jvm.properties`](../../gradle/gradle-daemon-jvm.properties)
- [`gradle/wrapper/gradle-wrapper.properties`](../../gradle/wrapper/gradle-wrapper.properties)
- [`gradlew`](../../gradlew)
- [`gradlew.bat`](../../gradlew.bat)
- [`.gitignore`](../../.gitignore)
- [`app/.gitignore`](../../app/.gitignore)
- [`app/src/main/keepRules/rules.keep`](../../app/src/main/keepRules/rules.keep)
- [`app/src/main/AndroidManifest.xml`](../../app/src/main/AndroidManifest.xml)
- [`app/src/main/res/values/strings.xml`](../../app/src/main/res/values/strings.xml)
- [`app/src/main/res/values/colors.xml`](../../app/src/main/res/values/colors.xml)
- [`app/src/main/res/values/themes.xml`](../../app/src/main/res/values/themes.xml)
- [`app/src/main/res/xml/backup_rules.xml`](../../app/src/main/res/xml/backup_rules.xml)
- [`app/src/main/res/xml/data_extraction_rules.xml`](../../app/src/main/res/xml/data_extraction_rules.xml)
- [`app/src/main/res/drawable/ic_launcher_background.xml`](../../app/src/main/res/drawable/ic_launcher_background.xml)
- [`app/src/main/res/drawable/ic_launcher_foreground.xml`](../../app/src/main/res/drawable/ic_launcher_foreground.xml)
- [`app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`](../../app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml)
- [`app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`](../../app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml)
- [`app/schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json`](../../app/schemas/com.example.flashcardapp.data.local.FlashcardDatabase/1.json)
- [`presentation/requirements.txt`](../../presentation/requirements.txt)
