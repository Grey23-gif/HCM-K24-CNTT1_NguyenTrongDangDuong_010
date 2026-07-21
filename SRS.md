# Software Requirements Specification (SRS)
## Nâng cấp hệ thống eKYC & Chuyển khoản quốc tế

Tài liệu này đặc tả các yêu cầu kỹ thuật và luồng nghiệp vụ mới phục vụ cho việc tích hợp tính năng định danh điện tử (eKYC) và kiểm tra hạn mức đối với giao dịch chuyển khoản quốc tế trong hệ thống Core Banking.

---

## 1. Thiết kế Enum `KYC_Status`

Để quản lý mức độ xác thực danh tính của khách hàng, hệ thống bổ sung thuộc tính trạng thái eKYC (`KYC_Status`) vào thông tin khách hàng.

### 1.1. Định nghĩa các trạng thái của `KYCStatus`

| Trạng thái (Enum Value) | Ý nghĩa nghiệp vụ | Mô tả chi tiết |
| :--- | :--- | :--- |
| `UNVERIFIED` | Chưa xác minh | Tài khoản mới đăng ký trực tuyến hoặc thông tin định danh chưa được kiểm tra/phê duyệt. |
| `PENDING` | Đang chờ duyệt | Người dùng đã tải lên giấy tờ định danh (CMND/CCCD/Hộ chiếu) và đang chờ bộ phận vận hành (Backoffice) phê duyệt thủ công. |
| `VERIFIED` | Đã xác minh | Tài khoản đã hoàn thành quy trình eKYC thành công. Đầy đủ quyền hạn giao dịch. |

### 1.2. Mối liên kết giữa `KYC_Status` và Entity `Customer`

