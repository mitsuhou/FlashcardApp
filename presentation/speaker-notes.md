# Ghi chú thuyết trình (Speaker Notes) — FlashcardApp

Tài liệu này chứa lời dẫn thuyết trình chi tiết cho từng slide (21 slide, dự kiến trình bày trong 15–20 phút). Nội dung tương ứng cũng được nhúng trực tiếp vào phần **Speaker Notes** của file `FlashcardApp_Presentation.pptx`.

---

## Slide 1 — Trang bìa: FlashcardApp – Ứng dụng học tập bằng thẻ ghi nhớ

- **Nội dung trình bày:**
  "Em xin chào thầy/cô và các bạn. Hôm nay em xin trình bày đồ án môn học Lập trình di động: **FlashcardApp** — ứng dụng học tập bằng thẻ ghi nhớ hoạt động hoàn toàn offline trên Android, áp dụng phương pháp lặp lại ngắt quãng (Spaced Repetition) và được xây dựng bằng Kotlin cùng Jetpack Compose."
- **Giải thích hình ảnh:**
  "Bên phải slide là giao diện thực tế màn hình học thẻ của FlashcardApp chạy trên thiết bị Android 13, sử dụng bảng màu Dark Theme thiết kế theo chuẩn Material 3."
- **Ý cần nhấn mạnh:**
  Dự án được xây dựng bám sát và vận dụng thực tế các kiến thức từ khóa học *Android Basics with Compose* của Google, hoàn thiện đầy đủ phạm vi MVP v3.0.
- **Chuyển tiếp:**
  "Trước khi đi vào giao diện và mã nguồn, em xin chia sẻ ngắn gọn bối cảnh và lý do vì sao em lựa chọn xây dựng ứng dụng này."

---

## Slide 2 — Bối cảnh, vấn đề và lý do phát triển

- **Nội dung trình bày:**
  "Trong quá trình tự học ngoại ngữ hay các khái niệm chuyên ngành CNTT, đa số sinh viên gặp phải hiệu ứng quên lãng (Forgetting Curve): học hôm nay nhưng vài ngày sau quên gần hết nếu không ôn lại đúng thời điểm. Tuy nhiên, nhiều ứng dụng flashcard hiện nay lại yêu cầu tạo tài khoản, kết nối mạng liên tục, kèm quảng cáo hoặc giao diện quá phức tạp; đồng thời khó dùng chung một thiết bị mà vẫn tách biệt thư viện học của từng người."
- **Ý cần nhấn mạnh:**
  FlashcardApp giải quyết trực tiếp bài toán đó bằng định hướng **Offline-first** (không cần Internet, không xin quyền mạng), hỗ trợ **đa hồ sơ cục bộ (Local Profiles)**, và là cơ hội thực hành trọn vẹn kiến trúc Android hiện đại từ khóa học *Android Basics with Compose*.
- **Chuyển tiếp:**
  "Từ những vấn đề thực tế này, em xác định rõ mục tiêu, đối tượng sử dụng và phạm vi của phiên bản MVP hiện tại."

---

## Slide 3 — Mục tiêu, đối tượng sử dụng và ý tưởng chính

- **Nội dung trình bày:**
  "Ứng dụng hướng tới học sinh, sinh viên và người tự học muốn ôn luyện nhanh mọi lúc mọi nơi trên thiết bị Android từ API 24 trở lên. Ý tưởng cốt lõi gồm 3 trụ cột: thẻ ghi nhớ văn bản 2 mặt giúp chủ động gợi nhớ (Active Recall), lịch ôn tập bậc thang cố định từ 1 đến 60 ngày, và cơ chế đa hồ sơ cục bộ cô lập hoàn toàn dữ liệu."
- **Giải thích thông số:**
  "Về phạm vi hoàn thiện thực tế ở bản MVP v3.0, ứng dụng gồm 6 loại màn hình, 4 bảng Room, gói gọn trong 1 module `:app` và đã hoàn thành kiểm chứng 39/39 task qua 6 giai đoạn phát triển."
- **Chuyển tiếp:**
  "Cụ thể, những chức năng nào đã thực sự được triển khai trong mã nguồn? Em xin tổng hợp nhanh ở slide tiếp theo."

---

