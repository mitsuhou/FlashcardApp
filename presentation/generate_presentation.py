#!/usr/bin/env python3
"""
Generate FlashcardApp_Presentation.pptx (21 slides, 16:9, Material 3 Dark Theme).

Run:
    /tmp/pptx-venv/bin/python presentation/generate_presentation.py
Or with any Python environment containing python-pptx, Pillow, and Pygments:
    python3 presentation/generate_presentation.py
"""

from pathlib import Path
from PIL import Image
from pygments.lexers import KotlinLexer
from pygments.token import Token
from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.dml import MSO_LINE_DASH_STYLE
from pptx.enum.shapes import MSO_CONNECTOR, MSO_SHAPE
from pptx.enum.text import MSO_ANCHOR, PP_ALIGN
from pptx.oxml.ns import qn
from pptx.oxml.xmlchemy import OxmlElement
from pptx.util import Inches, Pt

# ---------------------------------------------------------------------------
# Paths
# ---------------------------------------------------------------------------
BASE_DIR = Path(__file__).resolve().parent
ASSETS_DIR = BASE_DIR / "assets"
SHOTS_DIR = ASSETS_DIR / "screenshots"
OUTPUT_PPTX = BASE_DIR / "FlashcardApp_Presentation.pptx"

# ---------------------------------------------------------------------------
# FlashcardApp Material 3 Dark Theme Palette (from ui/theme/Color.kt)
# ---------------------------------------------------------------------------
BG_NAVY = RGBColor(0x0D, 0x0D, 0x2F)
BG_HEADER = RGBColor(0x13, 0x16, 0x3D)
SURFACE_DARK = RGBColor(0x19, 0x20, 0x3F)
SURFACE_CARD = RGBColor(0x24, 0x2C, 0x4E)
SURFACE_ELEV = RGBColor(0x30, 0x3A, 0x54)
SURFACE_CODE = RGBColor(0x09, 0x0B, 0x1E)
CODE_BAR = RGBColor(0x16, 0x1B, 0x36)
BORDER = RGBColor(0x34, 0x3E, 0x57)
BORDER_BRIGHT = RGBColor(0x4E, 0x5B, 0x82)

INDIGO = RGBColor(0x45, 0x4B, 0xF5)
LAVENDER = RGBColor(0xA5, 0xAD, 0xFF)
TEXT_PRIMARY = RGBColor(0xF5, 0xF5, 0xFC)
TEXT_SECONDARY = RGBColor(0xC3, 0xC6, 0xD6)
TEXT_MUTED = RGBColor(0x9B, 0xA4, 0xB9)

REMEMBERED = RGBColor(0x20, 0xB8, 0x8A)
REMEMBERED_BG = RGBColor(0x13, 0x36, 0x3A)
FORGOT = RGBColor(0xFF, 0x9A, 0x60)
FORGOT_BG = RGBColor(0x3A, 0x24, 0x29)
CYAN = RGBColor(0x64, 0xD2, 0xFF)
GOLD = RGBColor(0xFF, 0xD1, 0x66)
PURPLE = RGBColor(0xC7, 0x92, 0xEA)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
PHONE_BODY = RGBColor(0x07, 0x08, 0x16)

FONT_SANS = "Noto Sans"
FONT_MONO = "DejaVu Sans Mono"

SLIDE_W = Inches(13.333)
SLIDE_H = Inches(7.5)
TOTAL_SLIDES = 21

KOTLIN_LEXER = KotlinLexer()

# ---------------------------------------------------------------------------
# Speaker Notes (synchronized with presentation/speaker-notes.md)
# ---------------------------------------------------------------------------
SPEAKER_NOTES = {
    1: (
        "Em xin chào thầy/cô và các bạn. Hôm nay em xin trình bày đồ án môn học Lập trình di động: "
        "FlashcardApp — ứng dụng học tập bằng thẻ ghi nhớ hoạt động hoàn toàn offline trên Android, "
        "áp dụng phương pháp lặp lại ngắt quãng (Spaced Repetition) và được xây dựng bằng Kotlin cùng Jetpack Compose.\n\n"
        "• Bên phải là ảnh chụp giao diện thực tế màn hình học thẻ của ứng dụng trên Android 13 với bảng màu Dark Theme Material 3.\n"
        "• Dự án bám sát lộ trình khóa học Android Basics with Compose và hoàn thiện đầy đủ phạm vi MVP v3.0.\n"
        "→ Chuyển tiếp: Trước khi xem chi tiết giao diện và mã nguồn, em xin trình bày bối cảnh và lý do phát triển."
    ),
    2: (
        "Trong quá trình tự học ngoại ngữ hay thuật ngữ CNTT, người học thường gặp hiệu ứng quên lãng (Ebbinghaus) nếu không ôn tập đúng thời điểm. "
        "Tuy nhiên nhiều ứng dụng flashcard hiện nay yêu cầu đăng nhập, Internet liên tục, có quảng cáo, và khó chia sẻ chung một thiết bị giữa nhiều người học.\n\n"
        "• Điểm nhấn: FlashcardApp hướng tới trải nghiệm 100% Offline-first (không xin quyền Internet), hỗ trợ đa hồ sơ cục bộ cô lập dữ liệu, "
        "đồng thời là sản phẩm thực hành trọn vẹn khóa học Android Basics with Compose.\n"
        "→ Chuyển tiếp: Từ vấn đề trên, em xác định rõ mục tiêu, đối tượng và phạm vi phiên bản MVP v3.0."
    ),
    3: (
        "Ứng dụng hướng tới học sinh, sinh viên và người tự học trên thiết bị Android từ API 24 trở lên.\n\n"
        "• Ý tưởng cốt lõi gồm 3 trụ cột: thẻ văn bản 2 mặt giúp chủ động gợi nhớ (Active Recall), lịch ôn tập Spaced Repetition bậc thang 1–60 ngày, "
        "và đa hồ sơ cục bộ cô lập dữ liệu theo từng người học.\n"
        "• Phạm vi thực tế MVP v3.0: 6 loại màn hình, 4 bảng Room, 1 module :app, đã hoàn thành và kiểm chứng 39/39 task qua 6 giai đoạn.\n"
        "→ Chuyển tiếp: Cụ thể những chức năng nào đã được triển khai trong mã nguồn hiện tại?"
    ),
    4: (
        "Trên slide là 6 nhóm chức năng thực sự đã được hoàn thiện trong mã nguồn:\n"
        "1. Quản lý hồ sơ cục bộ: tạo, đổi tên, chọn, xóa và cô lập dữ liệu theo profileId.\n"
        "2. Quản lý bộ thẻ (Study Sets) với thống kê tổng thẻ và thẻ sẵn sàng học trong ngày.\n"
        "3. Quản lý thẻ 2 mặt qua trình soạn thảo dùng chung; sửa chữ giữ nguyên lịch ôn và lịch sử.\n"
        "4. Học có chấm điểm (Start study): lọc thẻ mới/đến hạn, lưu log và lịch nguyên tử.\n"
        "5. Ôn tập tự do (Start review): ôn toàn bộ thẻ trong bộ (kể cả thẻ tương lai), Room chỉ đọc.\n"
        "6. Tổng kết phiên học (Review Summary) và tự làm mới số thẻ đến hạn khi sang ngày cục bộ mới.\n"
        "→ Chuyển tiếp: Em xin chuyển sang Phần II để minh họa luồng sử dụng và ảnh chụp giao diện thực tế."
    ),
    5: (
        "FlashcardApp đi theo một trục điều hướng duy nhất, rõ ràng:\n"
        "• Khi khởi chạy, ứng dụng đọc ID hồ sơ đã lưu trong Preferences DataStore và đối chiếu với Room. "
        "Nếu hợp lệ, mở thẳng SetListScreen; nếu chưa có hồ sơ hoặc hồ sơ vừa bị xóa, mở ProfileScreen yêu cầu chọn tường minh.\n"
        "• Từ SetList → SetDetail → mở EditorScreen dùng chung để tạo/sửa bộ thẻ và thẻ, hoặc vào GradedStudyScreen (Start study / Start review) → ReviewSummaryScreen → Done quay lại đúng SetDetail ban đầu.\n"
        "→ Chuyển tiếp: Sau đây là ảnh chụp màn hình thực tế của từng bước."
    ),
    6: (
        "Bên trái là ProfileScreen thực tế với 2 hồ sơ Minh Anh (Active profile) và Quốc Bảo. "
        "Người dùng có thể tạo mới, chọn chuyển đổi, đổi tên inline hoặc xóa kèm hộp thoại cảnh báo cascade.\n\n"
        "• Bên phải là SetListScreen của Minh Anh: góc trên phải hiển thị hồ sơ đang hoạt động để chuyển nhanh; "
        "khi chuyển hồ sơ, toàn bộ back stack cũ bị xóa sạch để đảm bảo cô lập tuyệt đối.\n"
        "• Mỗi dòng bộ thẻ hiển thị tổng thẻ và số thẻ ready to study trong ngày.\n"
        "→ Chuyển tiếp: Nhấn vào bộ 'Android Basics with Compose' để xem chi tiết bộ thẻ và trình soạn thảo."
    ),
    7: (
        "Ảnh trái là SetDetailScreen hiển thị tên, mô tả, thống kê '5 cards, 4 ready to study', 3 hành động Start study, Start review, Add card, "
        "menu Set actions (Edit/Delete set) và ngày ôn kế tiếp (Next review: Dec 14, 2026) trên các thẻ đã từng ôn.\n\n"
        "• Ảnh phải là EditorScreen — một màn hình duy nhất phục vụ cả 4 chế độ (Create/Edit Set & Create/Edit Card).\n"
        "• Kiểm tra hợp lệ tức thì bằng LibraryValidation.kt (tên bộ 1–80, mô tả ≤ 500, mặt thẻ 1–2.000 ký tự), bảo toàn bản nháp khi xoay màn hình hoặc lỗi lưu.\n"
        "→ Chuyển tiếp: Hãy xem quy trình học thẻ và màn hình tổng kết ngay sau đây."
    ),
    8: (
        "Đây là 3 trạng thái thực tế liên tiếp của một phiên Start study:\n"
        "• Ảnh 1 (Mặt trước): Hiện câu hỏi, nhãn Tap to flip, vị trí Card 1 of 4; hai nút ✕ Forgot và ✓ Remembered đang khóa để buộc người học tự nhớ trước.\n"
        "• Ảnh 2 (Mặt sau): Sau khi chạm lật đáp án, hai nút chấm điểm sáng màu ngữ nghĩa (cam / xanh ngọc). Khi đang lưu Room, khóa thao tác lật, chấm điểm và nút Back; lỗi ghi vẫn giữ nguyên đáp án để Retry.\n"
        "• Ảnh 3 (Tổng kết): Sau 4 thẻ (3 nhớ, 1 quên), ReviewSummaryScreen hiển thị 75% Recall; nếu 0 thẻ đã chấm sẽ tự ẩn dòng Recall. Nút Done quay về đúng SetDetail.\n"
        "→ Chuyển tiếp: Đằng sau hai nút Remembered và Forgot, thuật toán Spaced Repetition tính lịch như thế nào?"
    ),
    9: (
        "Toàn bộ logic lập lịch được viết thuần Kotlin trong domain/ReviewRules.kt để dễ kiểm thử trên JVM.\n\n"
        "• Bậc thang 6 mức cố định: rememberedIntervals = [1, 3, 7, 14, 30, 60] ngày.\n"
        "• Thẻ mới ở stage 0, dueDay = null (sẵn sàng ngay). Nhấn Remembered tăng 1 bậc (trần bậc 6 = +60 ngày); nhấn Forgot ở bất kỳ bậc nào reset về stage 0 và hẹn ngày mai (reviewDate + 1).\n"
        "• Hàng đợi Start study ưu tiên thẻ quá hạn/đến hạn trước (dueDay, id), thẻ mới sau (createdAt, id).\n"
        "• Thẻ quá hạn luôn tính từ ngày ôn thực tế: ví dụ bậc 1 hạn 22/11 nhưng 24/11 mới ôn Remembered → lên bậc 2, hạn mới 27/11 (+3 ngày).\n"
        "→ Chuyển tiếp: Tiếp theo em xin chuyển sang Phần III để trình bày kiến trúc và công nghệ."
    ),
    10: (
        "Dự án quản lý phụ thuộc tập trung qua Version Catalog (gradle/libs.versions.toml): Kotlin 2.2.10, AGP 9.3.3, Gradle 9.5.0, minSdk 24, compileSdk/targetSdk 37, một module :app.\n\n"
        "• Nhóm thư viện chính: Jetpack Compose BOM 2026.02.01 & Material 3, Navigation Compose 2.10.2, Lifecycle Compose 2.11.0, Room 2.8.5 + KSP 2.3.14, "
        "DataStore Preferences 1.3.0, Coroutines 1.10.2, Core Library Desugaring 2.1.5 (dùng java.time.LocalDate trên API 24), JUnit 4 & Compose UI Test.\n"
        "• Điểm nhấn: Không dùng thư viện mạng hay quyền Internet; allowBackup=false bảo vệ dữ liệu cục bộ.\n"
        "→ Chuyển tiếp: Các công nghệ này được tổ chức thành kiến trúc tổng thể như thế nào?"
    ),
    11: (
        "FlashcardApp áp dụng kiến trúc MVVM kết hợp Repository Pattern và Manual DI theo đúng chuẩn khóa học Android Basics with Compose.\n\n"
        "• Em chủ đích KHÔNG tự gán nhãn Clean Architecture phức tạp hay tạo UseCase/Mapper thừa, mà tách gọn 3 vùng trách nhiệm thực tế:\n"
        "  1. UI Layer (ui/): 6 Compose Screens stateless, 5 ViewModels, FlashcardNavHost và Theme.\n"
        "  2. Data Layer (data/, data/local/): 3 Repositories, 3 DAOs, 4 Room Entities, FlashcardDatabase và Preferences DataStore.\n"
        "  3. Pure Kotlin Rules (domain/): ReviewRules.kt & LibraryValidation.kt không phụ thuộc Android SDK.\n"
        "→ Chuyển tiếp: Hãy xem luồng dữ liệu một chiều (UDF) và cơ chế tiêm phụ thuộc thủ công ở slide tiếp theo."
    ),
    12: (
        "Sơ đồ trên minh họa Unidirectional Data Flow (UDF): Thao tác người dùng đi qua event callback lên ViewModel → gọi Repository ghi Room/DataStore bằng coroutine trong viewModelScope → "
        "Room/DataStore phát Flow mới → ViewModel chuyển sang StateFlow<UiState> → Compose lắng nghe bằng collectAsStateWithLifecycle() và tự động recompose.\n\n"
        "• Bên dưới là Manual DI: FlashcardApplication giữ AppContainer (khởi tạo lazy), tiêm trực tiếp DAO & DataStore vào 3 Repository; "
        "AppViewModelFactory cung cấp cả 5 ViewModel kèm createSavedStateHandle() đọc route arguments.\n"
        "→ Chuyển tiếp: Tiếp theo là cấu trúc điều hướng giữa các màn hình trong FlashcardNavHost.kt."
    ),
    13: (
        "Toàn bộ điều hướng đặt trong một NavHost duy nhất (FlashcardNavHost.kt) với 8 route đích định kiểu LongType và StringType rõ ràng.\n\n"
        "• ReviewSummaryScreen không tạo route rời mà render ngay trong GradedStudyDestination khi state là GradedStudyUiState.Finished, giúp chia sẻ SessionCounts an toàn và nút Done quay về đúng SetDetail gốc.\n"
        "• Điểm nhấn bảo vệ cô lập hồ sơ: LaunchedEffect theo dõi activeProfileId; khi đổi hoặc xóa hồ sơ, tự động navigate kèm popUpTo(navController.graph.id) { inclusive = true } để xóa sạch back stack cũ; các route hết hạn/ngoại lai (Unavailable) tự fallback về Set List.\n"
        "→ Chuyển tiếp: Ở tầng cơ sở dữ liệu, Room Schema v1 gồm 4 bảng liên kết như thế nào?"
    ),
    14: (
        "Cơ sở dữ liệu FlashcardDatabase v1 gồm 4 bảng quan hệ phân cấp: profiles (1-N) → study_sets (1-N) → flashcards (1-N) → review_logs.\n\n"
        "• Cả 3 khóa ngoại đều cài ForeignKey.CASCADE nên xóa hồ sơ, bộ thẻ hay thẻ sẽ tự động dọn sạch toàn bộ bản ghi con và lịch sử liên quan.\n"
        "• flashcards lưu dueDay dạng epoch day (Long?) và có 2 chỉ mục tổ hợp (setId, createdAt, id) và (setId, dueDay, id) tối ưu hàng đợi.\n"
        "• review_logs dùng khóa chính tổ hợp (sessionId, cardId) chống ghi trùng lặp ngay ở tầng SQLite.\n"
        "• Schema được export ra file 1.json (identityHash f4090c94...) làm cơ sở kiểm chứng và migration sau này.\n"
        "→ Chuyển tiếp: Bây giờ em xin đi vào Phần IV — trọng tâm bài thuyết trình: vận dụng trực tiếp kiến thức khóa học Android Development With Compose."
    ),
    15: (
        "Ở ví dụ vận dụng đầu tiên (Unit 1–3: Jetpack Compose, Material 3 & State Hoisting):\n"
        "• Tất cả 6 màn hình đều tách Composable stateless nhận uiState và event callbacks từ bên ngoài, không giữ tham chiếu ViewModel trực tiếp trong nội dung UI.\n"
        "• Đoạn mã thực tế trích từ ui/study/GradedStudyScreen.kt cho thấy trạng thái chỉ phục vụ UI như showExitConfirmation được giữ bằng rememberSaveable (theo mẫu ItemDetailsScreen của Inventory App) để không mất khi xoay màn hình.\n"
        "• Kết hợp FlashcardAppTheme (Dark Material 3, contrast ≥ 4.5:1) và BoxWithConstraints đáp ứng cả màn hình dọc/ngang, mọi trạng thái đều có @Preview kiểm tra trực quan.\n"
        "→ Chuyển tiếp: Tiếp theo là cách quản lý trạng thái bằng ViewModel và Sealed UI State."
    ),
    16: (
        "Vận dụng kiến thức Unit 4 (Unscramble & Mars Photos): ViewModel, StateFlow và Sealed Interface.\n\n"
        "• Đoạn mã thực tế từ GradedStudyScreen.kt và GradedStudyViewModel.kt: GradedStudyUiState phân chia 6 trạng thái loại trừ lẫn nhau (Loading, Error, Empty, Closed, Finished, Ready).\n"
        "• ViewModel ẩn MutableStateFlow riêng tư, chỉ phơi bày StateFlow bất biến; hàm flip() kiểm tra điều kiện an toàn (chặn khi đang Saving) và tạo state mới qua copy(), đặt answerRevealed = true.\n"
        "• Lợi ích: Không bao giờ xảy ra trạng thái mâu thuẫn, bảo toàn phiên học khi xoay thiết bị, và giữ một nguồn chân lý duy nhất (Single Source of Truth).\n"
        "→ Chuyển tiếp: Làm sao kết nối các ViewModel này với Navigation và Manual DI?"
    ),
    17: (
        "Vận dụng từ Cupcake App (Single NavHost & callbacks) và Mars Photos / Inventory App (Manual DI & SavedStateHandle):\n\n"
        "• Đoạn mã trái từ AppContainer.kt và AppViewModelFactory.kt minh họa cách tiêm trực tiếp DAO + DataStore vào Repository và dùng createSavedStateHandle() truyền route arguments vào ViewModel mà không cần Hilt/Dagger.\n"
        "• Đoạn mã phải từ FlashcardNavHost.kt cho thấy bước phát triển thực tế: dùng LaunchedEffect giám sát activeProfileId, tự động xóa sạch back stack cũ bằng popUpTo(graph.id) { inclusive = true } mỗi khi chuyển hoặc xóa hồ sơ.\n"
        "• Lợi ích: Giảm phụ thuộc framework, dễ thay bằng in-memory DB trong Compose UI Test.\n"
        "→ Chuyển tiếp: Xuống tầng dữ liệu, em đã vận dụng Room, DataStore và Coroutines/Flow ra sao?"
    ),
    18: (
        "Vận dụng từ Inventory App (Room), Dessert Release (Preferences DataStore) và Kotlin Coroutines / Flow:\n\n"
        "• Đoạn mã trái từ ReviewDao.kt: @Transaction suspend fun submitGrade() gom kiểm tra sở hữu, chống chấm đúp (hasGrade), tính lịch mới, insertGrade và updateSchedule vào một giao dịch nguyên tử duy nhất — lỗi ở bước 2 sẽ rollback hoàn toàn bước 1.\n"
        "• Đoạn mã phải: ProfileRepository.kt dùng combine() kết hợp DataStore và Room để tự loại bỏ ID hồ sơ đã bị xóa; SetListViewModel.kt dùng SharingStarted.WhileSubscribed(0) kèm collectAsStateWithLifecycle(RESUMED) để mỗi lần quay lại app sang ngày mới tự đọc LocalDate.now() cập nhật số thẻ đến hạn.\n"
        "→ Chuyển tiếp: Để kiểm chứng toàn bộ các cơ chế này, em đã triển khai 59 bài test tự động ở slide tiếp theo."
    ),
    19: (
        "Vận dụng kiến thức kiểm thử Android của khóa học, dự án triển khai 59 bài test chia đều 3 tầng:\n"
        "• 24 JVM Unit Tests: ReviewRulesTest (7), LibraryValidationTest (7), ProfileViewModelTest (5), GradedStudyViewModelTest (4), ExampleUnitTest (1) — dùng StandardTestDispatcher và Fake DAO/DataStore.\n"
        "• 23 Room/DataStore/Container Tests: LibraryIntegrityTest (7), ProfileSelectionTest (7), ReviewQueueTest (4), GradeCommitTest (3), AppContainerTest (1), ExampleInstrumentedTest (1).\n"
        "• 12 Compose UI & Navigation Tests: ProfileNavigationTest (4), LibraryNavigationTest (3), StudyNavigationTest (5) dùng StateRestorationTester.\n\n"
        "• Đoạn mã thực tế từ GradeCommitTest.kt: dùng hai coroutine async gửi 2 đánh giá xung đột đồng thời kèm SQLite trigger chặn lần cập nhật lịch thứ hai, chứng minh chỉ đúng 1 log và 1 lịch được cam kết.\n"
        "→ Chuyển tiếp: Em xin tổng hợp các kết quả và minh chứng kiểm thử đạt được trong Phần V."
    ),
    20: (
        "Sau 6 giai đoạn phát triển, dự án đã hoàn thiện 39/39 task của phạm vi MVP v3.0.\n\n"
        "• Minh chứng kiểm thử tự động (T038): 24/24 JVM tests và 35/35 instrumentation tests trên WayDroid Android 13 (API 33) đạt 100%, 0 skipped, 0 lỗi.\n"
        "• Kiểm chứng thực tế offline (T039): Chạy trọn luồng trong Airplane mode, dữ liệu bền vững sau cold restart, xoay màn hình và cỡ chữ 130% ổn định; touch target đo thực tế ≥ 58×48 dp, độ tương phản chữ từ 5.60:1 đến 17.34:1 (vượt chuẩn 4.5:1).\n"
        "• Ảnh thực tế bên phải là SetDetailScreen ngay sau phiên học vừa demo: các thẻ tự động cập nhật Next review (Dec 12 & Dec 14, 2026), nút Start study tự tắt còn Start review vẫn mở.\n"
        "→ Chuyển tiếp: Cuối cùng, em xin trình bày các hạn chế hiện tại và định hướng phát triển ở slide kết thúc."
    ),
    21: (
        "Em xin đánh giá thẳng thắn 4 hạn chế hiện tại của bản MVP v3.0:\n"
        "1. Chỉ hỗ trợ thẻ văn bản thuần (chưa có hình ảnh/âm thanh).\n"
        "2. Chưa hỗ trợ gom bộ thẻ theo nhóm/thư mục.\n"
        "3. Thuật toán Spaced Repetition đang dùng bậc thang cố định (1–60 ngày), chưa cá nhân hóa hệ số khó như SM-2 hay FSRS.\n"
        "4. Lưu trữ thuần cục bộ, chưa có sao lưu CSV, đồng bộ đám mây hay thông báo nhắc lịch.\n\n"
        "• Định hướng mở rộng đã được quy hoạch sẵn (P2/P3): ảnh cục bộ (FR-06), thống kê độ phủ ôn tập (FR-13), đồng hồ đếm ngược (FR-14), tùy biến giao diện (FR-15), xuất/nhập CSV và nâng cấp thuật toán thích ứng.\n"
        "• Em xin chân thành cảm ơn thầy/cô và các bạn đã lắng nghe! Em rất mong nhận được câu hỏi và góp ý ạ."
    ),
}