*   Trạng thái KYC sẽ là một thuộc tính nằm trong lớp [Customer](file:///d:/Rikkei/IT212/KTCM/CoreBanking/src/main/java/com/banking/models/entities/Customer.java) (tương ứng trường `kyc_status` trong bảng `customers`).
*   **Kiểu dữ liệu:** Enum (`KYCStatus`), lưu trữ dưới dạng String trong database (`@Enumerated(EnumType.STRING)`).
*   **Giá trị mặc định:** Khi một khách hàng đăng ký tài khoản mới qua API `POST /api/v1/auth/register`, giá trị mặc định của `kycStatus` sẽ là `UNVERIFIED`.

---

## 2. Luồng kiểm tra điều kiện Giao dịch Chuyển khoản quốc tế

Khi khách hàng thực hiện lệnh chuyển khoản quốc tế, hệ thống bắt buộc phải thực hiện kiểm tra chéo giữa trạng thái định danh eKYC và hạn mức giao dịch quy đổi để đảm bảo tuân thủ các quy định phòng chống rửa tiền (AML) và quản lý ngoại hối.

### 2.1. Tham số đầu vào (Input Request)
Yêu cầu chuyển tiền quốc tế chứa các thông tin tối thiểu sau:
*   `customerId`: ID của khách hàng thực hiện giao dịch.
*   `amount`: Số tiền yêu cầu chuyển (kiểu số thực lớn / `BigDecimal`).
*   `currency`: Đơn vị tiền tệ của giao dịch (ví dụ: `"VND"`, `"USD"`).

### 2.2. Quy tắc nghiệp vụ (Business Rules)
1.  **Quy đổi ngoại tệ:**
    *   Nếu đơn vị tiền tệ `currency` là `"VND"`, số tiền quy đổi sang USD sẽ được tính: `amountUSD = amount / 25,000`.
    *   Nếu đơn vị tiền tệ `currency` là `"USD"`, giữ nguyên giá trị: `amountUSD = amount`.
2.  **Ràng buộc eKYC:**
    *   Nếu số tiền quy đổi `amountUSD` **lớn hơn $1,000 USD** và trạng thái KYC của khách hàng (`Customer.kycStatus`) **chưa đạt** `VERIFIED` (`kycStatus != KYCStatus.VERIFIED`), hệ thống sẽ **chặn giao dịch** và ném lỗi nghiệp vụ [BusinessException](file:///d:/Rikkei/IT212/KTCM/CoreBanking/src/main/java/com/banking/exceptions/BusinessException.java) (ví dụ: `400 Bad Request` hoặc `403 Forbidden` kèm thông báo *"Tài khoản chưa thực hiện xác minh eKYC hoặc không đủ hạn mức giao dịch"*).
    *   Các trường hợp còn lại (Số tiền quy đổi $\le$ $1,000 USD HOẶC Khách hàng đã đạt trạng thái `VERIFIED`) được phép tạo lệnh chuyển tiền thành công.

---

### 2.3. Sơ đồ luồng kiểm tra nghiệp vụ (Flowchart)

```mermaid
graph TD
    A([Bắt đầu: Lệnh chuyển tiền quốc tế]) --> B[Nhận request: customerId, amount, currency]
    B --> C{Kiểm tra currency?}
    
    C -- "currency == 'VND'" --> D[Quy đổi tiền tệ:<br>amountUSD = amount / 25,000]
    C -- "currency == 'USD'" --> E[Giữ nguyên tiền tệ:<br>amountUSD = amount]
    
    D --> F[Truy vấn thông tin Customer<br>Lấy kycStatus]
    E --> F
    
    F --> G{"amountUSD > 1000?"}
    
    G -- "Đúng (Có hạn mức cao)" --> H{"kycStatus == VERIFIED?"}
    G -- "Sai (Hạn mức nhỏ)" --> I[Cho phép tạo lệnh chuyển tiền]
    
    H -- "Đúng" --> I
    H -- "Sai (UNVERIFIED hoặc PENDING)" --> J[Ném lỗi vi phạm eKYC<br>Chặn giao dịch]
    
    I --> K([Kết thúc: Tạo lệnh thành công])
    J --> L([Kết thúc: Giao dịch thất bại])
    
    style J fill:#ffcccc,stroke:#ff0000,stroke-width:2px;
    style I fill:#ccffcc,stroke:#00aa00,stroke-width:2px;
```

### 2.4. Luồng xử lý chi tiết (Text-based Flowchart)

1.  **BƯỚC 1:** Tiếp nhận API Request chuyển tiền quốc tế từ phía khách hàng chứa `customerId`, `amount`, và `currency`.
2.  **BƯỚC 2 (Quy đổi tiền tệ):** 
    *   Nếu `currency` là `"VND"`, thực hiện phép tính chia số tiền gửi lên cho tỉ giá `25,000` để lấy giá trị quy đổi sang USD.
    *   Nếu `currency` là `"USD"`, gán số tiền quy đổi bằng chính số tiền gửi lên.
3.  **BƯỚC 3 (Lấy thông tin Customer):**
    *   Truy vấn thực thể [Customer](file:///d:/Rikkei/IT212/KTCM/CoreBanking/src/main/java/com/banking/models/entities/Customer.java) từ CSDL thông qua `customerId`. 
    *   Lấy ra giá trị thuộc tính `kycStatus`.
4.  **BƯỚC 4 (Kiểm tra điều kiện giao dịch):**
    *   **Trường hợp 1 (Vi phạm hạn mức eKYC):** Nếu số tiền quy đổi sau bước 2 lớn hơn `1,000` (USD) **VÀ** `kycStatus` của khách hàng có giá trị khác `VERIFIED` (là `UNVERIFIED` hoặc `PENDING`):
        *   Hệ thống từ chối thực hiện.
        *   Ném lỗi `BusinessException` với thông báo lỗi thích hợp về client để yêu cầu khách hàng định danh trước khi thực hiện giao dịch lớn.
    *   **Trường hợp 2 (Hợp lệ):** Nếu số tiền quy đổi nhỏ hơn hoặc bằng `1,000` (USD) **HOẶC** `kycStatus` của khách hàng đã là `VERIFIED`:
        *   Ghi nhận lệnh chuyển khoản quốc tế vào hệ thống và phản hồi thành công về client.