## Slide 4 — Tổng quan các chức năng đã triển khai

- **Nội dung trình bày:**
  "Trên slide là 6 nhóm chức năng đã được cài đặt hoàn chỉnh trong mã nguồn hiện tại:
  Thứ nhất là **Quản lý hồ sơ người học cục bộ** — tạo, đổi tên, chọn, xóa và cô lập dữ liệu tuyệt đối theo `profileId`.
  Thứ hai là **Quản lý bộ thẻ (Study Sets)** kèm thống kê tổng số thẻ và số thẻ sẵn sàng học trong ngày.
  Thứ ba là **Quản lý thẻ 2 mặt (Flashcards)** qua trình soạn thảo dùng chung; đặc biệt khi chỉnh sửa nội dung chữ, lịch ôn và lịch sử của thẻ vẫn được giữ nguyên.
  Thứ tư và thứ năm là hai chế độ học: **Start study** (chấm điểm và cập nhật lịch Spaced Repetition) và **Start review** (ôn toàn bộ bộ thẻ kể cả thẻ chưa đến hạn mà không làm thay đổi lịch trong cơ sở dữ liệu).
  Cuối cùng là **Tổng kết phiên học (Review Summary)** và cơ chế tự động làm mới số lượng thẻ đến hạn khi sang ngày cục bộ mới."
- **Ý cần nhấn mạnh:**
  Tất cả 6 nhóm chức năng đều chạy 100% offline và đã có kiểm thử tự động đi kèm.
- **Chuyển tiếp:**
  "Để thầy/cô và các bạn dễ hình dung trải nghiệm thực tế, em xin chuyển sang Phần II để trình bày luồng sử dụng và ảnh chụp màn hình thật của ứng dụng."

---

## Slide 5 — Trải nghiệm người dùng & Luồng sử dụng tổng thể

- **Nội dung trình bày:**
  "FlashcardApp được thiết kế theo một trục điều hướng duy nhất, dễ hiểu và không có tab thừa. Khi khởi chạy, ứng dụng kiểm tra ID hồ sơ đã lưu trong Preferences DataStore đối chiếu với Room: nếu hợp lệ sẽ mở thẳng danh sách bộ thẻ (`SetListScreen`); nếu chưa có hồ sơ nào hoặc hồ sơ trước đó bị xóa, ứng dụng mở màn hình `ProfileScreen` yêu cầu người dùng tạo hoặc chọn hồ sơ tường minh."
- **Giải thích sơ đồ:**
  "Từ `SetListScreen`, người học mở chi tiết bộ thẻ (`SetDetailScreen`), có thể chuyển sang trình soạn thảo dùng chung (`EditorScreen`) để tạo/sửa bộ thẻ hoặc thẻ, hoặc bắt đầu học (`GradedStudyScreen`) theo chế độ *Start study* hay *Start review*. Khi hoàn thành hoặc xác nhận thoát sớm, ứng dụng hiển thị `ReviewSummaryScreen` và nút `Done` luôn đưa người học quay đúng về `SetDetailScreen` ban đầu."
- **Chuyển tiếp:**
  "Sau đây là giao diện thực tế của từng bước trong luồng này."

---

## Slide 6 — Quản lý hồ sơ & Danh sách bộ thẻ

- **Nội dung trình bày:**
  "Bên trái là màn hình `ProfileScreen` với hai hồ sơ mẫu là *Minh Anh* (đang gắn nhãn `Active profile`) và *Quốc Bảo*. Người dùng có thể tạo hồ sơ mới, chọn chuyển đổi, đổi tên trực tiếp trên giao diện hoặc xóa hồ sơ kèm hộp thoại xác nhận nêu rõ việc xóa sẽ kéo theo bộ thẻ, thẻ và lịch sử ôn tập của hồ sơ đó."
- **Giải thích ảnh chụp màn hình:**
  "Bên phải là `SetListScreen` của *Minh Anh*. Góc trên bên phải luôn hiển thị hồ sơ đang hoạt động để người dùng biết chắc mình đang ở thư viện nào và có thể bấm vào để chuyển hồ sơ. Khi chuyển sang *Quốc Bảo*, toàn bộ back stack cũ bị xóa sạch và không thể thấy các bộ thẻ của *Minh Anh*. Mỗi dòng bộ thẻ hiển thị ngay tổng số thẻ và số thẻ `ready to study` hôm nay."
