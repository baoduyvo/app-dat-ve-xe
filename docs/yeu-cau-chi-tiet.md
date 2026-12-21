# YÊU CẦU CHI TIẾT - HỆ THỐNG ĐẶT VÉ XE KHÁCH
**Document Version: 1.1 | Ngày: 21/12/2026**

> Bản 1.1 bổ sung yêu cầu xác thực: FR-CUS-001 (đăng ký), FR-CUS-011 đến FR-CUS-014, FR-ADM-005, SEC-007 đến SEC-009. Ô `[ ]` là phần chưa hoàn thành.

---

## 📋 MỤC LỤC
1. [Yêu cầu chức năng](#1-yêu-cầu-chức-năng)
2. [Yêu cầu phi chức năng](#2-yêu-cầu-phi-chức-năng)
3. [Yêu cầu bảo mật](#3-yêu-cầu-bảo-mật)
4. [Yêu cầu hiệu năng](#4-yêu-cầu-hiệu-năng)
5. [Yêu cầu giao diện](#5-yêu-cầu-giao-diện)
6. [Yêu cầu kiểm thử](#6-yêu-cầu-kiểm-thử)
7. [Yêu cầu triển khai](#7-yêu-cầu-triển-khai)

---

## 1. YÊU CẦU CHỨC NĂNG

### 1.1. Module Khách hàng (Customer)

#### FR-CUS-001: Đăng ký tài khoản
**Mô tả**: Khách hàng có thể tạo tài khoản mới để sử dụng hệ thống

**Yêu cầu chi tiết**:
- Thông tin bắt buộc: Email, Mật khẩu, Họ tên, Số điện thoại
- Email phải unique trong hệ thống
- Mật khẩu tối thiểu 8 ký tự, chứa chữ hoa, chữ thường, số
- Số điện thoại format: 10 số, bắt đầu bằng 0
- Sau khi đăng ký thành công, tự động tạo tài khoản loyalty tier BRONZE
- Gửi email xác nhận đến địa chỉ email đã đăng ký
- Email không phân biệt chữ hoa, chữ thường: chuyển về chữ thường và bỏ khoảng trắng đầu/cuối trước khi lưu
- Gán vai trò khách hàng (CLIENT) khi tạo tài khoản
- Khách phải đồng ý điều khoản sử dụng và chính sách bảo mật; lưu thời điểm và phiên bản đã đồng ý
- Email đã đăng ký nhưng chưa xác thực: không tạo tài khoản mới, app chuyển sang màn hình nhập mã và cho gửi lại mã (theo FR-CUS-011)
- Gửi email chạy nền: gửi lỗi không làm hỏng việc đăng ký, khách bấm gửi lại mã được
- Giới hạn đăng ký: tối đa 5 lần/giờ cho mỗi IP
- Phát hiện đăng ký hàng loạt thì yêu cầu CAPTCHA (Cloudflare Turnstile): quá 2 lần/giờ từ một IP, hoặc quá 30 lần/10 phút trên cả hệ thống
- Tài khoản không xác thực sau 7 ngày bị xóa tự động
- Báo lỗi bằng tiếng Việt, theo từng ô nhập

**Acceptance Criteria**:
- [x] Validate email format và kiểm tra unique
- [x] Hash password với BCrypt (strength: 10)
- [x] Validate số điện thoại format Việt Nam
- [x] Generate JWT token (expire 1h) và Refresh token (expire 7 days)
- [x] Tạo user_loyalty record với tier BRONZE, points = 0
- [x] Return response chứa user info + tokens
- [x] `A@x.com` và `a@x.com` được coi là cùng một email
- [x] Mật khẩu thiếu chữ hoa, chữ thường hoặc số thì bị từ chối
- [x] Số điện thoại không đủ 10 số hoặc không bắt đầu bằng 0 thì bị từ chối
- [ ] Chưa đồng ý điều khoản thì không đăng ký được
- [ ] Đăng ký lại bằng email chưa xác thực thì được gửi lại mã, mật khẩu đã lưu không bị ghi đè
- [x] Dịch vụ email bị lỗi thì tài khoản vẫn được tạo
- [x] Vượt giới hạn đăng ký thì trả về HTTP 429
- [x] Đăng ký hàng loạt mà không có CAPTCHA hợp lệ thì bị từ chối
- [ ] App hiện CAPTCHA khi API trả về lỗi `AUTH.040`
- [ ] Mỗi lỗi nhập liệu hiển thị đúng ô bị sai, bằng tiếng Việt
- [x] Tài khoản chưa xác thực quá 7 ngày bị xóa, tài khoản đã xác thực không bị ảnh hưởng

**Mở rộng (làm sau)**:
- Mã giới thiệu và điểm thưởng cho thành viên mới

---

#### FR-CUS-002: Đăng nhập
**Mô tả**: Khách hàng đăng nhập vào hệ thống

**Yêu cầu chi tiết**:
- Input: Email + Password
- Verify credentials với BCrypt
- Generate JWT access token (1h) và refresh token (7 days)
- Store refresh token trong database để có thể revoke
- Update last_login timestamp
- Rate limiting: Maximum 5 attempts trong 5 phút

**Acceptance Criteria**:
- [x] Validate credentials chính xác
- [x] Generate tokens với payload: {user_id, email, role, exp}
- [x] Store refresh token với user_id
- [x] Return tokens + user info
- [x] Block account sau 5 lần đăng nhập sai liên tiếp

---

#### FR-CUS-003: Tìm kiếm chuyến xe
**Mô tả**: Khách hàng tìm kiếm chuyến xe theo điểm đi, điểm đến, ngày giờ

**Yêu cầu chi tiết**:
- Input: from_city, to_city, date, passenger_count
- Query trips thỏa mãn:
  - Route khớp với from_city và to_city
  - Ngày khởi hành = date được chọn
  - Status = SCHEDULED
  - Published = true
  - available_seats >= passenger_count
- Hiển thị thông tin: operator, vehicle, giá, thời gian, số ghế trống
- Sort theo departure_time ASC
- Hỗ trợ filter: giá, giờ khởi hành, loại xe, tiện ích

**Acceptance Criteria**:
- [x] Query performance < 500ms với 1000 trips
- [x] Hiển thị đầy đủ thông tin operator, vehicle, route
- [x] Xử lý trường hợp không tìm thấy kết quả
- [x] Cache kết quả tìm kiếm trong 5 phút (Redis)

---

#### FR-CUS-004: Xem sơ đồ ghế
**Mô tả**: Khách hàng xem sơ đồ ghế ngồi của chuyến xe đã chọn

**Yêu cầu chi tiết**:
- Hiển thị tất cả ghế của chuyến xe với 3 trạng thái:
  - AVAILABLE (màu xanh): Ghế còn trống
  - HELD (màu vàng): Ghế đang được giữ bởi user khác
  - BOOKED (màu đỏ): Ghế đã được đặt
- Hiển thị giá từng ghế (có thể khác nhau theo seat_type)
- Hiển thị vị trí ghế (floor, row, column)
- Realtime update trạng thái ghế (WebSocket hoặc polling mỗi 5s)

**Acceptance Criteria**:
- [x] Load seat map < 300ms
- [x] Render UI đúng layout từ seat_map_config
- [x] Update realtime khi ghế được hold/book bởi user khác
- [x] Hiển thị countdown timer cho HELD seats

---

#### FR-CUS-005: Chọn ghế và giữ ghế (Hold)
**Mô tả**: Khách hàng chọn ghế và hệ thống tự động giữ ghế trong 15 phút

**Yêu cầu chi tiết**:
- Cho phép chọn tối đa 10 ghế cùng lúc (configurable)
- Khi chọn ghế, backend sử dụng Pessimistic Locking (SELECT FOR UPDATE)
- Validate tất cả ghế đều ở trạng thái AVAILABLE
- Hold ghế trong 15 phút (configurable)
- Update trạng thái ghế thành HELD
- Lưu held_by_user_id và held_until timestamp
- Decrease available_seats của trip
- Background job tự động release ghế hết hạn mỗi 1 phút

**Acceptance Criteria**:
- [x] Sử dụng SERIALIZABLE transaction để tránh race condition
- [x] Validate ghế chưa bị hold/book bởi user khác
- [x] Return held_until timestamp và expires_in_seconds
- [x] Scheduled job release expired seats chính xác
- [x] Handle concurrent requests (2 users cùng chọn 1 ghế)

---

#### FR-CUS-006: Tạo booking
**Mô tả**: Khách hàng tạo booking với ghế đã hold

**Yêu cầu chi tiết**:
- Input:
  - trip_id, seat_numbers
  - pickup_point_id, dropoff_point_id
  - passenger_name, passenger_phone, passenger_email
  - promotion_code (optional)
- Validate:
  - Ghế vẫn đang HELD bởi current user
  - Promotion code hợp lệ và chưa hết hạn
- Calculate giá:
  - subtotal = sum(seat_prices)
  - discount = apply_promotion()
  - total = subtotal - discount
- Generate unique booking_code (format: BC-XXXXXX)
- Status = PENDING, payment_status = UNPAID
- expires_at = now + 15 minutes
- Link seat_instances với booking_id

**Acceptance Criteria**:
- [x] Transaction ACID đảm bảo consistency
- [x] Validate promotion: còn hạn, chưa đạt max usage
- [x] Calculate discount chính xác (%, fixed amount, max discount)
- [x] Generate unique booking_code
- [x] Store booking_promotions record nếu có promotion
- [x] Log audit trail

---

#### FR-CUS-007: Thanh toán VNPay
**Mô tả**: Khách hàng thanh toán booking qua VNPay

**Yêu cầu chi tiết**:
- **Step 1**: Tạo payment record và VNPay URL
  - Generate unique transaction_id
  - Build VNPay parameters theo spec 2.1.0
  - Calculate secure hash (HMAC SHA512)
  - Return payment URL cho user redirect
  
- **Step 2**: Xử lý callback từ VNPay
  - Verify secure hash
  - Process theo response code:
    - 00: SUCCESS → Confirm booking
    - Khác: FAILED → Release seats
  - Update payment status
  - Update booking status
  - Generate tickets với QR code
  - Update loyalty points
  - Send confirmation email/notification

**Acceptance Criteria**:
- [x] Generate correct VNPay URL với signature hợp lệ
- [x] Verify callback signature từ VNPay
- [x] Handle idempotency (callback có thể gọi nhiều lần)
- [x] Transaction atomic: payment + booking + seats + tickets
- [x] Rollback nếu có lỗi bất kỳ
- [x] Log tất cả payment requests/responses

---

#### FR-CUS-008: Xem vé điện tử và QR code
**Mô tả**: Khách hàng xem danh sách vé và QR code để check-in

**Yêu cầu chi tiết**:
- Hiển thị thông tin booking:
  - booking_code, status, trip info
  - pickup/dropoff points
  - Ngày giờ khởi hành/đến
  - Operator info
- Hiển thị từng vé:
  - ticket_code, seat_number
  - passenger info
  - QR code (image + encrypted data)
  - is_used status
- QR code data format: encrypted JSON
  ```json
  {
    "booking_code": "BC-123456",
    "trip_id": 123,
    "seat_number": "A1",
    "issued_at": "2025-01-15T10:00:00"
  }
  ```

**Acceptance Criteria**:
- [x] Load tickets < 500ms
- [x] Generate QR code với mã hóa AES-256
- [x] Store QR image trên Cloudinary
- [x] Support download vé PDF (optional)
- [x] Show booking timeline (reserved → paid → confirmed)

---

#### FR-CUS-009: Hủy vé và hoàn tiền
**Mô tả**: Khách hàng hủy vé và nhận hoàn tiền theo chính sách

**Yêu cầu chi tiết**:
- Chỉ cho phép hủy booking với status = CONFIRMED
- Calculate refund theo policy:
  - Trước 24h: 80% giá vé
  - 2-24h: 50% giá vé
  - < 2h: 0% (không hoàn)
- Tạo refund record
- Update booking status = CANCELLED
- Release seats về AVAILABLE
- Update trip available_seats
- Process refund qua VNPay (nếu amount > 0)
- Reverse loyalty points
- Send cancellation notification

**Acceptance Criteria**:
- [x] Validate cancellation eligibility
- [x] Calculate refund chính xác theo hours_before_departure
- [x] Transaction atomic: booking + seats + refund + points
- [x] Prevent double cancellation
- [x] Log cancellation reason và description
- [x] Trigger refund workflow

---

#### FR-CUS-010: Đánh giá chuyến đi
**Mô tả**: Khách hàng đánh giá sau khi hoàn thành chuyến đi

**Yêu cầu chi tiết**:
- Chỉ cho phép review với booking status = COMPLETED
- Mỗi booking chỉ review được 1 lần
- Rating categories (1-5 stars):
  - rating_overall: Đánh giá chung
  - rating_driver: Tài xế
  - rating_vehicle: Xe
  - rating_service: Dịch vụ
- comment: Text (optional)
- images: Upload ảnh (tối đa 5)
- verified_purchase = true
- Update operator rating (average của tất cả reviews)
- Bonus 10 loyalty points khi đánh giá

**Acceptance Criteria**:
- [x] Validate booking completed và chưa review
- [x] Upload images lên Cloudinary
- [x] Calculate và update operator rating
- [x] Award bonus loyalty points
- [x] Visible = true (có thể ẩn bởi admin nếu vi phạm)

---

#### FR-CUS-011: Xác thực email
**Mô tả**: Khách hàng nhập mã được gửi qua email để kích hoạt tài khoản

**Yêu cầu chi tiết**:
- Input: Email + mã OTP 6 số (không được chỉ nhận mã)
- Mã hết hạn sau 15 phút, chỉ dùng được 1 lần
- Nhập sai 5 lần thì mã bị hủy, khách phải yêu cầu mã mới
- Gửi lại mã: dùng cùng định dạng 6 số, mã cũ bị hủy, cách nhau tối thiểu 60 giây
- Tài khoản chưa xác thực email không đăng nhập được

**Acceptance Criteria**:
- [x] Mã đúng nhưng email không khớp thì bị từ chối
- [x] Mã hết hạn, đã dùng hoặc sai quá 5 lần thì bị từ chối
- [ ] Mã gửi lại nhập được trên app giống mã gửi lần đầu
- [x] Hai người có cùng mã 6 số không gây lỗi hệ thống

---

#### FR-CUS-012: Quên mật khẩu
**Mô tả**: Khách hàng đặt lại mật khẩu bằng mã gửi qua email

**Yêu cầu chi tiết**:
- **Step 1**: Nhập email để nhận mã OTP 6 số (hết hạn sau 15 phút)
  - Luôn trả về cùng một thông báo, dù email có tồn tại hay không
- **Step 2**: Gửi email + mã OTP để nhận reset token (hết hạn sau 30 phút, dùng 1 lần)
  - Nhập sai 5 lần thì mã bị hủy
- **Step 3**: Gửi reset token + mật khẩu mới
  - Mật khẩu mới theo cùng quy tắc như khi đăng ký, khác mật khẩu cũ
  - Hủy tất cả refresh token của tài khoản

**Acceptance Criteria**:
- [x] Không xác nhận được mã nếu thiếu hoặc sai email
- [x] Nhập sai 5 lần thì mã đúng cũng không dùng được nữa
- [ ] Không thể biết email nào đã đăng ký qua thông báo trả về
- [x] Mật khẩu mới không đạt quy tắc thì bị từ chối
- [x] Đổi xong thì các phiên đăng nhập cũ không gia hạn được nữa

---

#### FR-CUS-013: Đăng nhập bằng Google, Apple và số điện thoại
**Mô tả**: Khách hàng đăng nhập không cần mật khẩu

**Yêu cầu chi tiết**:
- **Google**: Chỉ nhận tài khoản Google đã xác thực email
- **Apple** (cần có khi phát hành trên App Store cùng với đăng nhập Google): app iOS gửi identity token, backend kiểm tra chữ ký, app nhận token (Bundle ID), thời hạn và nonce. Khách ẩn email thì dùng email chuyển tiếp của Apple
- Email đã có tài khoản nhưng chưa xác thực: người đăng nhập bằng Google/Apple nhận tài khoản đó, mật khẩu và số điện thoại chưa xác thực bị xóa
- **Số điện thoại**: Gửi OTP 6 số qua SMS, hết hạn sau 5 phút, sai 3 lần thì khóa số đó 1 giờ
- Lần đầu đăng nhập thì tự tạo tài khoản và gán vai trò khách hàng (CLIENT)
- Facebook: ẩn trên app và từ chối ở API cho đến khi làm xong

**Acceptance Criteria**:
- [ ] Tài khoản mới tạo có vai trò CLIENT và đặt được vé ngay
- [ ] OTP được gửi thật tới điện thoại; nếu chưa có dịch vụ SMS thì ẩn chức năng này
- [x] Không tạo trùng tài khoản khi email đã tồn tại
- [x] Backend từ chối token Apple giả, hết hạn hoặc cấp cho app khác
- [ ] App iOS có nút đăng nhập Apple; khách xóa tài khoản thì thu hồi quyền Apple đã cấp
- [x] Tài khoản đang bị khóa không đăng nhập được bằng Google hoặc số điện thoại

---

#### FR-CUS-014: Quản lý phiên đăng nhập
**Mô tả**: Khách hàng duy trì đăng nhập, đăng xuất và đổi mật khẩu an toàn

**Yêu cầu chi tiết**:
- Refresh token: mỗi lần gia hạn thì hủy token cũ và cấp token mới
- API gia hạn chỉ nhận token loại REFRESH_TOKEN
- Đăng xuất: hủy refresh token của tài khoản
- Đổi mật khẩu: yêu cầu mật khẩu cũ, sau đó hủy tất cả refresh token
- Update last_login mỗi lần đăng nhập thành công, với mọi cách đăng nhập

**Acceptance Criteria**:
- [ ] Refresh token đã dùng hoặc đã hủy không dùng lại được
- [ ] Mã OTP hoặc reset token không dùng để gia hạn phiên được
- [ ] Sau khi đổi mật khẩu, thiết bị khác phải đăng nhập lại khi access token hết hạn
- [ ] last_login được cập nhật đúng

---

### 1.2. Module Nhà xe (Operator)

#### FR-OPR-001: Đăng ký nhà xe
**Mô tả**: Nhà xe đăng ký tài khoản để sử dụng hệ thống

**Yêu cầu chi tiết**:
- Thông tin bắt buộc:
  - name, business_license, tax_code
  - address, phone, email
  - logo (image file)
  - documents (GPKD, giấy phép vận tải)
- Upload documents lên Cloudinary
- Status mặc định: verification_status = PENDING
- Active = false (chờ admin duyệt)
- Tạo default operator_settings
- Send notification tới admin

**Acceptance Criteria**:
- [x] Validate business_license và tax_code unique
- [x] Upload và store document URLs
- [x] Create operator_settings với default values
- [x] Send email notification tới admin panel
- [x] Return operator info với pending status

---

#### FR-OPR-002: Quản lý xe
**Mô tả**: Nhà xe thêm/sửa/xóa thông tin xe

**Yêu cầu chi tiết**:
- **Create Vehicle**:
  - Input: plate_number, vehicle_type, brand, model, manufacture_year
  - total_seats, floor_count, amenities
  - seat_map_config (JSON layout)
  - Auto-generate seats từ seat_map_config
  - Mỗi seat có: seat_number, seat_type, floor, row, col, price_multiplier
  
- **Update Vehicle**:
  - Cho phép update thông tin xe
  - Không cho update total_seats nếu có trips đang active
  
- **Delete Vehicle**:
  - Soft delete (active = false)
  - Validate không có trips scheduled

**Acceptance Criteria**:
- [x] Auto-create seats từ seat_map_config
- [x] Validate plate_number unique
- [x] Support multiple vehicle types: BUS, LIMOUSINE, SLEEPER_BUS
- [x] Calculate seat price_multiplier by seat_type
- [x] Prevent delete nếu có active trips

---

#### FR-OPR-003: Quản lý tài xế
**Mô tả**: Nhà xe thêm/sửa/xóa thông tin tài xế

**Yêu cầu chi tiết**:
- Input:
  - full_name, phone, license_number, license_type
  - date_of_birth, id_card, address
  - experience_years
- Verify bằng lái còn hạn (license_expiry)
- Verified = false (cần xác thực)
- Active = true

**Acceptance Criteria**:
- [x] Validate license_number unique
- [x] Validate license_expiry > current_date
- [x] Calculate experience_years
- [x] Support license types: B, C, D, E, F
- [x] Soft delete drivers (active = false)

---

#### FR-OPR-004: Tạo chuyến xe
**Mô tả**: Nhà xe tạo chuyến xe mới

**Yêu cầu chi tiết**:
- **Single Trip**:
  - Input: route_id, vehicle_id, driver_id (optional)
  - departure_time, arrival_time, base_price
  - Generate unique trip_code
  - Copy total_seats từ vehicle
  - available_seats = total_seats
  - Status = SCHEDULED, published = true
  - Auto-create seat_instances từ vehicle seats
  - Calculate seat price = base_price * price_multiplier
  - Assign driver (tạo trip_assignment)

- **Bulk Create (Recurring)**:
  - Input: start_date, end_date, days_of_week
  - Tạo multiple trips theo lịch
  - Validate không trùng lịch với trips hiện tại

**Acceptance Criteria**:
- [x] Generate unique trip_code (format: TR-XXXXX)
- [x] Auto-create seat_instances cho mỗi trip
- [x] Validate departure_time < arrival_time
- [x] Validate vehicle và driver available
- [x] Support bulk create với date range

---

#### FR-OPR-005: Xem danh sách booking
**Mô tả**: Nhà xe xem tất cả bookings của mình

**Yêu cầu chi tiết**:
- Filter by:
  - status (PENDING, CONFIRMED, COMPLETED, CANCELLED)
  - date range
  - trip
- Sort by: created_at DESC
- Pagination: 20 items/page
- Export to Excel/CSV

**Acceptance Criteria**:
- [x] Query performance < 1s với 10,000 bookings
- [x] Support multiple filters
- [x] Export data với format đúng
- [x] Show booking details: customer, seats, price, payment

---

#### FR-OPR-006: Dashboard và báo cáo
**Mô tả**: Nhà xe xem thống kê và báo cáo doanh thu

**Yêu cầu chi tiết**:
- **Overview metrics**:
  - Total bookings (period)
  - Total revenue (period)
  - Total trips (period)
  - Average occupancy rate
  - Cancellation rate
  
- **Revenue chart**:
  - Daily/Weekly/Monthly
  - Line chart: revenue vs time
  
- **Top routes**:
  - By bookings count
  - By revenue
  
- **Period filter**: TODAY, THIS_WEEK, THIS_MONTH, CUSTOM

**Acceptance Criteria**:
- [x] Calculate metrics chính xác
- [x] Chart data format for frontend
- [x] Cache dashboard data 5 minutes
- [x] Support custom date range
- [x] Export report to PDF

---

### 1.3. Module Admin

#### FR-ADM-001: Duyệt nhà xe
**Mô tả**: Admin duyệt/từ chối đăng ký nhà xe

**Yêu cầu chi tiết**:
- List tất cả operators với status = PENDING
- View documents đã upload
- Action: APPROVE hoặc REJECT
- Nếu APPROVE:
  - verification_status = VERIFIED
  - verified_at = now
  - active = true
- Nếu REJECT:
  - verification_status = REJECTED
  - notes (lý do)
- Send email notification tới operator

**Acceptance Criteria**:
- [x] List pending operators với pagination
- [x] View documents inline
- [x] Update status atomically
- [x] Send email với kết quả xét duyệt
- [x] Log action vào audit_logs

---

#### FR-ADM-002: Quản lý tuyến đường
**Mô tả**: Admin tạo/sửa/xóa tuyến đường

**Yêu cầu chi tiết**:
- Create route:
  - name, from_province, from_city, to_province, to_city
  - distance_km, estimated_duration_minutes
  - popular flag
- Add pickup/dropoff points cho route:
  - location_name, address, lat, lng
  - display_order
- Validate không duplicate route

**Acceptance Criteria**:
- [x] Create route với đầy đủ thông tin
- [x] Add multiple pickup/dropoff points
- [x] Validate route unique (from_city + to_city)
- [x] Soft delete routes (active = false)

---

#### FR-ADM-003: Dashboard tổng quan
**Mô tả**: Admin xem thống kê toàn hệ thống

**Yêu cầu chi tiết**:
- **Metrics**:
  - Total users (by role)
  - Total operators (verified/pending)
  - Total bookings (period)
  - Total revenue (period)
  - System commission
  
- **Charts**:
  - Revenue growth chart
  - Bookings growth chart
  - Top operators (by revenue)
  - Top routes (by bookings)
  
- **Recent activities**:
  - New registrations
  - Recent bookings
  - Pending verifications

**Acceptance Criteria**:
- [x] Calculate all metrics accurately
- [x] Chart data với time series
- [x] Cache dashboard 10 minutes
- [x] Support period filter
- [x] Export reports

---

#### FR-ADM-004: Quản lý khuyến mãi
**Mô tả**: Admin tạo/sửa/xóa mã khuyến mãi

**Yêu cầu chi tiết**:
- Input:
  - code (unique, uppercase)
  - discount_type (PERCENTAGE, FIXED_AMOUNT)
  - discount_value
  - max_discount (cho PERCENTAGE)
  - min_order_value
  - valid_from, valid_until
  - max_usage, max_usage_per_user
  - applicable_routes (optional)
  - active flag
  
- Validate:
  - Code format (6-12 chars, A-Z0-9)
  - valid_from < valid_until
  - discount_value > 0

**Acceptance Criteria**:
- [x] Create promotion với validation
- [x] Support both discount types
- [x] Track usage count
- [x] Auto-deactivate expired promotions
- [x] Apply to specific routes

---

#### FR-ADM-005: Khóa và mở khóa tài khoản
**Mô tả**: Admin khóa tài khoản vi phạm và mở lại khi cần

**Yêu cầu chi tiết**:
- Action: LOCK hoặc UNLOCK, bắt buộc nhập lý do khi khóa
- Khi khóa:
  - is_active = false
  - Hủy tất cả refresh token của tài khoản
- Kiểm tra is_active khi đăng nhập, khi gia hạn token và ở mọi request có access token
- Admin không tự khóa được tài khoản của mình

**Acceptance Criteria**:
- [ ] Tài khoản bị khóa không đăng nhập được bằng bất kỳ cách nào
- [ ] Access token còn hạn của tài khoản bị khóa bị từ chối ngay
- [ ] Mở khóa xong thì đăng nhập lại bình thường
- [ ] Log action vào audit_logs

---

## 2. YÊU CẦU PHI CHỨC NĂNG

### NFR-001: Scalability
- Hệ thống phải xử lý được:
  - 10,000 concurrent users
  - 1,000 bookings/hour
  - 100,000 trips active
  - 1,000,000 users

### NFR-002: Availability
- Uptime: 99.5% (downtime < 3.65 days/year)
- Planned maintenance: Sau 12h đêm, thông báo trước 24h
- Backup database: Daily full backup + hourly incremental

### NFR-003: Response Time
- API endpoints:
  - Search trips: < 500ms
  - Load seat map: < 300ms
  - Create booking: < 1s
  - Payment callback: < 2s
- Page load time: < 2s (mobile)

### NFR-004: Data Retention
- Bookings: Lưu vĩnh viễn
- Audit logs: 3 years
- User activity logs: 1 year
- Payment records: 10 years (theo quy định)

### NFR-005: Compliance
- GDPR: Cho phép user xóa dữ liệu cá nhân
- PCI-DSS: Không lưu thông tin thẻ
- Vietnam E-Commerce: Theo Nghị định 52/2013/NĐ-CP

---

## 3. YÊU CẦU BẢO MẬT

### SEC-001: Authentication
- JWT với expire time: 1 hour
- Refresh token: 7 days
- Password hashing: BCrypt (strength 10)
- Rate limiting: 5 attempts/5 minutes

### SEC-002: Authorization
- Role-based access control (RBAC)
- Roles: CUSTOMER, OPERATOR_ADMIN, DRIVER, ADMIN
- JWT payload chứa role
- Spring Security với @PreAuthorize

### SEC-003: Data Encryption
- HTTPS required (TLS 1.2+)
- Encrypt sensitive data: passwords, payment info
- QR code data: AES-256 encryption
- Database: Encrypt at rest (optional)

### SEC-004: SQL Injection Prevention
- Sử dụng JPA/Hibernate Parameterized queries
- Không concat SQL strings
- Validate input length và format

### SEC-005: XSS Prevention
- Sanitize user input trước khi lưu
- Escape output trong HTML
- Content Security Policy headers

### SEC-006: CSRF Prevention
- CSRF tokens cho form submissions
- SameSite cookie attribute

### SEC-007: Chống dò mật khẩu và mã OTP
- Đăng nhập: tối đa 5 lần sai trong 5 phút, tính theo email và theo IP
- Mã OTP qua email: tối đa 5 lần sai cho mỗi mã, sau đó mã bị hủy
- Gửi mã (đăng ký, gửi lại, quên mật khẩu): tối thiểu 60 giây giữa 2 lần, tối đa 5 lần/giờ cho mỗi email
- Mã OTP luôn phải đi kèm email hoặc số điện thoại
- Vượt giới hạn: trả về HTTP 429
- Annotation `@RateLimit` phải có code xử lý thật và được gắn cho mọi API công khai trong `/api/v1/auth`

### SEC-008: Lưu trữ và thời hạn token
- Access token phải có thời hạn ngắn hơn refresh token (1 giờ và 7 ngày theo SEC-001)
- Không lưu giá trị gốc trong database:
  - Refresh token, reset token: lưu bản băm SHA-256
  - Mã OTP 6 số: lưu bản băm HMAC-SHA256 với khóa bí mật của server (mã quá ngắn nên SHA-256 thường vẫn dò ngược được)
- Không ghi token hoặc mã OTP ra log
- Không nhận access token qua tham số URL
- Job chạy hằng ngày xóa token đã hết hạn quá 30 ngày

### SEC-009: Ràng buộc dữ liệu tài khoản
- Thực hiện bằng các migration Flyway mới, không sửa các migration cũ (`V10` đã làm phần email, các phần còn lại dùng từ `V11`)

| Bảng | Thay đổi | Lý do |
|---|---|---|
| `tokens` | Bỏ UNIQUE trên `token_value` với mã OTP, giữ cho REFRESH_TOKEN và PASSWORD_RESET_TOKEN | Mã 6 số có thể trùng giữa nhiều người |
| `tokens` | Thêm `attempt_count INTEGER NOT NULL DEFAULT 0` | Đếm số lần nhập sai |
| `tokens` | Lưu bản băm trong `token_value` | Lộ database cũng không dùng được token |
| `users` | UNIQUE theo `lower(email)` | Không tạo hai tài khoản chỉ khác chữ hoa, chữ thường |
| `users` | `is_active` thành `NOT NULL DEFAULT TRUE` | Luôn xác định được tài khoản có bị khóa không |
| `users` | Thêm `terms_accepted_at TIMESTAMPTZ` và `terms_version VARCHAR(20)`, cho phép NULL | Lưu việc đồng ý điều khoản; tài khoản cũ chưa có dữ liệu này |
| `user_roles` | UNIQUE (`user_id`, `role_id`) | Không gán trùng vai trò |

- Trước khi chạy trên production: kiểm tra dữ liệu trùng và sao lưu database
- Token cũ mất hiệu lực sau khi chuyển sang lưu bản băm, người dùng phải đăng nhập lại một lần

---

## 4. YÊU CẦU HIỆU NĂNG

### PERF-001: Database
- Index các columns thường query:
  - trips: (route_id, departure_time, status)
  - seat_instances: (trip_id, status)
  - bookings: (user_id, status, created_at)
- Query optimization:
  - Avoid N+1 queries (use JOIN)
  - Use pagination (limit, offset)
  - Analyze slow queries (> 100ms)

### PERF-002: Caching
- Redis cache cho:
  - Search results: 5 minutes
  - Dashboard data: 5-10 minutes
  - Static data (routes, amenities): 1 hour
- Cache invalidation strategy: TTL + Manual clear

### PERF-003: API Optimization
- Response compression (gzip)
- API pagination: max 100 items
- Field filtering: cho phép client chọn fields cần thiết
- Rate limiting: 100 requests/minute/user

### PERF-004: Image Optimization
- Upload images: max 5MB
- Auto-resize và compress (Cloudinary)
- Serve via CDN
- Lazy loading trong mobile app

---

## 5. YÊU CẦU GIAO DIỆN

### UI-001: Mobile App (Flutter)
- Material Design guidelines
- Support cả Android và iOS
- Responsive: 4.7" - 6.7" screens
- Dark mode support (optional)

### UI-002: Color Scheme
- Primary: Blue (#1976D2)
- Secondary: Orange (#FF9800)
- Success: Green (#4CAF50)
- Error: Red (#F44336)
- Background: White/Light Gray

### UI-003: Typography
- Font family: Roboto (Android), San Francisco (iOS)
- Sizes: 12sp, 14sp, 16sp, 18sp, 24sp

### UI-004: Components
- Buttons: Elevated, Text, Outlined
- Cards: Rounded corners (8dp), shadow
- Input fields: Outlined với label
- Loading: Circular progress indicator
- Toast/Snackbar cho notifications

### UI-005: Accessibility
- Font size: Configurable (Settings)
- High contrast mode
- Screen reader support
- Touch target: min 48x48 dp