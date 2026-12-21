# PHÂN TÍCH NGHIỆP VỤ - HỆ THỐNG ĐẶT VÉ XE KHÁCH
**Dự án đồ án tốt nghiệp - Phiên bản tối ưu**

---

## 📋 MỤC LỤC
1. [Tổng quan hệ thống](#1-tổng-quan-hệ-thống)
2. [Database Schema (28 tables)](#2-database-schema)
3. [User Flows - Khách hàng](#3-user-flows---khách-hàng)
4. [Operator Flows - Nhà xe](#4-operator-flows---nhà-xe)
5. [Admin Flows - Quản trị](#5-admin-flows---quản-trị)
6. [Technical Implementation](#6-technical-implementation)
7. [Flutter BLoC Architecture](#7-flutter-bloc-architecture)
8. [API Endpoints](#8-api-endpoints)
9. [Testing Strategy](#9-testing-strategy)
10. [Deployment](#10-deployment)

---

## 1. TỔNG QUAN HỆ THỐNG

### 1.1. Mô tả dự án
Hệ thống đặt vé xe khách online giúp:
- **Khách hàng**: Tìm kiếm, đặt vé, thanh toán online, quản lý vé
- **Nhà xe**: Quản lý chuyến xe, xe, tài xế, doanh thu
- **Admin**: Quản trị toàn hệ thống, duyệt nhà xe, xem báo cáo

### 1.2. Công nghệ sử dụng
```
Backend:  Java Spring Boot 3.x + PostgreSQL + Redis
Mobile:   Flutter 3.x + BLoC Pattern
Payment:  VNPay (Sandbox)
Storage:  Cloudinary (images)
Deploy:   Docker + Docker Compose
```

### 1.3. Kiến trúc hệ thống
```
┌─────────────────────────────────────┐
│     Flutter Mobile App (BLoC)       │
│  - Customer  - Operator  - Driver   │
└──────────────┬──────────────────────┘
               │ REST API (JSON)
               ↓
┌─────────────────────────────────────┐
│    Spring Boot Backend (MVC)        │
│  - Controllers  - Services          │
│  - Repositories - Security          │
└──────────────┬──────────────────────┘
               │
       ┌───────┴────────┐
       ↓                ↓
┌─────────────┐  ┌─────────────┐
│ PostgreSQL  │  │    Redis    │
│  (Primary)  │  │   (Cache)   │
└─────────────┘  └─────────────┘
```

---

## 2. DATABASE SCHEMA

### 2.1. Danh sách 28 tables (tối ưu)

**Core Tables (15):**
1. users - Người dùng
2. roles - Vai trò
3. user_roles - Phân quyền
4. operators - Nhà xe
5. routes - Tuyến đường
6. vehicles - Xe
7. seats - Ghế ngồi
8. drivers - Tài xế
9. trips - Chuyến xe
10. seat_instances - Trạng thái ghế theo chuyến
11. bookings - Đơn đặt vé
12. payments - Thanh toán
13. tickets - Vé điện tử
14. reviews - Đánh giá
15. notifications - Thông báo

**Support Tables (13):**
16. operator_settings - Cài đặt nhà xe
17. pickup_points - Điểm đón
18. dropoff_points - Điểm trả
19. trip_assignments - Phân công tài xế
20. promotions - Mã giảm giá
21. booking_promotions - Áp dụng khuyến mãi
22. refunds - Hoàn tiền
23. loyalty_tiers - Hạng thành viên
24. user_loyalty - Điểm tích lũy
25. audit_logs - Nhật ký hệ thống
26. refresh_tokens - JWT refresh
27. system_settings - Cài đặt hệ thống
28. notification_templates - Mẫu thông báo

### 2.2. ERD Quan hệ chính

```
users (1) ──< (M) bookings ──> (1) trips
  │                 │              │
  │                 └──> (1) payments
  │                      └──> (M) tickets
  │
  ├──< (M) user_roles ──> (M) roles
  └──< (1) user_loyalty ──> (1) loyalty_tiers

operators (1) ──< (M) trips
    │              │
    │              └──> (1) routes
    │              └──> (1) vehicles ──> (M) seats
    │              └──> (M) seat_instances
    │
    ├──< (M) drivers
    ├──< (M) trip_assignments
    └──< (1) operator_settings

trips (1) ──< (M) seat_instances ──> (M) bookings
```

---

## 3. USER FLOWS - KHÁCH HÀNG

### 3.1. ĐĂNG KÝ / ĐĂNG NHẬP

#### Flow đăng ký
```
1. User nhập: email, password, full_name, phone
2. Validate dữ liệu (email unique, phone format)
3. Hash password với BCrypt
4. Insert vào users table
5. Tạo user_loyalty (tier = BRONZE, points = 0)
6. Generate JWT + Refresh Token
7. Return tokens + user info
```

**API Request:**
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "full_name": "Nguyễn Văn A",
  "phone": "0901234567"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "user": {
      "id": 1,
      "email": "user@example.com",
      "full_name": "Nguyễn Văn A",
      "role": "CUSTOMER"
    },
    "access_token": "eyJhbGciOiJ...",
    "refresh_token": "refresh_token_here"
  }
}
```

#### Flow đăng nhập
```
1. User nhập email + password
2. Validate credentials (BCrypt compare)
3. Generate JWT (expire: 1h) + Refresh Token (expire: 7 days)
4. Insert refresh_token vào DB
5. Update last_login timestamp
6. Return tokens
```

**Security:**
- JWT payload: `{user_id, email, role, exp}`
- Refresh token stored in DB để có thể revoke
- Rate limiting: 5 attempts/5 minutes

---

### 3.2. TÌM KIẾM CHUYẾN XE

#### Flow tìm kiếm
```
1. User input: from_city, to_city, date, passenger_count
2. Backend query:
   - Find routes matching cities
   - Join với trips (date, status = SCHEDULED)
   - Join với operators, vehicles
   - Filter: available_seats >= passenger_count
   - Order by departure_time
3. Return danh sách trips
```

**API Request:**
```http
GET /api/trips/search?from=HCM&to=DaLat&date=2025-01-20&passengers=2
```

**SQL Query:**
```sql
SELECT 
  t.id, t.trip_code, t.departure_time, t.arrival_time,
  t.base_price, t.available_seats,
  o.id as operator_id, o.name as operator_name, o.rating,
  v.vehicle_type, v.amenities,
  r.name as route_name, r.distance_km
FROM trips t
INNER JOIN routes r ON t.route_id = r.id
INNER JOIN operators o ON t.operator_id = o.id
INNER JOIN vehicles v ON t.vehicle_id = v.id
WHERE r.from_city = 'HCM'
  AND r.to_city = 'DaLat'
  AND DATE(t.departure_time) = '2025-01-20'
  AND t.available_seats >= 2
  AND t.status = 'SCHEDULED'
  AND t.published = true
ORDER BY t.departure_time ASC;
```

**Response:**
```json
{
  "success": true,
  "data": {
    "trips": [
      {
        "id": 123,
        "trip_code": "TR-001",
        "departure_time": "2025-01-20T08:00:00",
        "arrival_time": "2025-01-20T14:00:00",
        "base_price": 250000,
        "available_seats": 35,
        "operator": {
          "id": 1,
          "name": "Phương Trang",
          "rating": 4.5
        },
        "vehicle": {
          "type": "SLEEPER_BUS",
          "amenities": ["WIFI", "AC", "USB", "TV"]
        },
        "route": {
          "name": "TP.HCM - Đà Lạt",
          "distance_km": 308
        }
      }
    ]
  }
}
```

---

### 3.3. XEM SƠ ĐỒ GHẾ & CHỌN GHẾ

#### Flow xem sơ đồ ghế
```
1. User click vào 1 trip
2. Backend query seat_instances của trip:
   SELECT seat_number, status, price 
   FROM seat_instances 
   WHERE trip_id = ?
3. Return seat map với status:
   - AVAILABLE (màu xanh)
   - HELD (màu vàng - đang giữ)
   - BOOKED (màu đỏ - đã đặt)
```

**API Request:**
```http
GET /api/trips/123/seats
```

**Response:**
```json
{
  "success": true,
  "data": {
    "trip_id": 123,
    "total_seats": 40,
    "available_seats": 35,
    "seats": [
      {
        "seat_number": "A1",
        "seat_type": "VIP",
        "floor": 1,
        "status": "AVAILABLE",
        "price": 275000
      },
      {
        "seat_number": "A2",
        "seat_type": "VIP",
        "floor": 1,
        "status": "BOOKED",
        "price": 275000
      },
      {
        "seat_number": "B1",
        "seat_type": "STANDARD",
        "floor": 2,
        "status": "HELD",
        "price": 250000,
        "held_until": "2025-01-15T10:15:00"
      }
    ]
  }
}
```

---

### 3.4. HOLD GHẾ (QUAN TRỌNG!)

#### Flow hold ghế - Tránh race condition

**Backend Implementation:**
```java
@Transactional(isolation = Isolation.SERIALIZABLE)
public HoldSeatsResponse holdSeats(Long tripId, List<String> seatNumbers, Long userId) {
    
    // 1. Pessimistic Lock với FOR UPDATE
    List<SeatInstance> seats = entityManager.createQuery(
        "SELECT s FROM SeatInstance s " +
        "WHERE s.tripId = :tripId AND s.seatNumber IN :seatNumbers " +
        "FOR UPDATE", SeatInstance.class)
        .setParameter("tripId", tripId)
        .setParameter("seatNumbers", seatNumbers)
        .getResultList();
    
    // 2. Validate tất cả ghế AVAILABLE
    for (SeatInstance seat : seats) {
        if (!"AVAILABLE".equals(seat.getStatus())) {
            throw new SeatNotAvailableException(seat.getSeatNumber());
        }
    }
    
    // 3. Hold ghế (15 phút)
    LocalDateTime heldUntil = LocalDateTime.now().plusMinutes(15);
    seats.forEach(seat -> {
        seat.setStatus("HELD");
        seat.setHeldByUserId(userId);
        seat.setHeldUntil(heldUntil);
    });
    
    // 4. Update available_seats của trip
    Trip trip = tripRepository.findById(tripId).orElseThrow();
    trip.setAvailableSeats(trip.getAvailableSeats() - seats.size());
    
    return new HoldSeatsResponse(heldUntil, 900); // 15 mins = 900 seconds
}
```

**Background Job - Release expired holds:**
```java
@Scheduled(fixedRate = 60000) // Chạy mỗi 1 phút
public void releaseExpiredSeats() {
    LocalDateTime now = LocalDateTime.now();
    
    List<SeatInstance> expiredSeats = seatInstanceRepository
        .findByStatusAndHeldUntilBefore("HELD", now);
    
    if (!expiredSeats.isEmpty()) {
        expiredSeats.forEach(seat -> {
            seat.setStatus("AVAILABLE");
            seat.setHeldByUserId(null);
            seat.setHeldUntil(null);
            
            // Update trip available_seats
            Trip trip = seat.getTrip();
            trip.setAvailableSeats(trip.getAvailableSeats() + 1);
        });
        
        seatInstanceRepository.saveAll(expiredSeats);
    }
}
```

**API Request:**
```http
POST /api/bookings/hold-seats
Authorization: Bearer {token}
Content-Type: application/json

{
  "trip_id": 123,
  "seat_numbers": ["A1", "A2"]
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "held_until": "2025-01-15T10:30:00",
    "expires_in_seconds": 900,
    "seats": ["A1", "A2"]
  }
}
```

---

### 3.5. TẠO BOOKING

#### Flow tạo booking
```
1. Validate seats vẫn đang HELD bởi user
2. Validate promotion code (nếu có)
3. Calculate giá:
   - subtotal = sum(seat_prices)
   - discount = apply_promotion()
   - total = subtotal - discount
4. Create booking:
   - Generate booking_code
   - status = PENDING
   - payment_status = UNPAID
   - expires_at = now + 15 min
5. Update seat_instances.booking_id
6. Insert booking_promotions (nếu có)
7. Return booking info
```

**API Request:**
```http
POST /api/bookings/create
Authorization: Bearer {token}
Content-Type: application/json

{
  "trip_id": 123,
  "seat_numbers": ["A1", "A2"],
  "pickup_point_id": 1,
  "dropoff_point_id": 3,
  "passenger_name": "Nguyễn Văn A",
  "passenger_phone": "0901234567",
  "passenger_email": "user@example.com",
  "promotion_code": "SUMMER2025"
}
```

**Backend Logic:**
```java
@Transactional
public BookingResponse createBooking(BookingRequest request) {
    
    // 1. Validate seats
    List<SeatInstance> seats = seatInstanceRepository
        .findByTripIdAndSeatNumbers(request.getTripId(), request.getSeatNumbers());
    
    for (SeatInstance seat : seats) {
        if (!"HELD".equals(seat.getStatus()) || 
            !seat.getHeldByUserId().equals(currentUserId)) {
            throw new InvalidSeatStateException();
        }
    }
    
    // 2. Calculate price
    BigDecimal subtotal = seats.stream()
        .map(SeatInstance::getPrice)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
    
    BigDecimal discount = BigDecimal.ZERO;
    Promotion promotion = null;
    
    if (request.getPromotionCode() != null) {
        promotion = validateAndApplyPromotion(
            request.getPromotionCode(), 
            subtotal
        );
        discount = calculateDiscount(subtotal, promotion);
    }
    
    BigDecimal total = subtotal.subtract(discount);
    
    // 3. Create booking
    Booking booking = Booking.builder()
        .bookingCode(generateBookingCode())
        .userId(currentUserId)
        .tripId(request.getTripId())
        .pickupPointId(request.getPickupPointId())
        .dropoffPointId(request.getDropoffPointId())
        .seatNumbers(request.getSeatNumbers())
        .totalSeats(seats.size())
        .subtotal(subtotal)
        .discountAmount(discount)
        .totalPrice(total)
        .status("PENDING")
        .paymentStatus("UNPAID")
        .passengerName(request.getPassengerName())
        .passengerPhone(request.getPassengerPhone())
        .passengerEmail(request.getPassengerEmail())
        .expiresAt(LocalDateTime.now().plusMinutes(15))
        .build();
    
    bookingRepository.save(booking);
    
    // 4. Update seat_instances
    seats.forEach(seat -> seat.setBookingId(booking.getId()));
    
    // 5. Insert promotion usage
    if (promotion != null) {
        bookingPromotionRepository.save(new BookingPromotion(
            booking.getId(), promotion.getId(), discount
        ));
        promotion.setUsedCount(promotion.getUsedCount() + 1);
    }
    
    // 6. Log audit
    auditLogRepository.save(new AuditLog(
        booking.getId(), currentUserId, "BOOKING_CREATED", null, booking
    ));
    
    return BookingResponse.from(booking);
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "booking_id": 456,
    "booking_code": "BC-123456",
    "total_price": 450000,
    "discount": 50000,
    "subtotal": 500000,
    "status": "PENDING",
    "expires_at": "2025-01-15T10:30:00"
  }
}
```

---

### 3.6. THANH TOÁN VNPay

#### Flow thanh toán

**Step 1: Tạo payment URL**
```http
POST /api/payments/create
Authorization: Bearer {token}
Content-Type: application/json

{
  "booking_id": 456,
  "payment_method": "VNPAY"
}
```

**Backend:**
```java
@Service
public class VNPayService {
    
    public String createPaymentUrl(Booking booking) {
        
        // 1. Create payment record
        Payment payment = Payment.builder()
            .bookingId(booking.getId())
            .transactionId(generateTransactionId())
            .amount(booking.getTotalPrice())
            .status("PENDING")
            .paymentMethod("VNPAY")
            .build();
        paymentRepository.save(payment);
        
        // 2. Build VNPay parameters
        Map<String, String> vnpParams = new HashMap<>();
        vnpParams.put("vnp_Version", "2.1.0");
        vnpParams.put("vnp_Command", "pay");
        vnpParams.put("vnp_TmnCode", vnpayConfig.getTmnCode());
        vnpParams.put("vnp_Amount", String.valueOf(
            booking.getTotalPrice().longValue() * 100
        ));
        vnpParams.put("vnp_CurrCode", "VND");
        vnpParams.put("vnp_TxnRef", payment.getTransactionId());
        vnpParams.put("vnp_OrderInfo", "Thanh toan ve xe " + booking.getBookingCode());
        vnpParams.put("vnp_OrderType", "other");
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_ReturnUrl", vnpayConfig.getReturnUrl());
        vnpParams.put("vnp_IpAddr", getClientIp());
        vnpParams.put("vnp_CreateDate", 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
        );
        
        // 3. Create secure hash
        String queryString = buildQueryString(vnpParams);
        String secureHash = hmacSHA512(
            vnpayConfig.getHashSecret(), 
            queryString
        );
        vnpParams.put("vnp_SecureHash", secureHash);
        
        // 4. Build payment URL
        String paymentUrl = vnpayConfig.getPaymentUrl() + "?" + 
            buildQueryString(vnpParams);
        
        return paymentUrl;
    }
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "payment_url": "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?...",
    "transaction_id": "TXN-789",
    "expires_at": "2025-01-15T10:30:00"
  }
}
```

**Step 2: VNPay Callback**
```http
GET /api/payments/vnpay/callback?vnp_ResponseCode=00&vnp_TxnRef=TXN-789&...
```

**Backend xử lý callback:**
```java
@GetMapping("/api/payments/vnpay/callback")
@Transactional
public ResponseEntity<?> vnpayCallback(@RequestParam Map<String, String> params) {
    
    // 1. Verify signature
    String receivedHash = params.get("vnp_SecureHash");
    params.remove("vnp_SecureHash");
    params.remove("vnp_SecureHashType");
    
    String calculatedHash = hmacSHA512(
        vnpayConfig.getHashSecret(),
        buildQueryString(params)
    );
    
    if (!receivedHash.equals(calculatedHash)) {
        return ResponseEntity.badRequest().body("Invalid signature");
    }
    
    String txnId = params.get("vnp_TxnRef");
    String responseCode = params.get("vnp_ResponseCode");
    
    Payment payment = paymentRepository.findByTransactionId(txnId)
        .orElseThrow(() -> new PaymentNotFoundException(txnId));
    
    Booking booking = payment.getBooking();
    
    // 2. Process theo response code
    if ("00".equals(responseCode)) { // SUCCESS
        
        payment.setStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());
        payment.setProviderTransactionId(params.get("vnp_TransactionNo"));
        payment.setProviderResponse(new JSONObject(params));
        
        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("PAID");
        booking.setConfirmedAt(LocalDateTime.now());
        
        // Update seat_instances: HELD -> BOOKED
        List<SeatInstance> seats = seatInstanceRepository
            .findByBookingId(booking.getId());
        seats.forEach(seat -> {
            seat.setStatus("BOOKED");
            seat.setHeldUntil(null);
        });
        
        // Generate tickets
        generateTickets(booking);
        
        // Update loyalty points
        updateLoyaltyPoints(booking.getUser(), booking.getTotalPrice());
        
        // Send notification
        notificationService.sendBookingConfirmation(booking);
        
        // Log audit
        auditLogRepository.save(new AuditLog(
            booking.getId(), booking.getUserId(), 
            "PAYMENT_SUCCESS", null, payment
        ));
        
        return ResponseEntity.ok("Payment successful");
        
    } else { // FAILED
        
        payment.setStatus("FAILED");
        payment.setErrorMessage("Payment failed: " + responseCode);
        
        // Release seats
        releaseSeats(booking);
        
        booking.setStatus("CANCELLED");
        
        return ResponseEntity.ok("Payment failed");
    }
}
```

**Step 3: Generate Tickets**
```java
private void generateTickets(Booking booking) {
    List<String> seatNumbers = booking.getSeatNumbers();
    
    for (String seatNumber : seatNumbers) {
        Ticket ticket = Ticket.builder()
            .bookingId(booking.getId())
            .ticketCode(generateTicketCode())
            .seatNumber(seatNumber)
            .passengerName(booking.getPassengerName())
            .passengerPhone(booking.getPassengerPhone())
            .qrCodeData(encryptQRData(
                booking.getBookingCode(),
                booking.getTripId(),
                seatNumber
            ))
            .isUsed(false)
            .build();
        
        ticketRepository.save(ticket);
        
        // Generate QR code image (optional)
        String qrImageUrl = qrCodeService.generateAndUpload(
            ticket.getQrCodeData()
        );
        ticket.setQrCodeImageUrl(qrImageUrl);
    }
}
```

---

### 3.7. XEM VÉ & QR CODE

**API Request:**
```http
GET /api/bookings/456/tickets
Authorization: Bearer {token}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "booking": {
      "booking_code": "BC-123456",
      "status": "CONFIRMED",
      "trip": {
        "trip_code": "TR-001",
        "departure_time": "2025-01-20T08:00:00",
        "arrival_time": "2025-01-20T14:00:00",
        "route": "TP.HCM - Đà Lạt",
        "operator": "Phương Trang"
      },
      "pickup_point": {
        "name": "Bến xe Miền Đông",
        "address": "292 Đinh Bộ Lĩnh, Q.Bình Thạnh"
      },
      "dropoff_point": {
        "name": "Bến xe Đà Lạt",
        "address": "1 Tô Hiến Thành, Đà Lạt"
      }
    },
    "tickets": [
      {
        "ticket_code": "TK-001",
        "seat_number": "A1",
        "passenger_name": "Nguyễn Văn A",
        "qr_code_data": "encrypted_data_here",
        "qr_code_image_url": "https://cloudinary.com/qr_001.png",
        "is_used": false
      },
      {
        "ticket_code": "TK-002",
        "seat_number": "A2",
        "passenger_name": "Nguyễn Văn A",
        "qr_code_data": "encrypted_data_here",
        "qr_code_image_url": "https://cloudinary.com/qr_002.png",
        "is_used": false
      }
    ]
  }
}
```

---

### 3.8. HỦY VÉ & HOÀN TIỀN

**API Request:**
```http
POST /api/bookings/456/cancel
Authorization: Bearer {token}
Content-Type: application/json

{
  "reason": "CHANGE_PLAN",
  "description": "Có việc đột xuất không đi được"
}
```

**Backend Logic:**
```java
@Transactional
public RefundResponse cancelBooking(Long bookingId, CancelRequest request) {
    
    Booking booking = bookingRepository.findById(bookingId)
        .orElseThrow(() -> new BookingNotFoundException(bookingId));
    
    // 1. Validate can cancel
    if (!"CONFIRMED".equals(booking.getStatus())) {
        throw new InvalidBookingStatusException();
    }
    
    // 2. Calculate refund based on policy
    Trip trip = booking.getTrip();
    OperatorSettings settings = trip.getOperator().getSettings();
    
    long hoursBeforeDeparture = ChronoUnit.HOURS.between(
        LocalDateTime.now(), 
        trip.getDepartureTime()
    );
    
    BigDecimal refundPercentage;
    BigDecimal cancellationFee;
    
    if (hoursBeforeDeparture >= settings.getCancellationHoursBefore()) {
        refundPercentage = settings.getRefundPercentage();
    } else if (hoursBeforeDeparture >= 2) {
        refundPercentage = new BigDecimal("50");
    } else {
        refundPercentage = BigDecimal.ZERO;
    }
    
    BigDecimal refundAmount = booking.getTotalPrice()
        .multiply(refundPercentage)
        .divide(new BigDecimal("100"));
    
    cancellationFee = booking.getTotalPrice().subtract(refundAmount);
    
    // 3. Create refund record
    Refund refund = Refund.builder()
        .bookingId(booking.getId())
        .paymentId(booking.getPayment().getId())
        .requestedAmount(refundAmount)
        .approvedAmount(refundAmount)
        .cancellationFee(cancellationFee)
        .status("APPROVED")
        .reason(request.getReason())
        .description(request.getDescription())
        .requestedBy(currentUserId)
        .build();
    
    refundRepository.save(refund);
    
    // 4. Update booking status
    booking.setStatus("CANCELLED");
    booking.setCancelledAt(LocalDateTime.now());
    
    // 5. Release seats
    List<SeatInstance> seats = seatInstanceRepository
        .findByBookingId(booking.getId());
    seats.forEach(seat -> {
        seat.setStatus("AVAILABLE");
        seat.setBookingId(null);
    });
    
    // 6. Update trip available_seats
    trip.setAvailableSeats(trip.getAvailableSeats() + seats.size());
    
    // 7. Process refund via VNPay (if amount > 0)
    if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
        vnPayService.processRefund(booking.getPayment(), refundAmount);
    }
    
    // 8. Reverse loyalty points
    loyaltyService.reversePoints(booking.getUser(), booking.getTotalPrice());
    
    // 9. Send notification
    notificationService.sendCancellationConfirmation(booking, refund);
    
    return RefundResponse.from(refund);
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "refund_id": 789,
    "refund_amount": 360000,
    "cancellation_fee": 90000,
    "status": "APPROVED",
    "refund_method": "VNPAY",
    "estimated_date": "2025-01-18"
  }
}
```

---

### 3.9. ĐÁNH GIÁ SAU CHUYẾN ĐI

**API Request:**
```http
POST /api/reviews/create
Authorization: Bearer {token}
Content-Type: application/json