# ---------------------------------------------------------------------------
# Low-level XML helpers for clean rounded corners & crisp connectors
# ---------------------------------------------------------------------------
def set_shape_radius(shape, radius_ratio=0.08):
    """Adjust rounded rectangle corner radius safely."""
    try:
        if shape.adjustments and len(shape.adjustments) > 0:
            shape.adjustments[0] = radius_ratio
    except Exception:
        pass


def disable_shadow(shape):
    """Ensure crisp flat Material 3 appearance without default PowerPoint drop shadows."""
    spPr = shape._element.spPr
    effectLst = spPr.find(qn("a:effectLst"))
    if effectLst is not None:
        spPr.remove(effectLst)
    spPr.append(OxmlElement("a:effectLst"))


def add_arrow_head(connector, end=True, start=False):
    ln = connector._element.spPr.find(qn("a:ln"))
    if ln is None:
        ln = OxmlElement("a:ln")
        connector._element.spPr.append(ln)
    if end:
        tail = OxmlElement("a:tailEnd")
        tail.set("type", "triangle")
        tail.set("w", "med")
        tail.set("len", "med")
        ln.append(tail)
    if start:
        head = OxmlElement("a:headEnd")
        head.set("type", "triangle")
        head.set("w", "med")
        head.set("len", "med")
        ln.append(head)


def set_cell_margins(cell, left=0.08, right=0.08, top=0.05, bottom=0.05):
    cell.margin_left = Inches(left)
    cell.margin_right = Inches(right)
    cell.margin_top = Inches(top)
    cell.margin_bottom = Inches(bottom)


def set_cell_border(cell, color_hex="343E57", width_emu=9525):
    tcPr = cell._tc.get_or_add_tcPr()
    for edge in ("lnL", "lnR", "lnT", "lnB"):
        existing = tcPr.find(qn(f"a:{edge}"))
        if existing is not None:
            tcPr.remove(existing)
        ln = OxmlElement(f"a:{edge}")
        ln.set("w", str(width_emu))
        ln.set("cap", "flat")
        ln.set("cmpd", "sng")
        ln.set("algn", "ctr")
        solidFill = OxmlElement("a:solidFill")
        srgbClr = OxmlElement("a:srgbClr")
        srgbClr.set("val", color_hex)
        solidFill.append(srgbClr)
        ln.append(solidFill)
        tcPr.append(ln)


# ---------------------------------------------------------------------------
# High-level UI Components
# ---------------------------------------------------------------------------
def new_slide(prs, slide_num):
    slide = prs.slides.add_slide(prs.slide_layouts[6])  # blank
    bg = slide.background
    fill = bg.fill
    fill.solid()
    fill.fore_color.rgb = BG_NAVY
    # Attach speaker notes
    notes = SPEAKER_NOTES.get(slide_num, "")
    if notes:
        notes_slide = slide.notes_slide
        notes_slide.notes_text_frame.text = notes
    return slide


def add_rect(slide, left, top, width, height, fill=SURFACE_DARK, border=BORDER,
             border_pt=1.0, rounded=True, radius=0.06):
    shape_type = MSO_SHAPE.ROUNDED_RECTANGLE if rounded else MSO_SHAPE.RECTANGLE
    s = slide.shapes.add_shape(shape_type, Inches(left), Inches(top), Inches(width), Inches(height))
    if rounded:
        set_shape_radius(s, radius)
    if fill is not None:
        s.fill.solid()
        s.fill.fore_color.rgb = fill
    else:
        s.fill.background()
    if border is not None:
        s.line.color.rgb = border
        s.line.width = Pt(border_pt)
    else:
        s.line.fill.background()
    disable_shadow(s)
    return s


def add_text(slide, text, left, top, width, height, size=13, color=TEXT_PRIMARY,
             bold=False, italic=False, font=FONT_SANS, align=PP_ALIGN.LEFT,
             valign=MSO_ANCHOR.TOP, line_spacing=1.18):
    tb = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = tb.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = valign
    tf.margin_left = Inches(0.02)
    tf.margin_right = Inches(0.02)
    tf.margin_top = Inches(0.01)
    tf.margin_bottom = Inches(0.01)
    lines = str(text).split("\n")
    for idx, line in enumerate(lines):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.alignment = align
        p.line_spacing = line_spacing
        run = p.add_run()
        run.text = line
        run.font.name = font
        run.font.size = Pt(size)
        run.font.bold = bold
        run.font.italic = italic
        run.font.color.rgb = color
    return tb


def add_bullets(slide, items, left, top, width, height, size=12.5, color=TEXT_PRIMARY,
                bullet_color=LAVENDER, space_after=6, line_spacing=1.18):
    """Add formatted bullet items. Each item may be str or (bold_prefix, rest_text)."""
    tb = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = tb.text_frame
    tf.word_wrap = True
    tf.margin_left = Inches(0.02)
    tf.margin_right = Inches(0.02)
    tf.margin_top = Inches(0.01)
    tf.margin_bottom = Inches(0.01)

    for idx, item in enumerate(items):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.space_after = Pt(space_after)
        p.line_spacing = line_spacing

        b_run = p.add_run()
        b_run.text = "▸ "
        b_run.font.name = FONT_SANS
        b_run.font.size = Pt(size)
        b_run.font.bold = True
        b_run.font.color.rgb = bullet_color

        if isinstance(item, tuple):
            lead, body = item
            r1 = p.add_run()
            r1.text = lead
            r1.font.name = FONT_SANS
            r1.font.size = Pt(size)
            r1.font.bold = True
            r1.font.color.rgb = TEXT_PRIMARY

            r2 = p.add_run()
            r2.text = body
            r2.font.name = FONT_SANS
            r2.font.size = Pt(size)
            r2.font.color.rgb = color
        else:
            r = p.add_run()
            r.text = item
            r.font.name = FONT_SANS
            r.font.size = Pt(size)
            r.font.color.rgb = color
    return tb


def add_pill(slide, text, left, top, width, height=0.30, fill=INDIGO, color=WHITE,
             size=10, bold=True, border=None):
    s = add_rect(slide, left, top, width, height, fill=fill, border=border,
                 border_pt=1.0, rounded=True, radius=0.45)
    tf = s.text_frame
    tf.word_wrap = False
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    tf.margin_left = Inches(0.06)
    tf.margin_right = Inches(0.06)
    tf.margin_top = Inches(0.01)
    tf.margin_bottom = Inches(0.01)
    p = tf.paragraphs[0]
    p.alignment = PP_ALIGN.CENTER
    r = p.add_run()
    r.text = text
    r.font.name = FONT_SANS
    r.font.size = Pt(size)
    r.font.bold = bold
    r.font.color.rgb = color
    return s


def add_card(slide, left, top, width, height, fill=SURFACE_DARK, border=BORDER,
             accent_top=None, accent_left=None, radius=0.06):
    card = add_rect(slide, left, top, width, height, fill=fill, border=border,
                    border_pt=1.0, rounded=True, radius=radius)
    if accent_top is not None:
        add_rect(slide, left + 0.12, top, width - 0.24, 0.055,
                 fill=accent_top, border=None, rounded=False)
    if accent_left is not None:
        add_rect(slide, left, top + 0.12, 0.065, height - 0.24,
                 fill=accent_left, border=None, rounded=False)
    return card


def add_slide_chrome(slide, section, title, subtitle, slide_num):
    """Consistent header & footer for slides 2..21."""
    # Subtle header band
    add_rect(slide, 0, 0, 13.333, 1.24, fill=BG_HEADER, border=None, rounded=False)
    # Bottom accent hairline under header
    add_rect(slide, 0, 1.24, 13.333, 0.02, fill=BORDER, border=None, rounded=False)
    add_rect(slide, 0.55, 1.23, 2.2, 0.04, fill=INDIGO, border=None, rounded=False)

    # Section tag
    add_text(slide, section.upper(), 0.55, 0.14, 10.0, 0.24,
             size=9.5, color=LAVENDER, bold=True)
    # Main slide title
    add_text(slide, title, 0.55, 0.36, 11.4, 0.46,
             size=23, color=TEXT_PRIMARY, bold=True)
    # One-line subtitle
    if subtitle:
        add_text(slide, subtitle, 0.55, 0.84, 11.8, 0.32,
                 size=12, color=TEXT_SECONDARY, italic=False)

    # Small transparent app icon badge in top-right header
    icon_path = ASSETS_DIR / "app_icon_clean.png"
    if not icon_path.exists():
        icon_path = ASSETS_DIR / "app_icon.png"
    if icon_path.exists():
        slide.shapes.add_picture(str(icon_path), Inches(12.34), Inches(0.28), width=Inches(0.56))

    # Footer separator & text
    add_rect(slide, 0.55, 7.06, 12.23, 0.015, fill=BORDER, border=None, rounded=False)
    add_text(slide, "FlashcardApp  ·  Android Development with Compose  ·  MVP v3.0",
             0.55, 7.12, 8.5, 0.28, size=9.5, color=TEXT_MUTED)
    add_text(slide, f"{slide_num} / {TOTAL_SLIDES}",
             11.3, 7.12, 1.48, 0.28, size=9.5, color=LAVENDER, bold=True, align=PP_ALIGN.RIGHT)


def add_connector(slide, x1, y1, x2, y2, color=LAVENDER, width_pt=1.8,
                  arrow_end=True, arrow_start=False, dashed=False):
    conn = slide.shapes.add_connector(
        MSO_CONNECTOR.STRAIGHT, Inches(x1), Inches(y1), Inches(x2), Inches(y2)
    )
    conn.line.color.rgb = color
    conn.line.width = Pt(width_pt)
    if dashed:
        conn.line.dash_style = MSO_LINE_DASH_STYLE.DASH
    add_arrow_head(conn, end=arrow_end, start=arrow_start)
    return conn


def add_phone_mockup(slide, img_path, left, top, height, caption=None, caption_sub=None):
    """Render a real screenshot inside a sleek editable phone frame, preserving aspect ratio."""
    with Image.open(img_path) as im:
        iw, ih = im.size
    ratio = iw / ih

    bezel_pad_x = 0.09
    bezel_pad_top = 0.16
    bezel_pad_bot = 0.14
    screen_h = height - bezel_pad_top - bezel_pad_bot
    screen_w = screen_h * ratio
    frame_w = screen_w + 2 * bezel_pad_x

    # Outer phone bezel
    add_rect(slide, left, top, frame_w, height, fill=PHONE_BODY,
             border=BORDER_BRIGHT, border_pt=1.5, rounded=True, radius=0.09)
    # Subtle speaker pill at top
    add_rect(slide, left + frame_w * 0.36, top + 0.055, frame_w * 0.28, 0.04,
             fill=BORDER, border=None, rounded=True, radius=0.5)
    # Real screenshot
    slide.shapes.add_picture(
        str(img_path),
        Inches(left + bezel_pad_x),
        Inches(top + bezel_pad_top),
        width=Inches(screen_w),
        height=Inches(screen_h),
    )
    # Optional caption below
    if caption:
        add_text(slide, caption, left - 0.15, top + height + 0.08, frame_w + 0.30, 0.26,
                 size=11.5, color=TEXT_PRIMARY, bold=True, align=PP_ALIGN.CENTER)
    if caption_sub:
        add_text(slide, caption_sub, left - 0.18, top + height + 0.32, frame_w + 0.36, 0.34,
                 size=10, color=TEXT_MUTED, align=PP_ALIGN.CENTER)
    return frame_w