- **Chuyển tiếp:**
  "Khi nhấn vào bộ thẻ *Android Basics with Compose*, chúng ta sẽ vào màn hình chi tiết bộ thẻ và trình soạn thảo."

---

## Slide 7 — Chi tiết bộ thẻ & Trình soạn thảo dùng chung

- **Nội dung trình bày:**
  "Ở ảnh bên trái là `SetDetailScreen` của bộ *Android Basics with Compose*. Màn hình hiển thị mô tả, thống kê *5 cards, 4 ready to study*, và 3 hành động rõ ràng: `Start study`, `Start review` và `Add card`. Góc phải có menu `Set actions` để sửa hoặc xóa bộ thẻ. Đặc biệt, trên từng thẻ đã từng ôn, ngày ôn tiếp theo như `Next review: Dec 14, 2026` được hiển thị trực tiếp."
- **Giải thích ảnh bên phải:**
  "Khi nhấn `Edit` trên thẻ hoặc tạo mới bộ thẻ/thẻ, ứng dụng mở cùng một màn hình `EditorScreen` phục vụ cả 4 chế độ. Các ô nhập kiểm tra hợp lệ theo `LibraryValidation.kt` (tên bộ 1–80 ký tự, mô tả tối đa 500 ký tự, mỗi mặt thẻ 1–2.000 ký tự). Nút `Save` chỉ bật khi dữ liệu hợp lệ; bản nháp được bảo toàn khi xoay màn hình hoặc khi xảy ra lỗi ghi."
- **Chuyển tiếp:**
  "Bây giờ hãy xem luồng cốt lõi nhất của ứng dụng: màn hình học thẻ và tổng kết phiên học."

---

## Slide 8 — Học thẻ ghi nhớ & Tổng kết phiên học

- **Nội dung trình bày:**
  "Ở đây em minh họa 3 bước liên tiếp trong một phiên *Start study*.
  Ảnh 1 là mặt trước (`Front`): hiển thị câu hỏi cùng nhãn `Tap to flip`, vị trí `Card 1 of 4` và `Rated 0`. Lưu ý hai nút `✕ Forgot` và `✓ Remembered` đang ở trạng thái khóa để buộc người học tự suy nghĩ trước khi lật đáp án.
  Ảnh 2 là mặt sau (`Back`): sau khi chạm lật thẻ, hai nút đánh giá được kích hoạt với màu ngữ nghĩa rõ ràng (cam cho *Forgot*, xanh ngọc cho *Remembered*). Trong lúc lưu xuống Room, ứng dụng tạm khóa thao tác lật thẻ, chấm điểm và nút Back để tránh ghi trùng lặp.
  Ảnh 3 là `ReviewSummaryScreen` sau khi hoàn tất 4 thẻ: 3 nhớ, 1 quên, tỷ lệ ghi nhớ 75%. Nếu thoát sớm khi chưa chấm thẻ nào, dòng `Recall` sẽ tự động được ẩn."
- **Chuyển tiếp:**
  "Vậy đằng sau hai nút *Remembered* và *Forgot*, ứng dụng tính toán ngày ôn tiếp theo như thế nào? Em xin phân tích thuật toán Spaced Repetition ở slide kế tiếp."

---

## Slide 9 — Thuật toán Spaced Repetition đã triển khai

- **Nội dung trình bày:**
  "Toàn bộ quy tắc lập lịch được viết thành các hàm thuần Kotlin trong `domain/ReviewRules.kt` để tách khỏi Android framework và kiểm thử dễ dàng. Ứng dụng sử dụng bậc thang khoảng cách cố định 6 mức: **1, 3, 7, 14, 30 và 60 ngày**."
- **Giải thích bảng và sơ đồ:**
  "Một thẻ mới bắt đầu ở `stage = 0` và `dueDay = null`, nghĩa là sẵn sàng học ngay. Mỗi lần người học chọn **Remembered**, thẻ tăng thêm 1 bậc và cộng số ngày tương ứng vào ngày ôn thực tế (`reviewDate`); đạt bậc 6 sẽ giữ trần chu kỳ 60 ngày. Ngược lại, nếu chọn **Forgot** ở bất kỳ bậc nào, thẻ quay về `stage = 0` và được hẹn ôn lại vào ngày mai (`reviewDate + 1`)."