{
  "booking_id": 456,
  "rating_overall": 5,
  "rating_driver": 5,
  "rating_vehicle": 4,
  "rating_service": 5,
  "comment": "Chuyến đi tuyệt vời, tài xế thân thiện",
  "images": ["url1.jpg", "url2.jpg"]
}
```

**Backend Logic:**
```java
@Transactional
public ReviewResponse createReview(ReviewRequest request) {
    
    Booking booking = bookingRepository.findById(request.getBookingId())
        .orElseThrow();
    
    // Validate: booking completed & chưa review
    if (!"COMPLETED".equals(booking.getStatus())) {
        throw new InvalidBookingStatusException();
    }
    
    if (reviewRepository.existsByBookingId(booking.getId())) {
        throw new DuplicateReviewException();
    }
    
    // Create review
    Review review = Review.builder()
        .bookingId(booking.getId())
        .userId(currentUserId)
        .operatorId(booking.getTrip().getOperatorId())
        .tripId(booking.getTripId())
        .ratingOverall(request.getRatingOverall())
        .ratingDriver(request.getRatingDriver())
        .ratingVehicle(request.getRatingVehicle())
        .ratingService(request.getRatingService())
        .comment(request.getComment())
        .images(request.getImages())
        .verifiedPurchase(true)
        .visible(true)
        .build();
    
    reviewRepository.save(review);
    
    // Update operator rating
    updateOperatorRating(booking.getTrip().getOperator());
    
    // Bonus loyalty points
    loyaltyService.addBonusPoints(booking.getUser(), 10);
    
    return ReviewResponse.from(review);
}
```

---

## 4. OPERATOR FLOWS - NHÀ XE

### 4.1. ĐĂNG KÝ NHÀ XE

**API Request:**
```http
POST /api/operators/register
Content-Type: multipart/form-data