def _token_color(ttype):
    if ttype in Token.Comment or ttype.parent in Token.Comment:
        return RGBColor(0x7A, 0x85, 0xA8)
    if ttype in Token.Keyword or ttype.parent in Token.Keyword:
        return PURPLE
    if ttype in Token.Name.Decorator:
        return GOLD
    if ttype in Token.Name.Class or ttype in Token.Name.Builtin or ttype in Token.Keyword.Type:
        return CYAN
    if ttype in Token.Name.Function:
        return LAVENDER
    if ttype in Token.Literal.String or ttype.parent in Token.Literal.String:
        return REMEMBERED
    if ttype in Token.Literal.Number or ttype.parent in Token.Literal.Number:
        return FORGOT
    if ttype in Token.Operator:
        return RGBColor(0x89, 0xDD, 0xFF)
    return TEXT_PRIMARY


def add_code_block(slide, filename, code, left, top, width, height, font_size=10.0):
    """Editable Kotlin syntax-highlighted code card using Pygments + native PowerPoint runs."""
    # Main container
    add_rect(slide, left, top, width, height, fill=SURFACE_CODE, border=BORDER,
             border_pt=1.0, rounded=True, radius=0.04)
    # Header bar
    bar_h = 0.34
    add_rect(slide, left + 0.01, top + 0.01, width - 0.02, bar_h, fill=CODE_BAR,
             border=None, rounded=False)
    # 3 subtle window dots
    for i, dot_col in enumerate((FORGOT, GOLD, REMEMBERED)):
        d = slide.shapes.add_shape(
            MSO_SHAPE.OVAL,
            Inches(left + 0.14 + i * 0.17),
            Inches(top + 0.12),
            Inches(0.10),
            Inches(0.10),
        )
        d.fill.solid()
        d.fill.fore_color.rgb = dot_col
        d.line.fill.background()
        disable_shadow(d)
    # File name label
    add_text(slide, filename, left + 0.72, top + 0.05, width - 0.85, 0.25,
             size=9.8, color=LAVENDER, bold=True, font=FONT_MONO)

    # Code textbox
    tb = slide.shapes.add_textbox(
        Inches(left + 0.14),
        Inches(top + bar_h + 0.08),
        Inches(width - 0.24),
        Inches(height - bar_h - 0.14),
    )
    tf = tb.text_frame
    tf.word_wrap = True
    tf.margin_left = Inches(0.02)
    tf.margin_right = Inches(0.02)
    tf.margin_top = Inches(0.01)
    tf.margin_bottom = Inches(0.01)

    lines = code.strip("\n").split("\n")
    for li, line in enumerate(lines):
        p = tf.paragraphs[0] if li == 0 else tf.add_paragraph()
        p.line_spacing = 1.08
        p.space_after = Pt(0.5)
        tokens = list(KOTLIN_LEXER.get_tokens(line))
        # Pygments appends a trailing newline token; strip it cleanly
        for ttype, val in tokens:
            val_clean = val.rstrip("\n")
            if not val_clean:
                continue
            r = p.add_run()
            r.text = val_clean
            r.font.name = FONT_MONO
            r.font.size = Pt(font_size)
            r.font.color.rgb = _token_color(ttype)
            if ttype in Token.Comment or ttype.parent in Token.Comment:
                r.font.italic = True
            elif ttype in Token.Keyword or ttype in Token.Name.Decorator:
                r.font.bold = True


def add_table(slide, headers, rows, left, top, width, height, col_widths=None,
              header_size=11.5, cell_size=11.0, col_aligns=None):
    shape = slide.shapes.add_table(
        len(rows) + 1, len(headers),
        Inches(left), Inches(top), Inches(width), Inches(height)
    )
    table = shape.table
    if col_widths:
        for i, w in enumerate(col_widths):
            table.columns[i].width = Inches(w)

    # Header row
    for c, h in enumerate(headers):
        cell = table.cell(0, c)
        cell.fill.solid()
        cell.fill.fore_color.rgb = SURFACE_ELEV
        cell.vertical_anchor = MSO_ANCHOR.MIDDLE
        set_cell_margins(cell, 0.09, 0.09, 0.05, 0.05)
        set_cell_border(cell, "454BF5", 12700)
        p = cell.text_frame.paragraphs[0]
        p.alignment = col_aligns[c] if col_aligns else PP_ALIGN.LEFT
        r = p.add_run()
        r.text = h
        r.font.name = FONT_SANS
        r.font.size = Pt(header_size)
        r.font.bold = True
        r.font.color.rgb = LAVENDER

    # Body rows
    for r_idx, row in enumerate(rows):
        row_bg = SURFACE_DARK if r_idx % 2 == 0 else BG_HEADER
        for c, val in enumerate(row):
            cell = table.cell(r_idx + 1, c)
            cell.fill.solid()
            cell.fill.fore_color.rgb = row_bg
            cell.vertical_anchor = MSO_ANCHOR.MIDDLE
            set_cell_margins(cell, 0.09, 0.09, 0.04, 0.04)
            set_cell_border(cell, "343E57", 9525)
            p = cell.text_frame.paragraphs[0]
            p.alignment = col_aligns[c] if col_aligns else PP_ALIGN.LEFT
            if isinstance(val, tuple):
                txt, col, is_bold, fnt = val
                r = p.add_run()
                r.text = txt
                r.font.name = fnt
                r.font.size = Pt(cell_size)
                r.font.bold = is_bold
                r.font.color.rgb = col
            else:
                r = p.add_run()
                r.text = str(val)
                r.font.name = FONT_SANS
                r.font.size = Pt(cell_size)
                r.font.color.rgb = TEXT_PRIMARY if c == 0 else TEXT_SECONDARY
                if c == 0:
                    r.font.bold = True
    return shape


def add_diagram_node(slide, left, top, width, height, title, subtitle=None,
                     fill=SURFACE_CARD, border=INDIGO, title_color=TEXT_PRIMARY,
                     title_size=12, sub_size=10.0, border_pt=1.5):
    s = add_rect(slide, left, top, width, height, fill=fill, border=border,
                 border_pt=border_pt, rounded=True, radius=0.10)
    tf = s.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    tf.margin_left = Inches(0.08)
    tf.margin_right = Inches(0.08)
    tf.margin_top = Inches(0.04)
    tf.margin_bottom = Inches(0.04)

    p = tf.paragraphs[0]
    p.alignment = PP_ALIGN.CENTER
    r = p.add_run()
    r.text = title
    r.font.name = FONT_SANS
    r.font.size = Pt(title_size)
    r.font.bold = True
    r.font.color.rgb = title_color

    if subtitle:
        p2 = tf.add_paragraph()
        p2.alignment = PP_ALIGN.CENTER
        p2.space_before = Pt(2)
        r2 = p2.add_run()
        r2.text = subtitle
        r2.font.name = FONT_SANS
        r2.font.size = Pt(sub_size)
        r2.font.color.rgb = TEXT_SECONDARY
    return s


# ===========================================================================
# SLIDE BUILDERS (21 Slides)
# ===========================================================================

def build_slide_01_cover(prs):
    slide = new_slide(prs, 1)

    # Decorative geometric accent panel on right side
    add_rect(slide, 8.75, 0, 4.583, 7.5, fill=BG_HEADER, border=None, rounded=False)
    add_rect(slide, 8.73, 0, 0.03, 7.5, fill=BORDER, border=None, rounded=False)
    # Subtle indigo glow circle behind phone
    glow = slide.shapes.add_shape(MSO_SHAPE.OVAL, Inches(9.10), Inches(1.30), Inches(3.85), Inches(3.85))
    glow.fill.solid()
    glow.fill.fore_color.rgb = RGBColor(0x1D, 0x22, 0x5A)
    glow.line.fill.background()
    disable_shadow(glow)

    # Top accent bar
    add_rect(slide, 0.72, 0.62, 1.45, 0.07, fill=INDIGO, border=None, rounded=False)
    add_text(slide, "ĐỒ ÁN MÔN HỌC · INTRODUCTION TO MOBILE PROGRAMMING",
             0.72, 0.80, 7.6, 0.30, size=11, color=LAVENDER, bold=True)

    # App icon + Title
    icon_path = ASSETS_DIR / "app_icon_clean.png"
    if not icon_path.exists():
        icon_path = ASSETS_DIR / "app_icon.png"
    if icon_path.exists():
        slide.shapes.add_picture(str(icon_path), Inches(0.72), Inches(1.44), width=Inches(1.08))

    add_text(slide, "FlashcardApp", 1.98, 1.38, 6.4, 0.78,
             size=44, color=TEXT_PRIMARY, bold=True)
    add_text(slide, "Ứng dụng học tập bằng thẻ ghi nhớ trên Android",
             1.98, 2.18, 6.4, 0.45, size=18, color=LAVENDER, bold=True)

    # Concise description
    add_text(
        slide,
        "Ứng dụng học thẻ 2 mặt hoạt động 100% Offline, áp dụng phương pháp lặp lại ngắt quãng "
        "(Spaced Repetition) và cô lập đa hồ sơ cục bộ — minh họa việc vận dụng trọn vẹn khóa học "
        "Android Development With Compose.",
        0.72, 2.95, 7.55, 1.20, size=14, color=TEXT_SECONDARY, line_spacing=1.35
    )

    # Tech stack pills
    pills = [
        ("Kotlin 2.2", INDIGO, WHITE),
        ("Jetpack Compose", SURFACE_CARD, LAVENDER),
        ("Room 2.8", SURFACE_CARD, CYAN),
        ("DataStore", SURFACE_CARD, REMEMBERED),
        ("MVVM + UDF", SURFACE_CARD, FORGOT),
    ]
    px = 0.72
    for label, pfill, pcol in pills:
        pw = max(1.18, len(label) * 0.095 + 0.28)
        add_pill(slide, label, px, 4.42, pw, 0.36, fill=pfill, color=pcol,
                 size=10.5, border=BORDER if pfill != INDIGO else None)
        px += pw + 0.14

    # Project metadata card at bottom-left
    add_card(slide, 0.72, 5.25, 7.55, 1.48, fill=SURFACE_DARK, border=BORDER, accent_left=INDIGO)
    meta_rows = [
        ("Phiên bản:", "MVP v3.0 — Hoàn thành 39/39 task qua 6 giai đoạn"),
        ("Nền tảng:", "Native Android (minSdk 24 · targetSdk 37 · 100% Offline)"),
        ("Kiểm chứng:", "24 JVM Unit Tests + 35 Instrumentation Tests (0 failed, 0 skipped)"),
    ]
    for i, (k, v) in enumerate(meta_rows):
        y = 5.42 + i * 0.40
        add_text(slide, k, 0.96, y, 1.45, 0.30, size=12, color=LAVENDER, bold=True)
        add_text(slide, v, 2.40, y, 5.70, 0.30, size=12, color=TEXT_PRIMARY)

    # Real live screenshot inside phone mockup on right
    add_phone_mockup(
        slide,
        SHOTS_DIR / "06_study_back.png",
        left=9.58,
        top=0.68,
        height=5.95,
        caption="Ảnh giao diện thực tế",
        caption_sub="GradedStudyScreen · Android 13",
    )


def build_slide_02_context(prs):
    slide = new_slide(prs, 2)
    add_slide_chrome(
        slide,
        "Phần I · Tổng quan ứng dụng",
        "Bối cảnh, vấn đề và lý do phát triển",
        "Giải quyết nhu cầu ôn luyện chủ động hoàn toàn offline đồng thời thực hành chuẩn kiến trúc Android hiện đại.",
        2,
    )

    # Left column: Thực trạng & Vấn đề
    add_card(slide, 0.55, 1.48, 5.90, 5.32, fill=SURFACE_DARK, border=BORDER, accent_top=FORGOT)
    add_pill(slide, "VẤN ĐỀ THỰC TẾ", 0.80, 1.72, 1.80, 0.32, fill=FORGOT_BG, color=FORGOT, size=10, border=FORGOT)
    add_text(slide, "Khó khăn của người tự học hiện nay", 0.80, 2.15, 5.3, 0.38,
             size=16, color=TEXT_PRIMARY, bold=True)

    problems = [
        ("Hiệu ứng quên lãng (Ebbinghaus): ", "Đọc chép thụ động khiến kiến thức mới nhanh chóng bị quên nếu không được gợi nhớ lại đúng thời điểm."),
        ("Phụ thuộc Internet & tài khoản: ", "Nhiều ứng dụng flashcard buộc đăng nhập, đồng bộ mạng hoặc chèn quảng cáo gây mất tập trung khi tự học."),
        ("Thiếu cô lập khi dùng chung máy: ", "Nhiều người học dùng chung thiết bị dễ bị lẫn bộ thẻ và tiến độ ôn tập nếu không tách hồ sơ."),
        ("Rủi ro mất tiến độ học: ", "Đóng ứng dụng đột ngột, xoay màn hình hoặc lỗi ghi dễ làm sai lệch lịch ôn nếu thiếu giao dịch nguyên tử."),
    ]
    add_bullets(slide, problems, 0.80, 2.66, 5.40, 3.95, size=12.5, color=TEXT_SECONDARY,
                bullet_color=FORGOT, space_after=11, line_spacing=1.22)

    # Right column: Lý do & Cách tiếp cận của FlashcardApp
    add_card(slide, 6.85, 1.48, 5.93, 5.32, fill=SURFACE_DARK, border=BORDER, accent_top=REMEMBERED)
    add_pill(slide, "GIẢI PHÁP FLASHCARDAPP", 7.10, 1.72, 2.35, 0.32, fill=REMEMBERED_BG, color=REMEMBERED, size=10, border=REMEMBERED)
    add_text(slide, "Lý do lựa chọn & định hướng phát triển", 7.10, 2.15, 5.4, 0.38,
             size=16, color=TEXT_PRIMARY, bold=True)

    solutions = [
        ("100% Offline-first (Không quyền mạng): ", "Toàn bộ dữ liệu lưu cục bộ bằng Room và Preferences DataStore; chạy ổn định trong chế độ máy bay."),
        ("Active Recall + Spaced Repetition: ", "Thẻ 2 mặt buộc tự gợi nhớ trước khi lật đáp án, tự động lập lịch ôn theo bậc thang 1 → 60 ngày."),
        ("Đa hồ sơ cục bộ (Local Profiles): ", "Mỗi người học có thư viện và lịch sử riêng, cô lập hoàn toàn bằng profileId ở cả tầng UI lẫn SQLite."),
        ("Vận dụng trọn khóa học Google: ", "Áp dụng trực tiếp Jetpack Compose, Navigation, Room, DataStore, Coroutines/Flow và Testing vào một dự án thực tế."),
    ]
    add_bullets(slide, solutions, 7.10, 2.66, 5.43, 3.95, size=12.5, color=TEXT_SECONDARY,
                bullet_color=REMEMBERED, space_after=11, line_spacing=1.22)


def build_slide_03_goals(prs):
    slide = new_slide(prs, 3)
    add_slide_chrome(
        slide,
        "Phần I · Tổng quan ứng dụng",
        "Mục tiêu, đối tượng sử dụng và ý tưởng chính",
        "Tập trung vào luồng học tập cốt lõi: đơn giản, an toàn dữ liệu và tương thích từ Android 7.0 (API 24).",
        3,
    )

    cols = [
        (
            "01 · ĐỐI TƯỢNG SỬ DỤNG",
            "Người học & bối cảnh dùng",
            CYAN,
            [
                ("Sinh viên, học sinh: ", "Ôn thuật ngữ CNTT, từ vựng ngoại ngữ, công thức và câu hỏi kiểm tra."),
                ("Người tự học offline: ", "Học mọi lúc không cần Internet, không tạo tài khoản hay lo lộ dữ liệu."),
                ("Thiết bị dùng chung: ", "Nhiều người học giữ thư viện độc lập ngay trên cùng một máy Android."),
                ("Tương thích rộng: ", "Hỗ trợ từ API 24 (Android 7.0) đến API 37, đáp ứng tốt cả font scale 130%."),
            ],
        ),
        (
            "02 · Ý TƯỞNG CỐT LÕI",
            "Triết lý thiết kế sản phẩm",
            LAVENDER,
            [
                ("Thẻ văn bản 2 mặt: ", "Mặt trước đặt câu hỏi (Front), chạm lật mặt sau (Back) rồi tự đánh giá nhớ/quên."),
                ("Spaced Repetition bậc thang: ", "Khoảng cách cố định 1–3–7–14–30–60 ngày; quên quay về bậc 0 ôn lại ngày mai."),
                ("Hai chế độ tách biệt: ", "Start study chấm điểm & cập nhật lịch; Start review ôn tự do toàn bộ thẻ, không sửa DB."),
                ("Giao diện tối (Dark M3): ", "Nền Navy dịu mắt, chữ tương phản cao ≥ 4.5:1 giúp học lâu không mỏi mắt."),
            ],
        ),
        (
            "03 · MỤC TIÊU MVP v3.0",
            "Phạm vi cam kết & kết quả",
            REMEMBERED,
            [
                ("Một luồng chính mạch lạc: ", "Profiles → Set List → Set Detail ↔ Editor → Graded Study → Review Summary."),
                ("Toàn vẹn dữ liệu: ", "Lưu điểm và lịch trong 1 Room @Transaction; chống chấm đúp bằng khóa tổ hợp."),
                ("Kiến trúc sạch theo khóa học: ", "1 module :app, MVVM + Repository + Manual DI, không over-engineering."),
                ("Kiểm chứng đầy đủ: ", "Hoàn thành 39/39 task (6 phase), 59 bài test tự động đạt 100%."),
            ],
        ),
    ]

    for i, (tag, heading, accent, bullets) in enumerate(cols):
        x = 0.55 + i * 4.18
        add_card(slide, x, 1.48, 3.88, 4.30, fill=SURFACE_DARK, border=BORDER, accent_top=accent)
        add_text(slide, tag, x + 0.22, 1.70, 3.45, 0.24, size=10, color=accent, bold=True)
        add_text(slide, heading, x + 0.22, 1.98, 3.45, 0.36, size=15.5, color=TEXT_PRIMARY, bold=True)
        add_bullets(slide, bullets, x + 0.22, 2.44, 3.45, 3.20, size=11.8, color=TEXT_SECONDARY,
                    bullet_color=accent, space_after=8, line_spacing=1.18)

    # Bottom KPI summary ribbon
    add_card(slide, 0.55, 5.96, 12.23, 0.92, fill=SURFACE_CARD, border=BORDER, radius=0.14)
    stats = [
        ("6", "Loại màn hình Compose"),
        ("4", "Bảng Room Database v1"),
        ("5", "Screen ViewModels"),
        ("39 / 39", "Task MVP đã hoàn thành"),
        ("59 / 59", "Automated Tests Pass"),
    ]
    for idx, (val, lbl) in enumerate(stats):
        sx = 0.72 + idx * 2.40
        add_text(slide, val, sx, 6.06, 2.20, 0.42, size=22, color=LAVENDER, bold=True, align=PP_ALIGN.CENTER)
        add_text(slide, lbl, sx, 6.48, 2.20, 0.28, size=10.5, color=TEXT_SECONDARY, align=PP_ALIGN.CENTER)
        if idx < len(stats) - 1:
            add_rect(slide, sx + 2.30, 6.14, 0.015, 0.55, fill=BORDER, border=None, rounded=False)