- **Ý cần nhấn mạnh:**
  Hai điểm kỹ thuật quan trọng:
  1. **Thứ tự hàng đợi (`ReviewDao.getEligibleCardIds`):** Ưu tiên thẻ quá hạn và đến hạn trước (sắp theo `dueDay, id`), sau đó mới tới thẻ mới (sắp theo `createdAt, id`).
  2. **Xử lý thẻ quá hạn:** Ngày ôn tiếp theo luôn tính từ ngày thực tế ôn, không tính từ hạn cũ. Ví dụ thẻ bậc 1 hạn 22/11 nhưng đến 24/11 mới ôn và chọn *Remembered* sẽ lên bậc 2 và hẹn vào **27/11** (`24/11 + 3 ngày`).
- **Chuyển tiếp:**
  "Đó là toàn bộ chức năng và nghiệp vụ của FlashcardApp. Tiếp theo em xin chuyển sang Phần III để trình bày về công nghệ và kiến trúc hệ thống."

---

## Slide 10 — Công nghệ, Công cụ & Thư viện chính

- **Nội dung trình bày:**
  "Toàn bộ cấu hình phiên bản được quản lý tập trung qua Gradle Version Catalog (`gradle/libs.versions.toml`). Dự án sử dụng Kotlin `2.2.10`, AGP `9.3.3`, Gradle `9.5.0`, hỗ trợ từ Android 7.0 (`minSdk 24`) đến `compileSdk/targetSdk 37` và đóng gói gọn trong một module `:app`."
- **Giải thích danh sách thư viện:**
  "Về thư viện: Jetpack Compose BOM `2026.02.01` cùng Material 3 cho giao diện khai báo; Navigation Compose `2.10.2` cho điều hướng; Lifecycle Compose `2.11.0` cho ViewModel và `collectAsStateWithLifecycle`; Room `2.8.5` kết hợp KSP `2.3.14` để lưu trữ quan hệ cục bộ; Preferences DataStore `1.3.0` để nhớ ID hồ sơ đang chọn; Kotlin Coroutines `1.10.2` cho tác vụ bất đồng bộ; và **Core Library Desugaring `2.1.5`** giúp sử dụng `java.time.LocalDate` an toàn trên API 24."
- **Ý cần nhấn mạnh:**
  Ứng dụng không thêm thư viện mạng hay bên thứ ba không cần thiết, và manifest không xin quyền Internet.
- **Chuyển tiếp:**
  "Với các thư viện trên, mã nguồn FlashcardApp được tổ chức theo kiến trúc như thế nào?"

---

## Slide 11 — Kiến trúc tổng thể & Tổ chức mã nguồn

- **Nội dung trình bày:**
  "FlashcardApp áp dụng kiến trúc **MVVM kết hợp Repository Pattern và Manual Dependency Injection** đúng theo chuẩn hướng dẫn của khóa học *Android Basics with Compose*. Em chủ đích không gán nhãn hay tách thừa theo kiểu Clean Architecture nhiều module với UseCase/Mapper vì với quy mô ứng dụng học tập offline này, cấu trúc 2 tầng chính cộng các quy tắc thuần Kotlin là gọn gàng và dễ bảo trì nhất."
- **Giải thích sơ đồ kiến trúc:**
  - **UI Layer (`ui/`)**: Gồm 6 màn hình Jetpack Compose stateless, 5 ViewModel (`ProfileViewModel`, `SetListViewModel`, `SetDetailViewModel`, `EditorViewModel`, `GradedStudyViewModel`), `FlashcardNavHost` và Material 3 Theme.
  - **Data Layer (`data/` & `data/local/`)**: Gồm 3 Repository (`ProfileRepository`, `LibraryRepository`, `ReviewRepository`), 3 DAO (`ProfileDao`, `LibraryDao`, `ReviewDao`), 4 Room Entity, `FlashcardDatabase` và Preferences DataStore.
  - **Domain Rules (`domain/`)**: Chỉ chứa các hàm thuần túy không phụ thuộc Android (`ReviewRules.kt`, `LibraryValidation.kt`).
