# PHÂN TÍCH MỐI QUAN HỆ DATABASE
## Hệ Thống Đặt Vé Xe Khách - 28 Tables

---

## 📊 TỔNG QUAN HỆ THỐNG

### Thống Kê Database
- **Tổng số tables**: 28
- **Core tables**: 15
- **Support tables**: 13
- **Nhóm chức năng**: 9 groups
- **Loại quan hệ**: One-to-One, One-to-Many, Many-to-Many

---

## 🔐 1. NHÓM AUTHENTICATION & AUTHORIZATION

### 1.1. users ↔ roles (Many-to-Many)
**Bảng trung gian:** `user_roles`

**Mô tả:**
- 1 user có thể có nhiều vai trò (VD: vừa là CUSTOMER vừa là DRIVER)
- 1 vai trò được gán cho nhiều users
- Hỗ trợ phân quyền linh hoạt

**Quan hệ:**
```
users (1) ←→ (N) user_roles (N) ←→ (1) roles
```

**Foreign Keys:**
- `user_roles.user_id` → `users.id`
- `user_roles.role_id` → `roles.id`
- `user_roles.assigned_by` → `users.id` (self-reference: ai gán quyền)

**Use Cases:**
- User thường chỉ có 1 role: CUSTOMER
- Tài xế có 2 roles: CUSTOMER + DRIVER
- Admin nhà xe: CUSTOMER + OPERATOR_ADMIN
- Super admin: ADMIN role

---

### 1.2. users ↔ refresh_tokens (One-to-Many)

**Mô tả:**
- 1 user có thể có nhiều refresh tokens (đăng nhập nhiều thiết bị)
- 1 refresh token thuộc về 1 user duy nhất

**Quan hệ:**
```
users (1) ←→ (N) refresh_tokens
```

**Foreign Keys:**
- `refresh_tokens.user_id` → `users.id`

**Use Cases:**
- User đăng nhập trên mobile app
- User đăng nhập trên web
- User đăng nhập trên nhiều browser
- Revoke token khi logout hoặc security breach

---

## 🚌 2. NHÓM OPERATORS & VEHICLES

### 2.1. users → operators (One-to-Many)

**Mô tả:**
- Admin system duyệt/verify nhà xe

**Quan hệ:**
```
users (1) ←→ (N) operators
```

**Foreign Keys:**
- `operators.verified_by` → `users.id`

**Use Cases:**
- Admin duyệt giấy phép kinh doanh
- Admin verify tax code
- Track ai approved nhà xe nào

---

### 2.2. operators ↔ operator_settings (One-to-One)

**Mô tả:**
- 1 nhà xe có 1 bộ cài đặt duy nhất
- Cấu hình chính sách riêng của từng nhà xe

**Quan hệ:**
```
operators (1) ←→ (1) operator_settings
```

**Foreign Keys:**
- `operator_settings.operator_id` → `operators.id` [UNIQUE]

**Cài đặt quan trọng:**
- `cancellation_hours_before`: Hủy trước bao nhiêu giờ
- `refund_percentage`: Hoàn lại bao nhiêu %
- `booking_buffer_minutes`: Đóng booking trước giờ khởi hành
- `commission_percentage`: Platform fee

---

### 2.3. operators → vehicles (One-to-Many)

**Mô tả:**
- 1 nhà xe sở hữu nhiều xe
- 1 xe thuộc về 1 nhà xe

**Quan hệ:**
```
operators (1) ←→ (N) vehicles
```

**Foreign Keys:**
- `vehicles.operator_id` → `operators.id`

**Attributes:**
- `plate_number`: Unique trong hệ thống
- `vehicle_type`: SEAT_BUS, SLEEPER_BUS, LIMOUSINE
- `total_seats`: Capacity
- `amenities`: JSON array (WIFI, AC, USB, TV...)

---

### 2.4. vehicles → seats (One-to-Many)

**Mô tả:**
- 1 xe có nhiều ghế (template/master data)
- Mỗi ghế thuộc về 1 xe cụ thể
- **Đây là template, chưa phải trạng thái thực tế**

**Quan hệ:**
```
vehicles (1) ←→ (N) seats
```

**Foreign Keys:**
- `seats.vehicle_id` → `vehicles.id`

**Unique Constraint:**
- `(vehicle_id, seat_number)`: Không được trùng số ghế trong 1 xe

**Attributes:**
- `seat_number`: A1, A2, B1, B2...
- `seat_type`: VIP, STANDARD, SLEEPER
- `price_multiplier`: Hệ số tính giá (VIP = 1.2, STANDARD = 1.0)
- `floor_number`: Tầng 1 hoặc 2

---

### 2.5. operators → drivers (One-to-Many)

**Mô tả:**
- 1 nhà xe có nhiều tài xế
- 1 tài xế làm việc cho 1 nhà xe

**Quan hệ:**
```
operators (1) ←→ (N) drivers
```

**Foreign Keys:**
- `drivers.operator_id` → `operators.id`

**Attributes:**
- `license_number`: Unique (số bằng lái)
- `license_type`: B2, C, D, E
- `verified`: Đã xác minh chưa
- `rating`: Đánh giá từ khách hàng

---

### 2.6. drivers ↔ users (One-to-One)

**Mô tả:**
- 1 driver có 1 tài khoản user
- Cho phép tài xế đăng nhập hệ thống, nhận chuyến

**Quan hệ:**
```
drivers (1) ←→ (1) users
```

**Foreign Keys:**
- `drivers.user_id` → `users.id` [UNIQUE]

---

## 🗺️ 3. NHÓM ROUTES & LOCATIONS

### 3.1. routes → pickup_points (One-to-Many)

**Mô tả:**
- 1 tuyến đường có nhiều điểm đón
- VD: TP.HCM → Đà Lạt có 3 điểm đón khác nhau

**Quan hệ:**
```
routes (1) ←→ (N) pickup_points
```

**Foreign Keys:**
- `pickup_points.route_id` → `routes.id`

**Attributes:**
- `location_name`: Bến xe Miền Đông, Bến xe An Sương...
- `latitude`, `longitude`: Tọa độ GPS
- `display_order`: Thứ tự hiển thị
- `active`: Có hoạt động không

---

### 3.2. routes → dropoff_points (One-to-Many)

**Mô tả:**
- 1 tuyến đường có nhiều điểm trả
- Tương tự pickup_points

**Quan hệ:**
```
routes (1) ←→ (N) dropoff_points
```

**Foreign Keys:**
- `dropoff_points.route_id` → `routes.id`

---

## 🚗 4. NHÓM TRIPS (Core Business Logic)

### 4.1. trips → routes (Many-to-One)

**Mô tả:**
- Nhiều chuyến xe chạy trên 1 tuyến đường
- VD: tuyến HCM-Đà Lạt có 10 chuyến/ngày

**Quan hệ:**
```
routes (1) ←→ (N) trips
```

**Foreign Keys:**
- `trips.route_id` → `routes.id`

---

### 4.2. trips → operators (Many-to-One)

**Mô tả:**
- 1 nhà xe điều hành nhiều chuyến
- 1 chuyến do 1 nhà xe điều hành

**Quan hệ:**
```
operators (1) ←→ (N) trips
```

**Foreign Keys:**
- `trips.operator_id` → `operators.id`

---

### 4.3. trips → vehicles (Many-to-One)

**Mô tả:**
- 1 xe có thể chạy nhiều chuyến (khác thời gian)
- 1 chuyến sử dụng 1 xe cụ thể

**Quan hệ:**
```
vehicles (1) ←→ (N) trips
```

**Foreign Keys:**
- `trips.vehicle_id` → `vehicles.id`

**Lưu ý:**
- Phải check schedule conflict: 1 xe không thể chạy 2 chuyến trùng thời gian

---

### 4.4. trips → seat_instances (One-to-Many) ⚠️ **QUAN TRỌNG NHẤT**

**Mô tả:**
- Mỗi chuyến xe tạo ra các `seat_instances` từ template `seats`
- Đây là bảng **quản lý trạng thái ghế theo thời gian thực**
- **Xử lý race condition** khi nhiều người đặt cùng lúc
- **Core của booking flow**

**Quan hệ:**
```
trips (1) ←→ (N) seat_instances
```