def build_slide_04_features(prs):
    slide = new_slide(prs, 4)
    add_slide_chrome(
        slide,
        "Phần I · Tổng quan ứng dụng",
        "Tổng quan các chức năng đã triển khai",
        "Chỉ trình bày các chức năng thực tế đã được cài đặt và kiểm thử trong mã nguồn hiện tại.",
        4,
    )

    features = [
        (
            "01",
            "Quản lý hồ sơ cục bộ",
            "ProfileScreen · ProfileRepository",
            LAVENDER,
            "Tạo, đổi tên, chọn, xóa hồ sơ kèm xác nhận cascade. Tự khôi phục hồ sơ hợp lệ khi mở lại app; chuyển hồ sơ xóa sạch back stack cũ.",
        ),
        (
            "02",
            "Quản lý bộ thẻ (Sets)",
            "SetListScreen · SetDetailScreen",
            CYAN,
            "Tạo, xem, sửa tên/mô tả và xóa bộ thẻ thuộc hồ sơ đang chọn. Hiển thị tổng số thẻ và số thẻ sẵn sàng học (ready to study).",
        ),
        (
            "03",
            "Quản lý thẻ 2 mặt",
            "EditorScreen · LibraryValidation",
            LAVENDER,
            "Trình soạn thảo dùng chung cho cả Set và Card. Kiểm tra hợp lệ đầu vào (1–80, ≤500, 1–2.000 ký tự). Sửa nội dung giữ nguyên lịch ôn.",
        ),
        (
            "04",
            "Học có chấm điểm (Study)",
            "GradedStudyScreen · ReviewDao",
            REMEMBERED,
            "Chụp hàng đợi thẻ mới/đến hạn/quá hạn của 1 bộ. Bắt buộc mở đáp án mới chấm Remembered/Forgot; lưu log & lịch trong 1 Room @Transaction.",
        ),
        (
            "05",
            "Ôn tập tự do (Review)",
            "StudyMode.Review · Read-only Room",
            GOLD,
            "Bật khi bộ có ≥ 1 thẻ (kể cả thẻ tương lai). Ôn theo thứ tự createdAt, id; đếm kết quả trên bộ nhớ phiên và giữ nguyên lịch đã lưu.",
        ),
        (
            "06",
            "Tổng kết & Làm mới ngày",
            "ReviewSummary · WhileSubscribed",
            FORGOT,
            "Hiển thị số thẻ đã ôn, nhớ, quên và tỷ lệ Recall % (ẩn khi 0 thẻ). Tự tính lại số thẻ đến hạn khi người dùng quay lại app sang ngày mới.",
        ),
    ]

    for idx, (num, title, ref, accent, desc) in enumerate(features):
        col = idx % 3
        row = idx // 3
        x = 0.55 + col * 4.18
        y = 1.50 + row * 2.74
        add_card(slide, x, y, 3.88, 2.48, fill=SURFACE_DARK, border=BORDER, accent_left=accent)
        add_pill(slide, num, x + 0.22, y + 0.22, 0.50, 0.30, fill=SURFACE_CARD, color=accent, size=10.5, border=accent)
        add_text(slide, title, x + 0.82, y + 0.22, 2.92, 0.34, size=13.5, color=TEXT_PRIMARY, bold=True)
        add_text(slide, ref, x + 0.22, y + 0.66, 3.48, 0.26, size=9.6, color=LAVENDER, font=FONT_MONO)
        add_text(slide, desc, x + 0.22, y + 1.00, 3.48, 1.36, size=11.8, color=TEXT_SECONDARY, line_spacing=1.22)


def build_slide_05_user_flow(prs):
    slide = new_slide(prs, 5)
    add_slide_chrome(
        slide,
        "Phần II · Chức năng và giao diện",
        "Trải nghiệm người dùng & Luồng sử dụng tổng thể",
        "6 màn hình liên kết theo một trục chính duy nhất, tối ưu thao tác một tay và xử lý an toàn mọi tình huống biên.",
        5,
    )

    # Diagram container
    add_card(slide, 0.55, 1.44, 12.23, 3.74, fill=SURFACE_DARK, border=BORDER)
    add_text(slide, "SƠ ĐỒ LUỒNG MÀN HÌNH THỰC TẾ (FlashcardNavHost)",
             0.80, 1.54, 7.0, 0.26, size=10.5, color=LAVENDER, bold=True)

    # Row 1: Main spine (shifted down so dashed loop has clean breathing room)
    add_diagram_node(slide, 0.82, 2.42, 2.10, 0.98,
                     "1. ProfileScreen", "Chọn / tạo / đổi tên /\nxóa hồ sơ cục bộ",
                     fill=SURFACE_CARD, border=LAVENDER, title_size=12, sub_size=9.6)
    add_diagram_node(slide, 3.48, 2.42, 2.10, 0.98,
                     "2. SetListScreen", "Danh sách bộ thẻ &\nsố thẻ sẵn sàng học",
                     fill=SURFACE_CARD, border=INDIGO, title_size=12, sub_size=9.6)
    add_diagram_node(slide, 6.14, 2.42, 2.18, 0.98,
                     "3. SetDetailScreen", "Chi tiết bộ thẻ, lịch ôn,\nStart study / review",
                     fill=SURFACE_CARD, border=CYAN, title_size=12, sub_size=9.6)
    add_diagram_node(slide, 8.88, 2.42, 2.05, 0.98,
                     "4. GradedStudy", "Lật thẻ Front/Back &\nchấm Remembered/Forgot",
                     fill=SURFACE_CARD, border=REMEMBERED, title_size=12, sub_size=9.6)
    add_diagram_node(slide, 11.20, 2.42, 1.38, 0.98,
                     "5. Summary", "Tổng kết &\nRecall %",
                     fill=REMEMBERED_BG, border=REMEMBERED, title_color=REMEMBERED, title_size=11.5, sub_size=9.4)

    # Row 2: Shared Editor underneath Set List & Set Detail
    add_diagram_node(slide, 4.18, 4.04, 3.65, 0.88,
                     "6. EditorScreen (Dùng chung 4 chế độ)",
                     "Create/Edit Set  ·  Create/Edit Card  ·  Inline Validation",
                     fill=SURFACE_CARD, border=FORGOT, title_size=11.5, sub_size=9.5)

    # Main arrows
    add_connector(slide, 2.92, 2.91, 3.48, 2.91, color=LAVENDER)
    add_connector(slide, 5.58, 2.91, 6.14, 2.91, color=CYAN)
    add_connector(slide, 8.32, 2.91, 8.88, 2.91, color=REMEMBERED)
    add_connector(slide, 10.93, 2.91, 11.20, 2.91, color=REMEMBERED)

    # Return arrow from Summary -> Set Detail (Done)
    add_connector(slide, 11.89, 3.40, 11.89, 4.46, color=REMEMBERED, arrow_end=False)
    add_connector(slide, 11.89, 4.46, 8.08, 4.46, color=REMEMBERED, arrow_end=False)
    add_connector(slide, 8.08, 4.46, 8.08, 3.40, color=REMEMBERED, arrow_end=True)
    add_text(slide, "Done (quay về đúng Set gốc)", 8.50, 4.54, 3.30, 0.26,
             size=9.8, color=REMEMBERED, bold=True, align=PP_ALIGN.CENTER)

    # Arrows to Editor (from Set List & Set Detail)
    add_connector(slide, 4.78, 3.40, 4.78, 4.04, color=FORGOT, arrow_end=True, arrow_start=True)
    add_text(slide, "Create set", 3.78, 3.58, 0.94, 0.24, size=9.2, color=FORGOT, align=PP_ALIGN.RIGHT)
    add_connector(slide, 6.72, 3.40, 6.72, 4.04, color=FORGOT, arrow_end=True, arrow_start=True)
    add_text(slide, "Edit set / Card", 6.80, 3.58, 1.24, 0.24, size=9.2, color=FORGOT)

    # Profile switch loop (Set List -> Profile), clearly below title
    add_connector(slide, 4.53, 2.42, 4.53, 2.12, color=LAVENDER, arrow_end=False, dashed=True)
    add_connector(slide, 4.53, 2.12, 1.87, 2.12, color=LAVENDER, arrow_end=False, dashed=True)
    add_connector(slide, 1.87, 2.12, 1.87, 2.42, color=LAVENDER, arrow_end=True, dashed=True)
    add_text(slide, "Đổi / quản lý hồ sơ (Active profile)", 1.75, 1.86, 2.95, 0.22,
             size=9.4, color=LAVENDER, align=PP_ALIGN.CENTER)

    # Bottom 3 insight cards
    insights = [
        (
            "Khởi chạy thông minh",
            LAVENDER,
            "Đọc ID hồ sơ từ DataStore và xác thực trong Room: nếu hợp lệ mở thẳng Set List; nếu chưa chọn hoặc vừa xóa hồ sơ đang dùng, bắt buộc chọn tường minh kể cả khi chỉ còn 1 hồ sơ.",
        ),
        (
            "Gián đoạn & Khôi phục",
            CYAN,
            "Xoay màn hình giữ nguyên bản nháp Editor và thẻ đang mở đáp án. Nếu app bị đóng giữa chừng, các điểm đã chấm vẫn bền vững trong Room; thẻ chưa chấm giữ nguyên trạng thái sẵn sàng.",
        ),
        (
            "Xử lý hàng đợi rỗng & Lỗi",
            REMEMBERED,
            "Kiểm tra lại điều kiện thẻ ngay khi bấm Start study. Nếu hàng đợi rỗng, giữ người dùng ở Set Detail kèm giải thích rõ ràng; mọi lỗi đọc/ghi đều có nút Retry mà không mất dữ liệu đang nhập.",
        ),
    ]
    for i, (heading, col, text) in enumerate(insights):
        x = 0.55 + i * 4.18
        add_card(slide, x, 5.32, 3.88, 1.56, fill=SURFACE_DARK, border=BORDER, accent_left=col)
        add_text(slide, heading, x + 0.22, 5.44, 3.48, 0.30, size=13, color=col, bold=True)
        add_text(slide, text, x + 0.22, 5.76, 3.48, 1.02, size=11.0, color=TEXT_SECONDARY, line_spacing=1.18)


def build_slide_06_profiles_sets(prs):
    slide = new_slide(prs, 6)
    add_slide_chrome(
        slide,
        "Phần II · Chức năng và giao diện",
        "Quản lý hồ sơ người học & Danh sách bộ thẻ",
        "Hồ sơ cục bộ tách biệt hoàn toàn thư viện giữa các người dùng; danh sách bộ thẻ phản ánh tiến độ theo thời gian thực.",
        6,
    )

    # Phone 1: ProfileScreen
    add_phone_mockup(
        slide, SHOTS_DIR / "01_profiles.png",
        left=0.65, top=1.48, height=4.78,
        caption="ProfileScreen", caption_sub="UI-01 · Quản lý & chọn hồ sơ"
    )
    # Phone 2: SetListScreen
    add_phone_mockup(
        slide, SHOTS_DIR / "02_set_list.png",
        left=3.55, top=1.48, height=4.78,
        caption="SetListScreen", caption_sub="UI-03 · Bộ thẻ theo hồ sơ"
    )

    # Right explanation column
    add_card(slide, 6.50, 1.48, 6.28, 2.55, fill=SURFACE_DARK, border=BORDER, accent_left=LAVENDER)
    add_text(slide, "1. Quản lý hồ sơ cục bộ (ProfileScreen)", 6.76, 1.62, 5.80, 0.34,
             size=15, color=LAVENDER, bold=True)
    add_bullets(slide, [
        ("Đầy đủ CRUD cục bộ: ", "Tạo hồ sơ mới, chọn (Select), đổi tên trực tiếp (Rename) và xóa (Delete) có hộp thoại cảnh báo xóa toàn bộ bộ thẻ & lịch sử."),
        ("Gắn nhãn Active profile: ", "Hiển thị rõ hồ sơ đang kích hoạt và lưu ID bền vững vào Preferences DataStore."),
        ("Cô lập tuyệt đối: ", "Đổi sang 'Quốc Bảo' lập tức xóa sạch back stack cũ; bộ thẻ của 'Minh Anh' hoàn toàn ẩn và bị chặn ở tầng DAO."),
    ], 6.76, 2.02, 5.82, 1.90, size=12, color=TEXT_SECONDARY, bullet_color=LAVENDER, space_after=6)

    add_card(slide, 6.50, 4.24, 6.28, 2.55, fill=SURFACE_DARK, border=BORDER, accent_left=INDIGO)
    add_text(slide, "2. Danh sách bộ thẻ (SetListScreen)", 6.76, 4.38, 5.80, 0.34,
             size=15, color=CYAN, bold=True)
    add_bullets(slide, [
        ("Ngữ cảnh hồ sơ rõ ràng: ", "TopAppBar góc phải hiển thị 'Active profile: Minh Anh', chạm để chuyển hoặc quản lý hồ sơ."),
        ("Đếm thẻ theo ngày cục bộ: ", "Truy vấn SQL tổng hợp SetWithCounts hiển thị đồng thời tổng số thẻ và số thẻ ready to study hôm nay."),
        ("Tự động cập nhật (Reactive): ", "Quan sát Room bằng Flow và collectAsStateWithLifecycle(RESUMED) để tự làm mới khi thêm/xóa thẻ hoặc sang ngày mới."),
    ], 6.76, 4.78, 5.82, 1.90, size=12, color=TEXT_SECONDARY, bullet_color=CYAN, space_after=6)


def build_slide_07_detail_editor(prs):
    slide = new_slide(prs, 7)
    add_slide_chrome(
        slide,
        "Phần II · Chức năng và giao diện",
        "Chi tiết bộ thẻ & Trình soạn thảo dùng chung",
        "Hiển thị ngày ôn tiếp theo của từng thẻ; tái sử dụng một màn hình EditorScreen duy nhất cho cả Bộ thẻ và Thẻ.",
        7,
    )

    add_phone_mockup(
        slide, SHOTS_DIR / "03_set_detail.png",
        left=0.65, top=1.48, height=4.78,
        caption="SetDetailScreen", caption_sub="UI-06 · Thẻ & ngày ôn tiếp theo"
    )
    add_phone_mockup(
        slide, SHOTS_DIR / "04_editor_card.png",
        left=3.55, top=1.48, height=4.78,
        caption="EditorScreen", caption_sub="UI-05 · Dùng chung Set & Card"
    )

    # Right cards
    add_card(slide, 6.50, 1.48, 6.28, 2.55, fill=SURFACE_DARK, border=BORDER, accent_left=CYAN)
    add_text(slide, "1. Chi tiết bộ thẻ (SetDetailScreen)", 6.76, 1.62, 5.80, 0.34,
             size=15, color=CYAN, bold=True)
    add_bullets(slide, [
        ("Hai lối vào học tập rõ ràng: ", "Start study (chỉ bật khi có thẻ đủ điều kiện ôn hôm nay) và Start review (bật khi bộ có ≥ 1 thẻ, không đổi lịch)."),
        ("Minh bạch lịch Spaced Repetition: ", "Mỗi thẻ đã từng ôn hiển thị ngày hẹn tiếp theo (VD: Next review: Dec 14, 2026) định dạng theo locale thiết bị."),
        ("Menu Set actions an toàn: ", "Chứa Edit set và Delete set; hộp thoại xóa nêu rõ tên bộ thẻ và hệ quả xóa toàn bộ thẻ kèm lịch sử."),
    ], 6.76, 2.02, 5.82, 1.90, size=12, color=TEXT_SECONDARY, bullet_color=CYAN, space_after=6)

    add_card(slide, 6.50, 4.24, 6.28, 2.55, fill=SURFACE_DARK, border=BORDER, accent_left=FORGOT)
    add_text(slide, "2. Trình soạn thảo dùng chung (EditorScreen)", 6.76, 4.38, 5.80, 0.34,
             size=15, color=FORGOT, bold=True)
    add_bullets(slide, [
        ("Một màn hình — 4 chế độ: ", "Phân biệt bằng sealed interface EditorForm (Set / Card) và route args: Create Set, Edit Set, Add Card, Edit Card."),
        ("Kiểm tra hợp lệ tức thì: ", "Tên bộ 1–80 ký tự, mô tả ≤ 500 ký tự (trống lưu thành null), mỗi mặt thẻ 1–2.000 ký tự; nút Save chỉ bật khi hợp lệ."),
        ("Bảo toàn bản nháp & lịch ôn: ", "Dùng rememberSaveable giữ chữ đang gõ khi xoay màn hình hoặc lỗi ghi; hỏi xác nhận Discard; sửa nội dung thẻ giữ nguyên stage và dueDay."),
    ], 6.76, 4.78, 5.82, 1.90, size=12, color=TEXT_SECONDARY, bullet_color=FORGOT, space_after=6)