- **Chuyển tiếp:**
  "Để thấy rõ các thành phần này tương tác ra sao khi chạy, em xin trình bày luồng dữ liệu một chiều (UDF) và cơ chế Manual DI."

---

## Slide 12 — Luồng dữ liệu (UDF), Quản lý trạng thái & Manual DI

- **Nội dung trình bày:**
  "Nhìn vào sơ đồ phía trên, FlashcardApp tuân thủ chặt chẽ **Unidirectional Data Flow**: khi người dùng tương tác (nhấn nút, lật thẻ, chấm điểm), màn hình Compose gọi event callback lên ViewModel. ViewModel khởi chạy coroutine trong `viewModelScope`, gọi xuống Repository để ghi vào Room hoặc DataStore. Khi cơ sở dữ liệu thay đổi, `Flow` tự động phát giá trị mới qua `StateFlow<UiState>`, màn hình lắng nghe bằng `collectAsStateWithLifecycle()` và tự động recompose."
- **Giải thích cơ chế Manual DI (phần dưới):**
  "Thay vì dùng Hilt/Dagger, dự án dùng Manual DI theo mẫu Mars Photos và Inventory: `FlashcardApplication` khởi tạo `lazy AppContainer`, tiêm trực tiếp các DAO từ `FlashcardDatabase` và `profileDataStore` vào 3 Repository. Sau đó `AppViewModelFactory` dùng DSL `viewModelFactory` kèm `createSavedStateHandle()` để khởi tạo cả 5 ViewModel."
- **Chuyển tiếp:**
  "Tiếp theo, em xin trình bày cấu trúc điều hướng giữa các màn hình trong `FlashcardNavHost.kt`."

---

## Slide 13 — Cấu trúc điều hướng (Navigation Compose)

- **Nội dung trình bày:**
  "Toàn bộ điều hướng của ứng dụng nằm tập trung trong một `NavHost` duy nhất là `FlashcardNavHost.kt`, gồm 8 route đích có tham số định kiểu rõ ràng (`NavType.LongType` cho các ID và `NavType.StringType` cho `mode`). Riêng màn hình `ReviewSummaryScreen` được render trực tiếp trong `GradedStudyDestination` khi trạng thái chuyển sang `GradedStudyUiState.Finished`, giúp chia sẻ dữ liệu tổng kết an toàn mà không cần truyền thêm tham số phức tạp qua URL."
- **Ý cần nhấn mạnh:**
  Điểm đáng chú ý là khối `LaunchedEffect(currentEntry, activeProfileId, loading)`: bất cứ khi nào người dùng đổi hoặc xóa hồ sơ đang hoạt động, `FlashcardNavHost` lập tức điều hướng lại và dùng `popUpTo(navController.graph.id) { inclusive = true }` để xóa sạch back stack của hồ sơ cũ, đảm bảo cô lập dữ liệu tuyệt đối.
- **Chuyển tiếp:**
  "Ở tầng dữ liệu phía dưới, Room Database được thiết kế với 4 bảng và các ràng buộc toàn vẹn như thế nào?"

---

## Slide 14 — Cấu trúc cơ sở dữ liệu Room (ERD & Schema v1)

- **Nội dung trình bày:**
  "Cơ sở dữ liệu `FlashcardDatabase` phiên bản 1 gồm 4 bảng liên kết phân cấp chặt chẽ: `profiles` → `study_sets` → `flashcards` → `review_logs`. Cả 3 khóa ngoại đều cài đặt `ForeignKey.CASCADE`, nên khi xóa một hồ sơ, bộ thẻ hay thẻ đơn lẻ, mọi dữ liệu con và lịch sử ôn tập liên quan đều tự động dọn sạch, không để lại bản ghi mồ côi."
- **Giải thích chi tiết kỹ thuật trên ERD:**
  - Bảng `flashcards` lưu `dueDay: Long?` dưới dạng epoch day (ngày dương lịch cục bộ, `null` nghĩa là thẻ mới) và `stage: Int` mặc định 0, kèm 2 chỉ mục tổ hợp `(setId, createdAt, id)` và `(setId, dueDay, id)` để tối ưu truy vấn hàng đợi.
  - Bảng `review_logs` dùng khóa chính tổ hợp `(sessionId, cardId)` để ngay ở mức SQLite đã ngăn chặn việc chấm điểm trùng lặp cho cùng một thẻ trong cùng một phiên học.
  - Dự án bật `exportSchema = true`, xuất file JSON schema `1.json` giúp kiểm soát cấu trúc và sẵn sàng cho migration sau này.