**Foreign Keys:**
- `seat_instances.trip_id` → `trips.id`
- `seat_instances.seat_id` → `seats.id` (reference template)
- `seat_instances.held_by_user_id` → `users.id`
- `seat_instances.booking_id` → `bookings.id`

**Unique Constraint:**
- `(trip_id, seat_number)`: 1 chuyến không có 2 ghế trùng số

**State Machine:**
```
AVAILABLE → HELD (15 phút) → BOOKED
    ↓           ↓
 (timeout)  (payment failed)
    ↓           ↓
AVAILABLE ← AVAILABLE
```

**Attributes:**
- `status`: AVAILABLE, HELD, BOOKED
- `held_until`: Timestamp hết hạn giữ ghế
- `price`: Giá đã tính (base_price * seat.price_multiplier)

**Race Condition Handling:**
```sql
-- Atomic update khi user chọn ghế
UPDATE seat_instances 
SET status = 'HELD', 
    held_by_user_id = :user_id,
    held_until = NOW() + INTERVAL '15 minutes'
WHERE trip_id = :trip_id 
  AND seat_number = :seat_number
  AND status = 'AVAILABLE'
RETURNING id;

-- Nếu affected rows = 0 → Ghế đã được người khác book
```

---

### 4.5. seat_instances → seats (Many-to-One)

**Mô tả:**
- Copy từ master data `seats` của vehicle
- Mỗi instance reference về seat template

**Quan hệ:**
```
seats (1) ←→ (N) seat_instances
```

**Foreign Keys:**
- `seat_instances.seat_id` → `seats.id`

---

### 4.6. seat_instances → users (Many-to-One)

**Mô tả:**
- User đang giữ ghế (chưa thanh toán)
- Expire sau 15 phút nếu không thanh toán

**Quan hệ:**
```
users (1) ←→ (N) seat_instances
```

**Foreign Keys:**
- `seat_instances.held_by_user_id` → `users.id`

---

### 4.7. trips → trip_assignments (One-to-Many)

**Mô tả:**
- 1 chuyến xe có thể có nhiều lần phân công
- VD: Driver chính + backup driver

**Quan hệ:**
```
trips (1) ←→ (N) trip_assignments
```

**Foreign Keys:**
- `trip_assignments.trip_id` → `trips.id`
- `trip_assignments.driver_id` → `drivers.id`

**Unique Constraint:**
- `(trip_id, driver_id)`: 1 tài xế không được assign 2 lần cho cùng 1 chuyến

**State Machine:**
```
ASSIGNED → ACCEPTED → STARTED → COMPLETED
    ↓
REJECTED
```

---

## 💰 5. NHÓM BOOKINGS & PAYMENTS (Luồng chính)

### 5.1. bookings → users (Many-to-One)

**Mô tả:**
- 1 user đặt nhiều vé
- 1 booking thuộc về 1 user

**Quan hệ:**
```
users (1) ←→ (N) bookings
```

**Foreign Keys:**
- `bookings.user_id` → `users.id`

---

### 5.2. bookings → trips (Many-to-One)

**Mô tả:**
- 1 chuyến xe có nhiều bookings
- 1 booking cho 1 chuyến cụ thể

**Quan hệ:**
```
trips (1) ←→ (N) bookings
```

**Foreign Keys:**
- `bookings.trip_id` → `trips.id`

---

### 5.3. bookings → pickup_points (Many-to-One)

**Mô tả:**
- User chọn điểm đón ưa thích trong list
- Optional (có thể NULL)

**Quan hệ:**
```
pickup_points (1) ←→ (N) bookings
```

**Foreign Keys:**
- `bookings.pickup_point_id` → `pickup_points.id`

---

### 5.4. bookings → dropoff_points (Many-to-One)

**Mô tả:**
- User chọn điểm trả ưa thích trong list
- Optional (có thể NULL)

**Quan hệ:**
```
dropoff_points (1) ←→ (N) bookings
```

**Foreign Keys:**
- `bookings.dropoff_point_id` → `dropoff_points.id`

---

### 5.5. seat_instances ↔ bookings (Many-to-One)

**Mô tả:**
- Khi booking CONFIRMED → seat_instances.booking_id được gán
- Nhiều ghế trong 1 booking (đặt nhiều ghế cùng lúc)

**Quan hệ:**
```
bookings (1) ←→ (N) seat_instances
```

**Foreign Keys:**
- `seat_instances.booking_id` → `bookings.id`

**Flow:**
```
1. User chọn 3 ghế → 3 seat_instances.status = 'HELD'
2. User thanh toán → booking.status = 'CONFIRMED'
3. Update 3 seat_instances:
   - status = 'BOOKED'
   - booking_id = :booking_id
```

---

### 5.6. bookings ↔ payments (One-to-One)

**Mô tả:**
- 1 booking có 1 payment duy nhất
- Quan hệ 1-1 chặt chẽ

**Quan hệ:**
```
bookings (1) ←→ (1) payments
```

**Foreign Keys:**
- `payments.booking_id` → `bookings.id` [UNIQUE]

**Payment Flow:**
```
1. User click "Thanh toán"
2. Tạo payment record (status = PENDING)
3. Redirect đến VNPay/MoMo
4. Callback từ gateway
5. Update payment.status = SUCCESS
6. Update booking.payment_status = PAID
7. Generate tickets
```

---

### 5.7. bookings → tickets (One-to-Many)

**Mô tả:**
- 1 booking tạo ra nhiều tickets (số lượng = số ghế đặt)
- Mỗi ticket = 1 ghế = 1 QR code
- **Vé điện tử**

**Quan hệ:**
```
bookings (1) ←→ (N) tickets
```

**Foreign Keys:**
- `tickets.booking_id` → `bookings.id`

**Unique Constraint:**
- `(booking_id, seat_number)`: 1 booking không có 2 ticket cho cùng 1 ghế

**Ticket Generation:**
```javascript
// Khi payment SUCCESS
for (seat_number of booking.seat_numbers) {
  const qr_data = encrypt({
    booking_code: booking.booking_code,
    ticket_code: generateTicketCode(),
    seat_number: seat_number,
    trip_id: booking.trip_id,
    passenger_name: booking.passenger_name
  });
  
  const qr_image_url = await generateQRImage(qr_data);
  
  await createTicket({
    booking_id: booking.id,
    seat_number: seat_number,
    qr_code_data: qr_data,
    qr_code_image_url: qr_image_url
  });
}
```

---

### 5.8. tickets → users (Many-to-One)

**Mô tả:**
- Driver scan QR code khi khách lên xe
- Track ai check-in

**Quan hệ:**
```
users (1) ←→ (N) tickets
```

**Foreign Keys:**
- `tickets.checked_in_by` → `users.id`

**Check-in Flow:**
```
1. Driver mở app, scan QR code
2. Decrypt qr_code_data
3. Validate:
   - Ticket tồn tại
   - Chưa được sử dụng (is_used = false)
   - Đúng chuyến xe
   - Đúng ngày
4. Update ticket:
   - is_used = true
   - used_at = NOW()
   - checked_in_by = driver.user_id
```

---

## 🎟️ 6. NHÓM PROMOTIONS

### 6.1. promotions → booking_promotions (One-to-Many)

**Mô tả:**
- 1 mã khuyến mãi được dùng nhiều lần
- Tracking usage

**Quan hệ:**
```
promotions (1) ←→ (N) booking_promotions
```

**Foreign Keys:**
- `booking_promotions.promotion_id` → `promotions.id`

**Validation:**
```javascript
// Kiểm tra mã khuyến mãi
function validatePromotion(code, user_id, total_amount) {
  const promo = getPromotion(code);
  
  // Check valid time
  if (NOW() < promo.valid_from || NOW() > promo.valid_to) {
    return { valid: false, error: 'Mã đã hết hạn' };
  }
  
  // Check usage limit
  if (promo.used_count >= promo.usage_limit) {
    return { valid: false, error: 'Mã đã hết lượt sử dụng' };
  }
  
  // Check per user limit
  const userUsageCount = countUserPromoUsage(user_id, promo.id);
  if (userUsageCount >= promo.per_user_limit) {
    return { valid: false, error: 'Bạn đã sử dụng mã này' };
  }
  
  // Check min order amount
  if (total_amount < promo.min_order_amount) {
    return { valid: false, error: 'Đơn hàng chưa đủ điều kiện' };
  }
  
  // Calculate discount
  let discount = 0;
  if (promo.discount_type === 'PERCENTAGE') {
    discount = total_amount * (promo.discount_value / 100);
  } else {
    discount = promo.discount_value;
  }
  
  // Apply max discount cap
  if (promo.max_discount_amount && discount > promo.max_discount_amount) {
    discount = promo.max_discount_amount;
  }
  
  return { valid: true, discount: discount };
}
```

