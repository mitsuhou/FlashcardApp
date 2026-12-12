# Dàn ý bài thuyết trình: FlashcardApp

- **Chủ đề:** FlashcardApp – Ứng dụng học tập bằng thẻ ghi nhớ (Spaced Repetition Offline)
- **Môn học:** Introduction to Mobile Programming (Phát triển ứng dụng Android với Jetpack Compose)
- **Đối tượng nghe:** Giảng viên và sinh viên ngành Công nghệ Thông tin
- **Số lượng slide:** 21 slide (tỷ lệ 16:9)
- **Thời lượng dự kiến:** 15–20 phút
- **Hệ màu thiết kế:** Đồng bộ Material 3 Dark Theme của `FlashcardApp` (`Navy #0D0D2F`, `CardSurface #303A54`, `Indigo #454BF5`, `Lavender #A5ADFF`, `Remembered #20B88A`, `Forgot #FF9A60`)

---

## Phần I. Tổng quan ứng dụng (Slides 1–4)

### Slide 1 — Trang bìa
- **Thông điệp chính:** Giới thiệu dự án *FlashcardApp – Ứng dụng học tập bằng thẻ ghi nhớ*.
- **Nội dung:** Logo ứng dụng (`ic_launcher-playstore.png`), tên dự án, phụ đề (Ứng dụng Android Offline áp dụng Spaced Repetition & Jetpack Compose), thông tin phạm vi MVP v3.0, bộ công nghệ cốt lõi (Kotlin · Jetpack Compose · Room · DataStore · MVVM) và ảnh giao diện thực tế đặt trong khung điện thoại.

### Slide 2 — Bối cảnh, vấn đề và lý do phát triển
- **Thông điệp chính:** Vì sao cần một ứng dụng flashcard tối giản, hoạt động hoàn toàn offline và cô lập theo hồ sơ cục bộ?
- **Nội dung:**
  - Vấn đề thực tế: Hiệu ứng quên lãng (Ebbinghaus), học thụ động kém hiệu quả, nhiều ứng dụng đòi mạng/đăng nhập/quảng cáo, khó chia sẻ thiết bị giữa nhiều người học mà không trộn lẫn dữ liệu.
  - Lý do phát triển: Giải quyết nhu cầu tự học mọi lúc không cần Internet (hỗ trợ Android API 24+), đồng thời vận dụng trọn vẹn các kiến trúc chuẩn từ khóa học *Android Basics with Compose*.

### Slide 3 — Mục tiêu, đối tượng sử dụng và ý tưởng chính
- **Thông điệp chính:** Thiết kế một ứng dụng tập trung vào lõi học tập — đơn giản, bền vững dữ liệu và dễ bảo trì.
- **Nội dung:**
  - Đối tượng sử dụng: Học sinh, sinh viên, người tự học ngoại ngữ/CNTT muốn học offline trên thiết bị cá nhân hoặc dùng chung.
  - Ý tưởng cốt lõi: Thẻ 2 mặt văn bản + Spaced Repetition bậc thang cố định (1 → 60 ngày) + 2 chế độ *Start study* / *Start review* + đa hồ sơ cục bộ (Local Profiles).
  - Phạm vi hoàn thiện thực tế (MVP v3.0): 6 loại màn hình, 4 bảng Room, 1 module `:app`, 39/39 task hoàn thành qua 6 giai đoạn.

### Slide 4 — Tổng quan các chức năng đã triển khai
- **Thông điệp chính:** 6 nhóm chức năng cốt lõi đã hoàn thiện và kiểm chứng trong mã nguồn hiện tại.
- **Nội dung:**
  1. **Quản lý hồ sơ cục bộ (`ProfileScreen`)**: Tạo, đổi tên, chọn, xóa hồ sơ kèm cô lập dữ liệu theo `profileId`.
  2. **Quản lý bộ thẻ (`SetListScreen`, `SetDetailScreen`)**: Tạo/sửa/xóa bộ thẻ, hiển thị tổng thẻ & số thẻ sẵn sàng học.
  3. **Quản lý thẻ 2 mặt (`EditorScreen`)**: Tạo/sửa/xóa thẻ văn bản 2 mặt; chỉnh sửa chữ giữ nguyên lịch ôn và lịch sử.
  4. **Học có chấm điểm (`Start study`)**: Hàng đợi thẻ mới/đến hạn/quá hạn, bắt buộc mở đáp án, chấm *Remembered* / *Forgot*, lưu nguyên tử.
  5. **Ôn tập không đổi lịch (`Start review`)**: Ôn toàn bộ thẻ trong bộ (kể cả thẻ tương lai), chấm điểm trên RAM, Room chỉ đọc.
  6. **Tổng kết & Cập nhật theo ngày (`ReviewSummaryScreen`)**: Thống kê số thẻ đã ôn, nhớ, quên, tỷ lệ `%` ghi nhớ; tự cập nhật số thẻ đến hạn khi sang ngày cục bộ mới.