{
  "name": "Phương Trang",
  "business_license": "123456789",
  "tax_code": "0123456789",
  "address": "123 Nguyễn Văn Linh, TP.HCM",
  "phone": "1900-xxxx",
  "email": "contact@phuongtrang.vn",
  "logo": <file>,
  "documents": [<file1>, <file2>]
}
```

**Backend:**
```java
@Transactional
public OperatorResponse registerOperator(OperatorRequest request) {
    
    // 1. Upload logo
    String logoUrl = fileStorageService.upload(
        request.getLogo(), 
        "operators/logos"
    );
    
    // 2. Create operator
    Operator operator = Operator.builder()
        .name(request.getName())
        .slug(generateSlug(request.getName()))
        .businessLicense(request.getBusinessLicense())
        .taxCode(request.getTaxCode())
        .address(request.getAddress())
        .phone(request.getPhone())
        .email(request.getEmail())
        .logoUrl(logoUrl)
        .verificationStatus("PENDING")
        .active(false)
        .build();
    
    operatorRepository.save(operator);
    
    // 3. Upload documents
    for (MultipartFile doc : request.getDocuments()) {
        String docUrl = fileStorageService.upload(doc, "operators/documents");
        operatorDocumentRepository.save(new OperatorDocument(
            operator.getId(), "BUSINESS_LICENSE", docUrl
        ));
    }
    
    // 4. Create default settings
    operatorSettingsRepository.save(OperatorSettings.builder()
        .operatorId(operator.getId())
        .cancellationHoursBefore(24)
        .refundPercentage(new BigDecimal("80"))
        .bookingBufferMinutes(30)
        .commissionPercentage(new BigDecimal("10"))
        .build());
    
    // 5. Send notification to admin
    notificationService.sendOperatorRegistrationNotification(operator);
    
    return OperatorResponse.from(operator);
}
```

---

### 4.2. QUẢN LÝ XE

**API Create Vehicle:**
```http
POST /api/operator/vehicles
Authorization: Bearer {token}
Content-Type: application/json