def build_slide_08_study_summary(prs):
    slide = new_slide(prs, 8)
    add_slide_chrome(
        slide,
        "Phần II · Chức năng và giao diện",
        "Học thẻ ghi nhớ & Tổng kết phiên học",
        "Áp dụng Active Recall: chỉ mở khóa đánh giá sau khi lật đáp án, lưu giao dịch an toàn và hiển thị tỷ lệ ghi nhớ.",
        8,
    )

    # 3 phones side-by-side
    add_phone_mockup(
        slide, SHOTS_DIR / "05_study_front.png",
        left=0.65, top=1.46, height=4.48,
        caption="1. Mặt trước (Front)", caption_sub="Khóa nút đánh giá trước khi lật"
    )
    add_connector(slide, 3.05, 3.65, 3.48, 3.65, color=LAVENDER, width_pt=2.2)

    add_phone_mockup(
        slide, SHOTS_DIR / "06_study_back.png",
        left=3.55, top=1.46, height=4.48,
        caption="2. Mặt sau (Back)", caption_sub="Bật ✕ Forgot & ✓ Remembered"
    )
    add_connector(slide, 5.95, 3.65, 6.38, 3.65, color=REMEMBERED, width_pt=2.2)

    add_phone_mockup(
        slide, SHOTS_DIR / "07_review_summary.png",
        left=6.45, top=1.46, height=4.48,
        caption="3. Review Summary", caption_sub="Reviewed 4 · Recall 75%"
    )

    # Right highlights panel
    add_card(slide, 9.05, 1.46, 3.73, 5.36, fill=SURFACE_DARK, border=BORDER, accent_top=REMEMBERED)
    add_text(slide, "Cơ chế vận hành thực tế", 9.28, 1.68, 3.30, 0.34,
             size=15, color=REMEMBERED, bold=True)
    add_bullets(slide, [
        ("Chụp hàng đợi cố định: ", "Lấy snapshot danh sách ID thẻ 1 lần lúc bắt đầu; giữ nguyên vị trí gốc (Card X of Y) và bỏ qua thẻ bị xóa."),
        ("Chạm thẻ để lật (Tap to flip): ", "Có thể lật qua lại nhiều lần; hai nút đánh giá mở khóa sau lần lộ đáp án đầu tiên."),
        ("An toàn khi lưu (Start study): ", "Khóa lật thẻ, đánh giá, Exit và Back lúc đang ghi Room; nếu lỗi ghi giữ nguyên mặt sau và hiện Retry."),
        ("Thích ứng màn hình ngang: ", "Dùng BoxWithConstraints tự chuyển bố cục ngang (Forgot | Card X of Y | Remembered)."),
        ("Tổng kết chuẩn xác: ", "Start study đọc từ review_logs đã cam kết; Start review đọc từ bộ nhớ phiên. Ẩn Recall % khi 0 lượt chấm."),
    ], 9.28, 2.12, 3.32, 4.55, size=11.4, color=TEXT_SECONDARY, bullet_color=REMEMBERED, space_after=8, line_spacing=1.18)


def build_slide_09_spaced_repetition(prs):
    slide = new_slide(prs, 9)
    add_slide_chrome(
        slide,
        "Phần II · Chức năng và giao diện",
        "Thuật toán Spaced Repetition đã triển khai",
        "Bậc thang khoảng cách cố định dựa trên ngày dương lịch cục bộ (LocalDate), cài đặt thuần Kotlin trong domain/ReviewRules.kt.",
        9,
    )

    # Top visual: 6-stage ladder diagram
    add_card(slide, 0.55, 1.44, 12.23, 1.98, fill=SURFACE_DARK, border=BORDER)
    add_text(slide, "BẬC THANG CHUYỂN TRẠNG THÁI (Remembered tăng bậc · Forgot reset về Stage 0, hẹn ngày mai)",
             0.78, 1.54, 11.5, 0.25, size=10.2, color=LAVENDER, bold=True)

    stages = [
        ("Stage 0", "Thẻ mới\ndueDay = null", SURFACE_CARD, TEXT_MUTED),
        ("Stage 1", "+1 ngày", SURFACE_CARD, CYAN),
        ("Stage 2", "+3 ngày", SURFACE_CARD, CYAN),
        ("Stage 3", "+7 ngày", SURFACE_CARD, LAVENDER),
        ("Stage 4", "+14 ngày", SURFACE_CARD, LAVENDER),
        ("Stage 5", "+30 ngày", SURFACE_CARD, REMEMBERED),
        ("Stage 6", "+60 ngày\n(Trần)", REMEMBERED_BG, REMEMBERED),
    ]
    sx = 0.78
    bw = 1.44
    gap = 0.28
    for i, (st, iv, bg, brd) in enumerate(stages):
        add_diagram_node(slide, sx, 1.88, bw, 0.86, st, iv, fill=bg, border=brd,
                         title_color=TEXT_PRIMARY if i < 6 else REMEMBERED,
                         title_size=11.5, sub_size=9.5, border_pt=1.5)
        if i < len(stages) - 1:
            add_connector(slide, sx + bw, 2.31, sx + bw + gap, 2.31, color=REMEMBERED, width_pt=1.8)
        sx += bw + gap

    # Forgot reset line below stages
    add_connector(slide, 11.82, 2.74, 11.82, 3.12, color=FORGOT, width_pt=1.6, arrow_end=False, dashed=True)
    add_connector(slide, 11.82, 3.12, 1.50, 3.12, color=FORGOT, width_pt=1.6, arrow_end=False, dashed=True)
    add_connector(slide, 1.50, 3.12, 1.50, 2.74, color=FORGOT, width_pt=1.6, arrow_end=True, dashed=True)
    add_text(slide, "✕ Forgot ở bất kỳ bậc nào  →  Stage 0  &  dueDate = reviewDate + 1 ngày (ngày mai)",
             3.20, 3.14, 7.20, 0.24, size=10.2, color=FORGOT, bold=True, align=PP_ALIGN.CENTER)

    # Bottom-left: Rules & Queue ordering & Overdue example
    add_card(slide, 0.55, 3.58, 5.95, 3.30, fill=SURFACE_DARK, border=BORDER, accent_left=CYAN)
    add_text(slide, "Nguyên lý lọc thẻ, xếp hàng đợi & xử lý quá hạn",
             0.80, 3.70, 5.55, 0.34, size=14, color=CYAN, bold=True)
    add_bullets(slide, [
        ("Điều kiện đủ chuẩn ôn: ", "dueDay == null (thẻ mới) HOẶC dueDay <= today (đến hạn / quá hạn) theo lịch cục bộ thiết bị."),
        ("Thứ tự hàng đợi (ReviewDao): ", "Ưu tiên thẻ quá hạn & đến hạn trước (dueDay ASC, id ASC), thẻ mới sau (createdAt ASC, id ASC)."),
        ("Tính từ ngày ôn thực tế: ", "Thẻ bậc 1 hạn 22/11 nhưng đến 24/11 mới ôn Remembered → lên bậc 2 và hẹn 27/11 (24/11 + 3 ngày)."),
        ("Bắt đầu Review không đổi lịch: ", "Start review lấy toàn bộ thẻ theo createdAt, id; không ghi review_logs và không đổi stage/dueDay."),
        ("Lưu trữ an toàn múi giờ: ", "dueDay lưu epoch day (Long?), reviewedAt lưu epoch ms; giữ nguyên lịch đã lưu khi đổi múi giờ."),
    ], 0.80, 4.08, 5.52, 2.70, size=11.3, color=TEXT_SECONDARY, bullet_color=CYAN, space_after=6, line_spacing=1.16)

    # Bottom-right: Real Kotlin code from domain/ReviewRules.kt (verbatim identifiers)
    code_rules = """private val rememberedIntervals = listOf(1L, 3L, 7L, 14L, 30L, 60L)
fun isEligibleForReview(dueDate: LocalDate?, today: LocalDate): Boolean =
    dueDate == null || dueDate <= today

fun nextReviewSchedule(
    currentStage: Int, grade: ReviewGrade, reviewDate: LocalDate
): ReviewSchedule {
    if (grade == ReviewGrade.FORGOT) {
        return ReviewSchedule(stage = 0, dueDate = reviewDate.plusDays(1))
    }
    val nextStage = (currentStage + 1).coerceAtMost(rememberedIntervals.size)
    val daysUntilReview = rememberedIntervals[nextStage - 1]
    return ReviewSchedule(nextStage, reviewDate.plusDays(daysUntilReview))
}"""
    add_code_block(slide, "domain/ReviewRules.kt", code_rules, 6.72, 3.58, 6.06, 3.30, font_size=8.6)


def build_slide_10_tech_stack(prs):
    slide = new_slide(prs, 10)
    add_slide_chrome(
        slide,
        "Phần III · Kiến trúc và công nghệ",
        "Công nghệ, Công cụ phát triển & Thư viện chính",
        "Toàn bộ phiên bản quản lý tập trung qua Gradle Version Catalog (gradle/libs.versions.toml), chạy 100% cục bộ.",
        10,
    )

    # Left: Build & Platform config card
    add_card(slide, 0.55, 1.48, 3.65, 5.36, fill=SURFACE_DARK, border=BORDER, accent_top=INDIGO)
    add_text(slide, "Cấu hình Build & Nền tảng", 0.78, 1.70, 3.20, 0.36,
             size=15, color=LAVENDER, bold=True)

    env_items = [
        ("Ngôn ngữ", "Kotlin 2.2.10 (Compose plugin)"),
        ("Build System", "Gradle 9.5.0 · Kotlin DSL · AGP 9.3.3"),
        ("Cấu trúc", "Single-module (:app), 32 file Kotlin"),
        ("Android SDK", "minSdk 24 · compileSdk / targetSdk 37"),
        ("JVM Bytecode", "Java 11 + Core Library Desugaring 2.1.5"),
        ("Codegen", "KSP 2.3.14 (Room compiler & schema)"),
        ("Quyền & Bảo mật", "Không xin quyền Internet · allowBackup=false"),
    ]
    ey = 2.16
    for k, v in env_items:
        add_text(slide, k, 0.78, ey, 3.20, 0.22, size=10.2, color=CYAN, bold=True)
        add_text(slide, v, 0.78, ey + 0.21, 3.20, 0.34, size=11.5, color=TEXT_PRIMARY)
        ey += 0.65

    # Right: Core Libraries Table
    headers = ["Thư viện", "Phiên bản", "Mục đích sử dụng trong FlashcardApp"]
    rows = [
        [
            ("Jetpack Compose BOM + Material 3", TEXT_PRIMARY, True, FONT_SANS),
            ("2026.02.01", LAVENDER, True, FONT_MONO),
            "Xây dựng toàn bộ 6 màn hình giao diện khai báo, Dark Theme, Scaffold, LazyColumn, AlertDialog.",
        ],
        [
            ("Navigation Compose", TEXT_PRIMARY, True, FONT_SANS),
            ("2.10.2", LAVENDER, True, FONT_MONO),
            "Điều hướng tập trung trong FlashcardNavHost (8 route đích có tham số LongType/StringType).",
        ],
        [
            ("Lifecycle Runtime & ViewModel", TEXT_PRIMARY, True, FONT_SANS),
            ("2.11.0", LAVENDER, True, FONT_MONO),
            "Quản lý 5 ViewModel, SavedStateHandle, và lắng nghe StateFlow an toàn vòng đời (collectAsStateWithLifecycle).",
        ],
        [
            ("Room Runtime + KSP Compiler", TEXT_PRIMARY, True, FONT_SANS),
            ("2.8.5", CYAN, True, FONT_MONO),
            "Lưu trữ quan hệ 4 bảng cục bộ, khóa ngoại CASCADE, chỉ mục, @Transaction và export schema v1.",
        ],
        [
            ("Preferences DataStore", TEXT_PRIMARY, True, FONT_SANS),
            ("1.3.0", REMEMBERED, True, FONT_MONO),
            "Lưu bất đồng bộ ID hồ sơ đang hoạt động (selected_profile_id) bền vững sau khi đóng ứng dụng.",
        ],
        [
            ("Kotlinx Coroutines Android / Test", TEXT_PRIMARY, True, FONT_SANS),
            ("1.10.2", PURPLE, True, FONT_MONO),
            "Xử lý bất đồng bộ bằng suspend, Flow, StateFlow, viewModelScope và kiểm thử với StandardTestDispatcher.",
        ],
        [
            ("Desugar JDK Libs", TEXT_PRIMARY, True, FONT_SANS),
            ("2.1.5", FORGOT, True, FONT_MONO),
            "Hỗ trợ API java.time (LocalDate, ZonedDateTime) chính xác trên thiết bị Android API 24–25.",
        ],
        [
            ("JUnit 4 + Compose UI Test", TEXT_PRIMARY, True, FONT_SANS),
            ("4.13.2 / BOM", GOLD, True, FONT_MONO),
            "24 JVM Unit Tests và 35 Room / DataStore / Compose Navigation Instrumentation Tests.",
        ],
    ]
    add_table(
        slide, headers, rows,
        left=4.42, top=1.48, width=8.36, height=5.36,
        col_widths=[2.62, 1.32, 4.42],
        header_size=11.2, cell_size=10.6,
    )


def build_slide_11_architecture(prs):
    slide = new_slide(prs, 11)
    add_slide_chrome(
        slide,
        "Phần III · Kiến trúc và công nghệ",
        "Kiến trúc tổng thể & Tổ chức mã nguồn",
        "Áp dụng mô hình MVVM + Repository Pattern + Manual DI bám sát khóa học — gọn nhẹ, không áp đặt Clean Architecture thừa.",
        11,
    )

    # Left: Layered Architecture Diagram (editable)
    add_card(slide, 0.55, 1.46, 7.65, 5.42, fill=SURFACE_DARK, border=BORDER)
    add_text(slide, "SƠ ĐỒ KIẾN TRÚC PHÂN TẦNG THỰC TẾ", 0.78, 1.58, 6.0, 0.26,
             size=10.5, color=LAVENDER, bold=True)

    # Layer 1: UI Layer
    add_rect(slide, 0.78, 1.92, 7.18, 1.66, fill=BG_HEADER, border=INDIGO, border_pt=1.3, radius=0.06)
    add_text(slide, "UI LAYER  (ui/)", 0.94, 1.98, 2.5, 0.24, size=10, color=LAVENDER, bold=True)
    add_diagram_node(slide, 0.94, 2.28, 2.25, 1.12,
                     "6 Compose Screens", "Stateless UI + @Preview\nMaterial 3 Dark Theme",
                     fill=SURFACE_CARD, border=LAVENDER, title_size=11.5, sub_size=9.5)
    add_diagram_node(slide, 3.42, 2.28, 2.08, 1.12,
                     "FlashcardNavHost", "Single NavHost · 8 routes\nBack-stack isolation",
                     fill=SURFACE_CARD, border=INDIGO, title_size=11.5, sub_size=9.5)
    add_diagram_node(slide, 5.72, 2.28, 2.08, 1.12,
                     "5 Screen ViewModels", "Sealed UiState · StateFlow\nviewModelScope + SSH",
                     fill=SURFACE_CARD, border=CYAN, title_size=11.5, sub_size=9.5)

    # Layer 2: Data Layer
    add_rect(slide, 0.78, 3.92, 5.05, 2.74, fill=BG_HEADER, border=REMEMBERED, border_pt=1.3, radius=0.06)
    add_text(slide, "DATA LAYER  (data/ · data/local/)", 0.94, 3.98, 3.6, 0.24, size=10, color=REMEMBERED, bold=True)
    add_diagram_node(slide, 0.94, 4.28, 4.72, 0.78,
                     "3 Repositories (Profile · Library · Review)",
                     "Kiểm tra đầu vào, điều phối DAO & DataStore, phơi bày Flow / suspend",
                     fill=SURFACE_CARD, border=REMEMBERED, title_size=11.2, sub_size=9.4)
    add_diagram_node(slide, 0.94, 5.34, 2.58, 1.12,
                     "3 Room DAOs + 4 Entities",
                     "FlashcardDatabase (SQLite)\nForeignKey CASCADE · @Transaction",
                     fill=SURFACE_CARD, border=CYAN, title_size=11.0, sub_size=9.3)
    add_diagram_node(slide, 3.74, 5.34, 1.92, 1.12,
                     "Preferences DataStore",
                     "profile_preferences\nselected_profile_id",
                     fill=SURFACE_CARD, border=GOLD, title_size=11.0, sub_size=9.3)

    # Side block: Pure Kotlin Rules + Manual DI
    add_diagram_node(slide, 6.02, 3.92, 1.94, 1.28,
                     "Pure Kotlin Rules\n(domain/)",
                     "ReviewRules.kt\nLibraryValidation.kt\n(0 phụ thuộc Android)",
                     fill=SURFACE_CARD, border=FORGOT, title_color=FORGOT, title_size=11.0, sub_size=9.3)
    add_diagram_node(slide, 6.02, 5.38, 1.94, 1.28,
                     "Manual DI (root)",
                     "FlashcardApplication\nAppContainer\nAppViewModelFactory",
                     fill=SURFACE_CARD, border=PURPLE, title_color=PURPLE, title_size=11.0, sub_size=9.3)

    # Connectors between layers
    add_connector(slide, 3.19, 2.84, 3.42, 2.84, color=LAVENDER, arrow_start=True, arrow_end=True)
    add_connector(slide, 5.50, 2.84, 5.72, 2.84, color=CYAN, arrow_start=True, arrow_end=True)
    # ViewModels -> Repositories
    add_connector(slide, 4.80, 3.58, 4.80, 4.28, color=REMEMBERED, width_pt=2.0)
    # Repositories -> DAOs & DataStore
    add_connector(slide, 2.23, 5.06, 2.23, 5.34, color=CYAN)
    add_connector(slide, 4.70, 5.06, 4.70, 5.34, color=GOLD)
    # Data -> Domain Rules
    add_connector(slide, 5.66, 4.58, 6.02, 4.58, color=FORGOT, dashed=True)

    # Right: Actual Package Structure & Component Roles
    add_card(slide, 8.42, 1.46, 4.36, 5.42, fill=SURFACE_DARK, border=BORDER, accent_top=CYAN)
    add_text(slide, "Cấu trúc gói mã nguồn", 8.64, 1.64, 3.95, 0.30,
             size=14.5, color=CYAN, bold=True)
    add_text(slide, "app/src/main/java/com/example/flashcardapp", 8.64, 1.96, 3.98, 0.24,
             size=8.6, color=LAVENDER, font=FONT_MONO)

    pkg_tree = """├─ FlashcardApplication.kt
├─ MainActivity.kt
├─ AppContainer.kt
├─ AppViewModelFactory.kt
├─ data/
│  ├─ ProfileRepository.kt
│  ├─ LibraryRepository.kt
│  ├─ ReviewRepository.kt
│  └─ local/
│     ├─ FlashcardDatabase.kt
│     ├─ Profile.kt · StudySet.kt
│     ├─ Flashcard.kt · ReviewLog.kt
│     └─ ProfileDao · LibraryDao · ReviewDao
├─ domain/
│  ├─ ReviewRules.kt
│  └─ LibraryValidation.kt
└─ ui/
   ├─ navigation/FlashcardNavHost.kt
   ├─ profile/ (Screen + ViewModel)
   ├─ library/ (SetList, SetDetail, Editor)
   ├─ study/   (GradedStudy, ReviewSummary)
   └─ theme/   (Color, Theme, Type)"""
    add_text(slide, pkg_tree, 8.62, 2.26, 4.02, 4.50,
             size=9.3, color=TEXT_PRIMARY, font=FONT_MONO, line_spacing=1.15)