---

## Phần II. Chức năng và giao diện (Slides 5–9)

### Slide 5 — Luồng sử dụng ứng dụng tổng thể
- **Thông điệp chính:** Trải nghiệm liền mạch theo một trục chính duy nhất từ chọn hồ sơ đến tổng kết phiên học.
- **Nội dung:**
  - Sơ đồ luồng 6 màn hình: `Profile Selection/Management` → `Set List` → `Set Detail` ↔ `Set/Card Editor` và `Set Detail` → `Graded Study` → `Review Summary` → `Set Detail`.
  - Cơ chế tự động khôi phục hồ sơ hợp lệ khi mở ứng dụng (`ProfileRepository.selectedProfileId`); yêu cầu chọn rõ ràng khi chưa có hồ sơ hoạt động hoặc sau khi xóa hồ sơ đang dùng.

### Slide 6 — Quản lý hồ sơ & Danh sách bộ thẻ
- **Thông điệp chính:** Cô lập thư viện học tập theo từng người dùng và theo dõi ngay tiến độ sẵn sàng học.
- **Hình ảnh thực tế (khung điện thoại):** `01_profiles.png` (`ProfileScreen`), `02_set_list.png` (`SetListScreen`).
- **Nội dung:**
  - Hiển thị nhãn `Active profile`, hỗ trợ tạo/đổi tên/xóa (có hộp thoại nêu rõ hệ quả xóa cascade toàn bộ bộ thẻ, thẻ và lịch sử).
  - Chuyển hồ sơ sẽ xóa sạch back stack cũ, ngăn rò rỉ dữ liệu giữa các hồ sơ.
  - `SetListScreen` hiển thị từng bộ thẻ kèm tổng số thẻ và số thẻ `ready to study` theo ngày hiện tại.

### Slide 7 — Chi tiết bộ thẻ & Trình soạn thảo dùng chung
- **Thông điệp chính:** Quản lý bộ thẻ/thẻ ghi nhớ tập trung với kiểm tra hợp lệ tức thì và bảo toàn bản nháp.
- **Hình ảnh thực tế (khung điện thoại):** `03_set_detail.png` (`SetDetailScreen`), `04_editor_card.png` (`EditorScreen`).
- **Nội dung:**
  - `SetDetailScreen` hiển thị tên, mô tả tùy chọn, nút `Start study`, `Start review`, `Add card`, menu `Set actions` (*Edit set*, *Delete set*) và ngày ôn kế tiếp (`Next review: ...`) trên từng thẻ đã ôn.
  - `EditorScreen` dùng chung cho 4 tác vụ (Create/Edit Set & Create/Edit Card), kiểm tra độ dài bằng `LibraryValidation.kt` (tên bộ 1–80, mô tả ≤ 500, mặt thẻ 1–2.000 ký tự), xác nhận khi hủy thay đổi, bảo toàn bản nháp khi xoay màn hình hoặc lỗi lưu.

### Slide 8 — Học thẻ ghi nhớ & Tổng kết phiên học
- **Thông điệp chính:** Quy trình tự đánh giá chủ động (Active Recall) an toàn dữ liệu và phản hồi kết quả rõ ràng.
- **Hình ảnh thực tế (khung điện thoại):** `05_study_front.png`, `06_study_back.png`, `07_review_summary.png`.
- **Nội dung:**
  - Mỗi thẻ mở ở mặt `Front`, chạm `Tap to flip` để lật đáp án `Back`; chỉ bật nút `✕ Forgot` và `✓ Remembered` sau lần mở đáp án đầu tiên.
  - Trong `Start study`: khóa lật thẻ, đánh giá, Exit và nút Back khi đang lưu Room; lỗi lưu giữ nguyên mặt sau để `Retry`.
  - `ReviewSummaryScreen` hiển thị *Reviewed*, *Remembered*, *Forgot*, và *Recall %* (ẩn tỷ lệ khi 0 thẻ đã chấm); bấm `Done` quay về đúng `SetDetailScreen` ban đầu.