{
  "plate_number": "51F-12345",
  "vehicle_type": "SLEEPER_BUS",
  "brand": "Hyundai Universe",
  "model": "Noble",
  "manufacture_year": 2023,
  "total_seats": 40,
  "floor_count": 2,
  "amenities": ["WIFI", "AC", "USB", "TV", "BLANKET"],
  "seat_map_config": {
    "floor_1": [
      {"seat_number": "A1", "seat_type": "VIP", "row": 1, "col": 1},
      {"seat_number": "A2", "seat_type": "VIP", "row": 1, "col": 2}
    ],
    "floor_2": [
      {"seat_number": "B1", "seat_type": "STANDARD", "row": 1, "col": 1}
    ]
  }
}
```

**Backend - Tự động tạo seats:**
```java
@Transactional
public VehicleResponse createVehicle(VehicleRequest request) {
    
    // 1. Create vehicle
    Vehicle vehicle = Vehicle.builder()
        .operatorId(currentOperatorId)
        .plateNumber(request.getPlateNumber())
        .vehicleType(request.getVehicleType())
        .brand(request.getBrand())
        .model(request.getModel())
        .manufactureYear(request.getManufactureYear())
        .totalSeats(request.getTotalSeats())
        .floorCount(request.getFloorCount())
        .amenities(request.getAmenities())
        .seatMapConfig(request.getSeatMapConfig())
        .active(true)
        .build();
    
    vehicleRepository.save(vehicle);
    
    // 2. Auto-create seats from config
    JSONObject seatMapConfig = new JSONObject(request.getSeatMapConfig());
    
    for (String floorKey : seatMapConfig.keySet()) {
        JSONArray floorSeats = seatMapConfig.getJSONArray(floorKey);
        int floorNumber = Integer.parseInt(floorKey.split("_")[1]);
        
        for (int i = 0; i < floorSeats.length(); i++) {
            JSONObject seatConfig = floorSeats.getJSONObject(i);
            
            Seat seat = Seat.builder()
                .vehicleId(vehicle.getId())
                .seatNumber(seatConfig.getString("seat_number"))
                .seatType(seatConfig.getString("seat_type"))
                .floorNumber(floorNumber)
                .rowNumber(seatConfig.getInt("row"))
                .columnNumber(seatConfig.getInt("col"))
                .priceMultiplier(getPriceMultiplier(
                    seatConfig.getString("seat_type")
                ))
                .isAvailable(true)
                .build();
            
            seatRepository.save(seat);
        }
    }
    
    return VehicleResponse.from(vehicle);
}

private BigDecimal getPriceMultiplier(String seatType) {
    return switch (seatType) {
        case "VIP" -> new BigDecimal("1.2");
        case "SLEEPER" -> new BigDecimal("1.1");
        default -> new BigDecimal("1.0");
    };
}
```

---

### 4.3. QUẢN LÝ TÀI XẾ

**API Create Driver:**
```http
POST /api/operator/drivers
Authorization: Bearer {token}
Content-Type: application/json

{
  "full_name": "Nguyễn Văn Tài",
  "phone": "0912345678",
  "license_number": "123456789",
  "license_type": "D",
  "license_expiry": "2028-12-31",
  "id_card": "079123456789",
  "date_of_birth": "1985-05-15",
  "address": "123 ABC, TP.HCM",
  "experience_years": 10
}
```

---

### 4.4. TẠO CHUYẾN XE

**API Create Trip:**
```http
POST /api/operator/trips
Authorization: Bearer {token}
Content-Type: application/json

{
  "route_id": 1,
  "vehicle_id": 5,
  "driver_id": 3,
  "departure_time": "2025-01-20T08:00:00",
  "arrival_time": "2025-01-20T14:00:00",
  "base_price": 250000
}
```

**Backend - Tự động tạo seat_instances:**
```java
@Transactional
public TripResponse createTrip(TripRequest request) {
    
    Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
        .orElseThrow();
    
    // 1. Create trip
    Trip trip = Trip.builder()
        .tripCode(generateTripCode())
        .routeId(request.getRouteId())
        .operatorId(currentOperatorId)
        .vehicleId(request.getVehicleId())
        .departureTime(request.getDepartureTime())
        .arrivalTime(request.getArrivalTime())
        .basePrice(request.getBasePrice())
        .totalSeats(vehicle.getTotalSeats())
        .availableSeats(vehicle.getTotalSeats())
        .status("SCHEDULED")
        .published(true)
        .build();
    
    tripRepository.save(trip);
    
    // 2. Auto-create seat_instances from vehicle seats
    List<Seat> seats = seatRepository.findByVehicleId(vehicle.getId());
    
    for (Seat seat : seats) {
        BigDecimal seatPrice = trip.getBasePrice()
            .multiply(seat.getPriceMultiplier());
        
        SeatInstance seatInstance = SeatInstance.builder()
            .tripId(trip.getId())
            .seatId(seat.getId())
            .seatNumber(seat.getSeatNumber())
            .status("AVAILABLE")
            .price(seatPrice)
            .build();
        
        seatInstanceRepository.save(seatInstance);
    }
    
    // 3. Assign driver
    if (request.getDriverId() != null) {
        tripAssignmentRepository.save(TripAssignment.builder()
            .tripId(trip.getId())
            .driverId(request.getDriverId())
            .assignmentStatus("ASSIGNED")
            .build());
    }
    
    return TripResponse.from(trip);
}
```

**Bulk Create (Recurring trips):**
```http
POST /api/operator/trips/bulk-create
Authorization: Bearer {token}