def build_slide_12_udf_di(prs):
    slide = new_slide(prs, 12)
    add_slide_chrome(
        slide,
        "Phần III · Kiến trúc và công nghệ",
        "Luồng dữ liệu một chiều (UDF) & Manual Dependency Injection",
        "Trạng thái chảy một chiều từ tầng lưu trữ lên UI; mọi phụ thuộc được khởi tạo tường minh qua AppContainer và Factory.",
        12,
    )

    # TOP HALF: UDF Diagram
    add_card(slide, 0.55, 1.44, 12.23, 2.62, fill=SURFACE_DARK, border=BORDER)
    add_text(slide, "1. LUỒNG DỮ LIỆU MỘT CHIỀU (UNIDIRECTIONAL DATA FLOW)",
             0.78, 1.56, 8.0, 0.25, size=10.5, color=LAVENDER, bold=True)

    # 4 main boxes in horizontal pipeline
    add_diagram_node(slide, 0.85, 2.02, 2.35, 1.42,
                     "Compose Screen\n(Stateless UI)",
                     "collectAsStateWithLifecycle()\nGửi callbacks: onFlip, onGrade...",
                     fill=SURFACE_CARD, border=LAVENDER, title_size=11.5, sub_size=9.5)
    add_diagram_node(slide, 3.85, 2.02, 2.55, 1.42,
                     "Screen ViewModel",
                     "StateFlow<SealedUiState>\nviewModelScope.launch { ... }",
                     fill=SURFACE_CARD, border=INDIGO, title_size=11.5, sub_size=9.5)
    add_diagram_node(slide, 7.05, 2.02, 2.40, 1.42,
                     "Repository",
                     "Validate & Scope theo\nprofileId / setId gốc",
                     fill=SURFACE_CARD, border=CYAN, title_size=11.5, sub_size=9.5)
    add_diagram_node(slide, 10.10, 2.02, 2.40, 1.42,
                     "Room Database &\nDataStore",
                     "Flow<List<...>> reactive\n@Transaction nguyên tử",
                     fill=SURFACE_CARD, border=REMEMBERED, title_size=11.5, sub_size=9.5)

    # Top path: Events (Left -> Right)
    add_connector(slide, 3.20, 2.42, 3.85, 2.42, color=FORGOT, width_pt=2.0)
    add_connector(slide, 6.40, 2.42, 7.05, 2.42, color=FORGOT, width_pt=2.0)
    add_connector(slide, 9.45, 2.42, 10.10, 2.42, color=FORGOT, width_pt=2.0)
    add_text(slide, "Events", 3.18, 2.14, 0.70, 0.24, size=9.2, color=FORGOT, bold=True, align=PP_ALIGN.CENTER)
    add_text(slide, "suspend", 6.38, 2.14, 0.70, 0.24, size=9.2, color=FORGOT, bold=True, align=PP_ALIGN.CENTER)
    add_text(slide, "SQL/Edit", 9.42, 2.14, 0.72, 0.24, size=9.2, color=FORGOT, bold=True, align=PP_ALIGN.CENTER)

    # Bottom path: State / Flow (Right -> Left)
    add_connector(slide, 10.10, 3.06, 9.45, 3.06, color=REMEMBERED, width_pt=2.0)
    add_connector(slide, 7.05, 3.06, 6.40, 3.06, color=REMEMBERED, width_pt=2.0)
    add_connector(slide, 3.85, 3.06, 3.20, 3.06, color=REMEMBERED, width_pt=2.0)
    add_text(slide, "Flow", 9.45, 3.12, 0.65, 0.24, size=9.2, color=REMEMBERED, bold=True, align=PP_ALIGN.CENTER)
    add_text(slide, "Flow", 6.40, 3.12, 0.65, 0.24, size=9.2, color=REMEMBERED, bold=True, align=PP_ALIGN.CENTER)
    add_text(slide, "UiState", 3.20, 3.12, 0.65, 0.24, size=9.2, color=REMEMBERED, bold=True, align=PP_ALIGN.CENTER)

    add_text(
        slide,
        "State đi xuống (Room/DataStore → Flow → StateFlow → Compose)  |  Events đi lên (User Action → Callback → ViewModel → suspend Write)",
        0.85, 3.64, 11.65, 0.28, size=11, color=TEXT_SECONDARY, align=PP_ALIGN.CENTER, italic=True
    )

    # BOTTOM HALF: Manual DI Wiring + Lifecycle State Management
    add_card(slide, 0.55, 4.24, 7.45, 2.64, fill=SURFACE_DARK, border=BORDER, accent_left=PURPLE)
    add_text(slide, "2. MANUAL DEPENDENCY INJECTION (Không dùng Hilt/Dagger)",
             0.80, 4.38, 7.0, 0.28, size=11.5, color=PURPLE, bold=True)

    add_diagram_node(slide, 0.85, 4.82, 2.00, 1.10,
                     "FlashcardApplication", "lazy container\nSingleton DB + DataStore",
                     fill=SURFACE_CARD, border=PURPLE, title_size=10.8, sub_size=9.2)
    add_diagram_node(slide, 3.25, 4.82, 2.05, 1.10,
                     "AppContainer", "Tiêm DAO & DataStore\nvào 3 Repositories",
                     fill=SURFACE_CARD, border=INDIGO, title_size=10.8, sub_size=9.2)
    add_diagram_node(slide, 5.70, 4.82, 2.05, 1.10,
                     "AppViewModelFactory", "viewModelFactory {}\ncreateSavedStateHandle()",
                     fill=SURFACE_CARD, border=CYAN, title_size=10.8, sub_size=9.2)

    add_connector(slide, 2.85, 5.37, 3.25, 5.37, color=PURPLE, width_pt=1.8)
    add_connector(slide, 5.30, 5.37, 5.70, 5.37, color=CYAN, width_pt=1.8)

    add_text(slide, "Kiểm chứng bằng AppContainerTest: defaultViewModelCreationExtras trỏ đúng container duy nhất của Application.",
             0.85, 6.12, 6.95, 0.58, size=11, color=TEXT_SECONDARY)

    add_card(slide, 8.20, 4.24, 4.58, 2.64, fill=SURFACE_DARK, border=BORDER, accent_left=REMEMBERED)
    add_text(slide, "3. Phân tách quản lý trạng thái", 8.44, 4.38, 4.15, 0.30,
             size=13, color=REMEMBERED, bold=True)
    add_bullets(slide, [
        ("ViewModel (StateFlow): ", "Dữ liệu nghiệp vụ, hàng đợi học thẻ, trạng thái Loading/Error/Ready sống sót khi xoay màn hình."),
        ("Composable (rememberSaveable): ", "UI-only state: bản nháp đang gõ trong Editor, hộp thoại xác nhận xóa/thoát/hủy."),
        ("DataStore + Room: ", "Trạng thái bền vững xuyên suốt process death và khởi động lại thiết bị."),
    ], 8.44, 4.74, 4.16, 2.00, size=11.2, color=TEXT_SECONDARY, bullet_color=REMEMBERED, space_after=7, line_spacing=1.18)


def build_slide_13_navigation(prs):
    slide = new_slide(prs, 13)
    add_slide_chrome(
        slide,
        "Phần III · Kiến trúc và công nghệ",
        "Cấu trúc điều hướng (Navigation Compose)",
        "Một FlashcardNavHost duy nhất định nghĩa 8 route đích định kiểu rõ ràng và kiểm soát chặt cô lập hồ sơ.",
        13,
    )

    # Left: Navigation Graph (8 routes)
    add_card(slide, 0.55, 1.44, 8.10, 5.44, fill=SURFACE_DARK, border=BORDER)
    add_text(slide, "NAVIGATION GRAPH THỰC TẾ  (ui/navigation/FlashcardNavHost.kt)",
             0.78, 1.56, 7.6, 0.26, size=10.5, color=LAVENDER, bold=True)

    # Start destination
    add_diagram_node(slide, 0.80, 2.02, 2.15, 0.90,
                     "profiles", "startDestination\nProfileScreen",
                     fill=SURFACE_CARD, border=LAVENDER, title_size=11.5, sub_size=9.5)

    # Set List
    add_diagram_node(slide, 3.45, 2.02, 2.30, 0.90,
                     "set_list/{profileId}", "LongType · SetListScreen",
                     fill=SURFACE_CARD, border=INDIGO, title_size=11.2, sub_size=9.5)

    # Set Detail
    add_diagram_node(slide, 6.25, 2.02, 2.18, 0.90,
                     "set_detail/\n{profileId}/{setId}", "LongType × 2 · SetDetail",
                     fill=SURFACE_CARD, border=CYAN, title_size=10.8, sub_size=9.2)

    # Create Set (under Set List)
    add_diagram_node(slide, 1.05, 3.55, 2.38, 0.82,
                     "create_set/{profileId}", "EditorDestination (Set mới)",
                     fill=SURFACE_CARD, border=FORGOT, title_size=10.5, sub_size=9.2)

    # Edit Set / Create Card / Edit Card (3 editor routes under Set Detail)
    add_diagram_node(slide, 3.68, 3.55, 2.38, 0.82,
                     "edit_set/{pId}/{setId}", "EditorDestination (Sửa Set)",
                     fill=SURFACE_CARD, border=FORGOT, title_size=10.5, sub_size=9.2)
    add_diagram_node(slide, 1.05, 4.60, 2.38, 0.82,
                     "create_card/{pId}/{cSetId}", "EditorDestination (Thêm thẻ)",
                     fill=SURFACE_CARD, border=FORGOT, title_size=10.3, sub_size=9.2)
    add_diagram_node(slide, 3.68, 4.60, 2.38, 0.82,
                     "edit_card/{pId}/{cSetId}/{cId}", "EditorDestination (Sửa/Xóa thẻ)",
                     fill=SURFACE_CARD, border=FORGOT, title_size=9.9, sub_size=9.2)

    # Graded Study + Review Summary (right bottom)
    add_diagram_node(slide, 6.25, 3.55, 2.18, 1.12,
                     "graded_study/\n{pId}/{setId}/{mode}", "mode = Study | Review\nGradedStudyScreen",
                     fill=SURFACE_CARD, border=REMEMBERED, title_size=10.5, sub_size=9.2)
    add_diagram_node(slide, 6.25, 5.15, 2.18, 0.90,
                     "ReviewSummaryScreen", "Render tại chỗ khi state là\nGradedStudyUiState.Finished",
                     fill=REMEMBERED_BG, border=REMEMBERED, title_color=REMEMBERED, title_size=10.8, sub_size=9.0)

    # Connectors
    add_connector(slide, 2.95, 2.47, 3.45, 2.47, color=LAVENDER, arrow_start=True, arrow_end=True)
    add_connector(slide, 5.75, 2.47, 6.25, 2.47, color=CYAN)
    add_connector(slide, 4.60, 2.92, 2.24, 3.55, color=FORGOT)
    add_connector(slide, 6.80, 2.92, 4.87, 3.55, color=FORGOT)
    add_connector(slide, 7.34, 2.92, 7.34, 3.55, color=REMEMBERED)
    add_connector(slide, 7.34, 4.67, 7.34, 5.15, color=REMEMBERED)

    # Grouping note for 4 Editor routes
    add_text(slide, "↑ 4 route đích cùng dùng chung EditorDestination & EditorScreen (nhận ID qua SavedStateHandle)",
             0.82, 5.64, 5.30, 0.44, size=9.8, color=FORGOT, italic=True)
    add_text(slide, "Done / Back → popBackStack() quay về đúng SetDetail gốc",
             0.82, 6.32, 7.60, 0.30, size=10.2, color=REMEMBERED, bold=True)

    # Right column: Key navigation mechanisms
    add_card(slide, 8.85, 1.44, 3.93, 5.44, fill=SURFACE_DARK, border=BORDER, accent_top=INDIGO)
    add_text(slide, "Cơ chế bảo vệ điều hướng", 9.08, 1.66, 3.50, 0.34,
             size=15, color=LAVENDER, bold=True)
    add_bullets(slide, [
        ("Đồng bộ & Cô lập hồ sơ: ", "LaunchedEffect so sánh stackProfileId với activeProfileId. Khi đổi hoặc xóa hồ sơ, tự gọi popUpTo(graph.id) { inclusive = true } xóa sạch back stack cũ."),
        ("Chống mở trùng màn hình: ", "Mọi thao tác navigate sang đích mới đều đặt launchSingleTop = true."),
        ("Phòng thủ route ngoại lai: ", "Kiểm tra routeProfileId == activeProfileId và xử lý trạng thái Unavailable (bộ/thẻ đã xóa) để tự quay về Set List."),
        ("Chặn Back khi đang lưu: ", "GradedStudyScreen & EditorScreen dùng BackHandler vô hiệu hóa nút Back hệ thống lúc đang ghi Room."),
        ("Kiểm chứng tự động: ", "12 bài Compose Navigation Test (Profile, Library, Study) kiểm tra đầy đủ back stack & route fallback."),
    ], 9.08, 2.08, 3.50, 4.65, size=11.5, color=TEXT_SECONDARY, bullet_color=LAVENDER, space_after=9, line_spacing=1.18)