### Slide 9 — Thuật toán Spaced Repetition đã triển khai
- **Thông điệp chính:** Lịch ôn tập bậc thang cố định dựa trên ngày dương lịch cục bộ, tách biệt hoàn toàn để kiểm thử trên JVM.
- **Nội dung:**
  - Quy tắc trong `domain/ReviewRules.kt`: `rememberedIntervals = [1, 3, 7, 14, 30, 60]` ngày.
  - Bảng chuyển trạng thái: Thẻ mới (`stage = 0, dueDay = null`) → *Remembered* tăng 1 bậc (tối đa bậc 6: +60 ngày); *Forgot* từ bất kỳ bậc nào → về `stage = 0`, `dueDate = reviewDate + 1 ngày`.
  - Điều kiện đủ chuẩn ôn (`isEligibleForReview`): `dueDay == null || dueDay <= today`.
  - Thứ tự hàng đợi (`ReviewDao.getEligibleCardIds`): Thẻ quá hạn/đến hạn trước (`dueDay, id`), thẻ mới sau (`createdAt, id`).
  - Xử lý thẻ quá hạn: tính từ ngày thực tế ôn (`reviewDate`), không tính từ ngày hạn cũ (ví dụ hạn 22/11, ôn 24/11 ở bậc 1 → lên bậc 2, hạn mới 27/11).

---

## Phần III. Kiến trúc và công nghệ (Slides 10–14)

### Slide 10 — Công nghệ, Công cụ & Thư viện chính
- **Thông điệp chính:** Stack Android hiện đại thuần Kotlin/Compose, quản lý phiên bản tập trung qua Version Catalog.
- **Nội dung:**
  - Môi trường & cấu hình thực tế (`libs.versions.toml`, `app/build.gradle.kts`): Kotlin `2.2.10`, AGP `9.3.3`, Gradle `9.5.0`, `minSdk = 24`, `compileSdk/targetSdk = 37`, Java 11, 1 module `:app`, không xin quyền Internet.
  - Bảng thư viện chính & mục đích: Compose BOM `2026.02.01` + Material 3, Navigation Compose `2.10.2`, Lifecycle Compose `2.11.0`, Room `2.8.5` + KSP `2.3.14`, DataStore Preferences `1.3.0`, Coroutines `1.10.2`, Core Library Desugaring `2.1.5` (`java.time.LocalDate` trên API 24), JUnit 4 + Compose UI Test.

### Slide 11 — Kiến trúc tổng thể & Tổ chức mã nguồn
- **Thông điệp chính:** Kiến trúc MVVM + Repository + Manual DI gọn gàng theo chuẩn khóa học, tách rõ UI Layer, Data Layer và Pure Kotlin Rules.
- **Nội dung:**
  - Sơ đồ kiến trúc thực tế: `Compose Screens` → `ViewModels (5)` → `Repositories (3)` → `Room DAOs (3)` + `Preferences DataStore` + `Pure Kotlin Rules (ReviewRules, LibraryValidation)`.
  - Giải thích trung thực: Dự án áp dụng MVVM và Repository Pattern (không tách thừa UseCase/Mapper hay Clean Architecture đa module vì không cần thiết cho phạm vi MVP).
  - Cây thư mục mã nguồn thực tế (`app/src/main/java/com/example/flashcardapp/`).

### Slide 12 — Luồng dữ liệu (UDF), Quản lý trạng thái & Manual DI
- **Thông điệp chính:** Dữ liệu chảy một chiều từ Room/DataStore lên UI, sự kiện đi xuống ViewModel; phụ thuộc được tiêm thủ công không dùng framework DI.
- **Nội dung:**
  - Sơ đồ Unidirectional Data Flow (UDF): User Event → ViewModel (`viewModelScope.launch`) → Repository → Room/DataStore → `Flow` → `StateFlow<UiState>` → `collectAsStateWithLifecycle()` → Compose UI.
  - Cơ chế Manual DI: `FlashcardApplication` khởi tạo `lazy AppContainer(database, profileDataStore)` → `AppViewModelFactory` tạo cả 5 ViewModel với `createSavedStateHandle()`.

### Slide 13 — Cấu trúc điều hướng (Navigation Compose)
- **Thông điệp chính:** Một `FlashcardNavHost` duy nhất quản lý toàn bộ 8 route đích có tham số định kiểu và kiểm soát chặt quyền sở hữu hồ sơ.
- **Nội dung:**
  - Sơ đồ điều hướng giữa các route thực tế trong `FlashcardNavHost.kt`:
    - `profiles`
    - `set_list/{profileId}`
    - `set_detail/{profileId}/{setId}`
    - `create_set/{profileId}`, `edit_set/{profileId}/{setId}`, `create_card/{profileId}/{cardSetId}`, `edit_card/{profileId}/{cardSetId}/{cardId}`
    - `graded_study/{profileId}/{setId}/{mode}` (chuyển sang `ReviewSummaryScreen` khi state là `Finished`)
  - Bảo vệ back stack: `LaunchedEffect` tự đồng bộ khi đổi/xóa hồ sơ (`popUpTo(graph.id) { inclusive = true }`), xử lý route ngoại lai/hết hạn quay về an toàn.