{
  "route_id": 1,
  "vehicle_id": 5,
  "departure_time": "08:00",
  "base_price": 250000,
  "start_date": "2025-01-20",
  "end_date": "2025-01-30",
  "days_of_week": ["MON", "WED", "FRI"]
}
```

---

### 4.5. XEM BÁO CÁO DOANH THU

**API Request:**
```http
GET /api/operator/dashboard?period=THIS_MONTH
Authorization: Bearer {token}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "overview": {
      "total_bookings": 1250,
      "total_revenue": 312500000,
      "total_trips": 150,
      "avg_occupancy_rate": 78.5,
      "cancellation_rate": 5.2
    },
    "revenue_chart": [
      {"date": "2025-01-01", "revenue": 12500000, "bookings": 50},
      {"date": "2025-01-02", "revenue": 15000000, "bookings": 60}
    ],
    "top_routes": [
      {
        "route_name": "HCM - Đà Lạt",
        "bookings": 350,
        "revenue": 87500000
      }
    ]
  }
}
```

---

## 5. ADMIN FLOWS - QUẢN TRỊ

### 5.1. DUYỆT NHÀ XE

**API List Pending Operators:**
```http
GET /api/admin/operators?verification_status=PENDING
Authorization: Bearer {admin_token}
```

**API Approve/Reject:**
```http
POST /api/admin/operators/{id}/verify
Authorization: Bearer {admin_token}

{
  "action": "APPROVE",
  "notes": "Đủ điều kiện hoạt động"
}
```

**Backend:**
```java
@Transactional
public void verifyOperator(Long operatorId, VerifyRequest request) {
    
    Operator operator = operatorRepository.findById(operatorId)
        .orElseThrow();
    
    if ("APPROVE".equals(request.getAction())) {
        operator.setVerificationStatus("VERIFIED");
        operator.setVerifiedAt(LocalDateTime.now());
        operator.setActive(true);
    } else {
        operator.setVerificationStatus("REJECTED");
    }
    
    // Send notification to operator
    notificationService.sendVerificationResult(operator, request);
}
```

---

### 5.2. QUẢN LÝ TUYẾN ĐƯỜNG

**API Create Route:**
```http
POST /api/admin/routes
Authorization: Bearer {admin_token}

{
  "name": "TP.HCM - Đà Lạt",
  "from_province": "TP. Hồ Chí Minh",
  "from_city": "HCM",
  "to_province": "Lâm Đồng",
  "to_city": "Đà Lạt",
  "distance_km": 308,
  "estimated_duration_minutes": 360,
  "popular": true
}
```

**Add Pickup/Dropoff Points:**
```http
POST /api/admin/routes/{route_id}/pickup-points

{
  "location_name": "Bến xe Miền Đông",
  "address": "292 Đinh Bộ Lĩnh, P.26, Q.Bình Thạnh",
  "latitude": 10.8142,
  "longitude": 106.7106,
  "display_order": 1
}
```

---

### 5.3. DASHBOARD TỔNG QUAN

**API Request:**
```http
GET /api/admin/dashboard?period=THIS_MONTH
Authorization: Bearer {admin_token}
```

**SQL Queries:**
```sql
-- Total users
SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER';

-- Total bookings this month
SELECT COUNT(*) FROM bookings 
WHERE DATE_TRUNC('month', created_at) = DATE_TRUNC('month', CURRENT_DATE)
  AND status IN ('CONFIRMED', 'COMPLETED');

-- Total revenue this month
SELECT SUM(total_price) FROM bookings
WHERE DATE_TRUNC('month', created_at) = DATE_TRUNC('month', CURRENT_DATE)
  AND status IN ('CONFIRMED', 'COMPLETED');

-- Top operators
SELECT 
  o.name,
  COUNT(b.id) as total_bookings,
  SUM(b.total_price) as total_revenue
FROM bookings b
JOIN trips t ON b.trip_id = t.id
JOIN operators o ON t.operator_id = o.id
WHERE b.created_at >= DATE_TRUNC('month', CURRENT_DATE)
GROUP BY o.id, o.name
ORDER BY total_revenue DESC
LIMIT 10;
```

---

## 6. TECHNICAL IMPLEMENTATION

### 6.1. SPRING BOOT PROJECT STRUCTURE

```
src/main/java/com/busbooking/
├── BusBookingApplication.java
├── config/
│   ├── SecurityConfig.java
│   ├── JwtConfig.java
│   ├── RedisConfig.java
│   └── SwaggerConfig.java
├── controller/
│   ├── AuthController.java
│   ├── TripController.java
│   ├── BookingController.java
│   ├── PaymentController.java
│   ├── OperatorController.java
│   └── AdminController.java
├── service/
│   ├── AuthService.java
│   ├── TripService.java
│   ├── BookingService.java
│   ├── PaymentService.java
│   ├── VNPayService.java
│   ├── NotificationService.java
│   └── LoyaltyService.java
├── repository/
│   ├── UserRepository.java
│   ├── TripRepository.java
│   ├── BookingRepository.java
│   ├── SeatInstanceRepository.java
│   └── ... (other repositories)
├── model/
│   ├── entity/
│   │   ├── User.java
│   │   ├── Trip.java
│   │   ├── Booking.java
│   │   └── ... (28 entities)
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   └── enums/
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── UserDetailsServiceImpl.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── SeatNotAvailableException.java
│   └── ... (custom exceptions)
└── util/
    ├── DateUtils.java
    ├── QRCodeGenerator.java
    └── SlugGenerator.java
```

---

### 6.2. JWT AUTHENTICATION

**JwtTokenProvider.java:**
```java
@Component
public class JwtTokenProvider {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpirationMs;
    
    public String generateToken(Authentication authentication) {
        UserDetailsImpl userPrincipal = 
            (UserDetailsImpl) authentication.getPrincipal();
        
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);
        
        return Jwts.builder()
            .setSubject(userPrincipal.getId().toString())
            .claim("email", userPrincipal.getEmail())
            .claim("role", userPrincipal.getRole())
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(SignatureAlgorithm.HS512, jwtSecret)
            .compact();
    }
    
    public Long getUserIdFromJWT(String token) {
        Claims claims = Jwts.parser()
            .setSigningKey(jwtSecret)
            .parseClaimsJws(token)
            .getBody();
        
        return Long.parseLong(claims.getSubject());
    }
    
    public boolean validateToken(String authToken) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(authToken);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
```

**JwtAuthenticationFilter.java:**
```java
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtTokenProvider tokenProvider;
    private final UserDetailsServiceImpl userDetailsService;
    
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            String jwt = getJwtFromRequest(request);
            
            if (jwt != null && tokenProvider.validateToken(jwt)) {
                Long userId = tokenProvider.getUserIdFromJWT(jwt);
                
                UserDetails userDetails = userDetailsService
                    .loadUserById(userId);
                
                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                    );
                
                SecurityContextHolder.getContext()
                    .setAuthentication(authentication);
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication", ex);
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && 
            bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

---