---

### 6.2. booking_promotions → bookings (Many-to-One)

**Mô tả:**
- 1 booking có thể áp nhiều mã (rare case)
- Thường là 1-1

**Quan hệ:**
```
bookings (1) ←→ (N) booking_promotions
```

**Foreign Keys:**
- `booking_promotions.booking_id` → `bookings.id`

**Unique Constraint:**
- `(booking_id, promotion_id)`: Không áp 2 lần cùng 1 mã

---

## 💸 7. NHÓM REFUNDS

### 7.1. refunds → bookings (Many-to-One)

**Mô tả:**
- 1 booking có thể có nhiều lần request refund
- VD: Request lần 1 bị reject → Request lần 2

**Quan hệ:**
```
bookings (1) ←→ (N) refunds
```

**Foreign Keys:**
- `refunds.booking_id` → `bookings.id`

---

### 7.2. refunds → payments (Many-to-One)

**Mô tả:**
- Reference đến payment cần hoàn tiền

**Quan hệ:**
```
payments (1) ←→ (N) refunds
```

**Foreign Keys:**
- `refunds.payment_id` → `payments.id`

---

### 7.3. refunds → users (Many-to-One)

**Mô tả:**
- Track ai yêu cầu, ai xử lý

**Quan hệ:**
```
users (1) ←→ (N) refunds (requested_by)
users (1) ←→ (N) refunds (processed_by)
```

**Foreign Keys:**
- `refunds.requested_by` → `users.id`
- `refunds.processed_by` → `users.id`

**Refund Flow:**
```
1. User click "Hủy vé"
2. Check operator_settings:
   - Còn bao nhiêu giờ trước giờ khởi hành?
   - cancellation_hours_before = 24h
   - refund_percentage = 80%
3. Calculate:
   - requested_amount = booking.total_price
   - cancellation_fee = requested_amount * 0.2
   - approved_amount = requested_amount * 0.8
4. Create refund (status = PENDING)
5. Admin review → APPROVED/REJECTED
6. If APPROVED:
   - Update payment.status = REFUNDED
   - Update booking.payment_status = REFUNDED
   - Transfer money back to user
```

---

## ⭐ 8. NHÓM REVIEWS & LOYALTY

### 8.1. reviews ↔ bookings (One-to-One)

**Mô tả:**
- 1 booking chỉ có 1 review
- Review sau khi hoàn thành chuyến

**Quan hệ:**
```
bookings (1) ←→ (1) reviews
```

**Foreign Keys:**
- `reviews.booking_id` → `bookings.id` [UNIQUE]

---

### 8.2. reviews → users (Many-to-One)

**Mô tả:**
- 1 user viết nhiều reviews

**Quan hệ:**
```
users (1) ←→ (N) reviews
```

**Foreign Keys:**
- `reviews.user_id` → `users.id`

---

### 8.3. reviews → operators (Many-to-One)

**Mô tả:**
- Đánh giá nhà xe
- Cập nhật rating trung bình

**Quan hệ:**
```
operators (1) ←→ (N) reviews
```

**Foreign Keys:**
- `reviews.operator_id` → `operators.id`

**Auto Update:**
```sql
-- Trigger khi insert review
CREATE TRIGGER update_operator_rating
AFTER INSERT ON reviews
FOR EACH ROW
EXECUTE FUNCTION update_operator_rating_func();

-- Function
CREATE OR REPLACE FUNCTION update_operator_rating_func()
RETURNS TRIGGER AS $$
BEGIN
  UPDATE operators
  SET rating = (
    SELECT AVG(rating_overall) 
    FROM reviews 
    WHERE operator_id = NEW.operator_id
  ),
  total_reviews = total_reviews + 1
  WHERE id = NEW.operator_id;
  
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;
```

---

### 8.4. reviews → trips (Many-to-One)

**Mô tả:**
- Đánh giá chuyến xe cụ thể

**Quan hệ:**
```
trips (1) ←→ (N) reviews
```

**Foreign Keys:**
- `reviews.trip_id` → `trips.id`

---

### 8.5. user_loyalty ↔ users (One-to-One)

**Mô tả:**
- 1 user có 1 bộ điểm tích lũy

**Quan hệ:**
```
users (1) ←→ (1) user_loyalty
```

**Foreign Keys:**
- `user_loyalty.user_id` → `users.id` [UNIQUE]

**Point Calculation:**
```javascript
// Sau khi hoàn thành chuyến
function addLoyaltyPoints(booking) {
  const points = Math.floor(booking.total_price / 1000); // 1 point per 1,000 VND
  
  const loyalty = getUserLoyalty(booking.user_id);
  loyalty.current_points += points;
  loyalty.lifetime_points += points;
  loyalty.total_spent += booking.total_price;
  loyalty.total_trips += 1;
  
  // Check tier upgrade
  const newTier = calculateTier(loyalty.current_points);
  if (newTier.id !== loyalty.tier_id) {
    loyalty.tier_id = newTier.id;
    sendNotification(booking.user_id, `Chúc mừng! Bạn lên hạng ${newTier.name}`);
  }
  
  saveLoyalty(loyalty);
}
```

---

### 8.6. user_loyalty → loyalty_tiers (Many-to-One)

**Mô tả:**
- Nhiều users cùng 1 hạng

**Quan hệ:**
```
loyalty_tiers (1) ←→ (N) user_loyalty
```

**Foreign Keys:**
- `user_loyalty.tier_id` → `loyalty_tiers.id`

**Tier Example:**
```
BRONZE:   0 - 999 points    (0% discount)
SILVER:   1,000 - 4,999     (5% discount)
GOLD:     5,000 - 9,999     (10% discount)
PLATINUM: 10,000+           (15% discount)
```

---

## 📬 9. NHÓM NOTIFICATIONS & SYSTEM

### 9.1. notifications → users (Many-to-One)

**Mô tả:**
- 1 user nhận nhiều thông báo

**Quan hệ:**
```
users (1) ←→ (N) notifications
```

**Foreign Keys:**
- `notifications.user_id` → `users.id`

**Types:**
- EMAIL: Gửi qua email
- SMS: Gửi qua số điện thoại
- PUSH: Push notification mobile app
- IN_APP: Hiển thị trong app

---

### 9.2. audit_logs → users (Many-to-One)

**Mô tả:**
- Tracking ai thực hiện action gì

**Quan hệ:**
```
users (1) ←→ (N) audit_logs
```

**Foreign Keys:**
- `audit_logs.user_id` → `users.id`

**Use Cases:**
```javascript
// Log mọi thay đổi quan trọng
logAudit({
  entity_type: 'BOOKING',
  entity_id: booking.id,
  user_id: current_user.id,
  action: 'CANCEL',
  old_value: { status: 'CONFIRMED' },
  new_value: { status: 'CANCELLED' },
  ip_address: req.ip,
  user_agent: req.headers['user-agent']
});
```

---

### 9.3. system_settings → users (Many-to-One)

**Mô tả:**
- Track admin cập nhật cài đặt

**Quan hệ:**
```
users (1) ←→ (N) system_settings
```

**Foreign Keys:**
- `system_settings.updated_by` → `users.id`

---

## 🔥 CÁC MỐI QUAN HỆ QUAN TRỌNG NHẤT

### 1. Race Condition Handling (Critical)

**Flow:**
```
trips → seat_instances (status: AVAILABLE/HELD/BOOKED)
        ↓
    held_until (timestamp 15 phút)
        ↓
    bookings (khi thanh toán thành công)
```

**Problem:** 2 users cùng chọn 1 ghế đồng thời