### Slide 14 — Cơ sở dữ liệu Room (ERD & Schema v1)
- **Thông điệp chính:** Thiết kế 4 bảng chuẩn hóa có toàn vẹn tham chiếu `ON DELETE CASCADE`, chỉ mục tối ưu truy vấn và chống trùng lặp chấm điểm.
- **Nội dung:**
  - Sơ đồ ERD 4 bảng thực tế (`FlashcardDatabase` v1, `1.json`):
    - `profiles` (`id`, `displayName`, `createdAt`)
    - `study_sets` (`id`, `ownerId` FK→profiles, `name`, `description?`)
    - `flashcards` (`id`, `setId` FK→study_sets, `front`, `back`, `createdAt`, `stage`, `dueDay?`)
    - `review_logs` (`PK(sessionId, cardId)`, `cardId` FK→flashcards, `grade`, `reviewedAt`)
  - 4 secondary indexes (`ownerId`, `(setId, createdAt, id)`, `(setId, dueDay, id)`, `cardId`) & khóa chính tổ hợp `(sessionId, cardId)` chống ghi đúp.

---

## Phần IV. Vận dụng kiến thức khóa học Android Development With Compose (Slides 15–19)

### Slide 15 — Vận dụng (1): Jetpack Compose, Material 3 & State Hoisting
- **Kiến thức khóa học:** Giao diện khai báo, Composable stateless, State Hoisting, `rememberSaveable`, Material 3 Theming & `@Preview`.
- **Áp dụng trong FlashcardApp:** Tất cả 6 màn hình tách stateless content khỏi ViewModel; UI-only state (dialog xác nhận, bản nháp đang gõ) dùng `rememberSaveable`; thiết kế Dark Theme đạt tương phản ≥ 4.5:1.
- **File & Code thực tế:** `ui/study/GradedStudyScreen.kt` (`GradedStudyScreen` nhận `uiState` + callbacks `onFlip`, `onGrade`, `onRetry`, `onExit`; dùng `rememberSaveable` cho `showExitConfirmation`; `BoxWithConstraints` điều chỉnh bố cục dọc/ngang).
- **Lợi ích:** Tái sử dụng cao, xem trước được mọi trạng thái qua `@Preview`, bảo toàn UI state khi xoay màn hình.

### Slide 16 — Vận dụng (2): ViewModel, Sealed UI State & UDF
- **Kiến thức khóa học:** `ViewModel`, `StateFlow`, Sealed Interface mô hình hóa trạng thái loại trừ lẫn nhau, Unidirectional Data Flow (Mars Photos / Unscramble).
- **Áp dụng trong FlashcardApp:** Mỗi màn hình có `sealed interface UiState` (`Loading`, `Error`, `Ready`, ...) đặt cạnh screen; ViewModel chỉ phơi bày `StateFlow` bất biến (`asStateFlow()`).
- **File & Code thực tế:** `ui/study/GradedStudyScreen.kt` (`GradedStudyUiState`) và `ui/study/GradedStudyViewModel.kt` (`flip()`, `uiState`).
- **Lợi ích:** Loại bỏ trạng thái mâu thuẫn (không thể vừa Loading vừa Error), sống sót qua thay đổi cấu hình, luồng dữ liệu dễ truy vết.

### Slide 17 — Vận dụng (3): Navigation Compose (Cupcake) & Manual DI (Mars Photos)
- **Kiến thức khóa học:** Single `NavHost` + callback điều hướng (Cupcake App); `AppContainer` + `ViewModelProvider.Factory` + `createSavedStateHandle()` (Mars Photos & Inventory).
- **Áp dụng trong FlashcardApp:** `FlashcardNavHost.kt` điều phối 8 route và đồng bộ hồ sơ đang chọn; `AppContainer.kt` & `AppViewModelFactory.kt` khởi tạo 3 Repository và 5 ViewModel không cần thư viện DI bên ngoài.
- **File & Code thực tế:** `AppContainer.kt`, `AppViewModelFactory.kt`, và khối `LaunchedEffect` trong `FlashcardNavHost.kt`.
- **Lợi ích:** Các màn hình không phụ thuộc trực tiếp `NavController`, dễ tiêm fake/in-memory repository trong Compose UI Test.