### 6.3. GLOBAL EXCEPTION HANDLER

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
        ResourceNotFoundException ex
    ) {
        ErrorResponse error = new ErrorResponse(
            "RESOURCE_NOT_FOUND",
            ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(SeatNotAvailableException.class)
    public ResponseEntity<ErrorResponse> handleSeatNotAvailable(
        SeatNotAvailableException ex
    ) {
        ErrorResponse error = new ErrorResponse(
            "SEAT_NOT_AVAILABLE",
            "Ghế đã được đặt, vui lòng chọn ghế khác"
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationErrors(
        MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage())
        );
        
        ValidationErrorResponse response = new ValidationErrorResponse(
            "VALIDATION_ERROR",
            "Invalid input data",
            errors
        );
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
        Exception ex
    ) {
        logger.error("Unexpected error occurred", ex);
        
        ErrorResponse error = new ErrorResponse(
            "INTERNAL_ERROR",
            "An unexpected error occurred"
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
```

---

## 7. FLUTTER BLOC ARCHITECTURE

### 7.1. PROJECT STRUCTURE

```
lib/
├── main.dart
├── app.dart
├── core/
│   ├── constants/
│   │   ├── api_constants.dart
│   │   ├── app_colors.dart
│   │   └── app_routes.dart
│   ├── network/
│   │   └── api_client.dart
│   └── utils/
│       └── validators.dart
├── data/
│   ├── models/
│   │   ├── user_model.dart
│   │   ├── trip_model.dart
│   │   └── booking_model.dart
│   └── repositories/
│       ├── auth_repository.dart
│       ├── trip_repository.dart
│       └── booking_repository.dart
├── presentation/
│   ├── blocs/
│   │   ├── auth/
│   │   ├── trip_search/
│   │   └── booking/
│   ├── screens/
│   │   ├── auth/
│   │   ├── home/
│   │   ├── search/
│   │   └── booking/
│   └── widgets/
│       ├── trip_card.dart
│       └── seat_map.dart
└── injection_container.dart
```

---

### 7.2. AUTH BLOC EXAMPLE

**auth_bloc.dart:**
```dart
class AuthBloc extends Bloc<AuthEvent, AuthState> {
  final AuthRepository authRepository;
  final SecureStorage secureStorage;
  
  AuthBloc({
    required this.authRepository,
    required this.secureStorage,
  }) : super(AuthInitial()) {
    on<LoginRequested>(_onLoginRequested);
    on<RegisterRequested>(_onRegisterRequested);
    on<LogoutRequested>(_onLogoutRequested);
  }
  
  Future<void> _onLoginRequested(
    LoginRequested event,
    Emitter<AuthState> emit,
  ) async {
    emit(AuthLoading());
    
    try {
      final result = await authRepository.login(
        email: event.email,
        password: event.password,
      );
      
      await secureStorage.saveToken(result.accessToken);
      await secureStorage.saveRefreshToken(result.refreshToken);
      
      emit(Authenticated(user: result.user, token: result.accessToken));
      
    } catch (e) {
      emit(AuthError(message: e.toString()));
    }
  }
}
```

---

### 7.3. BOOKING FLOW TRONG FLUTTER

**seat_selection_screen.dart:**
```dart
class SeatSelectionScreen extends StatelessWidget {
  final Trip trip;
  
  @override
  Widget build(BuildContext context) {
    return BlocProvider(
      create: (context) => sl<BookingBloc>()
        ..add(LoadSeatsRequested(tripId: trip.id)),
      child: Scaffold(
        appBar: AppBar(title: Text('Chọn ghế')),
        body: BlocConsumer<BookingBloc, BookingState>(
          listener: (context, state) {
            if (state is SeatsHeld) {
              // Navigate to booking info screen
              Navigator.push(context, ...);
            } else if (state is BookingError) {
              ScaffoldMessenger.of(context).showSnackBar(
                SnackBar(content: Text(state.message)),
              );
            }
          },
          builder: (context, state) {
            if (state is SeatsLoading) {
              return Center(child: CircularProgressIndicator());
            }
            
            if (state is SeatsLoaded) {
              return Column(
                children: [
                  Expanded(
                    child: SeatMapWidget(
                      seats: state.seats,
                      onSeatSelected: (seat) {
                        context.read<BookingBloc>().add(
                          SeatSelected(seat: seat)
                        );
                      },
                    ),
                  ),
                  _buildBottomBar(context, state),
                ],
              );
            }
            
            return Container();
          },
        ),
      ),
    );
  }
  
  Widget _buildBottomBar(BuildContext context, SeatsLoaded state) {
    return Container(
      padding: EdgeInsets.all(16),
      child: Row(
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text('Đã chọn: ${state.selectedSeats.length} ghế'),
                Text(
                  NumberFormat.currency(locale: 'vi', symbol: 'đ')
                    .format(state.totalPrice),
                  style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
                ),
              ],
            ),
          ),
          ElevatedButton(
            onPressed: state.selectedSeats.isEmpty ? null : () {
              context.read<BookingBloc>().add(
                HoldSeatsRequested(
                  tripId: trip.id,
                  seatNumbers: state.selectedSeats
                    .map((s) => s.seatNumber)
                    .toList(),
                )
              );
            },
            child: Text('Tiếp tục'),
          ),
        ],
      ),
    );
  }
}
```

---

## 8. API ENDPOINTS

### 8.1. AUTHENTICATION
```
POST   /api/auth/register          - Đăng ký
POST   /api/auth/login             - Đăng nhập
POST   /api/auth/refresh-token     - Refresh JWT
POST   /api/auth/logout            - Đăng xuất
GET    /api/auth/me                - Thông tin user hiện tại
```

### 8.2. TRIPS & SEARCH
```
GET    /api/trips/search           - Tìm kiếm chuyến
GET    /api/trips/{id}             - Chi tiết chuyến
GET    /api/trips/{id}/seats       - Sơ đồ ghế
GET    /api/routes                 - Danh sách tuyến đường
GET    /api/routes/{id}/pickup-points
GET    /api/routes/{id}/dropoff-points
```

### 8.3. BOOKINGS
```
POST   /api/bookings/hold-seats    - Giữ ghế
POST   /api/bookings/create        - Tạo booking
GET    /api/bookings/my-bookings   - Danh sách vé của tôi
GET    /api/bookings/{id}          - Chi tiết booking
GET    /api/bookings/{id}/tickets  - Vé điện tử + QR
POST   /api/bookings/{id}/cancel   - Hủy vé
```

### 8.4. PAYMENTS
```
POST   /api/payments/create        - Tạo payment URL
GET    /api/payments/vnpay/callback - VNPay callback
GET    /api/payments/{id}          - Trạng thái thanh toán
```

### 8.5. REVIEWS
```
POST   /api/reviews/create         - Tạo đánh giá
GET    /api/reviews/operator/{id}  - Đánh giá của nhà xe
PUT    /api/reviews/{id}           - Sửa đánh giá
DELETE /api/reviews/{id}           - Xóa đánh giá
```

### 8.6. OPERATOR PORTAL
```
POST   /api/operators/register     - Đăng ký nhà xe
GET    /api/operator/dashboard     - Dashboard
POST   /api/operator/vehicles      - Tạo xe
POST   /api/operator/drivers       - Tạo tài xế
POST   /api/operator/trips         - Tạo chuyến
POST   /api/operator/trips/bulk-create - Tạo hàng loạt
GET    /api/operator/bookings      - Danh sách booking
GET    /api/operator/reports       - Báo cáo
```

### 8.7. ADMIN PORTAL
```
GET    /api/admin/dashboard        - Dashboard tổng quan
GET    /api/admin/operators        - Danh sách nhà xe
POST   /api/admin/operators/{id}/verify - Duyệt nhà xe
POST   /api/admin/routes           - Tạo tuyến đường
POST   /api/admin/promotions       - Tạo khuyến mãi
GET    /api/admin/reports          - Báo cáo hệ thống
```

---

## 9. TESTING STRATEGY

### 9.1. UNIT TESTS (JUnit + Mockito)

**BookingServiceTest.java:**
```java
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    
    @Mock
    private BookingRepository bookingRepository;
    
    @Mock
    private SeatInstanceRepository seatInstanceRepository;
    
    @InjectMocks
    private BookingService bookingService;
    
    @Test
    void shouldCreateBookingSuccessfully() {
        // Given
        BookingRequest request = BookingRequest.builder()
            .tripId(1L)
            .seatNumbers(List.of("A1", "A2"))
            .passengerName("Test User")
            .build();
        
        List<SeatInstance> mockSeats = createMockAvailableSeats();
        when(seatInstanceRepository.findByTripIdAndSeatNumbers(any(), any()))
            .thenReturn(mockSeats);
        
        // When
        BookingResponse result = bookingService.createBooking(request);
        
        // Then
        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        assertEquals(2, result.getTotalSeats());
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }
    
    @Test
    void shouldThrowExceptionWhenSeatNotAvailable() {
        // Given
        BookingRequest request = createMockRequest();
        List<SeatInstance> bookedSeats = createMockBookedSeats();
        when(seatInstanceRepository.findByTripIdAndSeatNumbers(any(), any()))
            .thenReturn(bookedSeats);
        
        // When & Then
        assertThrows(SeatNotAvailableException.class, () -> {
            bookingService.createBooking(request);
        });
    }
}
```

---

### 9.2. INTEGRATION TESTS

**BookingIntegrationTest.java:**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
class BookingIntegrationTest {
    
    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    
    private static String authToken;
    private static Long bookingId;
    
    @Test
    @Order(1)
    void shouldLoginAndGetToken() throws Exception {
        LoginRequest request = new LoginRequest(
            "test@example.com",
            "password123"
        );
        
        MvcResult result = mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.access_token").exists())
            .andReturn();
        
        LoginResponse response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            LoginResponse.class
        );
        
        authToken = response.getData().getAccessToken();
    }
    
    @Test
    @Order(2)
    void shouldSearchTrips() throws Exception {
        mockMvc.perform(get("/api/trips/search")
            .param("from", "HCM")
            .param("to", "DaLat")
            .param("date", "2025-01-20")
            .param("passengers", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.trips").isArray())
            .andExpect(jsonPath("$.data.trips[0].trip_code").exists());
    }
    
    @Test
    @Order(3)
    void shouldCompleteBookingFlow() throws Exception {
        // 1. Hold seats
        mockMvc.perform(post("/api/bookings/hold-seats")
            .header("Authorization", "Bearer " + authToken)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"trip_id\":1,\"seat_numbers\":[\"A1\"]}"))
            .andExpect(status().isOk());
        
        // 2. Create booking
        BookingRequest bookingRequest = BookingRequest.builder()
            .tripId(1L)
            .seatNumbers(List.of("A1"))
            .passengerName("Test User")
            .passengerPhone("0901234567")
            .build();
        
        MvcResult bookingResult = mockMvc.perform(post("/api/bookings/create")
            .header("Authorization", "Bearer " + authToken)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(bookingRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.booking_code").exists())
            .andReturn();
        
        BookingResponse bookingResponse = objectMapper.readValue(
            bookingResult.getResponse().getContentAsString(),
            BookingResponse.class
        );
        
        bookingId = bookingResponse.getData().getBookingId();
        
        // 3. Get my bookings
        mockMvc.perform(get("/api/bookings/my-bookings")
            .header("Authorization", "Bearer " + authToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray());
    }
}
```

