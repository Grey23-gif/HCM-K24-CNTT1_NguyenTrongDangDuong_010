# LỊCH SỬ PROMPT (PROMPT HISTORY)

---

## Đọc hiểu & Khảo sát Base Code
- **Mục tiêu:** Cho AI nạp context dự án, phân tích kiến trúc hiện tại mà không làm hỏng cấu trúc cũ.
- **Prompt:**
  > "Tôi đang thực hiện bài tập nâng cấp hệ thống với các yêu cầu mới về eKYC và Chuyển khoản quốc tế. Hãy đọc và phân tích cấu trúc Base Code hiện tại của dự án:
  > 1. Tìm tất cả các file liên quan đến Entity `Customer` và hệ thống API hiện có.
  > 2. Cho tôi biết dự án đang sử dụng Framework gì, kiến trúc phân lớp ra sao (Controller - Service - Repository / Model / DTO)?
  > 3. Tóm tắt ngắn gọn cấu trúc thư mục và các file chính liên quan đến `Customer`."
- **Kết quả:** Đã xác định được kiến trúc phân lớp của dự án và các file liên quan đến Customer.

---

## Tạo đặc tả SRS & Flowchart
- **Mục tiêu:** Tạo nội dung chuẩn cho file `SRS.md` đáp ứng Nhiệm vụ 1.
- **Prompt:**
  > Dựa trên cấu trúc dự án đã phân tích, hãy giúp tôi soạn thảo nội dung hoàn chỉnh cho file `SRS.md` theo các yêu cầu sau:
  > 
  > 1. **Thiết kế Enum/Bảng KYC_Status**:
  >    - Định nghĩa các trạng thái: `UNVERIFIED` (Chưa xác minh), `VERIFIED` (Đã xác minh), `PENDING` (Đang chờ duyệt).
  >    - Mô tả mối liên kết giữa `KYC_Status` và Entity `Customer`.
  > 
  > 2. **Viết luồng kiểm tra điều kiện (Flowchart dạng chữ - Text Flowchart)** khi người dùng tạo Lệnh chuyển khoản quốc tế:
  >    - Bước 1: Nhận request (Customer ID, Số tiền `amount`, Đơn vị tiền tệ `currency`).
  >    - Bước 2: Quy đổi số tiền sang USD (Nếu currency là "VND", số tiền USD = amount / 25,000. Nếu là "USD" giữ nguyên).
  >    - Bước 3: Kiểm tra `Customer.kycStatus`.
  >    - Bước 4: Kiểm tra hạn mức giao dịch:
  >      - Nếu Số tiền quy đổi > $1,000 USD VÀ `kycStatus` != `VERIFIED` ➔ Ném lỗi vi phạm eKYC (Chặn giao dịch).
  >      - Ngược lại ➔ Cho phép tạo lệnh chuyển tiền thành công.
  > 
  > Hãy trình bày file `SRS.md` bằng định dạng Markdown sạch sẽ, chuyên nghiệp.
- **Kết quả:** Đã khởi tạo file `SRS.md` với đầy đủ thiết kế Enum và Text Flowchart rẽ nhánh hạn mức $1000 USD.

---

## Cập nhật Data Model (Enum & Entity)
- **Mục tiêu:** Thực hiện thay đổi Data Model an toàn, không làm vỡ logic hiện có.
- **Prompt:**
  > Bây giờ chúng ta sẽ bắt đầu bước lập trình tính năng bổ sung.
  > 
  > Hãy thực hiện từng bước nhỏ để cập nhật Data Model:
  > 1. Tạo Enum `KycStatus` gồm các giá trị: `UNVERIFIED`, `VERIFIED`, `PENDING`.
  > 2. Bổ sung trường `kycStatus` vào Entity `Customer` (đặt mặc định là `UNVERIFIED` nếu chưa có).
  > 3. Đảm bảo việc thêm trường này không phá hỏng các Constructor, Setter/Getter hoặc DB migration hiện có.
  > 4. Cập nhật các DTO/Response liên quan đến `Customer` nếu cần thiết.
  > 
  > Hãy đưa ra chi tiết code thay đổi của từng file.
- **Kết quả:** Đã tạo file `KycStatus.java` (hoặc tương đương) và cập nhật thành công Entity `Customer`.

---

## Lập trình API Chuyển tiền quốc tế & Business Logic
- **Mục tiêu:** Xử lý quy đổi tiền tệ (1 USD = 25.000 VNĐ) và kiểm tra điều kiện hạn mức $1000.
- **Prompt:**
  > Tiếp theo, hãy viết API Khởi tạo lệnh chuyển tiền quốc tế (International Transfer API):
  > 
  > 1. **Tạo Request DTO**:
  >    - `customerId` (ID khách hàng)
  >    - `amount` (Số tiền, BigDecimal / double)
  >    - `currency` (Tiền tệ, ví dụ: "USD", "VND")
  > 
  > 2. **Cấu hình Business Logic trong Service**:
  >    - Lấy thông tin `Customer` theo `customerId`.
  >    - Quy đổi tiền tệ: Tạm mặc định `1 USD = 25.000 VNĐ`. Nếu `currency` là "VND", chuyển `amountUSD = amount / 25000`.
  >    - Kiểm tra điều kiện:
  >      - Nếu `amountUSD > 1000` VÀ `customer.getKycStatus() != KycStatus.VERIFIED`: Ném ra một Custom Exception `KycRequiredException` (sẽ được xử lý ở bước sau).
  >      - Ngược lại: Trả về kết quả giao dịch thành công (bao gồm mã giao dịch, số tiền quy đổi USD, trạng thái "SUCCESS").
  > 
  > 3. **Tạo Controller Endpoint**:
  >    - Route: `POST /api/v1/transfers/international`
  > 
  > Hãy cung cấp mã nguồn sạch, tuân thủ đúng kiến trúc dự án hiện tại.
- **Kết quả:** Tạo thành công DTO, Service xử lý logic quy đổi & hạn mức, và Controller Endpoint.

---

## Tối ưu & Xử lý Ngoại lệ (Global Exception Handler)
- **Mục tiêu:** Xử lý lỗi tập trung, trả về HTTP Status 403 Forbidden, dọn dẹp console log.
- **Prompt:**
  > Bây giờ hãy tối ưu hóa việc xử lý ngoại lệ theo đúng Nhiệm vụ 3:
  > 
  > 1. Tạo Custom Exception `KycRequiredException` (nếu chưa tạo).
  > 2. Tạo/Cập nhật **Global Exception Handler** (`@RestControllerAdvice` hoặc middleware tương đương):
  >    - Bắt ngoại lệ `KycRequiredException`.
  >    - Trả về HTTP Status: `403 (Forbidden)`.
  >    - Response body JSON dạng:
  >      ```json
  >      {
  >        "status": 403,
  >        "error": "Forbidden",
  >        "message": "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC"
  >      }
  >      ```
  > 3. **Đảm bảo Console sạch sẽ**:
  >    - Khi ngoại lệ này xảy ra, CHỈ log một dòng warning/info ngắn gọn (vd: `[WARN] Customer X violates KYC limit for transfer`).
  >    - KHÔNG dùng `e.printStackTrace()` hoặc in ra các Stack-trace rác trong Console.
  > 
  > Hãy cung cấp code chi tiết cho Exception Class và Global Exception Handler.
- **Kết quả:** Tạo `GlobalExceptionHandler`, cấu hình trả về chuẩn HTTP 403 và log gọn gàng không stacktrace.