**Solution:** Atomic UPDATE + Row-level locking
```sql
BEGIN;

-- Lock row for update
SELECT * FROM seat_instances
WHERE trip_id = :trip_id 
  AND seat_number = :seat_number
FOR UPDATE;

-- Atomic update
UPDATE seat_instances 
SET status = 'HELD', 
    held_by_user_id = :user_id,
    held_until = NOW() + INTERVAL '15 minutes'
WHERE trip_id = :trip_id 
  AND seat_number = :seat_number
  AND status = 'AVAILABLE';

COMMIT;
```

---

### 2. Complete Booking Flow

**Step-by-Step:**

```
1. SEARCH TRIPS
   User input: from_city, to_city, departure_date
   ↓
   Query: routes → trips (JOIN operators, vehicles)
   Filter: published = true, status = 'SCHEDULED', available_seats > 0

2. SELECT SEATS
   User click chọn ghế
   ↓
   Query: seat_instances WHERE trip_id = X AND status = 'AVAILABLE'
   ↓
   Atomic UPDATE seat_instances:
   - status = 'HELD'
   - held_by_user_id = current_user_id
   - held_until = NOW() + 15 minutes
   ↓
   If UPDATE fails → "Ghế đã được đặt, vui lòng chọn ghế khác"

3. CREATE BOOKING
   Calculate price:
   - subtotal = SUM(seat_instances.price)
   - Apply promotion → discount_amount
   - total_price = subtotal - discount_amount
   ↓
   INSERT INTO bookings:
   - status = 'PENDING'
   - payment_status = 'UNPAID'
   - expires_at = NOW() + 15 minutes

4. PAYMENT
   Redirect to VNPay/MoMo
   ↓
   User thanh toán
   ↓
   Payment Gateway callback
   ↓
   Verify signature
   ↓
   UPDATE payments:
   - status = 'SUCCESS'
   - provider_transaction_id = vnpay_txn_id
   ↓
   UPDATE bookings:
   - status = 'CONFIRMED'
   - payment_status = 'PAID'
   - confirmed_at = NOW()
   ↓
   UPDATE seat_instances:
   - status = 'BOOKED'
   - booking_id = booking.id

5. GENERATE TICKETS
   FOR EACH seat_number IN booking.seat_numbers:
   ↓
   Generate QR code with encrypted data
   ↓
   Upload QR image to Cloudinary
   ↓
   INSERT INTO tickets

6. SEND NOTIFICATIONS
   - Email: Ticket PDF + QR codes
   - SMS: Booking code + link
   - Push: "Đặt vé thành công"
   - In-app: Notification badge

7. UPDATE LOYALTY
   Calculate points = total_price / 1000
   ↓
   UPDATE user_loyalty:
   - current_points += points
   - lifetime_points += points
   - total_spent += total_price
   - total_trips += 1
   ↓
   Check tier upgrade
```

---

### 3. Payment Flow (VNPay Integration)

**Forward Flow:**
```javascript
// 1. User click "Thanh toán"
async function createPayment(booking) {
  // Create payment record
  const payment = await Payment.create({
    booking_id: booking.id,
    transaction_id: generateTxnId(), // TXN-123456
    amount: booking.total_price,
    status: 'PENDING',
    payment_method: 'VNPAY'
  });
  
  // Generate VNPay payment URL
  const vnpayParams = {
    vnp_Version: '2.1.0',
    vnp_Command: 'pay',
    vnp_TmnCode: config.vnpay.tmnCode,
    vnp_Amount: booking.total_price * 100, // VNPay dùng đơn vị VND * 100
    vnp_CurrCode: 'VND',
    vnp_TxnRef: payment.transaction_id,
    vnp_OrderInfo: `Thanh toan ve xe ${booking.booking_code}`,
    vnp_OrderType: 'billpayment',
    vnp_Locale: 'vn',
    vnp_ReturnUrl: config.vnpay.returnUrl,
    vnp_IpAddr: req.ip,
    vnp_CreateDate: moment().format('YYYYMMDDHHmmss')
  };
  
  // Sort params & create signature
  const signData = createSignature(vnpayParams, config.vnpay.hashSecret);
  vnpayParams.vnp_SecureHash = signData;
  
  // Redirect user to VNPay
  const paymentUrl = `${config.vnpay.url}?${queryString.stringify(vnpayParams)}`;
  return paymentUrl;
}
```

**Return Flow (Callback):**
```javascript
// 2. VNPay callback to return URL
async function handleVNPayReturn(req) {
  const vnpParams = req.query;
  
  // Verify signature
  const secureHash = vnpParams.vnp_SecureHash;
  delete vnpParams.vnp_SecureHash;
  delete vnpParams.vnp_SecureHashType;
  
  const signed = createSignature(vnpParams, config.vnpay.hashSecret);
  
  if (secureHash !== signed) {
    throw new Error('Invalid signature');
  }
  
  // Get payment
  const txnRef = vnpParams.vnp_TxnRef;
  const payment = await Payment.findOne({ transaction_id: txnRef });
  const booking = await Booking.findById(payment.booking_id);
  
  // Check response code
  if (vnpParams.vnp_ResponseCode === '00') {
    // SUCCESS
    await Payment.update(payment.id, {
      status: 'SUCCESS',
      provider_transaction_id: vnpParams.vnp_TransactionNo,
      provider_response: JSON.stringify(vnpParams),
      paid_at: new Date()
    });
    
    await Booking.update(booking.id, {
      status: 'CONFIRMED',
      payment_status: 'PAID',
      confirmed_at: new Date()
    });
    
    // Update seat instances
    await SeatInstance.updateMany(
      { 
        trip_id: booking.trip_id,
        seat_number: { $in: booking.seat_numbers }
      },
      {
        status: 'BOOKED',
        booking_id: booking.id
      }
    );
    
    // Generate tickets
    await generateTickets(booking);
    
    // Send notifications
    await sendBookingConfirmation(booking);
    
    // Update loyalty points
    await addLoyaltyPoints(booking);
    
    return { success: true, booking };
  } else {
    // FAILED
    const errorMessages = {
      '07': 'Trừ tiền thành công. Giao dịch bị nghi ngờ (liên quan tới lừa đảo, giao dịch bất thường).',
      '09': 'Giao dịch không thành công do: Thẻ/Tài khoản của khách hàng chưa đăng ký dịch vụ InternetBanking tại ngân hàng.',
      '10': 'Giao dịch không thành công do: Khách hàng xác thực thông tin thẻ/tài khoản không đúng quá 3 lần',
      '11': 'Giao dịch không thành công do: Đã hết hạn chờ thanh toán.',
      '12': 'Giao dịch không thành công do: Thẻ/Tài khoản của khách hàng bị khóa.',
      '24': 'Giao dịch không thành công do: Khách hàng hủy giao dịch',
      '51': 'Giao dịch không thành công do: Tài khoản của quý khách không đủ số dư để thực hiện giao dịch.',
      '65': 'Giao dịch không thành công do: Tài khoản của Quý khách đã vượt quá hạn mức giao dịch trong ngày.',
      '75': 'Ngân hàng thanh toán đang bảo trì.',
      '79': 'Giao dịch không thành công do: KH nhập sai mật khẩu thanh toán quá số lần quy định.',
      '99': 'Các lỗi khác'
    };
    
    await Payment.update(payment.id, {
      status: 'FAILED',
      error_code: vnpParams.vnp_ResponseCode,
      error_message: errorMessages[vnpParams.vnp_ResponseCode] || 'Lỗi không xác định',
      provider_response: JSON.stringify(vnpParams)
    });
    
    // Release held seats
    await SeatInstance.updateMany(
      {
        trip_id: booking.trip_id,
        held_by_user_id: booking.user_id,
        status: 'HELD'
      },
      {
        status: 'AVAILABLE',
        held_by_user_id: null,
        held_until: null
      }
    );
    
    await Booking.update(booking.id, {
      status: 'CANCELLED',
      cancelled_at: new Date()
    });
    
    return { 
      success: false, 
      error: errorMessages[vnpParams.vnp_ResponseCode] 
    };
  }
}
```

---

### 4. Cancellation & Refund Flow