---

### 9.3. FLUTTER WIDGET TESTS

**login_screen_test.dart:**
```dart
void main() {
  group('LoginScreen Widget Tests', () {
    late AuthBloc authBloc;
    
    setUp(() {
      authBloc = MockAuthBloc();
    });
    
    testWidgets('should display login form', (WidgetTester tester) async {
      when(() => authBloc.state).thenReturn(AuthInitial());
      
      await tester.pumpWidget(
        MaterialApp(
          home: BlocProvider<AuthBloc>.value(
            value: authBloc,
            child: LoginScreen(),
          ),
        ),
      );
      
      expect(find.byType(TextFormField), findsNWidgets(2));
      expect(find.text('Email'), findsOneWidget);
      expect(find.text('Mật khẩu'), findsOneWidget);
      expect(find.byType(ElevatedButton), findsOneWidget);
    });
    
    testWidgets('should show error when login fails', 
        (WidgetTester tester) async {
      
      whenListen(
        authBloc,
        Stream.fromIterable([
          AuthLoading(),
          AuthError(message: 'Email hoặc mật khẩu không đúng'),
        ]),
        initialState: AuthInitial(),
      );
      
      await tester.pumpWidget(
        MaterialApp(
          home: BlocProvider<AuthBloc>.value(
            value: authBloc,
            child: LoginScreen(),
          ),
        ),
      );
      
      await tester.pump();
      expect(find.byType(CircularProgressIndicator), findsOneWidget);
      
      await tester.pump();
      expect(find.text('Email hoặc mật khẩu không đúng'), findsOneWidget);
    });
  });
}
```

---

### 9.4. FLUTTER BLOC TESTS

**auth_bloc_test.dart:**
```dart
void main() {
  group('AuthBloc Tests', () {
    late AuthRepository mockAuthRepository;
    late SecureStorage mockSecureStorage;
    late AuthBloc authBloc;
    
    setUp(() {
      mockAuthRepository = MockAuthRepository();
      mockSecureStorage = MockSecureStorage();
      authBloc = AuthBloc(
        authRepository: mockAuthRepository,
        secureStorage: mockSecureStorage,
      );
    });
    
    tearDown(() {
      authBloc.close();
    });
    
    test('initial state should be AuthInitial', () {
      expect(authBloc.state, equals(AuthInitial()));
    });
    
    blocTest<AuthBloc, AuthState>(
      'emits [AuthLoading, Authenticated] when login succeeds',
      build: () {
        when(() => mockAuthRepository.login(
          email: any(named: 'email'),
          password: any(named: 'password'),
        )).thenAnswer((_) async => LoginResult(
          user: User(id: 1, email: 'test@example.com', fullName: 'Test'),
          accessToken: 'jwt_token',
          refreshToken: 'refresh_token',
        ));
        
        when(() => mockSecureStorage.saveToken(any()))
            .thenAnswer((_) async => {});
        when(() => mockSecureStorage.saveRefreshToken(any()))
            .thenAnswer((_) async => {});
        
        return authBloc;
      },
      act: (bloc) => bloc.add(
        LoginRequested(
          email: 'test@example.com',
          password: 'password123',
        )
      ),
      expect: () => [
        AuthLoading(),
        isA<Authenticated>(),
      ],
      verify: (_) {
        verify(() => mockAuthRepository.login(
          email: 'test@example.com',
          password: 'password123',
        )).called(1);
        verify(() => mockSecureStorage.saveToken(any())).called(1);
      },
    );
  });
}
```

---

## 10. DEPLOYMENT

### 10.1. DOCKER SETUP

**Dockerfile:**
```dockerfile
FROM eclipse-temurin:17-jdk-alpine as build
WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN ./mvnw dependency:go-offline

COPY src src
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s \
  CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

**docker-compose.yml:**
```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: bus-booking-db
    environment:
      POSTGRES_DB: bus_booking
      POSTGRES_USER: admin
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - bus-booking-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U admin -d bus_booking"]
      interval: 10s
      timeout: 5s
      retries: 5
  
  redis:
    image: redis:7-alpine
    container_name: bus-booking-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - bus-booking-network
    command: redis-server --appendonly yes
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5
  
  backend:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: bus-booking-backend
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: production
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/bus_booking
      SPRING_DATASOURCE_USERNAME: admin
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PORT: 6379
      JWT_SECRET: ${JWT_SECRET}
      VNPAY_TMN_CODE: ${VNPAY_TMN_CODE}
      VNPAY_HASH_SECRET: ${VNPAY_HASH_SECRET}
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - bus-booking-network
    restart: unless-stopped

volumes:
  postgres_data:
  redis_data:

networks:
  bus-booking-network:
    driver: bridge
```

---

### 10.2. APPLICATION.PROPERTIES

**application.yml:**
```yaml
spring:
  application:
    name: bus-booking-api
  
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/bus_booking}
    username: ${SPRING_DATASOURCE_USERNAME:admin}
    password: ${SPRING_DATASOURCE_PASSWORD:admin}
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.PostgreSQLDialect
  
  redis:
    host: ${SPRING_REDIS_HOST:localhost}
    port: ${SPRING_REDIS_PORT:6379}
    timeout: 2000ms
  
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

jwt:
  secret: ${JWT_SECRET:your-secret-key-min-256-bits}
  expiration: 3600000 # 1 hour

vnpay:
  tmn-code: ${VNPAY_TMN_CODE:your-tmn-code}
  hash-secret: ${VNPAY_HASH_SECRET:your-hash-secret}
  payment-url: https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
  return-url: ${VNPAY_RETURN_URL:http://localhost:8080/api/payments/vnpay/callback}

cloudinary:
  cloud-name: ${CLOUDINARY_CLOUD_NAME:your-cloud-name}
  api-key: ${CLOUDINARY_API_KEY:your-api-key}
  api-secret: ${CLOUDINARY_API_SECRET:your-api-secret}

logging:
  level:
    root: INFO
    com.busbooking: DEBUG

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
```

---

### 10.3. DATABASE MIGRATIONS

**V1__create_tables.sql:**
```sql
-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    role VARCHAR(50) DEFAULT 'CUSTOMER',
    email_verified BOOLEAN DEFAULT FALSE,
    phone_verified BOOLEAN DEFAULT FALSE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- Roles table
CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- User roles (many-to-many)
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id INTEGER NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_id)
);