def build_slide_14_database(prs):
    slide = new_slide(prs, 14)
    add_slide_chrome(
        slide,
        "Phần III · Kiến trúc và công nghệ",
        "Cấu trúc cơ sở dữ liệu Room (ERD & Schema v1)",
        "4 bảng chuẩn hóa với toàn vẹn tham chiếu ON DELETE CASCADE, chỉ mục tổ hợp và khóa chính chống trùng lặp.",
        14,
    )

    # Helper to draw an ERD table card
    def add_erd_entity(x, y, w, h, table_name, accent, columns):
        add_rect(slide, x, y, w, h, fill=SURFACE_DARK, border=accent, border_pt=1.5, rounded=True, radius=0.05)
        add_rect(slide, x + 0.01, y + 0.01, w - 0.02, 0.42, fill=SURFACE_CARD, border=None, rounded=False)
        add_text(slide, table_name, x + 0.12, y + 0.08, w - 0.24, 0.28,
                 size=12.5, color=accent, bold=True, font=FONT_MONO, align=PP_ALIGN.CENTER)

        cy = y + 0.50
        for badge, col_name, col_type in columns:
            if badge:
                bcol = GOLD if "PK" in badge else (CYAN if "FK" in badge else TEXT_MUTED)
                add_text(slide, badge, x + 0.08, cy, 0.58, 0.26, size=8.8, color=bcol, bold=True, font=FONT_MONO)
            add_text(slide, col_name, x + 0.68, cy, w - 1.56, 0.26, size=10.0, color=TEXT_PRIMARY, font=FONT_MONO)
            add_text(slide, col_type, x + w - 0.90, cy, 0.82, 0.26, size=9.2, color=TEXT_MUTED, font=FONT_MONO, align=PP_ALIGN.RIGHT)
            cy += 0.29

    # 4 ERD entities in clean horizontal flow with spacious gaps for CASCADE
    add_erd_entity(0.55, 1.50, 2.52, 1.72, "profiles", LAVENDER, [
        ("PK", "id", "LONG AI"),
        ("", "displayName", "TEXT"),
        ("", "createdAt", "LONG"),
    ])

    add_erd_entity(3.62, 1.50, 2.66, 2.00, "study_sets", LAVENDER, [
        ("PK", "id", "LONG AI"),
        ("FK", "ownerId", "LONG"),
        ("", "name", "TEXT"),
        ("", "description", "TEXT?"),
    ])

    add_erd_entity(6.83, 1.50, 2.78, 2.86, "flashcards", CYAN, [
        ("PK", "id", "LONG AI"),
        ("FK", "setId", "LONG"),
        ("", "front", "TEXT"),
        ("", "back", "TEXT"),
        ("", "createdAt", "LONG"),
        ("", "stage", "INT = 0"),
        ("", "dueDay", "LONG?"),
    ])

    add_erd_entity(10.16, 1.50, 2.62, 2.00, "review_logs", REMEMBERED, [
        ("PK", "sessionId", "TEXT"),
        ("PK,FK", "cardId", "LONG"),
        ("", "grade", "TEXT"),
        ("", "reviewedAt", "LONG"),
    ])

    # Relationship connectors with 1:N & CASCADE labels
    add_connector(slide, 3.07, 2.34, 3.62, 2.34, color=LAVENDER, width_pt=2.0)
    add_text(slide, "1 : N", 3.07, 2.08, 0.55, 0.22, size=8.6, color=LAVENDER, bold=True, align=PP_ALIGN.CENTER)
    add_text(slide, "CASCADE", 3.02, 2.40, 0.65, 0.20, size=7.6, color=FORGOT, bold=True, align=PP_ALIGN.CENTER)

    add_connector(slide, 6.28, 2.34, 6.83, 2.34, color=CYAN, width_pt=2.0)
    add_text(slide, "1 : N", 6.28, 2.08, 0.55, 0.22, size=8.6, color=CYAN, bold=True, align=PP_ALIGN.CENTER)
    add_text(slide, "CASCADE", 6.23, 2.40, 0.65, 0.20, size=7.6, color=FORGOT, bold=True, align=PP_ALIGN.CENTER)

    add_connector(slide, 9.61, 2.34, 10.16, 2.34, color=REMEMBERED, width_pt=2.0)
    add_text(slide, "1 : N", 9.61, 2.08, 0.55, 0.22, size=8.6, color=REMEMBERED, bold=True, align=PP_ALIGN.CENTER)
    add_text(slide, "CASCADE", 9.56, 2.40, 0.65, 0.20, size=7.6, color=FORGOT, bold=True, align=PP_ALIGN.CENTER)

    # Bottom technical detail cards (3 columns)
    cards = [
        (
            "4 Secondary Indexes tối ưu truy vấn",
            CYAN,
            [
                ("study_sets: ", "(ownerId) — lọc bộ thẻ theo hồ sơ."),
                ("flashcards #1: ", "(setId, createdAt, id) — danh sách & review."),
                ("flashcards #2: ", "(setId, dueDay, id) — hàng đợi Start study."),
                ("review_logs: ", "(cardId) — hỗ trợ CASCADE & đếm phiên."),
            ],
        ),
        (
            "Ràng buộc & Chống dữ liệu bẩn",
            REMEMBERED,
            [
                ("Composite PK (sessionId, cardId): ", "Ngăn ghi đúp 2 lượt chấm cho 1 thẻ trong 1 phiên."),
                ("ON DELETE CASCADE: ", "Xóa Profile / Set / Card tự động xóa bản ghi con & log."),
                ("Kiểm tra sở hữu SQL: ", "Mọi truy vấn đều JOIN/subquery theo ownerId = :profileId."),
            ],
        ),
        (
            "Schema Export & Kiểu thời gian",
            GOLD,
            [
                ("exportSchema = true: ", "Xuất app/schemas/.../1.json (hash f4090c94...) hỗ trợ migration."),
                ("dueDay: Long? (epoch day): ", "Ngày dương lịch độc lập giờ/phút; null = thẻ mới."),
                ("reviewedAt: Long (epoch ms): ", "Thời điểm thực tế chấm điểm phục vụ kiểm tra."),
            ],
        ),
    ]
    for i, (heading, col, bullets) in enumerate(cards):
        x = 0.55 + i * 4.18
        add_card(slide, x, 4.56, 3.88, 2.34, fill=SURFACE_DARK, border=BORDER, accent_left=col)
        add_text(slide, heading, x + 0.20, 4.68, 3.55, 0.28, size=12.2, color=col, bold=True)
        add_bullets(slide, bullets, x + 0.20, 5.00, 3.55, 1.82, size=10.3, color=TEXT_SECONDARY,
                    bullet_color=col, space_after=4, line_spacing=1.14)


def build_slide_15_course_compose(prs):
    slide = new_slide(prs, 15)
    add_slide_chrome(
        slide,
        "Phần IV · Vận dụng kiến thức khóa học Android Development With Compose",
        "1. Jetpack Compose, Material 3 & State Hoisting",
        "Đối chiếu Unit 1–3: Giao diện khai báo, tách Composable stateless, rememberSaveable (Inventory) & Material Theme.",
        15,
    )

    # Left structured analysis (Points 1, 2, 3, 5, 6)
    add_card(slide, 0.55, 1.46, 5.50, 5.42, fill=SURFACE_DARK, border=BORDER, accent_left=LAVENDER)
    sections = [
        ("Kiến thức khóa học", LAVENDER,
         "Xây dựng UI khai báo với Composable functions, Material 3 Theme, State Hoisting (đưa state lên caller), rememberSaveable và @Preview."),
        ("Áp dụng trong FlashcardApp", CYAN,
         "Toàn bộ 6 màn hình viết dạng stateless nhận uiState + callbacks; giữ UI-only state (dialog, bản nháp đang gõ) bằng rememberSaveable. Dark Theme đạt tương phản ≥ 4.5:1 (NFR-04)."),
        ("File & Hàm thực tế", GOLD,
         "ui/study/GradedStudyScreen.kt (GradedStudyScreen, StudyCard)\nui/theme/Theme.kt & Color.kt (FlashcardAppTheme)"),
        ("Vai trò đoạn mã bên phải", TEXT_PRIMARY,
         "Màn hình không giữ ViewModel mà nhận uiState cùng 4 callback; showExitConfirmation sống sót khi xoay máy qua rememberSaveable; BoxWithConstraints tự thích ứng bố cục dọc/ngang."),
        ("Lợi ích đạt được", REMEMBERED,
         "Tách biệt hoàn toàn hiển thị và logic, dễ kiểm tra mọi trạng thái bằng @Preview (Loading, Error, Landscape 130%) và tái sử dụng cao."),
    ]
    sy = 1.58
    for heading, col, body in sections:
        add_text(slide, heading.upper(), 0.80, sy, 5.05, 0.22, size=9.5, color=col, bold=True)
        h_box = 0.62 if "\n" not in body else 0.52
        if len(body) > 135:
            h_box = 0.90
        elif len(body) > 105:
            h_box = 0.78
        add_text(slide, body, 0.80, sy + 0.21, 5.05, h_box, size=11.0, color=TEXT_SECONDARY, line_spacing=1.16)
        sy += h_box + 0.28

    # Right: Real verbatim code from GradedStudyScreen.kt
    code_screen = """@Composable
fun GradedStudyScreen(
    mode: StudyMode, uiState: GradedStudyUiState,
    onFlip: () -> Unit, onGrade: (ReviewGrade) -> Unit,
    onRetry: () -> Unit, onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExitConfirmation by rememberSaveable { mutableStateOf(false) }
    val gradeStatus = if (uiState is GradedStudyUiState.Ready) {
        uiState.gradeStatus
    } else {
        StudyGradeStatus.Idle
    }
    val saving = gradeStatus == StudyGradeStatus.Saving
    BackHandler(onBack = ::requestExit)
}"""
    add_code_block(slide, "ui/study/GradedStudyScreen.kt", code_screen, 6.26, 1.46, 6.52, 3.92, font_size=8.8)

    # Mini color contrast showcase card below code
    add_card(slide, 6.26, 5.56, 6.52, 1.32, fill=SURFACE_CARD, border=BORDER, accent_left=REMEMBERED)
    add_text(slide, "FlashcardAppTheme (ui/theme/Color.kt · Theme.kt)", 6.50, 5.66, 6.0, 0.26,
             size=11.5, color=LAVENDER, bold=True)
    swatches = [
        ("Navy", BG_NAVY, TEXT_PRIMARY),
        ("CardSurface", SURFACE_ELEV, TEXT_PRIMARY),
        ("Indigo", INDIGO, WHITE),
        ("Lavender", LAVENDER, BG_NAVY),
        ("Remembered", REMEMBERED, BG_NAVY),
        ("Forgot", FORGOT, BG_NAVY),
    ]
    swx = 6.50
    for name, bgc, fgc in swatches:
        add_pill(slide, name, swx, 6.02, 0.96, 0.34, fill=bgc, color=fgc, size=8.8, border=BORDER_BRIGHT)
        swx += 1.03
    add_text(slide, "Độ tương phản đo thực tế: 5.60:1 (Remembered) đến 17.34:1 (Text/Navy) — vượt chuẩn 4.5:1.",
             6.50, 6.46, 6.10, 0.28, size=10.2, color=TEXT_SECONDARY)


def build_slide_16_course_viewmodel(prs):
    slide = new_slide(prs, 16)
    add_slide_chrome(
        slide,
        "Phần IV · Vận dụng kiến thức khóa học Android Development With Compose",
        "2. ViewModel, Sealed UI State & Unidirectional Data Flow",
        "Đối chiếu Unit 4 (Unscramble & Mars Photos): StateFlow bất biến, Sealed Interface cho trạng thái loại trừ lẫn nhau.",
        16,
    )

    # Left analysis panel
    add_card(slide, 0.55, 1.46, 5.35, 5.42, fill=SURFACE_DARK, border=BORDER, accent_left=CYAN)
    sections = [
        ("Kiến thức khóa học", LAVENDER,
         "Tách logic trạng thái màn hình sang ViewModel, dùng StateFlow phơi bày UI State bất biến và Sealed Interface mô tả các trạng thái rời nhau (Mars Photos)."),
        ("Áp dụng trong FlashcardApp", CYAN,
         "Cả 5 màn hình động (Profile, SetList, SetDetail, Editor, GradedStudy) đều khai báo sealed interface UiState riêng đặt cạnh screen, chỉ cập nhật qua MutableStateFlow riêng tư."),
        ("File & Class thực tế", GOLD,
         "ui/study/GradedStudyScreen.kt (GradedStudyUiState)\nui/study/GradedStudyViewModel.kt (flip, rate, uiState)"),
        ("Vai trò đoạn mã bên phải", TEXT_PRIMARY,
         "6 nhánh state (Loading, Error, Empty, Closed, Finished, Ready) loại trừ lẫn nhau. Hàm flip() chặn thao tác khi đang Saving và tạo state mới qua copy(), bật answerRevealed = true."),
        ("Lợi ích đạt được", REMEMBERED,
         "Triệt tiêu trạng thái mâu thuẫn (không thể vừa Loading vừa Ready), giữ nguyên thẻ đang lật khi xoay màn hình và tạo luồng UDF dễ debug."),
    ]
    sy = 1.60
    for heading, col, body in sections:
        add_text(slide, heading.upper(), 0.80, sy, 4.90, 0.22, size=9.5, color=col, bold=True)
        h_box = 0.68 if "\n" not in body else 0.54
        if len(body) > 135:
            h_box = 0.84
        add_text(slide, body, 0.80, sy + 0.21, 4.90, h_box, size=11.2, color=TEXT_SECONDARY, line_spacing=1.18)
        sy += h_box + 0.26

    # Right: Two real code blocks stacked (crisp 10-12 lines each, zero wrap)
    code_state = """sealed interface GradedStudyUiState {
    object Loading : GradedStudyUiState
    object Error : GradedStudyUiState
    object Empty : GradedStudyUiState
    object Closed : GradedStudyUiState
    data class Finished(val counts: SessionCounts) : GradedStudyUiState
    data class Ready(
        val cardText: String, val face: StudyCardFace,
        val position: Int, val queueSize: Int,
        val ratedCount: Int, val answerRevealed: Boolean,
        val gradeStatus: StudyGradeStatus = StudyGradeStatus.Idle
    ) : GradedStudyUiState
}"""
    add_code_block(slide, "ui/study/GradedStudyScreen.kt", code_state, 6.12, 1.46, 6.66, 2.66, font_size=8.6)

    code_vm = """private val _uiState =
    MutableStateFlow<GradedStudyUiState>(GradedStudyUiState.Loading)
val uiState: StateFlow<GradedStudyUiState> = _uiState.asStateFlow()
fun flip() {
    val state = _uiState.value
    if (state !is GradedStudyUiState.Ready ||
        state.gradeStatus == StudyGradeStatus.Saving) return
    val card = currentCard ?: return
    _uiState.value = when (state.face) {
        StudyCardFace.Front -> state.copy(
            cardText = card.back, face = StudyCardFace.Back, answerRevealed = true)
        StudyCardFace.Back -> state.copy(cardText = card.front, face = StudyCardFace.Front)
    }
}"""
    add_code_block(slide, "ui/study/GradedStudyViewModel.kt", code_vm, 6.12, 4.24, 6.66, 2.64, font_size=8.3)


def build_slide_17_course_nav_di(prs):
    slide = new_slide(prs, 17)
    add_slide_chrome(
        slide,
        "Phần IV · Vận dụng kiến thức khóa học Android Development With Compose",
        "3. Navigation Compose (Cupcake) & Manual DI (Mars Photos)",
        "Kết hợp Single NavHost + navigation callbacks với AppContainer, ViewModelProvider.Factory và SavedStateHandle.",
        17,
    )

    # Top summary strip (points 1, 2, 3, 6)
    add_card(slide, 0.55, 1.44, 12.23, 1.42, fill=SURFACE_DARK, border=BORDER, accent_left=INDIGO)
    cols = [
        ("Kiến thức khóa học", LAVENDER,
         "Cupcake: Single NavHost + truyền callbacks xuống Screen.\nMars Photos & Inventory: AppContainer + ViewModelFactory + createSavedStateHandle()."),
        ("Áp dụng & Phát triển thêm", CYAN,
         "AppContainer tiêm trực tiếp DAO/DataStore; AppViewModelFactory khởi tạo 5 ViewModel. FlashcardNavHost mở rộng bằng LaunchedEffect đồng bộ & xóa sạch back stack khi đổi hồ sơ."),
        ("Lợi ích thực tế", REMEMBERED,
         "Màn hình độc lập với NavController; không cần cấu hình Hilt phức tạp; cực kỳ dễ tiêm in-memory Room DB vào FlashcardNavHost khi viết Compose Navigation Test."),
    ]
    for i, (h, col, txt) in enumerate(cols):
        cx = 0.80 + i * 4.02
        add_text(slide, h.upper(), cx, 1.56, 3.82, 0.22, size=9.5, color=col, bold=True)
        add_text(slide, txt, cx, 1.80, 3.82, 0.96, size=10.8, color=TEXT_SECONDARY, line_spacing=1.18)

    # Bottom-left: Manual DI code (AppContainer + AppViewModelFactory, clean indentation)
    code_di = """class AppContainer(
    database: FlashcardDatabase, dataStore: DataStore<Preferences>
) {
    val profileRepository = ProfileRepository(database.profileDao(), dataStore)
    val libraryRepository = LibraryRepository(database.libraryDao())
    val reviewRepository = ReviewRepository(database.reviewDao())
}
// AppViewModelFactory.kt
val Factory: ViewModelProvider.Factory = viewModelFactory {
    initializer {
        ProfileViewModel(flashcardApplication().container.profileRepository)
    }
    initializer {
        SetListViewModel(
            createSavedStateHandle(),
            flashcardApplication().container.libraryRepository
        )
    }
}"""
    add_code_block(slide, "AppContainer.kt & AppViewModelFactory.kt", code_di, 0.55, 3.00, 6.08, 3.26, font_size=7.9)
    add_text(slide, "Vai trò: Khởi tạo tập trung 3 Repository và cấp SavedStateHandle đọc route args cho từng ViewModel.",
             0.60, 6.36, 6.00, 0.52, size=10.8, color=TEXT_SECONDARY)

    # Bottom-right: Navigation isolation code (FlashcardNavHost.kt, 12 crisp lines)
    code_nav = """LaunchedEffect(currentEntry, activeProfileId, loading) {
    val entry = currentEntry ?: return@LaunchedEffect
    if (loading) return@LaunchedEffect
    val ownedEntry = if (entry.destination.route == PROFILES_ROUTE) {
        navController.previousBackStackEntry
    } else entry
    val stackProfileId = ownedEntry?.arguments?.getLong(PROFILE_ID_ARG)
    if (stackProfileId != activeProfileId) {
        val route = if (activeProfileId == null) PROFILES_ROUTE
            else "$SET_LIST_ROUTE/$activeProfileId"
        navController.navigate(route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }
}"""
    add_code_block(slide, "ui/navigation/FlashcardNavHost.kt", code_nav, 6.82, 3.00, 5.96, 3.26, font_size=8.3)
    add_text(slide, "Vai trò: Giám sát activeProfileId — tự động điều hướng và xóa sạch back stack cũ khi đổi/xóa hồ sơ.",
             6.87, 6.36, 5.90, 0.52, size=10.8, color=TEXT_SECONDARY)