- **Chuyển tiếp:**
  "Vừa rồi là bức tranh kiến trúc tổng thể. Sau đây em xin đi vào Phần IV — phần trọng tâm nhất của bài trình bày: cách em vận dụng trực tiếp các kiến thức từ khóa học *Android Development With Compose* vào mã nguồn thực tế của FlashcardApp."

---

## Slide 15 — Vận dụng (1): Jetpack Compose, Material 3 & State Hoisting

- **Nội dung trình bày:**
  "Kiến thức nền tảng đầu tiên từ Unit 1 đến Unit 3 của khóa học là xây dựng giao diện khai báo bằng Jetpack Compose, Material 3 Theme và kỹ thuật **State Hoisting**."
- **Giải thích đoạn mã (`ui/study/GradedStudyScreen.kt`):**
  "Trong FlashcardApp, tất cả 6 màn hình đều được viết dạng stateless: nhận `uiState` và các callback như `onFlip`, `onGrade`, `onRetry`, `onExit` từ ngoài vào. Trạng thái chỉ phục vụ UI như `showExitConfirmation` được giữ cục bộ bằng `rememberSaveable` giống mẫu `ItemDetailsScreen` của Inventory App để không mất khi xoay màn hình. Màn hình còn dùng `BoxWithConstraints` để tự thích ứng bố cục dọc/ngang và `key(uiState.position, uiState.face)` để reset thanh cuộn khi đổi thẻ."
- **Ý cần nhấn mạnh:**
  Nhờ tách stateless + bọc trong `FlashcardAppTheme`, mọi trạng thái (Loading, Error, Empty, Portrait, Landscape 130% font scale) đều có `@Preview` kiểm tra trực quan ngay trong Android Studio.
- **Chuyển tiếp:**
  "Để cấp dữ liệu sạch cho các composable stateless này, em áp dụng mô hình ViewModel và Sealed UI State ở slide tiếp theo."

---

## Slide 16 — Vận dụng (2): ViewModel, Sealed UI State & UDF

- **Nội dung trình bày:**
  "Từ Unit 4 và dự án mẫu Unscramble / Mars Photos, em vận dụng `ViewModel`, `StateFlow` và **Sealed Interface** để mô hình hóa các trạng thái loại trừ lẫn nhau của màn hình."
- **Giải thích đoạn mã (`GradedStudyScreen.kt` & `GradedStudyViewModel.kt`):**
  "Như thầy/cô thấy trên slide, `GradedStudyUiState` định nghĩa 6 trạng thái rạch ròi: `Loading`, `Error`, `Empty`, `Closed`, `Finished(counts)` và `Ready(...)`. Trong `GradedStudyViewModel`, trạng thái được giữ qua `MutableStateFlow` riêng tư và chỉ phơi bày `StateFlow` chỉ đọc. Khi người dùng chạm lật thẻ, hàm `flip()` kiểm tra điều kiện an toàn (bỏ qua nếu đang `Saving`) rồi tạo bản sao immutable mới qua `state.copy(...)`, đặt `answerRevealed = true`."
- **Lợi ích:**
  "Nhờ đó ứng dụng không bao giờ rơi vào trạng thái mâu thuẫn (như vừa hiển thị loading vừa cho chấm điểm), đồng thời giữ nguyên thẻ đang lật khi người dùng xoay ngang thiết bị."
- **Chuyển tiếp:**
  "Tiếp theo là cách kết nối các màn hình và tiêm phụ thuộc theo mẫu hai dự án nổi tiếng của khóa học: Cupcake và Mars Photos."

---

## Slide 17 — Vận dụng (3): Navigation Compose (Cupcake) & Manual DI (Mars Photos)

- **Nội dung trình bày:**
  "Từ **Cupcake App**, em học cách đặt một `NavHost` trung tâm và truyền các lambda callback điều hướng xuống màn hình con để màn hình không phụ thuộc `NavController`. Từ **Mars Photos** và **Inventory**, em áp dụng Manual DI bằng `AppContainer` và `AppViewModelFactory`."