### Slide 18 — Vận dụng (4): Room (Inventory), DataStore (Dessert Release) & Coroutines/Flow
- **Kiến thức khóa học:** Room Entity/DAO/Transaction (Inventory App), Preferences DataStore (Dessert Release), Kotlin Coroutines & Flow (`combine`, `stateIn`, `collectAsStateWithLifecycle`).
- **Áp dụng trong FlashcardApp:**
  - `ReviewDao.kt`: `@Transaction suspend fun submitGrade(...)` ghi `ReviewLog` và cập nhật `stage`/`dueDay` nguyên tử.
  - `ProfileRepository.kt`: `combine(dataStore.data, profileDao.observeProfiles())` xác thực ID hồ sơ đã lưu với Room.
  - `SetListViewModel.kt`: `SharingStarted.WhileSubscribed(0)` + `collectAsStateWithLifecycle(RESUMED)` tự tính lại ngày cục bộ khi quay lại app.
- **Lợi ích:** Đảm bảo toàn vẹn dữ liệu ngay cả khi lỗi ghi/tranh chấp, giao diện phản ứng tức thì với thay đổi DB và tiết kiệm tài nguyên.

### Slide 19 — Vận dụng (5): Kiểm thử ứng dụng Android
- **Kiến thức khóa học:** Unit Test trên JVM (JUnit 4, `kotlinx-coroutines-test`), Room Database Test, Compose UI & Navigation Test.
- **Áp dụng trong FlashcardApp:** 59 bài test chia 3 tầng: 24 JVM tests (Rules, Validation, ViewModel với Fake DAO/DataStore) + 23 Room/DataStore/Container tests + 12 Compose Navigation/UI tests (`StateRestorationTester`, SQLite trigger mô phỏng lỗi rollback).
- **File & Code thực tế:** `app/src/test/.../domain/ReviewRulesTest.kt` và `app/src/androidTest/.../data/GradeCommitTest.kt` (kiểm thử rollback nguyên tử & tranh chấp song song `async`).
- **Lợi ích:** Phát hiện sớm sai lệch logic lịch ôn, rò rỉ dữ liệu liên hồ sơ và lỗi vòng đời UI.

---

## Phần V. Kết quả và tổng kết (Slides 20–21)

### Slide 20 — Kết quả đạt được & Minh chứng kiểm thử
- **Thông điệp chính:** Hoàn thành 100% phạm vi MVP v3.0 với minh chứng kiểm thử tự động và kiểm tra thực tế trên thiết bị.
- **Nội dung:**
  - Tiến độ: **39/39 task** hoàn thành qua 6 giai đoạn (Setup → Data/Room → Profile → Library/Editor → Study/Summary → Final Verification).
  - Kiểm thử tự động (T038): **24/24 JVM unit tests** + **35/35 instrumentation tests** trên WayDroid Android 13 (API 33), **0 skipped, 0 failed**.
  - Kiểm tra thực tế offline (T039): Hoạt động hoàn toàn trong Airplane mode, dữ liệu bền vững sau cold restart, giữ bản nháp & trạng thái thẻ khi xoay ngang/dọc ở font scale 100% & 130%, touch target ≥ 58×48 dp, độ tương phản đo thực tế **5.60:1 – 17.34:1**.
  - Ảnh thực tế `08_set_detail_after_study.png` chứng minh các ngày `Next review` đã lưu sau phiên học.

### Slide 21 — Hạn chế, Hướng phát triển & Kết thúc (Q&A)
- **Thông điệp chính:** Đánh giá trung thực phạm vi hiện tại và định hướng nâng cấp có lộ trình rõ ràng.
- **Nội dung:**
  - Hạn chế hiện tại: Chỉ hỗ trợ thẻ văn bản (chưa có hình ảnh/âm thanh), chưa nhóm bộ thẻ theo thư mục, thuật toán bậc thang cố định (chưa cá nhân hóa độ dễ từng thẻ như SM-2/FSRS), thuần cục bộ chưa có đồng bộ đám mây hay thông báo nhắc học.
  - Hướng phát triển tương lai: Đính kèm ảnh cục bộ (`FR-06`), thống kê tiến độ/độ phủ ôn tập (`FR-13`), đồng hồ đếm ngược nhớ lại (`FR-14`), tùy biến giao diện (`FR-15`), nhập/xuất CSV & thuật toán thích ứng.
  - Kết thúc & mời Q&A từ giảng viên và các bạn sinh viên.