def build_slide_18_course_room_flow(prs):
    slide = new_slide(prs, 18)
    add_slide_chrome(
        slide,
        "Phần IV · Vận dụng kiến thức khóa học Android Development With Compose",
        "4. Room (Inventory), DataStore (Dessert Release) & Flow",
        "Kết hợp Room @Transaction nguyên tử, Preferences DataStore reactive và Coroutines Flow tự làm mới theo ngày.",
        18,
    )

    # Top strip
    add_card(slide, 0.55, 1.44, 12.23, 1.38, fill=SURFACE_DARK, border=BORDER, accent_left=REMEMBERED)
    cols = [
        ("Kiến thức khóa học", LAVENDER,
         "Inventory App: Room Entity, DAO, Flow & Repository tiêm DAO trực tiếp.\nDessert Release: Preferences DataStore.\nUnit 5–6: Coroutines, combine(), stateIn()."),
        ("Áp dụng trong FlashcardApp", CYAN,
         "ReviewDao gom ghi log + cập nhật lịch vào 1 @Transaction. ProfileRepository combine() DataStore với Room. SetListViewModel dùng WhileSubscribed(0) + RESUMED."),
        ("Lợi ích thực tế", REMEMBERED,
         "Đảm bảo tính nguyên tử (ACID) khi chấm điểm, tự loại ID hồ sơ rác sau khi xóa, và tự làm mới số thẻ sẵn sàng khi sang ngày mới mà không cần ghi DB."),
    ]
    for i, (h, col, txt) in enumerate(cols):
        cx = 0.80 + i * 4.02
        add_text(slide, h.upper(), cx, 1.54, 3.82, 0.22, size=9.5, color=col, bold=True)
        add_text(slide, txt, cx, 1.78, 3.82, 0.94, size=10.7, color=TEXT_SECONDARY, line_spacing=1.16)

    # Bottom-left: ReviewDao @Transaction (verbatim, crisp fit)
    code_room = """@Transaction
suspend fun submitGrade(
    profileId: Long, setId: Long, sessionId: String, cardId: Long,
    grade: ReviewGrade, reviewedAt: Long, reviewDate: LocalDate
): Boolean {
    val card = getCard(profileId, setId, cardId) ?: return false
    if (hasGrade(profileId, setId, sessionId, cardId)) return true
    val dueDay = card.dueDay
    val dueDate = if (dueDay == null) null else LocalDate.ofEpochDay(dueDay)
    if (!isEligibleForReview(dueDate, reviewDate)) return false
    val schedule = nextReviewSchedule(card.stage, grade, reviewDate)
    insertGrade(profileId, setId, sessionId, cardId, grade, reviewedAt)
    val updated = updateSchedule(
        profileId, setId, cardId, schedule.stage, schedule.dueDate.toEpochDay())
    check(updated == 1) { "Could not update the graded card's schedule." }
    return true
}"""
    add_code_block(slide, "data/local/ReviewDao.kt", code_room, 0.55, 2.96, 6.32, 3.34, font_size=7.9)
    add_text(slide, "Vai trò: Ghi ReviewLog & cập nhật stage/dueDay trong cùng 1 giao dịch Room — lỗi là rollback toàn bộ.",
             0.60, 6.38, 6.22, 0.48, size=10.5, color=TEXT_SECONDARY)

    # Bottom-right: DataStore + Flow combine + stateIn (verbatim, crisp fit)
    code_flow = """// data/ProfileRepository.kt
val selectedProfileId: Flow<Long?> =
    combine(dataStore.data, profileDao.observeProfiles()) { prefs, profiles ->
        val savedId = prefs[SELECTED_PROFILE_ID]
        profiles.find { it.id == savedId }?.id
    }.distinctUntilChanged()

// ui/library/SetListViewModel.kt
val uiState: StateFlow<SetListUiState> = flow {
    while (true) {
        val today = LocalDate.now().toEpochDay()
        emitAll(libraryRepository.observeSets(profileId, today)
            .map { SetListUiState.Ready(it) }.catch { emit(SetListUiState.Error) })
        retryCount.first { it != attempt }
    }
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(0), SetListUiState.Loading)"""
    add_code_block(slide, "ProfileRepository.kt & SetListViewModel.kt", code_flow, 7.05, 2.96, 5.73, 3.34, font_size=7.7)
    add_text(slide, "Vai trò: Xác thực ID DataStore với Room và tự đọc LocalDate.now() mới mỗi lần màn hình RESUMED.",
             7.10, 6.38, 5.66, 0.48, size=10.5, color=TEXT_SECONDARY)


def build_slide_19_course_testing(prs):
    slide = new_slide(prs, 19)
    add_slide_chrome(
        slide,
        "Phần IV · Vận dụng kiến thức khóa học Android Development With Compose",
        "5. Kiểm thử ứng dụng Android (Unit, Room & Compose UI)",
        "Xây dựng kim tự tháp kiểm thử 3 tầng (59 test thực tế) sử dụng JUnit 4, Coroutines Test, Room Test & Compose Testing.",
        19,
    )

    # Left: 3-tier test matrix table + benefits
    headers = ["Tầng kiểm thử", "Số test", "File thực tế & Nội dung kiểm chứng"]
    rows = [
        [
            ("JVM Unit Tests\n(app/src/test)", CYAN, True, FONT_SANS),
            ("24", CYAN, True, FONT_MONO),
            "ReviewRulesTest (7), LibraryValidationTest (7), ProfileViewModelTest (5), GradedStudyViewModelTest (4), Example (1). Dùng Fake DAO/DataStore & StandardTestDispatcher.",
        ],
        [
            ("Room & DataStore\n(androidTest)", REMEMBERED, True, FONT_SANS),
            ("23", REMEMBERED, True, FONT_MONO),
            "LibraryIntegrityTest (7), ProfileSelectionTest (7), ReviewQueueTest (4), GradeCommitTest (3), AppContainerTest (1), Example (1). Kiểm tra cô lập, CASCADE, rollback, đổi múi giờ.",
        ],
        [
            ("Compose UI & Nav\n(androidTest)", LAVENDER, True, FONT_SANS),
            ("12", LAVENDER, True, FONT_MONO),
            "ProfileNavigationTest (4), LibraryNavigationTest (3), StudyNavigationTest (5). Dùng createAndroidComposeRule & StateRestorationTester.",
        ],
    ]
    add_table(
        slide, headers, rows,
        left=0.55, top=1.46, width=6.15, height=3.65,
        col_widths=[1.75, 0.78, 3.62],
        header_size=11.0, cell_size=10.3,
        col_aligns=[PP_ALIGN.LEFT, PP_ALIGN.CENTER, PP_ALIGN.LEFT],
    )

    # Benefits card bottom-left
    add_card(slide, 0.55, 5.28, 6.15, 1.58, fill=SURFACE_DARK, border=BORDER, accent_left=REMEMBERED)
    add_text(slide, "Lợi ích của chiến lược kiểm thử đa tầng", 0.80, 5.40, 5.70, 0.28,
             size=13, color=REMEMBERED, bold=True)
    add_bullets(slide, [
        ("Tách logic thuần Kotlin giúp test nhanh: ", "24 JVM tests chạy không cần emulator, bao phủ năm nhuận, DST, làm tròn tỷ lệ."),
        ("Bắt lỗi tinh vi ở DB & UI: ", "Phát hiện lỗi rollback, tranh chấp ghi đồng thời, rò rỉ dữ liệu liên hồ sơ và mất trạng thái khi khôi phục Activity."),
    ], 0.80, 5.72, 5.72, 1.08, size=11.0, color=TEXT_SECONDARY, bullet_color=REMEMBERED, space_after=5)

    # Right: Real test code from GradeCommitTest.kt
    code_test = """@Test
fun competingGradesCommitOneLogAndOneScheduleUpdate() = runBlocking {
    // Reject any second schedule update on this new card
    db.openHelper.writableDatabase.execSQL(\"\"\"
        CREATE TRIGGER reject_second_schedule
        BEFORE UPDATE OF stage, dueDay ON flashcards
        WHEN OLD.dueDay IS NOT NULL
        BEGIN SELECT RAISE(ABORT, 'second schedule update'); END
    \"\"\")
    val remembered = async { grade(cardId, ReviewGrade.REMEMBERED) }
    val forgot = async { grade(cardId, ReviewGrade.FORGOT) }
    assertTrue(remembered.await())
    assertTrue(forgot.await())

    val counts = review.getSessionCounts(profileId, setId, "session")
    assertEquals(1, counts.remembered + counts.forgot)
}"""
    add_code_block(slide, "androidTest/.../data/GradeCommitTest.kt", code_test, 6.92, 1.46, 5.86, 4.30, font_size=8.9)

    add_card(slide, 6.92, 5.90, 5.86, 0.96, fill=SURFACE_CARD, border=BORDER, accent_left=GOLD)
    add_text(slide, "Vai trò đoạn mã trên:", 7.16, 5.98, 5.45, 0.24, size=10.5, color=GOLD, bold=True)
    add_text(
        slide,
        "Gửi song song 2 coroutine chấm điểm xung đột trên cùng thẻ. Nhờ @Transaction + PK (sessionId, cardId), "
        "Room đảm bảo chỉ cam kết đúng 1 log và 1 lịch duy nhất.",
        7.16, 6.24, 5.45, 0.56, size=10.6, color=TEXT_SECONDARY, line_spacing=1.16
    )


def build_slide_20_results(prs):
    slide = new_slide(prs, 20)
    add_slide_chrome(
        slide,
        "Phần V · Kết quả và tổng kết",
        "Kết quả đạt được & Minh chứng kiểm thử",
        "Hoàn thành 100% phạm vi MVP v3.0 (39/39 task qua 6 giai đoạn) với đầy đủ kết quả test tự động và đo đạc thực tế.",
        20,
    )

    # Top 4 KPI metric tiles (left area width 9.25")
    metrics = [
        ("39 / 39", "Task hoàn thành\n(6/6 Phase MVP)", LAVENDER),
        ("24 / 24", "JVM Unit Tests\n(0 skipped · 0 fail)", CYAN),
        ("35 / 35", "Device Tests\n(WayDroid API 33)", REMEMBERED),
        ("5.60 : 1+", "Contrast thực đo\n(Target ≥ 58×48dp)", GOLD),
    ]
    for i, (val, lbl, col) in enumerate(metrics):
        mx = 0.55 + i * 2.34
        add_card(slide, mx, 1.46, 2.18, 1.20, fill=SURFACE_CARD, border=col, radius=0.10)
        add_text(slide, val, mx + 0.08, 1.56, 2.02, 0.44, size=22, color=col, bold=True, align=PP_ALIGN.CENTER)
        add_text(slide, lbl, mx + 0.08, 2.04, 2.02, 0.50, size=10.2, color=TEXT_SECONDARY, align=PP_ALIGN.CENTER)

    # Left middle: Verification evidence
    add_card(slide, 0.55, 2.82, 9.20, 2.44, fill=SURFACE_DARK, border=BORDER, accent_left=REMEMBERED)
    add_text(slide, "Minh chứng kiểm chứng thực tế (T038 & T039 · quickstart.md)",
             0.80, 2.94, 8.70, 0.28, size=13.2, color=REMEMBERED, bold=True)
    add_bullets(slide, [
        ("Offline Walkthrough (Airplane mode): ", "Tạo hồ sơ, bộ thẻ, chấm điểm, force-stop & cold launch — khôi phục đúng ngày ôn đã lưu và thẻ còn lại."),
        ("Cô lập & Cascade: ", "Chuyển đổi giữa 2 hồ sơ không rò rỉ dữ liệu; hủy/xác nhận xóa bộ thẻ hoạt động đúng, không ảnh hưởng bộ thẻ khác."),
        ("Xoay màn hình & Accessibility (100% & 130%): ", "Giữ nguyên bản nháp Editor và thẻ đã lật ở cả dọc/ngang; văn bản 2.000 ký tự cuộn mượt trong thẻ."),
        ("Đo đạc trực tiếp trên WayDroid API 33: ", "Touch target ≥ 58×48 dp (Save 608×48 dp); độ tương phản chữ từ 5.60:1 đến 17.34:1 (đạt chuẩn WCAG 4.5:1)."),
    ], 0.80, 3.28, 8.75, 1.90, size=10.8, color=TEXT_SECONDARY, bullet_color=REMEMBERED, space_after=4, line_spacing=1.14)

    # Skills card
    add_card(slide, 0.55, 5.40, 9.20, 1.48, fill=SURFACE_DARK, border=BORDER, accent_left=LAVENDER)
    add_text(slide, "Kiến thức & Kỹ năng đã rèn luyện", 0.80, 5.50, 8.70, 0.28,
             size=13.2, color=LAVENDER, bold=True)
    add_bullets(slide, [
        ("Lập trình Android hiện đại: ", "Thành thạo Jetpack Compose, Material 3, Navigation Compose, Room Database, Preferences DataStore, Coroutines & Flow."),
        ("Tư duy kỹ thuật & Kiểm thử: ", "Thiết kế trạng thái bằng Sealed Interface/UDF, Manual DI, Spec-Driven Development, viết Unit/Room/Compose Test có kiểm chứng rõ ràng."),
    ], 0.80, 5.84, 8.75, 0.96, size=11.0, color=TEXT_SECONDARY, bullet_color=LAVENDER, space_after=5, line_spacing=1.15)

    # Right phone: real screenshot AFTER study showing saved Next review dates!
    add_phone_mockup(
        slide, SHOTS_DIR / "08_set_detail_after_study.png",
        left=10.12, top=1.46, height=4.74,
        caption="Sau phiên học thực tế",
        caption_sub="Tự cập nhật Next review & 0 ready"
    )


def build_slide_21_conclusion(prs):
    slide = new_slide(prs, 21)
    add_slide_chrome(
        slide,
        "Phần V · Kết quả và tổng kết",
        "Hạn chế hiện tại, Hướng phát triển & Q&A",
        "Đánh giá trung thực giới hạn phiên bản MVP v3.0 và lộ trình mở rộng tự nhiên từ nền tảng kiến trúc sẵn có.",
        21,
    )

    # Left: Current Limitations
    add_card(slide, 0.55, 1.48, 5.90, 3.55, fill=SURFACE_DARK, border=BORDER, accent_top=FORGOT)
    add_pill(slide, "HẠN CHẾ HIỆN TẠI (MVP v3.0)", 0.80, 1.70, 2.55, 0.32, fill=FORGOT_BG, color=FORGOT, size=10, border=FORGOT)
    add_bullets(slide, [
        ("Chỉ hỗ trợ thẻ văn bản thuần: ", "Chưa hỗ trợ đính kèm hình ảnh, âm thanh phát âm hay định dạng Markdown trên mặt thẻ."),
        ("Chưa phân nhóm bộ thẻ: ", "Các bộ thẻ liệt kê phẳng theo hồ sơ, chưa có thư mục/nhãn hoặc tìm kiếm khi thư viện lớn."),
        ("Lịch ôn bậc thang cố định: ", "Chu kỳ 1–3–7–14–30–60 ngày dùng chung cho mọi thẻ, chưa cá nhân hóa hệ số khó (như SM-2 / FSRS)."),
        ("Thuần cục bộ trên 1 thiết bị: ", "Chưa có sao lưu/nhập xuất CSV, đồng bộ đám mây hoặc thông báo nhắc lịch học hằng ngày."),
    ], 0.80, 2.18, 5.42, 2.75, size=12.0, color=TEXT_SECONDARY, bullet_color=FORGOT, space_after=9, line_spacing=1.20)

    # Right: Future Roadmap
    add_card(slide, 6.85, 1.48, 5.93, 3.55, fill=SURFACE_DARK, border=BORDER, accent_top=REMEMBERED)
    add_pill(slide, "ĐỊNH HƯỚNG PHÁT TRIỂN", 7.10, 1.70, 2.35, 0.32, fill=REMEMBERED_BG, color=REMEMBERED, size=10, border=REMEMBERED)
    add_bullets(slide, [
        ("Thẻ đa phương tiện (FR-06): ", "Cho phép đính kèm ảnh cục bộ vào mặt trước/sau thẻ, hỗ trợ học từ vựng và sơ đồ trực quan."),
        ("Thống kê & Đếm ngược (FR-13, FR-14): ", "Bổ sung biểu đồ độ phủ ôn tập theo hồ sơ, chuỗi ngày học (streak) và đồng hồ đếm ngược gợi nhớ."),
        ("Tùy biến & Nhập xuất (FR-15): ", "Tùy chọn chủ đề sáng/tối, cỡ chữ, hỗ trợ nhập/xuất CSV và tổ chức bộ thẻ theo thư mục."),
        ("Thuật toán thích ứng & Nhắc học: ", "Nâng cấp lên SM-2/FSRS dựa trên dữ liệu review_logs sẵn có; bổ sung WorkManager nhắc lịch ôn."),
    ], 7.10, 2.18, 5.45, 2.75, size=12.0, color=TEXT_SECONDARY, bullet_color=REMEMBERED, space_after=9, line_spacing=1.20)

    # Bottom Q&A Thank You Banner
    add_card(slide, 0.55, 5.26, 12.23, 1.62, fill=SURFACE_CARD, border=INDIGO, radius=0.12)
    add_rect(slide, 0.55, 5.26, 0.14, 1.62, fill=INDIGO, border=None, rounded=False)

    icon_path = ASSETS_DIR / "app_icon_clean.png"
    if not icon_path.exists():
        icon_path = ASSETS_DIR / "app_icon.png"
    if icon_path.exists():
        slide.shapes.add_picture(str(icon_path), Inches(0.95), Inches(5.60), width=Inches(0.94))

    add_text(slide, "Cảm ơn thầy/cô và các bạn đã lắng nghe!",
             2.15, 5.48, 7.60, 0.52, size=24, color=TEXT_PRIMARY, bold=True)
    add_text(slide, "Rất mong nhận được câu hỏi, trao đổi và góp ý cho dự án FlashcardApp.",
             2.15, 6.06, 7.60, 0.36, size=13.5, color=LAVENDER)

    add_pill(slide, "Q & A", 10.60, 5.66, 1.75, 0.78, fill=INDIGO, color=WHITE, size=22, bold=True)


# ---------------------------------------------------------------------------
# Main entrypoint
# ---------------------------------------------------------------------------
def main():
    prs = Presentation()
    prs.slide_width = SLIDE_W
    prs.slide_height = SLIDE_H

    builders = [
        build_slide_01_cover,
        build_slide_02_context,
        build_slide_03_goals,
        build_slide_04_features,
        build_slide_05_user_flow,
        build_slide_06_profiles_sets,
        build_slide_07_detail_editor,
        build_slide_08_study_summary,
        build_slide_09_spaced_repetition,
        build_slide_10_tech_stack,
        build_slide_11_architecture,
        build_slide_12_udf_di,
        build_slide_13_navigation,
        build_slide_14_database,
        build_slide_15_course_compose,
        build_slide_16_course_viewmodel,
        build_slide_17_course_nav_di,
        build_slide_18_course_room_flow,
        build_slide_19_course_testing,
        build_slide_20_results,
        build_slide_21_conclusion,
    ]

    assert len(builders) == TOTAL_SLIDES, f"Expected {TOTAL_SLIDES} builders, got {len(builders)}"
    for builder in builders:
        builder(prs)

    prs.save(str(OUTPUT_PPTX))
    print(f"Generated {OUTPUT_PPTX} ({len(prs.slides)} slides)")


if __name__ == "__main__":
    main()