**Flow:**
```
1. USER REQUEST CANCELLATION
   User click "Hủy vé"
   ↓
   Check conditions:
   - booking.status = 'CONFIRMED'
   - booking.payment_status = 'PAID'
   - trip.departure_time > NOW()

2. CHECK REFUND POLICY
   Get operator_settings
   ↓
   hours_before = (trip.departure_time - NOW()) / 3600
   ↓
   IF hours_before >= operator_settings.cancellation_hours_before:
     refund_percentage = operator_settings.refund_percentage (80%)
   ELSE:
     refund_percentage = 50% (hoặc không hoàn)

3. CALCULATE REFUND
   requested_amount = booking.total_price
   cancellation_fee = requested_amount * (1 - refund_percentage/100)
   approved_amount = requested_amount - cancellation_fee

4. CREATE REFUND REQUEST
   INSERT INTO refunds:
   - booking_id
   - payment_id
   - requested_amount
   - cancellation_fee
   - status = 'PENDING'
   - reason = 'CHANGE_PLAN' / 'EMERGENCY' / 'OTHER'
   - requested_by = current_user_id

5. ADMIN REVIEW (Optional)
   IF auto_approve = true:
     status = 'APPROVED'
     processed_by = SYSTEM
     processed_at = NOW()
   ELSE:
     Wait for admin approval

6. PROCESS REFUND
   IF refund.status = 'APPROVED':
     ↓
     Call payment gateway API to refund
     ↓
     UPDATE payments:
     - status = 'REFUNDED'
     - refunded_at = NOW()
     ↓
     UPDATE bookings:
     - status = 'CANCELLED'
     - payment_status = 'REFUNDED'
     - cancelled_at = NOW()
     ↓
     UPDATE seat_instances:
     - status = 'AVAILABLE'
     - booking_id = NULL
     ↓
     UPDATE trips:
     - available_seats += booking.total_seats
     ↓
     UPDATE refunds:
     - status = 'COMPLETED'
     - completed_at = NOW()
     ↓
     Send notification to user

7. DEDUCT LOYALTY POINTS (Optional)
   points_to_deduct = approved_amount / 1000
   ↓
   UPDATE user_loyalty:
   - current_points -= points_to_deduct
   - total_spent -= approved_amount
   - total_trips -= 1
```

---

### 5. Expired Booking Cleanup (Background Job)

**Cron Job chạy mỗi 1 phút:**
```javascript
// Clean up expired bookings
async function cleanupExpiredBookings() {
  // Find expired bookings
  const expiredBookings = await Booking.find({
    status: 'PENDING',
    payment_status: 'UNPAID',
    expires_at: { $lt: new Date() }
  });
  
  for (const booking of expiredBookings) {
    // Release held seats
    await SeatInstance.updateMany(
      {
        trip_id: booking.trip_id,
        booking_id: booking.id,
        status: 'HELD'
      },
      {
        status: 'AVAILABLE',
        held_by_user_id: null,
        held_until: null,
        booking_id: null
      }
    );
    
    // Update booking
    await Booking.update(booking.id, {
      status: 'CANCELLED',
      cancelled_at: new Date()
    });
    
    // Log audit
    await AuditLog.create({
      entity_type: 'BOOKING',
      entity_id: booking.id,
      action: 'AUTO_CANCEL',
      old_value: { status: 'PENDING' },
      new_value: { status: 'CANCELLED' },
      user_id: null // System action
    });
  }
  
  console.log(`Cleaned up ${expiredBookings.length} expired bookings`);
}

// Schedule: Run every 1 minute
cron.schedule('* * * * *', cleanupExpiredBookings);
```

---

## 📈 ĐẶC ĐIỂM THIẾT KẾ NỔI BẬT

### ✅ 1. Separation of Concerns

**seats (Master Data) vs seat_instances (Runtime State)**
```
seats: Template, không thay đổi
- Định nghĩa cấu trúc ghế của xe
- Số ghế, loại ghế, vị trí
- Hệ số giá

seat_instances: Trạng thái theo chuyến
- Copy từ seats khi tạo trip
- Thay đổi status theo thời gian thực
- Track ai đang giữ, ai đã đặt
```

**users (Authentication) vs drivers (Business Entity)**
```
users: Tài khoản đăng nhập
- Username, password, email
- Roles & permissions

drivers: Thông tin nghiệp vụ
- License, experience
- Rating, total trips
- Reference đến users qua user_id
```

---

### ✅ 2. Audit Trail (Nhật ký đầy đủ)

**audit_logs table:**
```javascript
// Track mọi thay đổi quan trọng
const auditableActions = [
  'CREATE', 'UPDATE', 'DELETE',
  'CANCEL', 'REFUND', 'CONFIRM',
  'CHECK_IN', 'COMPLETE'
];

const auditableEntities = [
  'BOOKING', 'PAYMENT', 'TRIP',
  'VEHICLE', 'DRIVER', 'OPERATOR'
];

// Example: Log booking cancellation
await logAudit({
  entity_type: 'BOOKING',
  entity_id: booking.id,
  user_id: current_user.id,
  action: 'CANCEL',
  old_value: { 
    status: 'CONFIRMED',
    payment_status: 'PAID' 
  },
  new_value: { 
    status: 'CANCELLED',
    payment_status: 'REFUNDED' 
  },
  ip_address: req.ip,
  user_agent: req.headers['user-agent']
});
```

**Timestamp fields:**
```
Mọi table đều có:
- created_at: Khi nào tạo
- updated_at: Lần cuối cập nhật

Các tables quan trọng có thêm:
- confirmed_at: Khi nào confirm
- cancelled_at: Khi nào hủy
- paid_at: Khi nào thanh toán
- refunded_at: Khi nào hoàn tiền
- used_at: Khi nào sử dụng (tickets)
- verified_at: Khi nào verify (operators, drivers)
```

---

### ✅ 3. Soft Delete Pattern

**Không xóa vật lý, chỉ đánh dấu:**
```sql
-- BAD: Hard delete
DELETE FROM vehicles WHERE id = 123;

-- GOOD: Soft delete
UPDATE vehicles 
SET active = false, 
    updated_at = NOW() 
WHERE id = 123;

-- Query chỉ lấy active records
SELECT * FROM vehicles WHERE active = true;
```

**Lợi ích:**
- Giữ lại data cho audit
- Có thể restore nếu cần
- Không phá vỡ foreign key references
- Track history đầy đủ

---

### ✅ 4. Denormalization hợp lý

**Tối ưu query performance:**
```
operators table:
- rating (calculated from reviews)
- total_reviews (count from reviews)
- total_trips (count from trips)

→ Không cần JOIN khi hiển thị danh sách nhà xe

trips table:
- available_seats (calculated from seat_instances)

→ Không cần COUNT khi search trips

user_loyalty table:
- current_points
- lifetime_points
- total_spent
- total_trips

→ Dashboard nhanh, không cần aggregate
```

**Sync bằng triggers:**
```sql
-- Trigger: Update operator rating khi có review mới
CREATE TRIGGER update_operator_rating
AFTER INSERT ON reviews
FOR EACH ROW
EXECUTE FUNCTION sync_operator_rating();

-- Trigger: Update available_seats khi booking
CREATE TRIGGER update_trip_seats
AFTER UPDATE ON seat_instances
FOR EACH ROW
WHEN (OLD.status <> NEW.status)
EXECUTE FUNCTION sync_trip_seats();
```

---

### ✅ 5. Flexible JSON Storage

**Khi nào dùng JSONB:**
```
vehicles.amenities: ['WIFI', 'AC', 'USB', 'TV']
vehicles.seat_map_config: { rows: 10, cols: 4, layout: [...] }

seats: Không dùng JSON (searchable fields)

payments.provider_response: Full response từ VNPay

promotions.applicable_routes: [1, 5, 10]
promotions.applicable_operators: [2, 8]

reviews.images: ['url1.jpg', 'url2.jpg']

bookings.seat_numbers: ['A1', 'A2', 'B3']

notification_templates.variables: ['booking_code', 'passenger_name']
```

**Lợi ích:**
- Dễ mở rộng không cần ALTER TABLE
- Query được với JSON operators:
```sql
SELECT * FROM vehicles 
WHERE amenities @> '["WIFI"]';

SELECT * FROM promotions
WHERE applicable_routes @> '[5]';
```

---

### ✅ 6. Index Strategy (Tối ưu query)

**Single column indexes:**
```sql
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_trips_trip_code ON trips(trip_code);
CREATE INDEX idx_bookings_booking_code ON bookings(booking_code);
```