- **Giải thích hai đoạn mã thực tế:**
  "Đoạn mã trái cho thấy `AppContainer.kt` tiêm trực tiếp DAO và DataStore vào 3 Repository, còn `AppViewModelFactory.kt` sử dụng `createSavedStateHandle()` để tự động lấy `profileId`, `setId`, `cardId`, `mode` từ route arguments vào ViewModel.
  Đoạn mã phải từ `FlashcardNavHost.kt` minh họa bước phát triển cao hơn bài mẫu: dùng `LaunchedEffect` theo dõi `activeProfileId`; nếu phát hiện back stack hiện tại không khớp hồ sơ đang chọn, `NavHost` tự động điều hướng lại kèm `popUpTo(navController.graph.id) { inclusive = true }`."
- **Lợi ích:**
  "Kiến trúc vừa đơn giản không cần thư viện DI phức tạp, vừa cực kỳ dễ thay bằng database in-memory trong các bài Compose Navigation Test."
- **Chuyển tiếp:**
  "Bây giờ hãy xuống tầng lưu trữ để xem cách em kết hợp kiến thức của Inventory App và Dessert Release cùng Coroutines & Flow."

---

## Slide 18 — Vận dụng (4): Room (Inventory), DataStore (Dessert Release) & Coroutines/Flow

- **Nội dung trình bày:**
  "Từ Unit 5 và Unit 6 của khóa học, em kết hợp **Room Database** (Inventory App), **Preferences DataStore** (Dessert Release) và **Kotlin Coroutines / Flow**."
- **Giải thích hai đoạn mã thực tế:**
  "Ở đoạn mã trái (`ReviewDao.kt`), hàm `submitGrade()` được gắn `@Transaction` để kiểm tra quyền sở hữu thẻ, chống chấm đúp bằng `hasGrade()`, tính lịch mới bằng `nextReviewSchedule()`, rồi ghi `ReviewLog` và cập nhật `stage`/`dueDay` trong **cùng một giao dịch nguyên tử** — nếu bước cập nhật lịch thất bại, bản ghi log cũng tự động rollback.
  Ở đoạn mã phải (`ProfileRepository.kt` & `SetListViewModel.kt`), `combine()` kết hợp luồng ID từ DataStore với danh sách hồ sơ từ Room để phát hiện ID rác nếu hồ sơ bị xóa; còn `SetListViewModel` dùng `SharingStarted.WhileSubscribed(0)` kết hợp `collectAsStateWithLifecycle(RESUMED)` giúp mỗi khi quay lại app sang ngày cục bộ mới, truy vấn tự lấy `LocalDate.now()` mới mà không cần ghi xuống database."
- **Lợi ích:**
  "Đảm bảo an toàn dữ liệu tuyệt đối, UI tự phản ứng theo thời gian thực và tiết kiệm pin khi ứng dụng ở nền."
- **Chuyển tiếp:**
  "Để chứng minh toàn bộ logic phức tạp này hoạt động chính xác, em đã xây dựng hệ thống kiểm thử tự động ở slide tiếp theo."

---

## Slide 19 — Vận dụng (5): Kiểm thử ứng dụng Android

- **Nội dung trình bày:**
  "Vận dụng kiến thức kiểm thử trong khóa học, em không chỉ test các hàm đơn giản mà tổ chức thành 3 tầng với tổng cộng **59 bài test tự động**:
  - **24 JVM Unit Tests:** kiểm thử thuật toán `ReviewRules`, chuẩn hóa `LibraryValidation`, và 2 ViewModel bằng `StandardTestDispatcher` cùng Fake DAO/DataStore.
  - **23 Room/DataStore/Container Integration Tests:** kiểm thử cô lập 2 hồ sơ, xóa cascade, mở lại file DB, đổi múi giờ, rollback và ghi tranh chấp (`LibraryIntegrityTest`, `ProfileSelectionTest`, `ReviewQueueTest`, `GradeCommitTest`, `AppContainerTest`, `ExampleInstrumentedTest`).
  - **12 Compose Navigation & UI Tests:** kiểm thử luồng màn hình đầy đủ (`ProfileNavigationTest`, `LibraryNavigationTest`, `StudyNavigationTest`) và mô phỏng khôi phục trạng thái bằng `StateRestorationTester`."
