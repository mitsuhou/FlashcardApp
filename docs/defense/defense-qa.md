# FlashcardApp — Câu hỏi và trả lời bảo vệ kỹ thuật

Bộ **125 câu hỏi** bám theo phiên bản mã trong workspace, từ thao tác demo cho tới đoạn SQL và điều kiện trong ViewModel. Mỗi câu trả lời ngắn là mẫu nói. Mức độ và khả năng được hỏi là đánh giá luyện tập. Các câu về động cơ và trade-off phân biệt thông tin trong tài liệu dự án với cách lý giải dựa trên mã.

Có thể mở file theo liên kết dòng khi giảng viên yêu cầu chỉ code. Phần deep dive có diễn giải đầy đủ hơn và chỉ mục ký hiệu. Các kết quả kiểm thử được dẫn theo checkpoint của project. [Phân tích mã nguồn](source-code-deep-dive.md), [Android Basics with Compose](https://developer.android.com/courses/android-basics-compose/course)

<a id="top-30"></a>

## Top 30 câu hỏi nên luyện trước

1. [Q001 — Em giới thiệu FlashcardApp trong 20 giây được không?](#q001)
2. [Q004 — Ứng dụng dựa vào đâu để hoạt động khi bật chế độ máy bay?](#q004)
3. [Q009 — Dựa vào code nào để gọi project này là MVVM?](#q009)
4. [Q012 — Từ lúc bấm icon, Android vào file nào và thấy màn gì trước?](#q012)
5. [Q008 — Chỉ vào cây package và trình bày đường đi của thao tác Save.](#q008)
6. [Q026 — State Hoisting nằm ở đâu khi người dùng bấm Remembered?](#q026)
7. [Q027 — remember và rememberSaveable khác nhau ra sao trong app?](#q027)
8. [Q035 — MutableStateFlow khác StateFlow ở đâu trong GradedStudyViewModel?](#q035)
9. [Q037 — Nếu Android hủy process giữa phiên, lần mở sau khôi phục chính xác đến đâu?](#q037)
10. [Q044 — Route truyền gì sang màn Editor và vì sao dùng Long?](#q044)
11. [Q045 — Khi đổi profile A sang B, Back có quay về màn của A không?](#q045)
12. [Q047 — Profile hợp lệ nhưng setId hoặc cardId ở route đã bị xóa thì sao?](#q047)
13. [Q052 — Vì sao dùng Room cho flashcard và DataStore cho profile đang chọn?](#q052)
14. [Q053 — Đọc bốn Entity và quan hệ giữa các khóa giúp em giải thích gì?](#q053)
15. [Q056 — LibraryDao.observeSets dùng LEFT JOIN và COUNT(c.id) vì sao?](#q056)
16. [Q058 — Tại sao insert ReviewLog và update lịch cần cùng transaction?](#q058)
17. [Q062 — ViewModel gọi Repository thay cho DAO mang lại gì trong app này?](#q062)
18. [Q064 — Khởi tạo AppContainer chính xác xảy ra lúc nào và cấp những gì?](#q064)
19. [Q065 — Tại sao Manual DI hợp lý ở đây và khác Hilt ra sao?](#q065)
20. [Q071 — Khai báo suspend có tự chạy trên background thread không?](#q071)
21. [Q074 — Vì sao Set List và Set Detail collect ở RESUMED?](#q074)
22. [Q078 — Giải thích Spaced Repetition của app trong 20 giây.](#q078)
23. [Q080 — Start study và Start review khác nhau về thẻ và việc lưu kết quả thế nào?](#q080)
24. [Q082 — Tại sao phiên giữ danh sách ID thay vì giữ toàn bộ Flashcard?](#q082)
25. [Q085 — Thoát giữa phiên sau hai thẻ đã chấm, chuyện gì xảy ra với thẻ còn lại?](#q085)
26. [Q090 — Chứng minh rollback grade bằng test nào và vì sao bằng chứng đáng tin?](#q090)
27. [Q104 — Trong submitGrade(), vì sao hasGrade phải chạy trước kiểm tra đến hạn?](#q104)
28. [Q105 — check(updated == 1) bảo vệ điều gì sau insertGrade?](#q105)
29. [Q107 — Tại sao đã chặn nút Saving mà vẫn cần chống trùng ở Room?](#q107)
30. [Q108 — Đã kiểm count ở Set Detail, vì sao GradedStudyViewModel còn kiểm lại queue và slot?](#q108)

## Tra theo chủ đề

- [A. Tổng quan ứng dụng](#nhom-a) · Q001–Q007
- [B. Kiến trúc và cấu trúc project](#nhom-b) · Q008–Q015
- [C. Kotlin](#nhom-c) · Q016–Q024
- [D. Jetpack Compose](#nhom-d) · Q025–Q033
- [E. ViewModel và UI State](#nhom-e) · Q034–Q042
- [F. Navigation](#nhom-f) · Q043–Q051
- [G. Room Database](#nhom-g) · Q052–Q061
- [H. Repository và Dependency Injection](#nhom-h) · Q062–Q069
- [I. Coroutines và Reactive Programming](#nhom-i) · Q070–Q077
- [J. Business Logic của FlashcardApp](#nhom-j) · Q078–Q088
- [K. Testing và xử lý lỗi](#nhom-k) · Q089–Q097
- [L. Vận dụng kiến thức khóa học](#nhom-l) · Q098–Q103
- [M. Code Review và câu hỏi phản biện](#nhom-m) · Q104–Q125
- [Mock Defense](#mock-defense) · ba lượt hỏi thử có đáp án mẫu

<a id="nhom-a"></a>

## A. Tổng quan ứng dụng

<a id="q001"></a>

### Q001. Em giới thiệu FlashcardApp trong 20 giây được không?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [1-Overview.md](../../docs/1-Overview.md), [GradedStudyViewModel.kt dòng 61](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L61)

**Câu trả lời ngắn:** FlashcardApp giúp người học tự tạo và học thẻ hai mặt theo từng bộ. Em có thể học các thẻ đến lượt, tự chấm mức độ ghi nhớ và xem ngày ôn lại mà vẫn dùng được khi offline.

<a id="q002"></a>

### Q002. Đối tượng chính và tình huống sử dụng của ứng dụng là gì?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [1-Overview.md](../../docs/1-Overview.md), [EditorScreen.kt dòng 236](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L236)

**Câu trả lời ngắn:** Ứng dụng phục vụ người học tự ôn nội dung dạng hỏi–đáp ngắn, ví dụ từ vựng và định nghĩa. Một thiết bị có thể giữ các thư viện riêng cho nhiều hồ sơ cục bộ.

<a id="q003"></a>

### Q003. Vì sao chọn đề tài flashcard hai mặt có lịch ôn?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [1-Overview.md](../../docs/1-Overview.md), [ReviewRules.kt dòng 18](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L18)

**Câu trả lời ngắn:** Một cách trình bày là thẻ hai mặt cho phép người học tự nhớ trước khi xem đáp án. Lịch theo kết quả giúp đồ án giải được vấn đề chọn thời điểm ôn tiếp theo. Đây là lý do có thể bảo vệ từ chức năng hiện tại, còn động cơ cá nhân nên nói theo trải nghiệm thật của em.

<a id="q004"></a>

### Q004. Ứng dụng dựa vào đâu để hoạt động khi bật chế độ máy bay?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [AndroidManifest.xml dòng 4](../../app/src/main/AndroidManifest.xml#L4), [AppContainer.kt dòng 10](../../app/src/main/java/com/example/flashcardapp/AppContainer.kt#L10)

**Câu trả lời ngắn:** Room lưu hồ sơ, bộ, thẻ và điểm Study ngay trên thiết bị. Preferences DataStore giữ ID hồ sơ đang chọn. Manifest nguồn không yêu cầu quyền Internet và các luồng chính dùng dữ liệu cục bộ.

**Giải thích bổ sung:** Gradle có thể cần mạng khi tải công cụ để build APK.

**Câu hỏi truy vấn tiếp:** Mở lại app có cần chọn profile từ đầu không? Nếu ID đã lưu vẫn tồn tại trong Room, app mở Set List của profile đó.

<a id="q005"></a>

### Q005. Hai người nhập cùng tên hồ sơ có dùng chung thư viện không?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [Profile.kt dòng 9](../../app/src/main/java/com/example/flashcardapp/data/local/Profile.kt#L9), [ProfileDao.kt dòng 11](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L11), [StudySet.kt dòng 23](../../app/src/main/java/com/example/flashcardapp/data/local/StudySet.kt#L23)

**Câu trả lời ngắn:** Mỗi Profile có ID tự tăng. StudySet gắn với ID chủ sở hữu, nên hai tên giống nhau vẫn có hai thư viện riêng. Giao diện có thể khó phân biệt các hàng trùng tên.

**Câu hỏi truy vấn tiếp:** FK tham chiếu tên hay ID?

**Trả lời:** ownerId của StudySet tham chiếu khóa id của Profile.

<a id="q006"></a>

### Q006. Nếu giảng viên hỏi về đồng bộ, nhắc lịch hoặc nhập CSV thì em demo được gì?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [1-Overview.md](../../docs/1-Overview.md), [FlashcardNavHost.kt dòng 44](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L44)

**Câu trả lời ngắn:** Bản hiện tại demo quản lý profile, bộ, thẻ, Study, Review và tổng kết trên thiết bị. Đồng bộ, nhắc lịch và CSV nằm ngoài phạm vi của bản này.

<a id="q007"></a>

### Q007. Sau khi tạo hồ sơ đầu tiên, vì sao app vẫn ở màn Profiles?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ProfileViewModel.kt dòng 69](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L69), [ProfileRepository.kt dòng 39](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L39), [ProfileNavigationTest.kt dòng 93](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L93)

**Câu trả lời ngắn:** Create chỉ thêm một dòng trong Room. Select là thao tác riêng lưu selected_profile_id vào DataStore rồi để NavHost mở Set List.

**Giải thích bổ sung:** Cách này cũng cho phép tạo thêm một hồ sơ khi đang quản lý mà chưa chuyển khỏi profile đang dùng.

**Câu hỏi truy vấn tiếp:** Nếu đã có profile khác đang active thì tạo profile mới có làm thay đổi lựa chọn không?

**Trả lời:** Lệnh Create chỉ ghi bản ghi mới, lựa chọn hiện hành giữ cho tới khi Select.

<a id="nhom-b"></a>

## B. Kiến trúc và cấu trúc project

<a id="q008"></a>

### Q008. Chỉ vào cây package và trình bày đường đi của thao tác Save.

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [EditorScreen.kt dòng 329](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L329), [EditorViewModel.kt dòng 114](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L114), [LibraryRepository.kt dòng 24](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L24), [LibraryDao.kt dòng 44](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L44)

**Câu trả lời ngắn:** Screen phát callback cho EditorViewModel. ViewModel kiểm tra và gọi LibraryRepository, rồi Repository gọi DAO để ghi Room. Khi ghi xong, VM phát Finished cho điều hướng, còn màn cha nhận dữ liệu mới từ Room Flow.

**Câu hỏi truy vấn tiếp:** NavHost nhận gì để biết lúc quay về?

**Trả lời:** EditorUiState.Finished, sau khi ViewModel xác nhận repository ghi thành công.

<a id="q009"></a>

### Q009. Dựa vào code nào để gọi project này là MVVM?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ProfileScreen.kt dòng 66](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L66), [ProfileViewModel.kt dòng 14](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L14), [ProfileRepository.kt dòng 15](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L15)

**Câu trả lời ngắn:** Screen nhận state và gửi event lên ViewModel. ViewModel điều phối dữ liệu qua repository và phát state để UI vẽ lại, như luồng tạo hoặc chọn Profile.

**Giải thích bổ sung:** NavHost ghép ViewModel với Screen. Composable không truy cập DAO.

<a id="q010"></a>

### Q010. Có thể gọi cấu trúc này là Clean Architecture đầy đủ không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewDao.kt dòng 8](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L8), [SetListScreen.kt dòng 36](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L36), [settings.gradle.kts dòng 26](../../settings.gradle.kts#L26)

**Câu trả lời ngắn:** Đây là một module Android theo MVVM và Repository, có package domain chứa các quy tắc Kotlin thuần. UI còn nhận projection ở data.local và không có hệ thống use case hoặc abstraction liên tầng đầy đủ, nên em gọi nó theo kiến trúc thực tế ấy.

**Câu hỏi truy vấn tiếp:** Đâu là bằng chứng UI có biết Data Layer?

**Trả lời:** SetListScreen nhận SetWithCounts được khai báo cùng LibraryDao.

<a id="q011"></a>

### Q011. Package domain đang làm gì trong ứng dụng này?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [LibraryValidation.kt dòng 11](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L11), [ReviewRules.kt dòng 18](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L18)

**Câu trả lời ngắn:** Domain giữ quy tắc trim, độ dài, eligibility, lịch và tỷ lệ nhớ. Các hàm này nhận dữ liệu đầu vào rõ ràng nên UI, tầng data và test JVM có thể dùng cùng một quy tắc.

**Câu hỏi truy vấn tiếp:** Hàm quy tắc lịch có cần Context không?

**Trả lời:** Không. Nó nhận stage, grade và LocalDate, nên test JVM truyền ngày cố định được.

<a id="q012"></a>

### Q012. Từ lúc bấm icon, Android vào file nào và thấy màn gì trước?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [AndroidManifest.xml dòng 5](../../app/src/main/AndroidManifest.xml#L5), [MainActivity.kt dòng 11](../../app/src/main/java/com/example/flashcardapp/MainActivity.kt#L11), [FlashcardNavHost.kt dòng 87](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L87)

**Câu trả lời ngắn:** Android tạo FlashcardApplication rồi mở MainActivity theo manifest. Activity bọc NavHost bằng FlashcardAppTheme. Graph bắt đầu ở Profiles và chuyển sang Set List nếu đọc được profile đang chọn hợp lệ.

**Câu hỏi truy vấn tiếp:** Technology nào nối Activity với Compose?

**Trả lời:** MainActivity là ComponentActivity và gọi extension setContent.

<a id="q013"></a>

### Q013. Vì sao Set List không nhận nguyên một StudySet kèm tất cả thẻ?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [LibraryDao.kt dòng 8](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L8), [LibraryDao.kt dòng 28](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L28), [SetListScreen.kt dòng 147](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L147)

**Câu trả lời ngắn:** Hàng Set List chỉ cần ID, tên và hai số đếm. Projection SetWithCounts lấy trực tiếp các cột và aggregate cho màn này, nên không phải tải toàn bộ nội dung từng thẻ.

<a id="q014"></a>

### Q014. Có phần nào em có thể bỏ bớt nếu đồ án chỉ còn một màn quản lý thẻ?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [AppViewModelFactory.kt dòng 15](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L15), [research.md dòng 38](../../specs/001-offline-flashcard-study/research.md#L38)

**Câu trả lời ngắn:** Với một màn, em có thể giảm số route và khai báo factory. Ở phạm vi hiện tại, factory chung đã đủ cho năm ViewModel. Thêm framework DI hoặc một lớp use case cho mỗi CRUD sẽ tăng số nơi phải đọc mà chưa có lợi ích rõ.

<a id="q015"></a>

### Q015. Mở Gradle, em phân biệt Version Catalog, KSP và Room schema export thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [libs.versions.toml dòng 1](../../gradle/libs.versions.toml#L1), [app/build.gradle.kts dòng 50](../../app/build.gradle.kts#L50), [app/build.gradle.kts dòng 42](../../app/build.gradle.kts#L42)

**Câu trả lời ngắn:** Version Catalog giữ alias và phiên bản dependency. KSP chạy Room compiler để sinh implementation. Room Gradle plugin cấu hình nơi ghi schema JSON để có thể đối chiếu cấu trúc database theo version.

<a id="nhom-c"></a>

## C. Kotlin

<a id="q016"></a>

### Q016. Vì sao có val uiState nhưng giao diện vẫn thay đổi?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ProfileViewModel.kt dòng 17](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L17), [ProfileViewModel.kt dòng 119](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L119)

**Câu trả lời ngắn:** Val giữ tham chiếu đến Flow, còn nội dung của MutableStateFlow vẫn có thể đổi qua value. Giao diện collect và nhận state mới, nên không cần gán lại biến uiState.

<a id="q017"></a>

### Q017. Vì sao Ready là data class và flip() gọi copy?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 68](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L68), [GradedStudyViewModel.kt dòng 47](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L47)

**Câu trả lời ngắn:** Data class hợp với snapshot UI có nhiều thuộc tính. copy tạo snapshot mới chỉ thay chữ, mặt thẻ hoặc cờ đã lật. Các giá trị như vị trí và số đã chấm được giữ lại.

**Câu hỏi truy vấn tiếp:** Nếu đổi mặt mà currentCard null thì sao?

**Trả lời:** ViewModel return trước khi cập nhật state vì chưa có snapshot thẻ nguồn.

<a id="q018"></a>

### Q018. object và companion object xuất hiện để làm gì ở đây?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [AppViewModelFactory.kt dòng 15](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L15), [FlashcardDatabase.kt dòng 18](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L18)

**Câu trả lời ngắn:** AppViewModelFactory là một object duy nhất có thể gọi theo tên. Companion object đặt instance và getDatabase cạnh lớp FlashcardDatabase, nên caller lấy database qua tên lớp.

<a id="q019"></a>

### Q019. Interface LibraryDao được ai triển khai và có ích gì khi test?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [LibraryDao.kt dòng 18](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L18), [LibraryNavigationTest.kt dòng 145](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L145)

**Câu trả lời ngắn:** Room sinh implementation dựa trên các annotation và SQL. Khi test, có thể delegate vào DAO thật rồi override một thao tác để ép lỗi, hoặc dùng fake phù hợp.

<a id="q020"></a>

### Q020. Khi nào code chọn enum, khi nào chọn sealed interface?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 56](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L56), [GradedStudyScreen.kt dòng 62](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L62)

**Câu trả lời ngắn:** StudyMode chỉ có hai nhãn mang ý nghĩa cố định nên dùng enum. GradedStudyUiState có các nhánh mang dữ liệu khác nhau, ví dụ Ready chứa thẻ và Finished chứa counts, nên dùng sealed interface để when bao quát từng nhánh.

**Câu hỏi truy vấn tiếp:** Vì sao Loading thường là data object?

**Trả lời:** Loading không mang payload riêng, nên chỉ cần một instance đại diện state.

<a id="q021"></a>

### Q021. onOpenSet: (Long) -> Unit và ::retry cho thấy điều gì về function type?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [SetListScreen.kt dòng 52](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L52), [FlashcardNavHost.kt dòng 142](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L142)

**Câu trả lời ngắn:** Callback onOpenSet nhận ID bộ và không trả dữ liệu. Screen chỉ gọi callback khi người dùng chạm. Host có thể truyền lambda để điều hướng hoặc dùng ::retry để truyền tham chiếu trực tiếp tới một hàm có chữ ký phù hợp.

<a id="q022"></a>

### Q022. Trong getEligibleCard, toán tử ?: return null có tác dụng gì?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ReviewRepository.kt dòng 27](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L27)

**Câu trả lời ngắn:** Khi DAO không trả thẻ đúng scope, hàm thoát ngay với null. Phần phía sau chỉ cần xử lý ngày của thẻ thực sự tồn tại. Null từ đây khiến Study bỏ qua slot.

<a id="q023"></a>

### Q023. CreationExtras.flashcardApplication() có phải thành viên thật của CreationExtras không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [AppViewModelFactory.kt dòng 47](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L47)

**Câu trả lời ngắn:** Đây là extension function có receiver CreationExtras. Nó đọc APPLICATION_KEY rồi cast sang FlashcardApplication để lấy container. internal giới hạn cách gọi trực tiếp trong cùng module Kotlin.

**Giải thích bổ sung:** Nếu test cấp extras khác mặc định thì sao? Cast có thể lỗi, nên test có thể truyền factory riêng vào NavHost.

<a id="q024"></a>

### Q024. .also ở getDatabase() và .map ở Set Detail khác mục đích thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardDatabase.kt dòng 28](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L28), [SetDetailViewModel.kt dòng 53](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L53)

**Câu trả lời ngắn:** also lưu instance vừa build và trả lại chính database đó. map biến từng thẻ thành SetDetailCardRow để màn hình có text và ngày hiển thị. Hai thao tác minh họa scope function và higher-order function cho collection.

<a id="nhom-d"></a>

## D. Jetpack Compose

<a id="q025"></a>

### Q025. Declarative UI thể hiện rõ ở đâu trong màn Study?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 150](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L150)

**Câu trả lời ngắn:** Màn hình nhận uiState rồi chọn nội dung bằng when, như Loading, Error và Ready. Khi state đổi, Compose chạy lại phần đọc state và hiển thị UI tương ứng.

**Câu hỏi truy vấn tiếp:** Người dùng tap thẻ ngay lúc đang Saving thì sao?

**Trả lời:** Card bị disable và hàm flip cũng có guard Saving.

<a id="q026"></a>

### Q026. State Hoisting nằm ở đâu khi người dùng bấm Remembered?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 85](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L85), [FlashcardNavHost.kt dòng 338](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L338)

**Câu trả lời ngắn:** Screen nhận state và phát grade qua callback. ViewModel sở hữu tiến trình và việc ghi. Cùng Composable có thể chạy preview bằng state mẫu và callback rỗng.

<a id="q027"></a>

### Q027. remember và rememberSaveable khác nhau ra sao trong app?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 146](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L146), [EditorScreen.kt dòng 244](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L244)

**Câu trả lời ngắn:** remember giữ giá trị qua recomposition trong composition. rememberSaveable còn tham gia saved state của Android để khôi phục những kiểu được hỗ trợ. Editor dùng nó cho frontDraft và hộp thoại, nên draft không phải nhập lại khi xoay máy.

**Giải thích bổ sung:** rememberScrollState là API riêng cho trạng thái cuộn trong Study.

**Câu hỏi truy vấn tiếp:** Có nên gửi cả buffer Study lên saved state không?

**Trả lời:** Đó là thay đổi chính sách phiên. Mã hiện tại chỉ đọc args từ handle và giữ queue trong VM.

<a id="q028"></a>

### Q028. ProfileList dùng LaunchedEffect để làm gì sau khi Save tên?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ProfileScreen.kt dòng 149](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileScreen.kt#L149)

**Câu trả lời ngắn:** Effect phản ứng theo write status. Khi create hoặc rename đã submit thành công, UI đưa form về trạng thái đóng và xóa draft. Đặt thao tác đó trong effect giúp tránh gán state trực tiếp trong lúc dựng UI.

<a id="q029"></a>

### Q029. Vì sao Set List dùng LazyColumn và key theo ID?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [SetListScreen.kt dòng 93](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L93), [SetListScreen.kt dòng 136](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListScreen.kt#L136)

**Câu trả lời ngắn:** LazyColumn compose các mục cần hiển thị khi cuộn. Key là ID ổn định, nên Compose nhận ra cùng một bộ khi thứ tự theo tên thay đổi hoặc danh sách có thêm mục.

**Giải thích bổ sung:** LazyColumn có làm SQL tự phân trang không? Không, Room vẫn phát toàn bộ kết quả của query hiện tại.

<a id="q030"></a>

### Q030. Modifier trong Editor giúp bố cục với bàn phím thế nào?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorScreen.kt dòng 329](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L329), [EditorScreen.kt dòng 373](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L373), [AndroidManifest.xml dòng 19](../../app/src/main/AndroidManifest.xml#L19)

**Câu trả lời ngắn:** Editor giới hạn chiều rộng, dùng cuộn và tính padding cho IME. Manifest đặt adjustResize. Người dùng có thể cuộn tới các trường và nút khi không còn nhiều chỗ trống.

<a id="q031"></a>

### Q031. Màu UI lấy từ resources XML hay MaterialTheme?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [Theme.kt dòng 29](../../app/src/main/java/com/example/flashcardapp/ui/theme/Theme.kt#L29), [Color.kt dòng 5](../../app/src/main/java/com/example/flashcardapp/ui/theme/Color.kt#L5), [themes.xml dòng 4](../../app/src/main/res/values/themes.xml#L4)

**Câu trả lời ngắn:** Theme XML đặt cửa sổ Android với NoActionBar. Compose dùng FlashcardAppTheme với dark color scheme từ Color.kt. Những nút chấm còn có chữ và ký hiệu để dễ phân biệt.

<a id="q032"></a>

### Q032. Khi xem Preview, em đã chạy Room hay điều hướng thật chưa?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewSummaryScreen.kt dòng 135](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt#L135), [GradedStudyScreen.kt dòng 455](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L455)

**Câu trả lời ngắn:** Preview cấp state và dữ liệu mẫu cho chính hàm render của màn hình. Nó giúp xem layout hoặc trạng thái lỗi khi chưa cần chạy nguyên flow app. Để kiểm Room và back stack cần test hoặc demo runtime.

**Câu hỏi truy vấn tiếp:** Preview nào hữu ích cho demo lỗi?

**Trả lời:** EditorSaveFailedPreview render form với trạng thái ghi thất bại mà không cần ép lỗi DB lúc preview.

<a id="q033"></a>

### Q033. Vì sao StudyCard dùng key theo position và face cho vùng nội dung?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 297](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L297)

**Câu trả lời ngắn:** Khi sang slot mới hoặc đổi mặt, phần nội dung trong key được tạo lại, nên vị trí cuộn của đoạn chữ cũ không được dùng cho mặt mới. Điều này hữu ích khi mặt trước hoặc mặt sau dài.

<a id="nhom-e"></a>

## E. ViewModel và UI State

<a id="q034"></a>

### Q034. Vì sao lịch ôn không được tính và ghi ngay trong thân Composable?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 61](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L61), [ReviewDao.kt dòng 100](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L100), [GradedStudyScreen.kt dòng 187](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L187)

**Câu trả lời ngắn:** Composable có thể chạy lại do đổi state hoặc cấu hình. Grade chỉ đi qua callback người dùng rồi qua ViewModel và transaction. Lịch nằm trong quy tắc domain để test riêng.

<a id="q035"></a>

### Q035. MutableStateFlow khác StateFlow ở đâu trong GradedStudyViewModel?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 32](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L32), [GradedStudyViewModel.kt dòng 33](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L33)

**Câu trả lời ngắn:** ViewModel có quyền gán value qua MutableStateFlow private. StateFlow public cho UI đọc giá trị hiện tại và collect cập nhật. Nhờ vậy cách đổi trạng thái phiên nằm ở các hàm như flip và rate.

**Câu hỏi truy vấn tiếp:** Copy ra Ready mới để làm gì?

**Trả lời:** Giữ snapshot UI dễ suy luận và để StateFlow phát thay đổi khi giá trị mới khác giá trị cũ.

<a id="q036"></a>

### Q036. Khi xoay máy lúc đang sửa hoặc đã lật thẻ thì state sống ở đâu?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [EditorScreen.kt dòng 244](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L244), [GradedStudyViewModel.kt dòng 37](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L37), [GradedStudyViewModel.kt dòng 47](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L47)

**Câu trả lời ngắn:** Draft Editor được Compose khôi phục bằng rememberSaveable. Mặt thẻ và vị trí của Study thuộc ViewModel theo back-stack entry và sống qua đổi cấu hình thông thường.

**Câu hỏi truy vấn tiếp:** Nếu quay Back để pop entry rồi mở lại thì còn cùng StudyViewModel không?

**Trả lời:** Entry mới tạo VM và phiên mới.

<a id="q037"></a>

### Q037. Nếu Android hủy process giữa phiên, lần mở sau khôi phục chính xác đến đâu?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 30](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L30), [GradedStudyViewModel.kt dòng 35](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L35), [AppViewModelFactory.kt dòng 40](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L40)

**Câu trả lời ngắn:** Những Study grade đã commit vẫn ở Room. Khi ViewModel bị tạo mới, nó đọc args của route nếu được khôi phục rồi tạo UUID và queue mới. Vị trí, reveal và điểm Review trong RAM không được ghi vào handle.

**Câu hỏi truy vấn tiếp:** Summary đang mở có được lưu thành một lịch sử phiên riêng không?

**Trả lời:** Summary dựng từ state của entry Study. Không có bảng Session riêng.

<a id="q038"></a>

### Q038. Editor dùng Loading, Error, Unavailable và Finished để phân biệt những gì?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorScreen.kt dòng 70](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L70), [EditorViewModel.kt dòng 44](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L44), [FlashcardNavHost.kt dòng 377](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L377)

**Câu trả lời ngắn:** Loading chờ form, Error đi với Retry, Unavailable cho mục mất hoặc không thuộc scope, Finished báo ghi xong để về cha. Lỗi ghi giữ Ready với writeStatus Failed, nên form và draft còn đó.

**Câu hỏi truy vấn tiếp:** Khi insert báo ID dương, Editor còn chờ Flow xác nhận để pop không?

**Trả lời:** VM phát Finished trực tiếp theo kết quả ghi. Màn cha nhận cập nhật từ query Flow của nó.

<a id="q039"></a>

### Q039. Vì sao ProfileViewModel tách writeStatus khỏi state đọc?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ProfileViewModel.kt dòng 20](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L20), [ProfileViewModel.kt dòng 32](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L32), [ProfileViewModel.kt dòng 119](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L119)

**Câu trả lời ngắn:** Danh sách Room và selection có thể phát giá trị mới trong lúc ghi. VM giữ writeStatus rồi copy vào Ready mỗi lần collect, để tiến trình Saving hoặc thông báo kết quả không bị ghi đè bởi emission danh sách.

<a id="q040"></a>

### Q040. Editor lấy initialForm từ Room rồi có cập nhật draft theo mọi emission không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorViewModel.kt dòng 44](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L44), [EditorScreen.kt dòng 171](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L171)

**Câu trả lời ngắn:** Emission đầu cung cấp initialForm. Khi đã Ready, observer chủ yếu phát hiện mục biến mất. Form giữ draft riêng, nên dữ liệu phát lại không tự đè lên chữ người dùng đang gõ.

<a id="q041"></a>

### Q041. ViewModel của Set Detail, Study và Profile sống theo cùng scope không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 60](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L60), [FlashcardNavHost.kt dòng 158](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L158), [FlashcardNavHost.kt dòng 324](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L324)

**Câu trả lời ngắn:** ProfileViewModel được lấy bên ngoài các destination, ở scope của owner chứa host. Set Detail và Study lấy viewModel trong entry tương ứng. Pop entry sẽ giải phóng scope của VM destination đó.

**Câu hỏi truy vấn tiếp:** Có bao nhiêu ViewModel phục vụ sáu màn hình?

**Trả lời:** Năm. Summary dùng state của StudyViewModel.

<a id="q042"></a>

### Q042. Bấm Retry trên Study khi lỗi đọc và lỗi lưu khác nhau thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 73](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L73), [GradedStudyViewModel.kt dòng 114](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L114)

**Câu trả lời ngắn:** Nếu Error khi tải, Retry đọc lại thẻ hoặc summary tùy finishing. Nếu Ready nhưng lưu grade Failed, nó dùng failedGrade để gửi lại cho thẻ hiện tại với cùng session ID.

<a id="nhom-f"></a>

## F. Navigation

<a id="q043"></a>

### Q043. NavHost và NavController có vai trò gì trong FlashcardApp?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 55](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L55), [FlashcardNavHost.kt dòng 55](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L55)

**Câu trả lời ngắn:** NavHost đăng ký các destination và dựng Composable cho route đang mở. NavController thực hiện navigate, pop và quản lý back stack. App đặt logic nối callback và route tại host.

<a id="q044"></a>

### Q044. Route truyền gì sang màn Editor và vì sao dùng Long?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 276](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L276), [EditorViewModel.kt dòng 27](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L27), [AppViewModelFactory.kt dòng 33](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L33)

**Câu trả lời ngắn:** Route sửa thẻ mang profileId, cardSetId và cardId dạng Long, khớp kiểu khóa trong Room. Factory cấp SavedStateHandle để EditorViewModel đọc những ID của entry. Nội dung thẻ đọc lại từ repository.

**Câu hỏi truy vấn tiếp:** Vì sao tách cardSetId khỏi setId trong Editor?

**Trả lời:** Các route card dùng cardSetId để chọn nhánh form Card, còn setId trong Editor là nhánh sửa Set.

<a id="q045"></a>

### Q045. Khi đổi profile A sang B, Back có quay về màn của A không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 66](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L66), [ProfileNavigationTest.kt dòng 139](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L139)

**Câu trả lời ngắn:** Khi profile hợp lệ trở thành B, host mở Set List của B và pop inclusive đến graph ID. Các entry của A bị loại khỏi stack. Các destination sở hữu dữ liệu cũng kiểm routeProfileId với activeProfileId trước khi render.

**Câu hỏi truy vấn tiếp:** Chọn lại A ở trang quản lý khi A vẫn active thì sao?

**Trả lời:** Nếu entry trước thuộc A, host pop trang quản lý thay vì chọn lại hoặc tạo chồng một Set List mới.

<a id="q046"></a>

### Q046. Sau Create, Edit hoặc Delete, app dựa vào đâu để quay về?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 379](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L379), [FlashcardNavHost.kt dòng 176](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L176)

**Câu trả lời ngắn:** Editor phát Finished khi save hoặc xóa card thành công, rồi host pop về parent hoặc fallback Set List. Khi xóa set, observer phát Unavailable vì set đã mất. Host đưa người dùng ra khỏi Detail.

**Câu hỏi truy vấn tiếp:** Khi xóa set trả 0 dòng thì sao?

**Trả lời:** SetDetailViewModel phát Failed, trừ khi observer đồng thời phát bộ mất và host đã quay về danh sách.

<a id="q047"></a>

### Q047. Profile hợp lệ nhưng setId hoặc cardId ở route đã bị xóa thì sao?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [SetDetailViewModel.kt dòng 51](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L51), [EditorViewModel.kt dòng 71](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L71), [FlashcardNavHost.kt dòng 378](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L378)

**Câu trả lời ngắn:** Room trả null nếu không tìm thấy đối tượng đúng bộ và chủ. Set Detail hoặc Editor phát Unavailable, rồi host đưa về Set List tương ứng. Nếu profile của route cũng sai, guard ở host là lớp chặn đầu tiên.

**Câu hỏi truy vấn tiếp:** Guard ở host có thay thế WHERE ownerId trong SQL không?

**Trả lời:** Hai lớp bảo vệ khác nhau. Host kiểm UI, DAO kiểm hàng được đọc hoặc sửa.

<a id="q048"></a>

### Q048. Study và Review có hai màn khác nhau trong NavHost không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 221](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L221), [GradedStudyViewModel.kt dòng 29](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L29), [FlashcardNavHost.kt dòng 330](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L330)

**Câu trả lời ngắn:** Cùng một destination nhận mode Study hoặc Review. ViewModel chọn logic theo mode. Khi Finished, host thay content của entry bằng ReviewSummaryScreen.

<a id="q049"></a>

### Q049. Vì sao Summary kiểm cả destination và hai ID trước khi pop?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 305](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L305)

**Câu trả lời ngắn:** Callback chỉ pop nếu entry trước đúng Set Detail của cùng profile và cùng bộ. Nếu thiếu hoặc sai màn gốc thì host mở explicit route tới đúng bộ. So khớp template route thôi có thể trả về Detail của bộ khác.

**Câu hỏi truy vấn tiếp:** Done và system Back ở Summary có đi cùng đường không?

**Trả lời:** Cả hai gọi returnToSetDetail.

<a id="q050"></a>

### Q050. launchSingleTop giải quyết tình huống nào và giới hạn ở đâu?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 137](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L137)

**Câu trả lời ngắn:** Nó tránh thêm bản sao destination khi destination đó đã ở trên đỉnh stack. Với luồng này, điều đó giảm một số trường hợp thao tác mở màn lặp. Khóa bấm Save hay chống ghi grade trùng vẫn có cơ chế riêng.

<a id="q051"></a>

### Q051. Lúc bấm quản lý hồ sơ rồi chọn lại chính profile đang dùng, effect xử lý sao?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 71](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L71), [FlashcardNavHost.kt dòng 96](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L96)

**Câu trả lời ngắn:** Khi Profiles nằm trên stack, effect lấy owner ở entry trước để biết thư viện đang thuộc ai. Chọn lại cùng profile và đúng entry trước thì chỉ pop Profiles. Chọn profile mới đi qua cập nhật DataStore và chuyển stack.

<a id="nhom-g"></a>

## G. Room Database

<a id="q052"></a>

### Q052. Vì sao dùng Room cho flashcard và DataStore cho profile đang chọn?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardDatabase.kt dòng 8](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L8), [ProfileRepository.kt dòng 24](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L24)

**Câu trả lời ngắn:** Flashcard có quan hệ nhiều cấp, cần lọc owner, đếm và giao dịch giữa lịch và log. Room cho em mô hình quan hệ và SQL để làm việc đó. Một ID lựa chọn là dữ liệu key–value nhỏ nên để trong Preferences DataStore.

<a id="q053"></a>

### Q053. Đọc bốn Entity và quan hệ giữa các khóa giúp em giải thích gì?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardDatabase.kt dòng 9](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L9), [StudySet.kt dòng 14](../../app/src/main/java/com/example/flashcardapp/data/local/StudySet.kt#L14), [Flashcard.kt dòng 15](../../app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt#L15), [ReviewLog.kt dòng 10](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt#L10)

**Câu trả lời ngắn:** Profile có nhiều StudySet, StudySet có nhiều Flashcard, Flashcard có nhiều ReviewLog. Ba bảng đầu có ID tự tăng. ReviewLog dùng khóa ghép sessionId và cardId, nên một thẻ có thể có nhiều log ở các phiên khác nhau.

**Câu hỏi truy vấn tiếp:** Tại sao ReviewLog không cần ownerId riêng?

**Trả lời:** Có thể truy owner bằng FK từ log đến flashcard rồi study set.

<a id="q054"></a>

### Q054. Lớp abstract FlashcardDatabase có thật sự chứa SQL CRUD không?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardDatabase.kt dòng 13](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L13), [ProfileDao.kt dòng 9](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L9)

**Câu trả lời ngắn:** Lớp database khai báo entities, version, DAO accessors và cách mở file. SQL CRUD nằm ở DAO. Room sinh lớp triển khai và ánh xạ kết quả từ SQL sang object Kotlin.

<a id="q055"></a>

### Q055. Xóa một profile đã học làm mất những bản ghi nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ProfileDao.kt dòng 23](../../app/src/main/java/com/example/flashcardapp/data/local/ProfileDao.kt#L23), [StudySet.kt dòng 15](../../app/src/main/java/com/example/flashcardapp/data/local/StudySet.kt#L15), [Flashcard.kt dòng 16](../../app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt#L16), [ReviewLog.kt dòng 16](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt#L16)

**Câu trả lời ngắn:** SQLite cascade từ profile xuống bộ, thẻ rồi log của các thẻ đó. Profile khác vẫn giữ dữ liệu. Repository còn xóa preference nếu ID đang chọn đúng profile vừa xóa.

**Câu hỏi truy vấn tiếp:** Xóa một card có xóa cả Profile không?

**Trả lời:** Cascade đi từ hàng cha bị xóa xuống hàng con. Xóa card chỉ cascade tới log của card.

<a id="q056"></a>

### Q056. LibraryDao.observeSets dùng LEFT JOIN và COUNT(c.id) vì sao?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [LibraryDao.kt dòng 20](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L20), [LibraryDao.kt dòng 28](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L28)

**Câu trả lời ngắn:** LEFT JOIN giữ cả bộ chưa có thẻ. COUNT(c.id) bỏ giá trị NULL của dòng ghép rỗng, nên bộ trống có số thẻ 0. Nếu dùng COUNT(*) ở đây thì dòng rỗng vẫn bị tính.

**Câu hỏi truy vấn tiếp:** Đếm eligible thế nào nếu dueDay tương lai?

**Trả lời:** CASE không trả ID cho thẻ đó, COUNT loại NULL nên nó không tăng eligibleCount.

<a id="q057"></a>

### Q057. Hai index của Flashcard phục vụ kiểu truy vấn nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [Flashcard.kt dòng 19](../../app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt#L19), [ReviewDao.kt dòng 32](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L32), [LibraryDao.kt dòng 59](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L59)

**Câu trả lời ngắn:** Cả hai bắt đầu từ setId để hỗ trợ truy vấn các thẻ trong một bộ. Một index tiếp theo theo createdAt, một theo dueDay. Query Study dùng biểu thức sắp xếp, nên em cần xem query plan trước khi khẳng định SQLite bỏ được phép sort.

<a id="q058"></a>

### Q058. Tại sao insert ReviewLog và update lịch cần cùng transaction?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewDao.kt dòng 99](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L99), [GradeCommitTest.kt dòng 71](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L71)

**Câu trả lời ngắn:** Một đánh giá chỉ có ý nghĩa khi lịch và lịch sử khớp. Nếu update lịch lỗi sau khi insert log, transaction rollback để lần thử sau không thấy một log đã lưu dở.

**Câu hỏi truy vấn tiếp:** Nếu transaction chèn log thành công nhưng update trả 0 thì sao?

**Trả lời:** check(updated == 1) ném lỗi để rollback cả log.

<a id="q059"></a>

### Q059. Từ một câu UPDATE SQLite, làm sao màn danh sách nhận được dữ liệu mới?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [LibraryDao.kt dòng 28](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L28), [SetListViewModel.kt dòng 28](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L28), [FlashcardNavHost.kt dòng 121](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L121)

**Câu trả lời ngắn:** Room invalidate query Flow theo bảng mà nó quan sát. ViewModel map kết quả thành Ready và giữ qua stateIn. NavHost collect theo lifecycle, nên SetListScreen hiển thị giá trị mới khi đang hoạt động phù hợp.

<a id="q060"></a>

### Q060. Vì sao SQL insert card không gán trực tiếp setId từ route?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [LibraryDao.kt dòng 73](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L73), [LibraryDao.kt dòng 75](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L75)

**Câu trả lời ngắn:** Subquery buộc bộ vừa tồn tại vừa thuộc profile yêu cầu ngay tại lúc insert. Nếu không có bộ phù hợp, kết quả NULL vi phạm ràng buộc setId bắt buộc. FK riêng chỉ xác minh bộ tồn tại.

**Câu hỏi truy vấn tiếp:** Cùng setId nhưng profile khác, sửa thẻ có trả lỗi SQL không?

**Trả lời:** Update dùng subquery nên hàng không khớp, trả 0. Insert với setId bắt buộc có thể ném lỗi constraint.

<a id="q061"></a>

### Q061. Database version 1 trong project có cơ chế migration khi tăng version chưa?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardDatabase.kt dòng 10](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L10), [FlashcardDatabase.kt dòng 24](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L24), [research.md dòng 40](../../specs/001-offline-flashcard-study/research.md#L40)

**Câu trả lời ngắn:** Builder hiện chưa đăng ký migration. Hồ sơ thiết kế cho phép reset baseline tiền phát hành khi thay schema phát triển. Nếu nâng schema trên bản có dữ liệu thật, em cần migration giữ dữ liệu và kiểm thử nâng cấp.

<a id="nhom-h"></a>

## H. Repository và Dependency Injection

<a id="q062"></a>

### Q062. ViewModel gọi Repository thay cho DAO mang lại gì trong app này?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [LibraryRepository.kt dòng 24](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L24), [ProfileRepository.kt dòng 50](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L50), [ReviewRepository.kt dòng 41](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L41)

**Câu trả lời ngắn:** Repository tập trung chuẩn hóa text, phối hợp Room với DataStore và đổi biểu diễn ngày trước khi gọi DAO. ViewModel dùng kết quả nghiệp vụ để chuyển UI state, còn SQL nằm ở tầng data.

<a id="q063"></a>

### Q063. Repository bắt buộc phải là interface mới đúng kiến trúc không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [LibraryRepository.kt dòng 14](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L14), [ProfileRepository.kt dòng 15](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L15), [ProfileViewModelTest.kt dòng 32](../../app/src/test/java/com/example/flashcardapp/ui/profile/ProfileViewModelTest.kt#L32)

**Câu trả lời ngắn:** Ba repository hiện là class với dependency truyền qua constructor. Test có thể tiêm DAO giả hoặc tạo Room test. Interface repository có thể hữu ích khi cần thay nhiều implementation hoặc test ở đúng biên đó.

<a id="q064"></a>

### Q064. Khởi tạo AppContainer chính xác xảy ra lúc nào và cấp những gì?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardApplication.kt dòng 11](../../app/src/main/java/com/example/flashcardapp/FlashcardApplication.kt#L11), [AppContainer.kt dòng 10](../../app/src/main/java/com/example/flashcardapp/AppContainer.kt#L10), [AppViewModelFactory.kt dòng 15](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L15)

**Câu trả lời ngắn:** Container là lazy, thường được đọc lần đầu khi factory tạo ProfileViewModel. Nó lấy các DAO từ cùng Room database và tạo ba repository. ProfileRepository nhận thêm Preferences DataStore.

**Câu hỏi truy vấn tiếp:** Xoay màn hình có tạo AppContainer mới không?

**Trả lời:** Không, Application và container vẫn giữ trong cùng process.

<a id="q065"></a>

### Q065. Tại sao Manual DI hợp lý ở đây và khác Hilt ra sao?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [AppContainer.kt dòng 10](../../app/src/main/java/com/example/flashcardapp/AppContainer.kt#L10), [AppViewModelFactory.kt dòng 16](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L16), [research.md dòng 38](../../specs/001-offline-flashcard-study/research.md#L38)

**Câu trả lời ngắn:** Phạm vi một module và ít dependency nên constructor wiring có thể đọc trực tiếp. Manual DI nghĩa là code tự lắp dependency và tạo ViewModel. Hilt có thể tự sinh wiring dựa trên binding, annotation và scope khi graph lớn hơn.

**Câu hỏi truy vấn tiếp:** Yêu cầu nào sẽ khiến em cân nhắc chuyển sang Hilt?

**Trả lời:** Khi graph dependency lớn, nhiều scope hoặc nhiều nhóm lắp implementation, có thể cân nhắc framework để chuẩn hóa wiring.

<a id="q066"></a>

### Q066. EditorViewModel nhận route arguments lẫn repository từ đâu?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [AppViewModelFactory.kt dòng 33](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L33), [EditorViewModel.kt dòng 23](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L23), [FlashcardNavHost.kt dòng 356](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L356)

**Câu trả lời ngắn:** Factory tạo SavedStateHandle từ CreationExtras của entry. Nó lấy LibraryRepository từ container của FlashcardApplication rồi truyền cả hai qua constructor. Bản thân EditorViewModel không cần Context.

<a id="q067"></a>

### Q067. Tại sao getDatabase dùng applicationContext, volatile và synchronized?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardDatabase.kt dòng 19](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L19), [FlashcardDatabase.kt dòng 22](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L22)

**Câu trả lời ngắn:** applicationContext phù hợp vòng đời database, tránh giữ Activity đã bị hủy. volatile giúp instance mới được thấy qua các thread. synchronized và kiểm tra lại bên trong tránh hai thread cùng build.

<a id="q068"></a>

### Q068. Làm sao chạy NavHost test với dữ liệu riêng mà không dùng kho thật của app?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 58](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L58), [LibraryNavigationTest.kt dòng 255](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L255)

**Câu trả lời ngắn:** Host nhận factory qua tham số có mặc định. Test truyền factory dựng VM từ repository, Room và DataStore dành cho test. Đây là điểm tiêm ở cả luồng UI.

<a id="q069"></a>

### Q069. Vì sao ProfileRepository không tin ngay ID trong Preferences?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ProfileRepository.kt dòng 24](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L24), [ProfileRepository.kt dòng 32](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L32)

**Câu trả lời ngắn:** Preferences lưu lựa chọn lịch sử, còn Room xác định profile có tồn tại. Repo kết hợp hai luồng để trả ID hợp lệ hoặc null. Khi ghi lựa chọn mới, nó cũng kiểm profile tồn tại trước khi ghi.

<a id="nhom-i"></a>

## I. Coroutines và Reactive Programming

<a id="q070"></a>

### Q070. Coroutine khác Thread thế nào trong Editor khi nhấn Save?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorViewModel.kt dòng 114](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L114), [LibraryDao.kt dòng 50](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L50)

**Câu trả lời ngắn:** Thread là tài nguyên thực thi. Coroutine có thể tạm dừng khi chờ thao tác Room và tiếp tục sau đó theo dispatcher. Editor launch trong viewModelScope để sắp xếp Busy rồi nhận kết quả, và công việc bị hủy khi ViewModel được clear.

<a id="q071"></a>

### Q071. Khai báo suspend có tự chạy trên background thread không?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [EditorViewModel.kt dòng 171](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L171), [LibraryDao.kt dòng 75](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L75)

**Câu trả lời ngắn:** Suspend cho phép hàm tạm dừng và tiếp tục. Dispatcher hoặc API được gọi quyết định nơi thực thi. Room cung cấp API suspend cho thao tác database, còn coroutine của ViewModel điều phối UI state.

**Câu hỏi truy vấn tiếp:** Một phép tính CPU nặng có tự rời Main khi đặt trong suspend fun không?

**Trả lời:** Không. Cần dispatcher phù hợp hoặc một API tự xử lý việc đó.

<a id="q072"></a>

### Q072. Vì sao các catch phải ném lại CancellationException?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [EditorViewModel.kt dòng 128](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L128), [GradedStudyViewModel.kt dòng 127](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L127)

**Câu trả lời ngắn:** Khi ViewModel bị clear, scope có thể hủy công việc. Ném lại CancellationException giữ hành vi hủy của coroutine. Nếu xử lý như lỗi ghi thông thường, UI có thể nhận Failed sai ngữ cảnh.

**Câu hỏi truy vấn tiếp:** Coroutine bị hủy có đồng nghĩa DB đã rollback mọi grade trước đó không?

**Trả lời:** Không. Dữ liệu transaction đã commit trước khi hủy vẫn còn.

<a id="q073"></a>

### Q073. Flow ở DAO và StateFlow ở ViewModel khác nhau thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [LibraryDao.kt dòng 28](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L28), [SetListViewModel.kt dòng 28](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L28), [SetListViewModel.kt dòng 38](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L38)

**Câu trả lời ngắn:** Flow query Room chạy khi được collect và phát kết quả khi dữ liệu liên quan đổi. stateIn biến luồng UI thành StateFlow có giá trị hiện tại để màn hình đọc ngay, kể cả Loading ban đầu.

<a id="q074"></a>

### Q074. Vì sao Set List và Set Detail collect ở RESUMED?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 122](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L122), [SetDetailViewModel.kt dòng 80](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L80), [SetListViewModel.kt dòng 32](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L32)

**Câu trả lời ngắn:** Khi tạm rời màn, collector dừng theo lifecycle và upstream có thể ngừng vì WhileSubscribed. Khi quay lại, subscription mới lấy ngày hiện tại, nên có thể làm mới số thẻ sẵn sàng mà không cần ghi database.

**Giải thích bổ sung:** Đang giữ mở màn qua nửa đêm thì sao? Không có timer đổi ngày ngay, nên số ready có thể giữ theo ngày cũ.

<a id="q075"></a>

### Q075. Bấm Save hai lần liên tiếp, vì sao thường chỉ có một lần ghi?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorViewModel.kt dòng 114](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L114), [EditorViewModel.kt dòng 120](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L120)

**Câu trả lời ngắn:** Save kiểm Ready và Busy, rồi gán Busy trước khi launch coroutine. Lần tap tiếp theo gặp guard dù UI chưa kịp vẽ lại. Đây là bảo vệ đường thao tác qua VM trên Main, không phải khóa toàn database.

<a id="q076"></a>

### Q076. .first() trong prepareStudy khác collect danh sách thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [SetDetailViewModel.kt dòng 100](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L100)

**Câu trả lời ngắn:** Khi bấm Start, VM cần một số đếm để quyết định vào phiên. first chờ emission đầu rồi kết thúc collection đó. Danh sách và Detail vẫn quan sát lâu dài để cập nhật giao diện.

<a id="q077"></a>

### Q077. Tại sao SetListViewModel có retryCount và vòng while thay vì gọi collect mới mỗi lần bấm?

**Mức độ:** Advanced

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [SetListViewModel.kt dòng 29](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L29), [SetListViewModel.kt dòng 36](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L36), [SetListViewModel.kt dòng 45](../../app/src/main/java/com/example/flashcardapp/ui/library/SetListViewModel.kt#L45)

**Câu trả lời ngắn:** Luồng hiện tại emitAll dữ liệu cho tới khi upstream lỗi. Sau khi phát Error, nó chờ counter khác lần trước để chạy lại rồi lấy ngày mới. Retry chỉ đổi counter ở Error, nên không mở thêm một collector chính trên trạng thái Ready.

<a id="nhom-j"></a>

## J. Business Logic của FlashcardApp

<a id="q078"></a>

### Q078. Giải thích Spaced Repetition của app trong 20 giây.

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewRules.kt dòng 13](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L13), [ReviewRules.kt dòng 18](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L18)

**Câu trả lời ngắn:** App dùng bậc cố định. Remembered tiến một bậc và lấy khoảng 1, 3, 7, 14, 30 hoặc 60 ngày, tối đa bậc 6. Forgot đặt về bậc 0 và hẹn ngày mai.

**Câu hỏi truy vấn tiếp:** Forgot ở bậc 6 hẹn 60 ngày hay một ngày?

**Trả lời:** Một ngày và stage 0.

<a id="q079"></a>

### Q079. Một thẻ đang stage 1 và đến hạn ngày 20/11, em chấm ngày 24/11. Lịch mới là gì?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewRules.kt dòng 18](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L18), [ReviewRepository.kt dòng 55](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L55)

**Câu trả lời ngắn:** Remembered lên stage 2 và cộng ba ngày từ 24/11, nên hạn mới là 27/11. Nếu chọn Forgot thì stage về 0 và hạn là 25/11. App tính từ ngày chấm, kể cả thẻ đã quá hạn.

<a id="q080"></a>

### Q080. Start study và Start review khác nhau về thẻ và việc lưu kết quả thế nào?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 196](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L196), [GradedStudyViewModel.kt dòng 103](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L103), [GradedStudyViewModel.kt dòng 114](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L114)

**Câu trả lời ngắn:** Study lấy thẻ mới hoặc đến hạn và lưu grade cùng lịch. Review duyệt mọi thẻ của bộ, kể cả thẻ chưa đến hạn. Review vẫn có đánh giá và tổng kết, còn các đếm nằm trong phiên.

**Câu hỏi truy vấn tiếp:** Bộ có toàn thẻ tương lai thì nút nào còn bật?

**Trả lời:** Start review có thể bật nếu bộ có thẻ và không đang có thao tác bận.

<a id="q081"></a>

### Q081. Thẻ nào được học trước nếu trong bộ có cả thẻ quá hạn và thẻ mới?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewDao.kt dòng 32](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L32), [ReviewDao.kt dòng 35](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L35)

**Câu trả lời ngắn:** Study xếp thẻ đã có ngày đến hạn trước, ngày cũ hơn lên trước. Thẻ mới theo createdAt. ID phá hòa để thứ tự ổn định. Review dùng createdAt và ID cho toàn bộ bộ thẻ.

**Câu hỏi truy vấn tiếp:** Review có ưu tiên thẻ quá hạn không?

**Trả lời:** Không. Query Review xếp theo createdAt rồi ID.

<a id="q082"></a>

### Q082. Tại sao phiên giữ danh sách ID thay vì giữ toàn bộ Flashcard?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 35](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L35), [GradedStudyViewModel.kt dòng 196](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L196), [ReviewRepository.kt dòng 27](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L27)

**Câu trả lời ngắn:** ID cố định giúp giữ thứ tự và danh sách slot lúc bắt đầu. Khi đến lượt, VM đọc thẻ theo owner và set, rồi kiểm tra ngày lại nếu là Study. Thẻ mới thêm sẽ vào phiên sau.

**Câu hỏi truy vấn tiếp:** Một thẻ đã mở có tự đổi nội dung nếu database update ngay không?

**Trả lời:** Màn dùng currentCard đã đọc cho slot hiện hành. Lần đọc sau mới lấy snapshot mới.

<a id="q083"></a>

### Q083. Sau khi lật về Front lần nữa, vì sao vẫn chấm được?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 47](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L47), [GradedStudyViewModel.kt dòng 61](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L61)

**Câu trả lời ngắn:** answerRevealed ghi nhận rằng người dùng đã xem đáp án ít nhất một lần ở slot hiện tại. Khi lật về Front, code đổi face và chữ, còn cờ giữ true. Thẻ kế tiếp đặt cờ về false.

**Câu hỏi truy vấn tiếp:** Giá trị face == Back và answerRevealed == true có tương đương không?

**Trả lời:** Back hàm ý đã reveal, nhưng trở về Front không xóa cờ reveal của slot.

<a id="q084"></a>

### Q084. Nếu cùng một sessionId và cardId gửi hai grade, kết quả nào được giữ?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewDao.kt dòng 110](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L110), [ReviewLog.kt dòng 10](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt#L10), [GradeCommitTest.kt dòng 99](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L99)

**Câu trả lời ngắn:** Grade commit trước được giữ. Lần gửi sau thấy hasGrade và trả true mà không đổi lịch lần hai. Khóa ghép và transaction tiếp tục bảo vệ ở tầng dữ liệu khi có ghi cạnh tranh.

**Câu hỏi truy vấn tiếp:** Nếu session mới chấm lại thẻ ngay khi nó vẫn chưa đến hạn thì sao?

**Trả lời:** Không có log cùng session mới, nên đi qua kiểm eligibility và bị trả false khi lịch còn tương lai.

<a id="q085"></a>

### Q085. Thoát giữa phiên sau hai thẻ đã chấm, chuyện gì xảy ra với thẻ còn lại?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 97](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L97), [GradedStudyViewModel.kt dòng 86](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L86), [GradedStudyViewModel.kt dòng 171](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L171)

**Câu trả lời ngắn:** Trong Ready, Exit hoặc Back mở hộp xác nhận. Sau khi xác nhận, Summary phản ánh các grade đã commit của Study hoặc số đã đếm của Review. Các thẻ chưa chấm giữ lịch cũ.

**Câu hỏi truy vấn tiếp:** Thoát khi chưa chấm thẻ nào nhưng đã mở thẻ thì thấy gì?

**Trả lời:** Summary có số đếm 0 và ẩn phần Recall.

<a id="q086"></a>

### Q086. Tổng kết tính phần trăm như thế nào và tại sao có lúc không thấy Recall?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewRules.kt dòng 29](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L29), [ReviewSummaryScreen.kt dòng 43](../../app/src/main/java/com/example/flashcardapp/ui/study/ReviewSummaryScreen.kt#L43)

**Câu trả lời ngắn:** Recall là Remembered chia tổng Remembered và Forgot, rồi làm tròn phần trăm. Với 2 Remembered và 1 Forgot, kết quả là 67%. Khi chưa chấm thẻ nào, mẫu số 0 nên hàm trả null và UI ẩn Recall.

**Câu hỏi truy vấn tiếp:** Nếu một Forgot và không Remembered thì sao?

**Trả lời:** Recall là 0%, vì mẫu số là 1. Trường hợp ẩn chỉ xảy ra khi tổng bằng 0.

<a id="q087"></a>

### Q087. Ngày tạo, ngày ôn và timestamp chấm khác nhau thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [Flashcard.kt dòng 30](../../app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt#L30), [Flashcard.kt dòng 33](../../app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt#L33), [ReviewRepository.kt dòng 54](../../app/src/main/java/com/example/flashcardapp/data/ReviewRepository.kt#L54)

**Câu trả lời ngắn:** createdAt và reviewedAt lưu epoch millis để biểu diễn thời điểm. dueDay lưu epoch day của LocalDate để so ngày ôn. App xác định lịch từ ngày địa phương lúc chấm, nên qua nửa đêm có thể dùng ngày khác với lúc bắt đầu.

<a id="q088"></a>

### Q088. Có thể chỉ ra streak hoặc ngày bắt đầu học của profile ở database không?

**Mức độ:** Basic

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardDatabase.kt dòng 9](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L9), [ReviewLog.kt dòng 25](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt#L25), [FlashcardNavHost.kt dòng 52](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L52)

**Câu trả lời ngắn:** App lưu dấu thời gian tạo profile, tạo thẻ và sự kiện rating Study. Schema và UI hiện chưa có streak, lịch hoạt động hoặc ngày bắt đầu học riêng. Review cũng không tạo ReviewLog.

<a id="nhom-k"></a>

## K. Testing và xử lý lỗi

<a id="q089"></a>

### Q089. Unit Test và Instrumentation Test trong repo kiểm những gì khác nhau?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewRulesTest.kt dòng 12](../../app/src/test/java/com/example/flashcardapp/domain/ReviewRulesTest.kt#L12), [GradeCommitTest.kt dòng 26](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L26), [StudyNavigationTest.kt dòng 67](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L67)

**Câu trả lời ngắn:** JVM test kiểm hàm nghiệp vụ và ViewModel bằng input kiểm soát được. Instrumentation chạy trên Android để kiểm Room, DataStore và cây Compose cùng điều hướng.

<a id="q090"></a>

### Q090. Chứng minh rollback grade bằng test nào và vì sao bằng chứng đáng tin?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradeCommitTest.kt dòng 71](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L71), [GradeCommitTest.kt dòng 73](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L73)

**Câu trả lời ngắn:** GradeCommitTest cài SQLite trigger làm câu update lịch thất bại. Kiểm thử xác nhận log cũng bị rollback, rồi bỏ trigger để thử lại và lưu đúng một grade. Đây là phép thử database thật trên Android.

**Câu hỏi truy vấn tiếp:** Vì sao có test reopen file sau retry?

**Trả lời:** Để xác minh kết quả còn sau khi đóng và mở lại Room, một kiểm tra khác với giao dịch thành công trong cùng instance.

<a id="q091"></a>

### Q091. Test nào chứng minh Review không ghi lịch hoặc lịch sử?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [StudyNavigationTest.kt dòng 206](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L206), [GradedStudyViewModelTest.kt dòng 86](../../app/src/test/java/com/example/flashcardapp/ui/study/GradedStudyViewModelTest.kt#L86)

**Câu trả lời ngắn:** Compose test đi qua phiên Review, xác nhận thứ tự thẻ và đối chiếu lịch cùng logs sau phiên. JVM test bổ sung điều kiện phải reveal và đếm đánh giá trong bộ nhớ.

<a id="q092"></a>

### Q092. Làm sao biết việc đổi profile thật sự dọn stack và dữ liệu không bị lộ?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ProfileNavigationTest.kt dòng 139](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L139), [LibraryNavigationTest.kt dòng 102](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L102)

**Câu trả lời ngắn:** Một test đổi hồ sơ rồi kiểm Back không mở lại stack cũ. Test còn lại dùng dữ liệu nhiều chủ, kiểm Set List và fallback khi mở route stale.

<a id="q093"></a>

### Q093. Test nào cho thấy người dùng không mất chữ sau lỗi Save?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [LibraryNavigationTest.kt dòng 138](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L138), [EditorViewModel.kt dòng 131](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L131)

**Câu trả lời ngắn:** LibraryNavigationTest làm thao tác ghi lỗi, quan sát feedback và xác nhận draft được giữ. Nó còn dùng StateRestorationTester để kiểm cơ chế khôi phục state Compose trong fixture.

<a id="q094"></a>

### Q094. Room in-memory dùng trong test khác lúc mở database thật thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ReviewQueueTest.kt dòng 38](../../app/src/androidTest/java/com/example/flashcardapp/data/ReviewQueueTest.kt#L38), [LibraryIntegrityTest.kt dòng 40](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L40), [FlashcardDatabase.kt dòng 24](../../app/src/main/java/com/example/flashcardapp/data/local/FlashcardDatabase.kt#L24)

**Câu trả lời ngắn:** Room in-memory tốt cho fixture độc lập, dữ liệu mất khi đóng instance. Test cần chứng minh dữ liệu tồn tại sau khi mở lại phải dùng file database. Database thật của app có tên flashcard_database.

<a id="q095"></a>

### Q095. Các checkpoint cho biết bao nhiêu test và còn giới hạn gì?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [quickstart.md dòng 184](../../specs/001-offline-flashcard-study/quickstart.md#L184), [quickstart.md dòng 60](../../specs/001-offline-flashcard-study/quickstart.md#L60)

**Câu trả lời ngắn:** T038 ghi nhận 24 JVM và 35 instrumentation test pass, device là WayDroid API 33. Đây là báo cáo lịch sử. Smoke lịch live API 24 đã được miễn, nên em không dùng kết quả ấy để khẳng định luồng lịch được kiểm trên máy API 24.

<a id="q096"></a>

### Q096. Error do hồ sơ mất khác Error do DataStore đọc thất bại thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ProfileRepository.kt dòng 24](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L24), [ProfileViewModel.kt dòng 32](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L32), [ProfileNavigationTest.kt dòng 112](../../app/src/androidTest/java/com/example/flashcardapp/ui/profile/ProfileNavigationTest.kt#L112)

**Câu trả lời ngắn:** ID không còn trong Room là dữ liệu hợp lệ với selection null. Lỗi đọc đưa state sang ProfileUiState.Error và UI hiện Retry. Nếu đọc lại thành công, host có thể mở thư viện của ID vẫn hợp lệ.

<a id="q097"></a>

### Q097. Những kịch bản nào cần test thêm nếu chuẩn bị phát hành rộng rãi?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [LibraryNavigationTest.kt dòng 162](../../app/src/androidTest/java/com/example/flashcardapp/ui/library/LibraryNavigationTest.kt#L162), [GradedStudyViewModel.kt dòng 30](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L30), [quickstart.md dòng 203](../../specs/001-offline-flashcard-study/quickstart.md#L203)

**Câu trả lời ngắn:** Em sẽ phân biệt restoration của Compose với process death thực sự, rồi kiểm lại route, draft và grade khi hệ thống dừng tiến trình. Em cũng sẽ kiểm lịch trên thiết bị tối thiểu và bổ sung ca giữ màn mở qua nửa đêm. Các checkpoint hiện tại chưa bao phủ toàn bộ các tình huống đó.

<a id="nhom-l"></a>

## L. Vận dụng kiến thức khóa học

<a id="q098"></a>

### Q098. Chỉ ra ba chỗ em áp dụng Inventory App vào FlashcardApp.

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [LibraryDao.kt dòng 18](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L18), [LibraryRepository.kt dòng 14](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L14), [AppViewModelFactory.kt dòng 22](../../app/src/main/java/com/example/flashcardapp/AppViewModelFactory.kt#L22), [Android Basics with Compose — Room](https://developer.android.com/courses/pathways/android-basics-compose-unit-6-pathway-2)

**Câu trả lời ngắn:** Em dùng DAO Flow và suspend cho CRUD, truyền DAO vào repository, rồi dùng createSavedStateHandle trong factory cho màn có đối số. Những chỗ này tương ứng với ItemDao, OfflineItemsRepository và AppViewModelProvider của Inventory.

**Câu hỏi truy vấn tiếp:** Trong mẫu Inventory, stateIn được dùng ở đâu?

**Trả lời:** HomeViewModel chuyển stream của danh sách item thành UI StateFlow. FlashcardApp áp dụng ở SetListViewModel.

<a id="q099"></a>

### Q099. Cupcake giúp em thiết kế phần điều hướng nào?

**Mức độ:** Basic

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 55](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L55), [FlashcardNavHost.kt dòng 305](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L305), [Android Basics with Compose — Navigation Compose](https://developer.android.com/courses/pathways/android-basics-compose-unit-4-pathway-2)

**Câu trả lời ngắn:** Cupcake gợi mẫu NavHost, callback từ screen và thao tác back stack ở host. FlashcardApp thêm IDs theo route, xác thực active profile và kiểm đúng màn gốc trước khi quay về.

<a id="q100"></a>

### Q100. Mars Photos ảnh hưởng gì đến code offline này?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [AppContainer.kt dòng 10](../../app/src/main/java/com/example/flashcardapp/AppContainer.kt#L10), [FlashcardApplication.kt dòng 11](../../app/src/main/java/com/example/flashcardapp/FlashcardApplication.kt#L11), [GradedStudyScreen.kt dòng 62](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L62), [Android Basics with Compose — Data layer](https://developer.android.com/courses/pathways/android-basics-compose-unit-5-pathway-2)

**Câu trả lời ngắn:** Em lấy cách lắp dependency ở Application, constructor injection và sealed UI state. FlashcardApp áp dụng cho DAO local và StateFlow, còn Mars Photos có repository gọi API ảnh và state trong ViewModel mẫu.

<a id="q101"></a>

### Q101. Dessert Release lưu gì và FlashcardApp mở rộng mẫu đó ra sao?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardApplication.kt dòng 8](../../app/src/main/java/com/example/flashcardapp/FlashcardApplication.kt#L8), [ProfileRepository.kt dòng 21](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L21), [ProfileRepository.kt dòng 24](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L24), [Android Basics with Compose — DataStore](https://developer.android.com/courses/pathways/android-basics-compose-unit-6-pathway-3)

**Câu trả lời ngắn:** Dessert Release lưu tùy chọn bố cục bằng Preferences DataStore. Ở đây app lưu Long là ID hồ sơ và đối chiếu nó với luồng Profile từ Room vì bản ghi được tham chiếu có thể bị xóa.

<a id="q102"></a>

### Q102. Trong phần Study, đoạn nào vượt ra ngoài ví dụ CRUD của Inventory?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ReviewDao.kt dòng 100](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L100), [ReviewRules.kt dòng 18](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L18), [ReviewLog.kt dòng 10](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewLog.kt#L10)

**Câu trả lời ngắn:** Study cần kiểm ngày, tính bậc tiếp theo, dùng PK ghép để xác định một đánh giá và cập nhật hai bảng trong cùng transaction. Đó là cách em mở rộng ví dụ Room và coroutines của khóa học cho nghiệp vụ flashcard.

<a id="q103"></a>

### Q103. Giải thích một điểm FlashcardApp học từ ItemDetailsScreen nhưng có xử lý riêng.

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorScreen.kt dòng 247](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L247), [EditorViewModel.kt dòng 136](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L136), [FlashcardNavHost.kt dòng 379](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L379)

**Câu trả lời ngắn:** Inventory giữ cờ xác nhận xóa bằng rememberSaveable trong Composable. FlashcardApp giữ hộp thoại trong UI theo cùng ý tưởng, rồi chờ VM xác nhận kết quả ghi trước khi điều hướng về màn cha.

<a id="nhom-m"></a>

## M. Code Review và câu hỏi phản biện

<a id="q104"></a>

### Q104. Trong submitGrade(), vì sao hasGrade phải chạy trước kiểm tra đến hạn?

**Mức độ:** Advanced

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewDao.kt dòng 110](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L110), [ReviewDao.kt dòng 114](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L114)

**Câu trả lời ngắn:** Lần commit đầu đã đẩy dueDay sang tương lai. Nếu lần retry kiểm ngày trước, nó có thể trả false dù grade cùng phiên và thẻ đã tồn tại. Kiểm hasGrade trước làm retry nhận đúng trạng thái đã lưu.

**Giải thích bổ sung:** getCard vẫn chạy trước hasGrade để xác minh thẻ đúng profile và bộ, kể cả khi sessionId trùng.

**Câu hỏi truy vấn tiếp:** Nếu đổi thứ tự và lại gửi Forgot cho thẻ Remembered đã commit thì người học thấy gì?

**Trả lời:** Lần retry có thể bị xử lý như thẻ không còn eligible, dù log Remembered vẫn tồn tại. Kiểm trùng trước giữ semantics true cho lần đó.

<a id="q105"></a>

### Q105. check(updated == 1) bảo vệ điều gì sau insertGrade?

**Mức độ:** Advanced

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewDao.kt dòng 119](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L119), [ReviewDao.kt dòng 97](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L97)

**Câu trả lời ngắn:** Nếu update không sửa đúng một hàng, check ném exception. Transaction rollback cả log vừa chèn. Bỏ check sẽ có đường báo thành công dù lịch chưa đổi.

**Câu hỏi truy vấn tiếp:** Vì sao không chỉ đổi check thành return false?

**Trả lời:** False kết thúc transaction bình thường. Log vừa chèn có thể bị commit và lệch lịch.

<a id="q106"></a>

### Q106. ReviewDao.submitGrade trả true, false và ném lỗi mang ba nghĩa gì?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ReviewDao.kt dòng 100](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L100), [GradedStudyViewModel.kt dòng 136](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L136)

**Câu trả lời ngắn:** True nghĩa là phiên có grade đã commit cho thẻ, có thể từ lượt trước. False là thẻ thiếu, ngoài phạm vi hoặc không còn đủ điều kiện. Exception từ ghi hoặc transaction làm VM giữ slot và hiện Retry.

**Giải thích bổ sung:** Nếu false thì có hiện nút Retry không? VM tiến sang vị trí tiếp theo và không tăng ratedCount.

<a id="q107"></a>

### Q107. Tại sao đã chặn nút Saving mà vẫn cần chống trùng ở Room?

**Mức độ:** Advanced

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 200](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L200), [GradedStudyViewModel.kt dòng 116](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L116), [GradeCommitTest.kt dòng 99](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L99)

**Câu trả lời ngắn:** Khóa UI và guard của VM xử lý thao tác lặp trong màn hình. Transaction và PK ghép bảo vệ dữ liệu nếu hai lệnh vẫn đến DAO. Test gửi hai grade cạnh tranh và xác nhận chỉ một log cùng một cập nhật lịch.

**Câu hỏi truy vấn tiếp:** UI disable cùng PK có đủ nếu bỏ transaction không?

**Trả lời:** PK ngăn log lặp, nhưng không bảo đảm log và cập nhật lịch commit hoặc rollback cùng nhau.

<a id="q108"></a>

### Q108. Đã kiểm count ở Set Detail, vì sao GradedStudyViewModel còn kiểm lại queue và slot?

**Mức độ:** Advanced

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [SetDetailViewModel.kt dòng 90](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L90), [GradedStudyViewModel.kt dòng 196](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L196), [StudyNavigationTest.kt dòng 276](../../app/src/androidTest/java/com/example/flashcardapp/ui/study/StudyNavigationTest.kt#L276)

**Câu trả lời ngắn:** Count chỉ đúng lúc nhấn Start. Dữ liệu, quyền sở hữu hoặc ngày có thể đổi trước khi vào màn hay trước một slot. VM phiên tải lại theo scope và có thể trở về Detail nếu không còn thẻ hợp lệ.

**Câu hỏi truy vấn tiếp:** Nếu cả lượt kiểm tra vẫn thấy card hợp lệ nhưng đến lúc chấm thì sao?

**Trả lời:** submitGrade kiểm scope và ngày lần nữa bên trong transaction.

<a id="q109"></a>

### Q109. Vì sao Card 3 of 3 có thể xuất hiện khi Rated mới là 1?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 153](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L153), [GradedStudyViewModel.kt dòng 196](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L196)

**Câu trả lời ngắn:** Position tính theo slot trong danh sách ID đã chụp. Nếu thẻ thứ hai bị xóa trước lượt đọc, VM bỏ qua slot đó. Rated chỉ tăng khi có grade hợp lệ, nên hai con số có thể khác nhau.

**Câu hỏi truy vấn tiếp:** Nếu Rated khác Position có phải thiếu dữ liệu không?

**Trả lời:** Có thể là chủ đích khi slot bị bỏ qua. Position và Rated đo hai đại lượng khác nhau.

<a id="q110"></a>

### Q110. finishing đặt ra để chặn tình huống nào sau một lệnh suspend?

**Mức độ:** Advanced

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 147](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L147), [GradedStudyViewModel.kt dòng 209](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L209), [GradedStudyViewModel.kt dòng 171](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L171)

**Câu trả lời ngắn:** Một lần đọc thẻ có thể trả về sau khi người dùng yêu cầu kết thúc. Các guard ngăn kết quả đọc đó mở lại Ready và đè trạng thái tổng kết. Đây là chốt cho state chuyển muộn, còn coroutine vẫn tuân theo vòng đời VM.

**Câu hỏi truy vấn tiếp:** Đang đọc summary mà em bấm Exit thì sao?

**Trả lời:** Khi finishing và chưa Error, finishSession return. Khi lỗi đọc tổng kết, Exit chuyển Closed.

<a id="q111"></a>

### Q111. Bấm Back đúng lúc hiện Saving một rating thì sao?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [GradedStudyScreen.kt dòng 97](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyScreen.kt#L97), [GradedStudyViewModel.kt dòng 86](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L86)

**Câu trả lời ngắn:** Nút Exit bị disable và BackHandler gọi requestExit, nơi Saving khiến hàm thoát ngay. ViewModel cũng tự guard. Khi ghi xong, người dùng có thể thoát hoặc tiếp tục theo trạng thái mới.

**Giải thích bổ sung:** Force-stop có bị chặn không? Không. Nếu Study đã commit thì dữ liệu vẫn tồn tại, còn trạng thái phiên trong RAM mất.

<a id="q112"></a>

### Q112. Retry sau lỗi ghi giữ nguyên thời điểm review ban đầu không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 73](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L73), [GradedStudyViewModel.kt dòng 115](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L115), [ReviewDao.kt dòng 110](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L110)

**Câu trả lời ngắn:** Retry giữ session, card và grade, nhưng lấy ZonedDateTime.now mới. Nếu lần trước rollback và người dùng retry qua nửa đêm, lịch lấy ngày mới. Nếu đã có log, nhánh idempotent giữ lịch đã commit.

**Câu hỏi truy vấn tiếp:** Nút Remembered và Forgot có bị khóa luôn ở trạng thái Failed không?

**Trả lời:** Không. Sau khi đã reveal, màn cho Retry grade cũ hoặc chọn một grade khác.

<a id="q113"></a>

### Q113. Có trường hợp Delete Profile báo lỗi dù Room đã xóa profile không?

**Mức độ:** Advanced

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [ProfileRepository.kt dòng 50](../../app/src/main/java/com/example/flashcardapp/data/ProfileRepository.kt#L50), [ProfileViewModel.kt dòng 97](../../app/src/main/java/com/example/flashcardapp/ui/profile/ProfileViewModel.kt#L97)

**Câu trả lời ngắn:** Có. Repository xóa Room trước rồi gọi edit DataStore để dọn ID. Nếu bước hai ném lỗi, VM báo Failed dù cascade đã commit. Luồng chọn vẫn lọc ID mồ côi khi dữ liệu Room đã đổi.

**Câu hỏi truy vấn tiếp:** Có thể dùng Room transaction để gộp luôn DataStore edit không?

**Trả lời:** Room transaction chỉ bao phần SQLite của nó. Hai kho cần một chính sách điều phối riêng nếu muốn xử lý partial failure.

<a id="q114"></a>

### Q114. Bỏ guard loading trong effect kiểm owner của NavHost thì hậu quả gì?

**Mức độ:** Advanced

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 68](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L68), [FlashcardNavHost.kt dòng 80](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L80)

**Câu trả lời ngắn:** Trong lúc đang khôi phục state, activeProfileId có thể chưa xác định. Nếu so ngay với ID của entry đã restore, host có thể xóa stack hợp lệ quá sớm. Guard cho việc đọc profile thời gian hoàn tất.

**Giải thích bổ sung:** Nếu đọc lỗi thì sao? Error có activeProfileId null và loading false, nên code hiện có thể dọn một stack sở hữu khi lỗi đọc xảy ra.

<a id="q115"></a>

### Q115. Editor xử lý thế nào nếu đối tượng Room biến mất lúc đang Busy?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorViewModel.kt dòng 61](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L61), [EditorViewModel.kt dòng 136](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L136)

**Câu trả lời ngắn:** Observer trì hoãn chuyển Unavailable trong lúc Busy, ví dụ lúc chính thao tác xóa làm query trả null. Kết quả lệnh ghi sau đó quyết định Finished hoặc Unavailable. Nếu lệnh ném lỗi, VM giữ Ready Failed và không tự chuyển theo một emission null đã bỏ qua.

**Câu hỏi truy vấn tiếp:** Xóa card thành công thì state nào điều hướng?

**Trả lời:** EditorUiState.Finished từ kết quả deleteCard.

<a id="q116"></a>

### Q116. Đang mở Editor rồi Flow đọc lỗi, em có thấy màn Error luôn không?

**Mức độ:** Advanced

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorViewModel.kt dòng 47](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L47), [EditorViewModel.kt dòng 48](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L48)

**Câu trả lời ngắn:** Màn Error chỉ được set nếu lỗi khi đang Loading. Nếu Editor đã Ready, catch không đổi state và collector đó kết thúc. Scoped write vẫn kiểm quyền khi người dùng Save, nhưng app hiện không báo lỗi quan sát trong form Ready.

**Câu hỏi truy vấn tiếp:** Nếu sửa hiện tại rồi nhấn Save sau lỗi đọc hậu kỳ thì code dựa vào gì?

**Trả lời:** Repository và DAO vẫn kiểm phạm vi của lần ghi. Observer đã kết thúc không tự xác nhận bản ghi.

<a id="q117"></a>

### Q117. Vì sao saveDraft dùng ID trong ViewModel dù EditorForm cũng có id?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorViewModel.kt dòng 28](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L28), [EditorViewModel.kt dòng 171](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L171), [EditorScreen.kt dòng 171](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L171)

**Câu trả lời ngắn:** ID trong form phục vụ nhận diện dữ liệu và khởi tạo draft. Đích ghi lấy từ route đã cấp cho VM, nên payload nhập liệu không tự chọn một bản ghi khác. DAO vẫn kiểm owner và set.

**Câu hỏi truy vấn tiếp:** Nếu draft mang ID của một thẻ khác thì sao?

**Trả lời:** isValidForm kiểm loại và nội dung. saveDraft chọn bản ghi từ các ID khóa ở constructor thay vì ID trong draft.

<a id="q118"></a>

### Q118. Nếu chỉ thêm một dấu cách cuối tên rồi Back, hộp Discard có mở không?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [EditorScreen.kt dòng 177](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L177), [LibraryValidation.kt dòng 7](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L7), [LibraryRepository.kt dòng 69](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L69)

**Câu trả lời ngắn:** Có, form so chuỗi draft gốc với initialForm. Repository mới trim lúc ghi. Với thay đổi chỉ gồm khoảng trắng, UX có thể hỏi Discard dù giá trị chuẩn hóa giống như cũ.

**Giải thích bổ sung:** Save có cần hasChanges không? Nút Save dựa vào hợp lệ và không Busy, nên form hợp lệ chưa sửa vẫn có thể lưu.

<a id="q119"></a>

### Q119. Nếu chỉ sửa nội dung của một thẻ đã ôn thì lịch và log có bị reset?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [LibraryDao.kt dòng 78](../../app/src/main/java/com/example/flashcardapp/data/local/LibraryDao.kt#L78), [LibraryIntegrityTest.kt dòng 152](../../app/src/androidTest/java/com/example/flashcardapp/data/LibraryIntegrityTest.kt#L152)

**Câu trả lời ngắn:** Update chỉ ghi front và back, giữ ID, stage và dueDay. Log trỏ tới cùng cardId nên cũng được giữ. Test còn mở lại file database để kiểm tính bền.

**Câu hỏi truy vấn tiếp:** Mặt thẻ được sửa giữa hai phiên có cần học lại từ stage 0 không?

**Trả lời:** Hiện sửa text giữ lịch. Reset tiến trình sẽ là thay đổi nghiệp vụ.

<a id="q120"></a>

### Q120. Nếu cả hai async trong test tranh ghi đều trả true thì sao biết chỉ một ghi?

**Mức độ:** Advanced

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [GradeCommitTest.kt dòng 99](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L99), [GradeCommitTest.kt dòng 102](../../app/src/androidTest/java/com/example/flashcardapp/data/GradeCommitTest.kt#L102)

**Câu trả lời ngắn:** True nghĩa phiên có một grade commit cho thẻ, có thể do coroutine bên kia. Test kiểm tổng log bằng 1 và cài trigger chặn cập nhật lịch lần hai. Nó còn so stage với grade thắng thực tế.

<a id="q121"></a>

### Q121. Điều gì bảo đảm stage trong 0..6, và có phải SQLite cũng chặn stage 7 không?

**Mức độ:** Advanced

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [ReviewRules.kt dòng 19](../../app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt#L19), [Flashcard.kt dòng 31](../../app/src/main/java/com/example/flashcardapp/data/local/Flashcard.kt#L31), [ReviewDao.kt dòng 97](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L97)

**Câu trả lời ngắn:** Quy tắc nextReviewSchedule yêu cầu stage hợp lệ và Remembered bị chặn ở bậc 6. Schema đặt giá trị mặc định 0 nhưng chưa có CHECK theo khoảng. Nếu caller gọi DAO cấp thấp với số ngoài miền, database chưa tự bảo vệ điều kiện đó.

**Câu hỏi truy vấn tiếp:** stage 0 có nói chắc rằng thẻ mới chưa?

**Trả lời:** Không. Forgot cũng đưa về stage 0 nhưng có dueDay. Thẻ mới dùng dueDay null.

<a id="q122"></a>

### Q122. Vì sao còn kiểm tra độ dài trong ViewModel và Repository khi nút Save đã bị khóa ở UI?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Cao

**Vị trí mã nguồn:** [EditorScreen.kt dòng 184](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorScreen.kt#L184), [EditorViewModel.kt dòng 158](../../app/src/main/java/com/example/flashcardapp/ui/library/EditorViewModel.kt#L158), [LibraryRepository.kt dòng 69](../../app/src/main/java/com/example/flashcardapp/data/LibraryRepository.kt#L69), [LibraryValidation.kt dòng 3](../../app/src/main/java/com/example/flashcardapp/domain/LibraryValidation.kt#L3)

**Câu trả lời ngắn:** UI phản hồi sớm, ViewModel kiểm loại form và dữ liệu trước khi ghi, còn Repository áp quy tắc cho mọi caller của nó. Cùng bộ hàm kiểm tên bộ 1–80, mô tả tối đa 500 và mỗi mặt thẻ 1–2.000 đơn vị độ dài String sau trim. Vì vậy một form gọi trực tiếp VM vẫn phải qua kiểm tra.

**Câu hỏi truy vấn tiếp:** Một mặt thẻ chỉ có dấu cách có qua validation không?

**Trả lời:** Không. Sau trim chuỗi rỗng, nên vi phạm độ dài tối thiểu là 1.

<a id="q123"></a>

### Q123. Em có thể dùng ratedCount thay getSessionCounts cho Summary Study không?

**Mức độ:** Advanced

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [GradedStudyViewModel.kt dòng 171](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L171), [ReviewDao.kt dòng 60](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L60), [ReviewDao.kt dòng 53](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L53)

**Câu trả lời ngắn:** ratedCount chỉ là số lượt chấp nhận trong VM. Summary Study cần phân loại Remembered và Forgot theo log đã commit, nên đọc Room cho đúng scope. Hệ quả là nếu log bị cascade trước lúc đọc, Summary phản ánh số log còn tồn tại.

**Câu hỏi truy vấn tiếp:** Có thể xem lại Summary phiên trước từ app hiện tại không?

**Trả lời:** Không có route lịch sử phiên. Sau Done, entry phiên kết thúc.

<a id="q124"></a>

### Q124. Nếu mở app qua nửa đêm mà nút Start study vẫn tắt, em giải thích và cải tiến thế nào?

**Mức độ:** Intermediate

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [SetDetailViewModel.kt dòng 40](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailViewModel.kt#L40), [SetDetailScreen.kt dòng 261](../../app/src/main/java/com/example/flashcardapp/ui/library/SetDetailScreen.kt#L261), [FlashcardNavHost.kt dòng 122](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L122)

**Câu trả lời ngắn:** Ready count lấy ngày khi subscription Detail bắt đầu hoặc khi preflight chạy. Màn ở nguyên qua nửa đêm chưa có nguồn phát sự kiện đổi ngày, nên nút có thể còn tắt. Có thể bổ sung nguồn ngày theo vòng đời và test ca đổi ngày mà màn vẫn RESUMED.

**Câu hỏi truy vấn tiếp:** Có buộc dùng WorkManager để sửa không?

**Trả lời:** Không. Nguồn ngày theo lifecycle hoặc cập nhật UI khi ngày đổi đủ cho vấn đề hiển thị ở màn đang mở.

<a id="q125"></a>

### Q125. Việc xác minh owner ở NavHost có đủ ngăn truy cập chéo khi một ViewModel cũ còn chạy không?

**Mức độ:** Advanced

**Khả năng được hỏi:** Trung bình

**Vị trí mã nguồn:** [FlashcardNavHost.kt dòng 354](../../app/src/main/java/com/example/flashcardapp/ui/navigation/FlashcardNavHost.kt#L354), [GradedStudyViewModel.kt dòng 27](../../app/src/main/java/com/example/flashcardapp/ui/study/GradedStudyViewModel.kt#L27), [ReviewDao.kt dòng 50](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L50), [ReviewDao.kt dòng 97](../../app/src/main/java/com/example/flashcardapp/data/local/ReviewDao.kt#L97)

**Câu trả lời ngắn:** Guard host kiểm quyền hiển thị. VM giữ ID route từ lúc khởi tạo, và SQL dùng cặp profile/set với cardId. Work cũ có thể hoàn tất cho A nếu đã commit trước khi hủy, nhưng nó không được đổi scope sang B.

**Câu hỏi truy vấn tiếp:** Lớp nào bảo vệ nếu có người gọi thẳng ReviewRepository với ID khác chủ?

**Trả lời:** ReviewDao giới hạn WHERE theo profile, set và card của lệnh.

<a id="mock-defense"></a>

## Mock Defense

Mỗi kịch bản đi theo một đường hỏi khác nhau. Có thể che câu trả lời mẫu, nói theo cách của mình, rồi mở câu tương ứng ở ngân hàng để kiểm lại chi tiết.

### Kịch bản 1 — Giảng viên tập trung vào Android cơ bản

1. **Em mô tả ứng dụng trong một lượt giới thiệu được không?** [Q001](#q001)

   Em tạo và ôn thẻ hai mặt theo từng bộ, dùng offline và có lịch ôn dựa trên mức tự đánh giá.

2. **Khi bấm icon, file Activity nào nhận quyền điều khiển?** [Q012](#q012)

   Android mở MainActivity theo intent launcher trong manifest. Activity đặt cây Compose qua setContent.

3. **Ở màn Study, UI thay đổi bằng cách nào khi ViewModel tải xong?** [Q025](#q025)

   State đổi từ Loading sang Ready. Composable đọc state mới và hiển thị thẻ.

4. **Ai nhận sự kiện Remembered và ai ghi dữ liệu?** [Q026](#q026)

   Screen phát grade qua callback, ViewModel điều phối gọi Repository rồi DAO trong mode Study.

5. **Xoay điện thoại khi đang gõ mặt trước có phải nhập lại không?** [Q027](#q027)

   Thông thường không. Editor giữ chuỗi draft với rememberSaveable để khôi phục khi Activity dựng lại.

6. **Composable có quyền trực tiếp gán uiState không?** [Q035](#q035)

   Nó nhận StateFlow chỉ đọc ở đường nối UI. ViewModel sở hữu MutableStateFlow để đổi giá trị.

7. **Em muốn mở một bộ từ Set List, dùng gì để chuyển màn?** [Q043](#q043)

   Callback mang setId. NavController điều hướng tới route Set Detail đã đăng ký trong NavHost.

8. **Tại sao dùng hai loại lưu trữ?** [Q052](#q052)

   Room giữ nội dung có quan hệ. DataStore lưu ID profile đang chọn.

9. **suspend có nghĩa là hàm tự chạy ở background không?** [Q071](#q071)

   Không. API hoặc dispatcher quyết định nơi chạy, còn suspend cho phép tạm dừng khi chờ.

10. **Em chọn test ở đâu để kiểm lịch và test ở đâu để kiểm nút Back?** [Q089](#q089)

   Dùng JVM test cho hàm lịch thuần. Dùng Compose instrumentation test cho Back và điều hướng trên Android.

### Kịch bản 2 — Giảng viên tập trung vào kiến trúc và mã nguồn

1. **Vì sao em gọi đây là MVVM?** [Q009](#q009)

   Composable render từ state. ViewModel nhận callback, điều phối Repository và phát state mới.

2. **Có package domain, vậy đây đã là Clean Architecture chưa?** [Q010](#q010)

   Em mô tả nó là MVVM một module với domain rules. UI vẫn biết một số kiểu ở data.local.

3. **ViewModel không tạo DAO, vậy ai lắp các thành phần?** [Q064](#q064)

   Application sở hữu AppContainer lazy. Container gắn ba repository với chung Room database và cấp DataStore cho Profile.

4. **Nếu Editor cần biết thẻ nào phải sửa, Factory lấy ID đó từ đâu?** [Q066](#q066)

   SavedStateHandle lấy route args từ extras của back-stack entry. Factory cũng truyền LibraryRepository.

5. **Có sẵn route profileId, em có thể tin hẳn vào nó không?** [Q125](#q125)

   Host so với active profile. SQL vẫn dùng owner, set và card để kiểm quyền dữ liệu lúc đọc hoặc ghi.

6. **Vì sao cả khi host đã kiểm owner, em vẫn phải dọn stack khi đổi profile?** [Q045](#q045)

   Điều đó tránh Back quay về entry cũ và giải phóng VM, phiên và draft của profile trước.

7. **Study và Review dùng chung nhiều như vậy, tại sao tách mode?** [Q080](#q080)

   Study có điều kiện lịch và commit grade. Review duyệt toàn bộ và giữ kết quả trong phiên.

8. **Nếu thư viện nói còn ba thẻ có thể học, có chắc phiên mở đủ ba không?** [Q108](#q108)

   Không. Count là snapshot và thẻ có thể đổi trước lần đọc từng slot, nên VM recheck.

9. **Chỉ disable nút Saving đã chống trùng đủ chưa?** [Q107](#q107)

   UI guard giúp trong một màn. DAO transaction và PK ghép bảo vệ khi lệnh cạnh tranh vẫn đến tầng lưu trữ.

10. **Nếu grade đã commit rồi front-end gửi lại, tại sao hasGrade cần chạy trước?** [Q104](#q104)

   Lịch của thẻ có thể đã đổi sang ngày mai. Kiểm log trước giúp lần gửi lại nhận true cho grade đã lưu.

11. **Nếu sau lúc insert log, update lịch trả 0, vì sao không return false?** [Q105](#q105)

   Return false kết thúc giao dịch bình thường. check ném lỗi để rollback cả log.

12. **Em có thể nói mọi thao tác xóa của app đều atomic giữa các kho không?** [Q113](#q113)

   Không. Cascade trong Room là một phần. Dọn preference là bước riêng, nên có khả năng lỗi sau khi Room đã xóa.

### Kịch bản 3 — Giảng viên mở source code từ dễ đến khó

1. **Mở AppViewModelFactory.kt. Vì sao dùng object cho factory holder?** [Q018](#q018)

   App chỉ cần một holder cho các initializer và dùng trực tiếp theo tên. Các VM vẫn được tạo theo owner.

2. **Ở cùng file, CreationExtras.flashcardApplication() làm ánh xạ nào?** [Q023](#q023)

   Extension lấy Application đã gắn vào extras rồi cast để truy cập container.

3. **Mở LibraryDao.observeSets. Bộ trống tạo một hàng JOIN, sao cardCount không thành 1?** [Q056](#q056)

   COUNT(c.id) không đếm NULL. LEFT JOIN vẫn giữ tên bộ trống trong kết quả.

4. **Ở insertCard, thay subquery bằng đúng tham số setId thì mất kiểm tra gì?** [Q060](#q060)

   Mất predicate owner ngay trong statement. Một setId có tồn tại vẫn có thể thuộc profile khác.

5. **Mở SetEditorContent. Tại sao một dấu cách lại kích hoạt hộp Discard?** [Q118](#q118)

   hasChanges so sánh chuỗi draft thô. Trim chỉ thực hiện ở đường kiểm tra và lưu.

6. **Mở saveDraft. Nếu id trên object EditorForm bị đổi, cập nhật nhầm thẻ không?** [Q117](#q117)

   Đích cập nhật lấy ID từ route giữ trong VM, sau đó DAO kiểm scope bằng WHERE.

7. **Mở SetListViewModel.uiState. Vòng while có chạy liên tục không?** [Q077](#q077)

   emitAll chờ luồng Room. Khi luồng lỗi nó đợi retryCount đổi rồi mới lặp.

8. **Mở SetDetailViewModel. Vì sao sáng hôm sau số ready có thể vẫn cũ?** [Q124](#q124)

   Ngày được làm mới khi subscription chạy lại hoặc khi thực hiện preflight. Màn luôn RESUMED chưa có nguồn phát nửa đêm.

9. **Mở flip. Giải thích điều kiện chấm khi face đã trở lại Front.** [Q083](#q083)

   Nhánh về Front giữ answerRevealed là true vì người dùng đã xem đáp án trong slot hiện tại.

10. **Mở findNextCard. Vì sao vị trí nhảy từ 1/3 sang 3/3?** [Q109](#q109)

   Thẻ thứ hai có thể mất hoặc không hợp lệ khi đọc lại. cardIndex tăng khi skip, còn queueSize giữ snapshot.

11. **Trong loadNextState, tại sao kiểm finishing sau khi đọc thẻ?** [Q110](#q110)

   Người dùng có thể kết thúc trong lúc query suspend. Guard ngăn kết quả trả muộn ghi Ready đè màn đang kết thúc.

12. **Mở ReviewDao.submitGrade. Phân biệt false, true và exception.** [Q106](#q106)

   False là không chấm được thẻ theo scope hoặc lịch. True là grade đã commit. Exception giữ thẻ để thử lại.

13. **Mở GradeCommitTest. Hai coroutine đều true, chỉ ra bằng chứng lịch được cập nhật một lần.** [Q120](#q120)

   Test có trigger chặn update thứ hai và kiểm đúng một review log. Stage khớp grade commit đầu tiên.