**Composite indexes (Quan trọng!):**
```sql
-- Search trips by route + date + status
CREATE INDEX idx_trips_search 
ON trips(route_id, departure_time, status, published);

-- Search bookings by user + status
CREATE INDEX idx_bookings_user 
ON bookings(user_id, status);

-- Seat availability check
CREATE INDEX idx_seat_instances_availability
ON seat_instances(trip_id, status);

-- Find expired bookings
CREATE INDEX idx_bookings_expires 
ON bookings(status, payment_status, expires_at);
```

**Unique constraints:**
```sql
-- Business logic constraints
UNIQUE (vehicle_id, seat_number) -- seats
UNIQUE (trip_id, seat_number) -- seat_instances
UNIQUE (booking_id, seat_number) -- tickets
UNIQUE (booking_id, promotion_id) -- booking_promotions
UNIQUE (trip_id, driver_id) -- trip_assignments
```

---

### ✅ 7. State Machine Pattern

**booking.status:**
```
PENDING → CONFIRMED → COMPLETED
   ↓           ↓
CANCELLED  CANCELLED
```

**payment.status:**
```
PENDING → SUCCESS → REFUNDED
   ↓
FAILED
```

**seat_instances.status:**
```
AVAILABLE → HELD → BOOKED
    ↑         ↓
    └─────────┘
   (timeout 15min)
```

**trip.status:**
```
SCHEDULED → IN_PROGRESS → COMPLETED
    ↓
CANCELLED
```

**refund.status:**
```
PENDING → APPROVED → COMPLETED
    ↓
REJECTED
```

---

## 🎯 QUERY EXAMPLES (Các truy vấn thực tế)

### 1. Search Available Trips

```sql
SELECT 
  t.*,
  r.name as route_name,
  r.from_city,
  r.to_city,
  o.name as operator_name,
  o.rating as operator_rating,
  v.vehicle_type,
  v.amenities,
  COUNT(CASE WHEN si.status = 'AVAILABLE' THEN 1 END) as available_seats
FROM trips t
JOIN routes r ON t.route_id = r.id
JOIN operators o ON t.operator_id = o.id
JOIN vehicles v ON t.vehicle_id = v.id
LEFT JOIN seat_instances si ON t.id = si.trip_id
WHERE r.from_city = 'TP.HCM'
  AND r.to_city = 'Đà Lạt'
  AND DATE(t.departure_time) = '2025-12-01'
  AND t.status = 'SCHEDULED'
  AND t.published = true
  AND t.available_seats > 0
GROUP BY t.id, r.id, o.id, v.id
ORDER BY t.departure_time ASC;
```

---

### 2. Get Seat Map for a Trip

```sql
SELECT 
  si.id,
  si.seat_number,
  si.status,
  si.price,
  s.seat_type,
  s.floor_number,
  s.row_number,
  s.column_number,
  CASE 
    WHEN si.status = 'HELD' AND si.held_until < NOW() THEN 'AVAILABLE'
    ELSE si.status 
  END as actual_status
FROM seat_instances si
JOIN seats s ON si.seat_id = s.id
WHERE si.trip_id = :trip_id
ORDER BY s.floor_number, s.row_number, s.column_number;
```

---

### 3. User Booking History

```sql
SELECT 
  b.booking_code,
  b.status,
  b.payment_status,
  b.total_price,
  b.reserved_at,
  t.trip_code,
  t.departure_time,
  t.arrival_time,
  r.from_city,
  r.to_city,
  o.name as operator_name,
  v.plate_number,
  array_agg(tk.ticket_code) as ticket_codes
FROM bookings b
JOIN trips t ON b.trip_id = t.id
JOIN routes r ON t.route_id = r.id
JOIN operators o ON t.operator_id = o.id
JOIN vehicles v ON t.vehicle_id = v.id
LEFT JOIN tickets tk ON b.id = tk.booking_id
WHERE b.user_id = :user_id
GROUP BY b.id, t.id, r.id, o.id, v.id
ORDER BY b.reserved_at DESC
LIMIT 20;
```

---

### 4. Operator Dashboard Stats

```sql
-- Total revenue this month
SELECT 
  o.id,
  o.name,
  COUNT(DISTINCT b.id) as total_bookings,
  SUM(b.total_price) as total_revenue,
  AVG(b.total_price) as avg_booking_value,
  COUNT(DISTINCT t.id) as total_trips
FROM operators o
LEFT JOIN trips t ON o.id = t.operator_id
LEFT JOIN bookings b ON t.id = b.trip_id
WHERE b.status = 'CONFIRMED'
  AND b.payment_status = 'PAID'
  AND DATE_TRUNC('month', b.confirmed_at) = DATE_TRUNC('month', CURRENT_DATE)
  AND o.id = :operator_id
GROUP BY o.id;
```

---

### 5. Find Best Rated Operators

```sql
SELECT 
  o.id,
  o.name,
  o.rating,
  o.total_reviews,
  o.total_trips,
  COUNT(DISTINCT v.id) as total_vehicles,
  AVG(r.rating_overall) as calculated_rating,
  json_agg(
    json_build_object(
      'rating', r.rating_overall,
      'comment', r.comment,
      'created_at', r.created_at
    ) ORDER BY r.created_at DESC
  ) FILTER (WHERE r.id IS NOT NULL) as recent_reviews
FROM operators o
LEFT JOIN vehicles v ON o.id = v.operator_id AND v.active = true
LEFT JOIN reviews r ON o.id = r.operator_id AND r.visible = true
WHERE o.active = true
  AND o.verification_status = 'VERIFIED'
GROUP BY o.id
HAVING COUNT(r.id) >= 10
ORDER BY o.rating DESC, o.total_reviews DESC
LIMIT 10;
```

---

### 6. Apply Promotion Code

```sql
-- Check if promotion is valid
SELECT 
  p.*,
  COUNT(bp.id) FILTER (WHERE b.user_id = :user_id) as user_usage_count
FROM promotions p
LEFT JOIN booking_promotions bp ON p.id = bp.promotion_id
LEFT JOIN bookings b ON bp.booking_id = b.id
WHERE p.code = :promo_code
  AND p.active = true
  AND NOW() BETWEEN p.valid_from AND p.valid_to
  AND (p.usage_limit IS NULL OR p.used_count < p.usage_limit)
  AND (
    p.applicable_routes IS NULL 
    OR p.applicable_routes @> :route_id::text::jsonb
  )
  AND (
    p.applicable_operators IS NULL 
    OR p.applicable_operators @> :operator_id::text::jsonb
  )
GROUP BY p.id
HAVING COUNT(bp.id) FILTER (WHERE b.user_id = :user_id) < p.per_user_limit;
```

---

### 7. Driver Schedule

```sql
SELECT 
  t.trip_code,
  t.departure_time,
  t.arrival_time,
  t.status,
  r.from_city,
  r.to_city,
  v.plate_number,
  ta.assignment_status,
  ta.accepted_at,
  COUNT(b.id) FILTER (WHERE b.status = 'CONFIRMED') as confirmed_bookings,
  SUM(b.total_seats) FILTER (WHERE b.status = 'CONFIRMED') as total_passengers
FROM trip_assignments ta
JOIN trips t ON ta.trip_id = t.id
JOIN routes r ON t.route_id = r.id
JOIN vehicles v ON t.vehicle_id = v.id
LEFT JOIN bookings b ON t.id = b.trip_id
WHERE ta.driver_id = :driver_id
  AND DATE(t.departure_time) = CURRENT_DATE
  AND ta.assignment_status IN ('ASSIGNED', 'ACCEPTED')
GROUP BY t.id, r.id, v.id, ta.id
ORDER BY t.departure_time ASC;
```

---

## 🚀 PERFORMANCE OPTIMIZATION TIPS

### 1. Use Connection Pooling
```javascript
// PostgreSQL with pg pool
const pool = new Pool({
  host: 'localhost',
  database: 'bus_booking',
  max: 20, // Max connections
  idleTimeoutMillis: 30000,
  connectionTimeoutMillis: 2000,
});
```