- **Giải thích đoạn mã (`GradeCommitTest.kt`):**
  "Đoạn mã trên slide là bài test thực tế trong `GradeCommitTest.kt`: dùng hai coroutine `async` chấm điểm đồng thời `REMEMBERED` và `FORGOT` trên cùng một thẻ trong cùng phiên học, kèm SQLite trigger chặn lần ghi lịch thứ hai — chứng minh giao dịch `@Transaction` + khóa `(sessionId, cardId)` chỉ cho phép cam kết đúng 1 log và 1 lịch duy nhất."
- **Chuyển tiếp:**
  "Vậy tổng kết lại sau quá trình phát triển và kiểm thử, dự án đã đạt được những kết quả cụ thể gì?"

---

## Slide 20 — Kết quả đạt được & Minh chứng kiểm thử

- **Nội dung trình bày:**
  "Tính đến thời điểm hoàn tất giai đoạn 6, FlashcardApp đã đạt đầy đủ các tiêu chí của phạm vi MVP v3.0: hoàn thành **39/39 task** qua 6 phase, biên dịch sạch cả debug APK lẫn release manifest."
- **Giải thích số liệu và hình ảnh:**
  - "Về kiểm thử tự động (checkpoint T038): **24/24 JVM unit tests** và **35/35 instrumentation tests** trên WayDroid Android 13 (API 33) đều đạt 100%, 0 skipped, 0 lỗi."
  - "Về kiểm tra thực tế offline (T039): ứng dụng chạy trơn tru trong chế độ máy bay, giữ nguyên dữ liệu sau cold restart, giữ bản nháp và thẻ đang lật khi xoay ngang/dọc ở cỡ chữ 100% và 130%. Các nút bấm đo thực tế đạt ít nhất **58 × 48 dp** và độ tương phản chữ từ **5.60:1 đến 17.34:1**, đều vượt chuẩn tiếp cận 4.5:1."
  - "Ảnh chụp bên phải là màn hình `SetDetailScreen` ngay sau phiên học vừa rồi: mọi thẻ đều đã tự cập nhật ngày `Next review: Dec 12` hoặc `Dec 14, 2026`, nút `Start study` tự chuyển sang tắt vì còn 0 thẻ đến hạn, trong khi `Start review` vẫn bật để ôn tự do."
- **Chuyển tiếp:**
  "Bên cạnh những kết quả đạt được, em cũng xin nhìn nhận thẳng thắn các hạn chế hiện tại và hướng phát triển tiếp theo ở slide cuối."

---

## Slide 21 — Hạn chế, Hướng phát triển & Kết thúc (Q&A)

- **Nội dung trình bày:**
  "Do định hướng tập trung hoàn thiện chắc chắn lõi MVP trong thời gian đồ án, ứng dụng hiện còn 4 hạn chế:
  1. Chỉ hỗ trợ thẻ văn bản thuần, chưa có hình ảnh hay âm thanh.
  2. Chưa có phân nhóm/thư mục cho số lượng bộ thẻ lớn.
  3. Thuật toán lặp lại ngắt quãng đang dùng bậc thang cố định (1–60 ngày), chưa cá nhân hóa độ khó từng thẻ như SM-2 hay FSRS.
  4. Lưu trữ thuần cục bộ, chưa có sao lưu CSV, đồng bộ đám mây hay thông báo nhắc lịch học."
- **Hướng phát triển:**
  "Từ nền tảng kiến trúc sẵn có, các bước nâng cấp ưu tiên gồm: bổ sung ảnh cục bộ cho thẻ (`FR-06`), thống kê độ phủ và tiến độ học (`FR-13`), đồng hồ đếm ngược gợi nhớ (`FR-14`), tùy biến giao diện (`FR-15`), xuất nhập CSV và nâng cấp thuật toán thích ứng."
- **Lời kết:**
  "Em xin chân thành cảm ơn thầy/cô và các bạn đã lắng nghe phần trình bày về dự án FlashcardApp. Em rất mong nhận được câu hỏi và góp ý từ thầy/cô và các bạn ạ!"
