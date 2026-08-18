# BÀI 5 – CRM Support Agent và áp dụng voucher tự động

## 1. Bối cảnh và mục tiêu

R-Hotels cần một trợ lý ảo có thể đọc lịch sử hội thoại để nhận diện khách hàng, tra cứu voucher còn hạn trong CRM, chọn voucher có phần trăm giảm cao nhất và cập nhật voucher vào hóa đơn. Mã nguồn trong project này là một bản demo Spring Boot chạy độc lập với repository in-memory; khi triển khai thật, `CrmRepository` được thay bằng JPA repository hoặc client gọi CRM/Travel Database.

Các quy tắc chịu lỗi:

- Không có Customer ID thì không gọi CRM, mà hỏi lại khách hàng.
- Không tìm thấy khách hàng, hóa đơn hoặc voucher thì trả `success=false` và thông điệp an toàn.
- Voucher hết hạn không được đưa vào danh sách hợp lệ và không được áp dụng.
- Hóa đơn đã thanh toán bị từ chối trước khi ghi database.
- Tool không ném exception cho các lỗi nghiệp vụ thông thường; chúng trả về DTO response có `success` và `message`.
- Dữ liệu request được kiểm tra null/rỗng; ID được trim và chuẩn hóa chữ hoa.

## 2. Sơ đồ luồng xử lý dữ liệu

```text
+-----------------------+
| User gửi chat          |
| conversationId, text  |
+-----------+-----------+
            |
            v
+-----------------------+       Chưa có ID
| ChatMemoryService      |------------------------------+
| đọc lịch sử hội thoại  |                              |
| tìm KHxxxx / điện thoại|                              v
+-----------+-----------+                    +----------------------+
            | Có Customer ID                 | Hỏi khách cung cấp ID|
            v                                +----------+-----------+
+-----------------------+                               |
| Phân tích invoiceId    |<------------------------------+
| (ví dụ HD999)          |
+-----------+-----------+
            |
            v
+-----------------------+   GetVouchersResponse
| Tool 1                 |--------------------+
| getCustomerVouchers    |                    |
+-----------+-----------+                    v
            |                    +--------------------------+
            |                    | Lọc voucher còn hạn      |
            |                    | Chọn discountPercent max |
            |                    +------------+-------------+
            |                                 |
            |                                 | voucherCode tốt nhất
            v                                 v
       +----+---------------------------------+----+
       | Tool 2: applyVoucherToInvoice(invoiceId, |
       | voucherCode)                              |
       +----------------------+-------------------+
                              |
                  +-----------v-----------+
                  | Kiểm tra hóa đơn      |
                  | tồn tại/chưa thanh toán|
                  | voucher còn hạn       |
                  +-----------+-----------+
                              |
                              v
                  +-----------------------+
                  | Lưu DB / repository   |
                  | appliedVoucherCode    |
                  +-----------+-----------+
                              v
                  +-----------------------+
                  | AI tổng hợp kết quả   |
                  | trả lời tự nhiên      |
                  +-----------------------+
```

## 3. Cấu trúc mã nguồn

```text
src/main/java/com/example/it213_ss5_bai5
├── controller/ChatController.java
├── dto/
│   ├── ChatRequest.java, ChatResponse.java
│   ├── GetVouchersRequest.java, GetVouchersResponse.java
│   ├── ApplyVoucherRequest.java, ApplyVoucherResponse.java
│   └── VoucherDto.java
├── model/Customer.java, Invoice.java, Voucher.java
├── repository/CrmRepository.java
└── service/
    ├── ChatMemoryService.java
    ├── CrmToolService.java
    └── CrmSupportAgentService.java
```

## 4. API và cách chạy thử

Chạy trong IntelliJ bằng class `It213Ss5Bai5Application`, hoặc:

```bash
./gradlew bootRun
```

Gọi endpoint:

```http
POST http://localhost:8080/api/chat
Content-Type: application/json

{"conversationId":"conv-01","message":"Áp dụng giúp tôi mã giảm giá tốt nhất vào đơn HD999"}
```

Lần đầu agent chưa biết danh tính nên yêu cầu mã khách hàng. Gửi tiếp trong cùng `conversationId`:

```json
{"conversationId":"conv-01","message":"Mã khách hàng của tôi là KH888"}
```

Kết quả: agent đọc lại memory, gọi Tool 1, chọn `VIP20` (20% lớn hơn 10%), gọi Tool 2 và trả lời thành công cho `HD999`.

Để kiểm tra lỗi nghiệp vụ, dùng `HD_PAID`; agent sẽ trả thông báo hóa đơn đã thanh toán và không ghi đè dữ liệu.

## 5. Giải trình tích hợp Spring AI và tool chaining

`CrmToolService` đánh dấu hai phương thức bằng `org.springframework.ai.tool.annotation.Tool`. Annotation cung cấp tên, mô tả và schema để Spring AI gửi danh sách tool cho model. Trong cấu hình dùng LLM thật, `ChatClient` nhận user message cùng `ChatMemory`, model quyết định gọi `getCustomerVouchers`.

Kết quả Tool 1 được Spring AI đưa trở lại message role `tool`. Model đọc mảng `vouchers`, so sánh `discountPercent`, rồi tạo một tool call thứ hai với:

```text
invoiceId = HD999
voucherCode = VIP20
```

Spring AI tiếp tục thực thi Tool 2, đưa `ApplyVoucherResponse` trở lại model và model sinh câu trả lời cuối cùng. Đây là tool chaining: dữ liệu đầu ra của bước trước trở thành dữ liệu đầu vào của bước sau. Lớp `CrmSupportAgentService` trong demo thể hiện rõ cùng quy tắc đó theo cách deterministic để project chạy được không cần khóa API; hai phương thức được tách độc lập nên có thể đăng ký trực tiếp vào `ChatClient` khi nối OpenAI/Azure Ollama.

Trong production nên bổ sung transaction ở tầng repository/service, optimistic locking cho hóa đơn, audit log, phân quyền tool và idempotency key. Việc kiểm tra lại voucher trong Tool 2 là bắt buộc vì Tool 1 và Tool 2 có thể xảy ra cách nhau một khoảng thời gian.

## 6. Kết luận

Thiết kế phân tách rõ memory, orchestration, tools và persistence. DTO response luôn có trạng thái thành công/thất bại, giúp AI diễn đạt lỗi nghiệp vụ an toàn thay vì làm crash ứng dụng. Demo data gồm `KH888`, `VIP20`, `WELCOME10`, `HD999` và `HD_PAID` để dễ trình diễn trên IntelliJ.