### 2. Implement Caching
```javascript
// Redis cache for frequently accessed data
const cacheTrips = async (routeId, date) => {
  const cacheKey = `trips:${routeId}:${date}`;
  
  // Check cache
  const cached = await redis.get(cacheKey);
  if (cached) return JSON.parse(cached);
  
  // Query DB
  const trips = await queryTrips(routeId, date);
  
  // Set cache (5 minutes)
  await redis.setex(cacheKey, 300, JSON.stringify(trips));
  
  return trips;
};
```

### 3. Batch Operations
```javascript
// Generate tickets in batch
const tickets = booking.seat_numbers.map(seatNumber => ({
  booking_id: booking.id,
  ticket_code: generateTicketCode(),
  seat_number: seatNumber,
  qr_code_data: generateQRData(booking, seatNumber),
  passenger_name: booking.passenger_name,
  passenger_phone: booking.passenger_phone
}));

await Ticket.insertMany(tickets);
```

### 4. Use Database Views
```sql
-- Materialized view for operator stats
CREATE MATERIALIZED VIEW operator_stats AS
SELECT 
  o.id as operator_id,
  COUNT(DISTINCT t.id) as total_trips,
  COUNT(DISTINCT b.id) as total_bookings,
  SUM(b.total_price) as total_revenue,
  AVG(b.total_price) as avg_booking_value
FROM operators o
LEFT JOIN trips t ON o.id = t.operator_id
LEFT JOIN bookings b ON t.id = b.trip_id
WHERE b.status = 'CONFIRMED'
GROUP BY o.id;

-- Refresh daily
REFRESH MATERIALIZED VIEW operator_stats;
```

---

## 🔒 SECURITY CONSIDERATIONS

### 1. SQL Injection Prevention
```javascript
// ❌ BAD: String concatenation
const query = `SELECT * FROM users WHERE email = '${email}'`;

// ✅ GOOD: Parameterized queries
const query = 'SELECT * FROM users WHERE email = $1';
const result = await db.query(query, [email]);
```

### 2. Password Hashing
```javascript
const bcrypt = require('bcrypt');

// Hash password
const passwordHash = await bcrypt.hash(password, 10);

// Verify password
const isValid = await bcrypt.compare(password, user.password_hash);
```

### 3. JWT Token Security
```javascript
// Generate access token (15 minutes)
const accessToken = jwt.sign(
  { userId: user.id, role: user.role },
  process.env.JWT_SECRET,
  { expiresIn: '15m' }
);

// Generate refresh token (7 days)
const refreshToken = jwt.sign(
  { userId: user.id },
  process.env.REFRESH_TOKEN_SECRET,
  { expiresIn: '7d' }
);

// Store refresh token in database
await RefreshToken.create({
  user_id: user.id,
  token: refreshToken,
  expires_at: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000)
});
```

### 4. QR Code Security
```javascript
const crypto = require('crypto');

// Encrypt ticket data
function generateSecureQRData(ticket) {
  const data = JSON.stringify({
    ticket_id: ticket.id,
    booking_code: ticket.booking_code,
    seat_number: ticket.seat_number,
    trip_id: ticket.trip_id,
    issued_at: ticket.issued_at.getTime()
  });
  
  const cipher = crypto.createCipheriv(
    'aes-256-gcm',
    Buffer.from(process.env.QR_ENCRYPTION_KEY, 'hex'),
    Buffer.from(process.env.QR_IV, 'hex')
  );
  
  let encrypted = cipher.update(data, 'utf8', 'hex');
  encrypted += cipher.final('hex');
  const authTag = cipher.getAuthTag().toString('hex');
  
  return `${encrypted}:${authTag}`;
}

// Decrypt & verify QR code
function verifyQRCode(qrData) {
  const [encrypted, authTag] = qrData.split(':');
  
  const decipher = crypto.createDecipheriv(
    'aes-256-gcm',
    Buffer.from(process.env.QR_ENCRYPTION_KEY, 'hex'),
    Buffer.from(process.env.QR_IV, 'hex')
  );
  
  decipher.setAuthTag(Buffer.from(authTag, 'hex'));
  
  let decrypted = decipher.update(encrypted, 'hex', 'utf8');
  decrypted += decipher.final('utf8');
  
  return JSON.parse(decrypted);
}
```

### 5. Rate Limiting
```javascript
const rateLimit = require('express-rate-limit');

// API rate limit
const apiLimiter = rateLimit({
  windowMs: 15 * 60 * 1000, // 15 minutes
  max: 100, // 100 requests per 15 minutes
  message: 'Too many requests from this IP'
});

app.use('/api/', apiLimiter);

// Payment endpoint - stricter limit
const paymentLimiter = rateLimit({
  windowMs: 60 * 1000, // 1 minute
  max: 5, // 5 requests per minute
  message: 'Too many payment attempts'
});

app.use('/api/payments', paymentLimiter);
```

---

## 📊 DATABASE STATISTICS & ESTIMATES

### Storage Estimates (1 năm hoạt động)

**Assumptions:**
- 100 operators
- 500 vehicles
- 1,000 trips/day
- 60% booking rate
- Avg 2 seats/booking

**Table Size Estimates:**

| Table | Rows/Year | Size Estimate |
|-------|-----------|---------------|
| users | 100,000 | ~15 MB |
| operators | 100 | <1 MB |
| vehicles | 500 | ~1 MB |
| seats | 15,000 | ~2 MB |
| routes | 200 | <1 MB |
| trips | 365,000 | ~50 MB |
| seat_instances | 14.6M | ~2 GB |
| bookings | 219,000 | ~100 MB |
| tickets | 438,000 | ~200 MB |
| payments | 219,000 | ~80 MB |
| reviews | 150,000 | ~100 MB |
| notifications | 2M | ~500 MB |
| audit_logs | 5M | ~1 GB |
| **TOTAL** | | **~4.5 GB** |

### Index Overhead
- Indexes add ~30-40% overhead
- **Total with indexes: ~6 GB**

### Growth Rate
- **Per month: ~500 MB**
- **Per year: ~6 GB**
- After 3 years: ~18 GB (manageable for modern databases)

---

## 🔄 DATA LIFECYCLE MANAGEMENT

### 1. Archive Old Data
```sql
-- Archive bookings older than 2 years
CREATE TABLE bookings_archive (LIKE bookings INCLUDING ALL);

INSERT INTO bookings_archive
SELECT * FROM bookings
WHERE reserved_at < NOW() - INTERVAL '2 years';

DELETE FROM bookings
WHERE reserved_at < NOW() - INTERVAL '2 years';

-- Same for related tables
-- tickets_archive, payments_archive, etc.
```

### 2. Partition Large Tables
```sql
-- Partition seat_instances by month
CREATE TABLE seat_instances (
  id bigserial,
  trip_id bigint NOT NULL,
  -- ... other columns
  created_at timestamp DEFAULT CURRENT_TIMESTAMP
) PARTITION BY RANGE (created_at);

-- Create partitions
CREATE TABLE seat_instances_2025_01 
  PARTITION OF seat_instances
  FOR VALUES FROM ('2025-01-01') TO ('2025-02-01');

CREATE TABLE seat_instances_2025_02 
  PARTITION OF seat_instances
  FOR VALUES FROM ('2025-02-01') TO ('2025-03-01');

-- Auto-create partitions monthly
```

### 3. Clean Up Temporary Data
```sql
-- Delete expired unheld seat_instances
DELETE FROM seat_instances
WHERE status = 'AVAILABLE'
  AND held_until < NOW() - INTERVAL '1 hour';

-- Delete old notifications (read + older than 30 days)
DELETE FROM notifications
WHERE read = true
  AND created_at < NOW() - INTERVAL '30 days';

-- Delete revoked refresh tokens
DELETE FROM refresh_tokens
WHERE revoked = true
  AND revoked_at < NOW() - INTERVAL '7 days';
```

---

## 🎯 BUSINESS LOGIC SUMMARY

### Core Workflows

#### 1. **Customer Journey**
```
Register → Login → Search Trips → Select Seats → Payment 
→ Receive Tickets → Check-in → Travel → Review
```

#### 2. **Operator Journey**
```
Register → Verification → Add Vehicles → Create Routes 
→ Schedule Trips → Assign Drivers → Monitor Bookings 
→ Manage Reviews → Revenue Reports
```