-- Operators table
CREATE TABLE operators (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    business_license VARCHAR(100) UNIQUE,
    tax_code VARCHAR(50),
    address TEXT,
    phone VARCHAR(20),
    email VARCHAR(255),
    logo_url VARCHAR(500),
    rating DECIMAL(3,2) DEFAULT 0,
    total_reviews INTEGER DEFAULT 0,
    verification_status VARCHAR(50) DEFAULT 'PENDING',
    verified_at TIMESTAMP,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Routes table
CREATE TABLE routes (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    from_province VARCHAR(100) NOT NULL,
    from_city VARCHAR(100) NOT NULL,
    to_province VARCHAR(100) NOT NULL,
    to_city VARCHAR(100) NOT NULL,
    distance_km DECIMAL(8,2),
    estimated_duration_minutes INTEGER,
    popular BOOLEAN DEFAULT FALSE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Vehicles table
CREATE TABLE vehicles (
    id SERIAL PRIMARY KEY,
    operator_id INTEGER NOT NULL REFERENCES operators(id),
    plate_number VARCHAR(20) UNIQUE NOT NULL,
    vehicle_type VARCHAR(50) NOT NULL,
    brand VARCHAR(100),
    model VARCHAR(100),
    manufacture_year INTEGER,
    total_seats INTEGER NOT NULL,
    floor_count INTEGER DEFAULT 1,
    amenities JSONB,
    seat_map_config JSONB,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Seats table
CREATE TABLE seats (
    id SERIAL PRIMARY KEY,
    vehicle_id INTEGER NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    seat_number VARCHAR(10) NOT NULL,
    seat_type VARCHAR(50) NOT NULL,
    floor_number INTEGER DEFAULT 1,
    row_number INTEGER,
    column_number INTEGER,
    price_multiplier DECIMAL(5,2) DEFAULT 1.0,
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(vehicle_id, seat_number)
);

-- Drivers table
CREATE TABLE drivers (
    id SERIAL PRIMARY KEY,
    operator_id INTEGER NOT NULL REFERENCES operators(id),
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    license_number VARCHAR(50) UNIQUE NOT NULL,
    license_type VARCHAR(50),
    date_of_birth DATE,
    rating DECIMAL(3,2) DEFAULT 0,
    verified BOOLEAN DEFAULT FALSE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Trips table
CREATE TABLE trips (
    id BIGSERIAL PRIMARY KEY,
    trip_code VARCHAR(50) UNIQUE,
    route_id INTEGER NOT NULL REFERENCES routes(id),
    operator_id INTEGER NOT NULL REFERENCES operators(id),
    vehicle_id INTEGER NOT NULL REFERENCES vehicles(id),
    departure_time TIMESTAMP NOT NULL,
    arrival_time TIMESTAMP NOT NULL,
    base_price DECIMAL(15,2) NOT NULL,
    total_seats INTEGER NOT NULL,
    available_seats INTEGER NOT NULL,
    status VARCHAR(50) DEFAULT 'SCHEDULED',
    published BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Seat instances table
CREATE TABLE seat_instances (
    id BIGSERIAL PRIMARY KEY,
    trip_id BIGINT NOT NULL REFERENCES trips(id) ON DELETE CASCADE,
    seat_id INTEGER NOT NULL REFERENCES seats(id),
    seat_number VARCHAR(10) NOT NULL,
    status VARCHAR(50) DEFAULT 'AVAILABLE',
    held_by_user_id BIGINT REFERENCES users(id),
    held_until TIMESTAMP,
    booking_id BIGINT,
    price DECIMAL(15,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(trip_id, seat_number)
);

-- Bookings table
CREATE TABLE bookings (
    id BIGSERIAL PRIMARY KEY,
    booking_code VARCHAR(20) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL REFERENCES users(id),
    trip_id BIGINT NOT NULL REFERENCES trips(id),
    pickup_point_id INTEGER,
    dropoff_point_id INTEGER,
    seat_numbers JSONB NOT NULL,
    total_seats INTEGER NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    discount_amount DECIMAL(15,2) DEFAULT 0,
    total_price DECIMAL(15,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    payment_status VARCHAR(50) DEFAULT 'UNPAID',
    passenger_name VARCHAR(255) NOT NULL,
    passenger_phone VARCHAR(20) NOT NULL,
    passenger_email VARCHAR(255),
    reserved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    confirmed_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    expires_at TIMESTAMP
);

-- Payments table
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT UNIQUE NOT NULL REFERENCES bookings(id),
    transaction_id VARCHAR(100) UNIQUE NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    payment_method VARCHAR(50),
    provider_transaction_id VARCHAR(255),
    provider_response JSONB,
    paid_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tickets table
CREATE TABLE tickets (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id),
    ticket_code VARCHAR(50) UNIQUE NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    qr_code_data TEXT NOT NULL,
    qr_code_image_url VARCHAR(500),
    passenger_name VARCHAR(255) NOT NULL,
    passenger_phone VARCHAR(20),
    is_used BOOLEAN DEFAULT FALSE,
    issued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    used_at TIMESTAMP,
    UNIQUE(booking_id, seat_number)
);

-- Create indexes
CREATE INDEX idx_trips_search ON trips(route_id, departure_time, status, published);
CREATE INDEX idx_seat_instances_trip_status ON seat_instances(trip_id, status);
CREATE INDEX idx_bookings_user_status ON bookings(user_id, status);
CREATE INDEX idx_bookings_trip ON bookings(trip_id);
```

---

### 10.4. SEED DATA

**V2__seed_data.sql:**
```sql
-- Insert roles
INSERT INTO roles (name, description) VALUES
('ROLE_CUSTOMER', 'Customer role'),
('ROLE_OPERATOR_ADMIN', 'Operator admin role'),
('ROLE_DRIVER', 'Driver role'),
('ROLE_ADMIN', 'System admin role');

-- Insert system settings
INSERT INTO system_settings (key, value, description) VALUES
('booking_expiry_minutes', '15', 'Thời gian hết hạn booking'),
('seat_hold_minutes', '15', 'Thời gian giữ ghế'),
('max_seats_per_booking', '10', 'Số ghế tối đa'),
('default_commission_percentage', '10', 'Hoa hồng mặc định');

-- Insert loyalty tiers
INSERT INTO loyalty_tiers (name, min_points, max_points, discount_percentage) VALUES
('BRONZE', 0, 99, 2.00),
('SILVER', 100, 499, 5.00),
('GOLD', 500, 999, 10.00),
('PLATINUM', 1000, NULL, 15.00);

-- Insert sample routes
INSERT INTO routes (name, from_province, from_city, to_province, to_city, distance_km, estimated_duration_minutes, popular) VALUES
('TP.HCM - Đà Lạt', 'TP. Hồ Chí Minh', 'HCM', 'Lâm Đồng', 'Đà Lạt', 308, 360, true),
('TP.HCM - Nha Trang', 'TP. Hồ Chí Minh', 'HCM', 'Khánh Hòa', 'Nha Trang', 448, 480, true),
('Hà Nội - Hải Phòng', 'Hà Nội', 'Hà Nội', 'Hải Phòng', 'Hải Phòng', 120, 120, true);

-- Insert pickup/dropoff points
INSERT INTO pickup_points (route_id, location_name, address, latitude, longitude, display_order) VALUES
(1, 'Bến xe Miền Đông', '292 Đinh Bộ Lĩnh, Q.Bình Thạnh', 10.8142, 106.7106, 1),
(1, 'Bến xe An Sương', '28 Quốc lộ 22, Q.12', 10.8531, 106.6189, 2);

INSERT INTO dropoff_points (route_id, location_name, address, latitude, longitude, display_order) VALUES
(1, 'Bến xe Đà Lạt', '1 Tô Hiến Thành, Đà Lạt', 11.9344, 108.4419, 1);
```

---

## 11. TỔNG KẾT & ROADMAP

### 11.1. SCOPE ĐỒ ÁN (8-12 TUẦN)

**Phase 1 (Tuần 1-2): Setup & Core**
- ✅ Setup project (Spring Boot + Flutter)
- ✅ Database design & migrations
- ✅ Authentication (JWT)
- ✅ Basic CRUD operations

**Phase 2 (Tuần 3-4): Customer Features**
- ✅ Tìm kiếm chuyến xe
- ✅ Xem sơ đồ ghế & chọn ghế
- ✅ Hold ghế với pessimistic locking
- ✅ Tạo booking

**Phase 3 (Tuần 5-6): Payment & Tickets**
- ✅ VNPay integration (sandbox)
- ✅ Generate QR code tickets
- ✅ Xem vé của tôi
- ✅ Email notification

**Phase 4 (Tuần 7-8): Operator Portal**
- ✅ CRUD xe, tài xế, chuyến
- ✅ View bookings
- ✅ Dashboard đơn giản

**Phase 5 (Tuần 9-10): Admin & Features**
- ✅ Admin dashboard
- ✅ Duyệt nhà xe
- ✅ Hủy vé & hoàn tiền
- ✅ Review system

**Phase 6 (Tuần 11-12): Polish & Testing**
- ✅ Unit tests (critical flows)
- ✅ Integration tests
- ✅ Flutter widget tests
- ✅ UI/UX improvements
- ✅ Documentation
- ✅ Demo preparation

---

### 11.2. DEMO SCENARIOS

**Scenario 1: Customer Journey**
1. Đăng ký/Đăng nhập
2. Tìm chuyến HCM → Đà Lạt, ngày 20/01/2025
3. Chọn chuyến 8:00 AM
4. Xem sơ đồ ghế & chọn 2 ghế A1, A2
5. Nhập thông tin hành khách + áp dụng mã giảm giá
6. Thanh toán VNPay (demo payment success)
7. Nhận email xác nhận + QR code tickets
8. Xem vé trong app

**Scenario 2: Operator Management**
1. Login as operator
2. Thêm xe mới (40 ghế, 2 tầng)
3. Thêm tài xế
4. Tạo chuyến mới cho tuần sau
5. Xem danh sách booking hôm nay
6. Xem báo cáo doanh thu tháng này

**Scenario 3: Admin Operations**
1. Login as admin
2. Xem dashboard tổng quan
3. Duyệt nhà xe mới đăng ký
4. Tạo tuyến đường mới
5. Tạo mã khuyến mãi
6. Xem báo cáo hệ thống

---

### END
# app-dat-ve-xe