#### 3. **Driver Journey**
```
Join Operator → Verification → Receive Assignments 
→ Accept Trips → Check-in Passengers → Complete Trip 
→ Receive Ratings
```

#### 4. **Admin Journey**
```
Monitor Platform → Verify Operators → Handle Refunds 
→ Resolve Disputes → System Configuration → Analytics
```

---

## 🔍 POTENTIAL IMPROVEMENTS

### 1. Add Real-time Features
```javascript
// WebSocket for live seat availability
io.on('connection', (socket) => {
  socket.on('watch-trip', (tripId) => {
    socket.join(`trip-${tripId}`);
  });
  
  // Broadcast when seat is booked
  io.to(`trip-${tripId}`).emit('seat-update', {
    seat_number: 'A1',
    status: 'BOOKED'
  });
});
```

### 2. Add Multi-language Support
```sql
-- Table: route_translations
CREATE TABLE route_translations (
  id serial PRIMARY KEY,
  route_id int REFERENCES routes(id),
  language varchar(10) NOT NULL, -- 'vi', 'en'
  name varchar(255),
  description text
);
```

### 3. Add Dynamic Pricing
```sql
-- Table: pricing_rules
CREATE TABLE pricing_rules (
  id serial PRIMARY KEY,
  operator_id int REFERENCES operators(id),
  rule_type varchar(50), -- 'PEAK_HOUR', 'WEEKEND', 'HOLIDAY'
  multiplier decimal(5,2),
  start_time time,
  end_time time,
  active boolean DEFAULT true
);
```

### 4. Add Seat Selection Preferences
```sql
-- Table: user_preferences
CREATE TABLE user_preferences (
  id serial PRIMARY KEY,
  user_id bigint UNIQUE REFERENCES users(id),
  preferred_seat_type varchar(50),
  preferred_floor int,
  preferred_position varchar(50), -- 'WINDOW', 'AISLE'
  created_at timestamp DEFAULT CURRENT_TIMESTAMP
);
```

### 5. Add Messaging System
```sql
-- Table: messages
CREATE TABLE messages (
  id bigserial PRIMARY KEY,
  booking_id bigint REFERENCES bookings(id),
  sender_id bigint REFERENCES users(id),
  receiver_id bigint REFERENCES users(id),
  message text NOT NULL,
  read boolean DEFAULT false,
  created_at timestamp DEFAULT CURRENT_TIMESTAMP
);
```

---

## 📚 RECOMMENDED INDEXES (Complete List)

```sql
-- ========================================
-- USERS & AUTH
-- ========================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_users_role_active ON users(role, active);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id, revoked);
CREATE INDEX idx_refresh_tokens_expires ON refresh_tokens(expires_at);

-- ========================================
-- OPERATORS & VEHICLES
-- ========================================
CREATE INDEX idx_operators_slug ON operators(slug);
CREATE INDEX idx_operators_verification ON operators(verification_status);
CREATE INDEX idx_operators_active_rating ON operators(active, rating);
CREATE INDEX idx_vehicles_operator ON vehicles(operator_id, active);
CREATE INDEX idx_vehicles_plate ON vehicles(plate_number);
CREATE INDEX idx_seats_vehicle ON seats(vehicle_id);
CREATE UNIQUE INDEX idx_seats_vehicle_number ON seats(vehicle_id, seat_number);
CREATE INDEX idx_drivers_operator ON drivers(operator_id, active);
CREATE INDEX idx_drivers_license ON drivers(license_number);

-- ========================================
-- ROUTES & LOCATIONS
-- ========================================
CREATE INDEX idx_routes_cities ON routes(from_city, to_city);
CREATE INDEX idx_routes_popular ON routes(popular);
CREATE INDEX idx_pickup_route ON pickup_points(route_id);
CREATE INDEX idx_dropoff_route ON dropoff_points(route_id);

-- ========================================
-- TRIPS & SEAT INSTANCES
-- ========================================
CREATE INDEX idx_trips_code ON trips(trip_code);
CREATE INDEX idx_trips_route_date ON trips(route_id, departure_time, status);
CREATE INDEX idx_trips_operator ON trips(operator_id, status);
CREATE INDEX idx_trips_search ON trips(departure_time, status, published);
CREATE UNIQUE INDEX idx_seat_inst_trip_seat ON seat_instances(trip_id, seat_number);
CREATE INDEX idx_seat_inst_status ON seat_instances(trip_id, status);
CREATE INDEX idx_seat_inst_held ON seat_instances(held_by_user_id, held_until);
CREATE INDEX idx_seat_inst_booking ON seat_instances(booking_id);
CREATE INDEX idx_trip_assign_trip ON trip_assignments(trip_id);
CREATE INDEX idx_trip_assign_driver ON trip_assignments(driver_id, assignment_status);
CREATE UNIQUE INDEX idx_trip_assign_unique ON trip_assignments(trip_id, driver_id);

-- ========================================
-- BOOKINGS & PAYMENTS
-- ========================================
CREATE INDEX idx_bookings_code ON bookings(booking_code);
CREATE INDEX idx_bookings_user ON bookings(user_id, status);
CREATE INDEX idx_bookings_trip ON bookings(trip_id, status);
CREATE INDEX idx_bookings_status ON bookings(status, payment_status);
CREATE INDEX idx_bookings_expires ON bookings(expires_at);
CREATE UNIQUE INDEX idx_payments_booking ON payments(booking_id);
CREATE INDEX idx_payments_txn ON payments(transaction_id);
CREATE INDEX idx_payments_status ON payments(status, payment_method);
CREATE INDEX idx_tickets_code ON tickets(ticket_code);
CREATE INDEX idx_tickets_booking ON tickets(booking_id);
CREATE UNIQUE INDEX idx_tickets_booking_seat ON tickets(booking_id, seat_number);
CREATE INDEX idx_tickets_qr ON tickets(qr_code_data);

-- ========================================
-- PROMOTIONS
-- ========================================
CREATE INDEX idx_promos_code ON promotions(code);
CREATE INDEX idx_promos_valid ON promotions(valid_from, valid_to, active);
CREATE UNIQUE INDEX idx_booking_promos ON booking_promotions(booking_id, promotion_id);

-- ========================================
-- REFUNDS
-- ========================================
CREATE INDEX idx_refunds_booking ON refunds(booking_id);
CREATE INDEX idx_refunds_payment ON refunds(payment_id);
CREATE INDEX idx_refunds_status ON refunds(status, requested_at);

-- ========================================
-- REVIEWS & LOYALTY
-- ========================================
CREATE UNIQUE INDEX idx_reviews_booking ON reviews(booking_id);
CREATE INDEX idx_reviews_operator ON reviews(operator_id, visible);
CREATE INDEX idx_reviews_trip ON reviews(trip_id, rating_overall);
CREATE INDEX idx_reviews_user ON reviews(user_id);
CREATE UNIQUE INDEX idx_loyalty_user ON user_loyalty(user_id);
CREATE INDEX idx_loyalty_tier ON user_loyalty(tier_id, current_points);

-- ========================================
-- NOTIFICATIONS & SYSTEM
-- ========================================
CREATE INDEX idx_notifs_user ON notifications(user_id, read);
CREATE INDEX idx_notifs_created ON notifications(created_at);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_user ON audit_logs(user_id);
CREATE INDEX idx_audit_created ON audit_logs(created_at);
CREATE INDEX idx_settings_key ON system_settings(key);
CREATE INDEX idx_notif_templates_code ON notification_templates(code);
CREATE INDEX idx_notif_templates_type ON notification_templates(type, active);
```

---

## 🎉 KẾT LUẬN

### ✅ Điểm mạnh của thiết kế này:

1. **Scalable**: Xử lý được hàng triệu bookings
2. **Robust**: Race condition handling, transaction safety
3. **Flexible**: JSON fields cho extensibility
4. **Auditable**: Full audit trail, soft deletes
5. **Performant**: Proper indexes, denormalization hợp lý
6. **Secure**: Encryption, password hashing, JWT
7. **Maintainable**: Clear separation of concerns

### 📊 Phù hợp cho:

- **Startup**: Đủ đơn giản để bắt đầu nhanh
- **Scale-up**: Đủ robust để scale đến millions records
- **Production**: Battle-tested patterns

### 🚀 End