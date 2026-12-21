package doan.cuoiky.webmvc.dtos.reponse.operator.booking;

public class OperatorBookingListResponseDTO {
    private Long id;
    private String bookingCode;

    // Passenger info
    private String passengerName;
    private String passengerPhone;
    private String passengerEmail;

    // Trip info
    private Long tripId;
    private String routeName;
    private String departureTime;
    private String arrivalTime;

    // Booking details
    private Integer totalSeats;
    private String seatNumbers; // "A1, A2, A3"
    private Long totalPrice;

    // Status
    private String status;
    private String paymentStatus;

    // Pickup/Dropoff points
    private String pickupPointName;
    private String dropoffPointName;

    // Timestamps
    private String reservedAt;
    private String confirmedAt;

    public OperatorBookingListResponseDTO() {
    }

    public OperatorBookingListResponseDTO(Long id, String bookingCode, String passengerName, String passengerPhone, String passengerEmail, Long tripId, String routeName, String departureTime, String arrivalTime, Integer totalSeats, String seatNumbers, Long totalPrice, String status, String paymentStatus, String pickupPointName, String dropoffPointName, String reservedAt, String confirmedAt) {
        this.id = id;
        this.bookingCode = bookingCode;
        this.passengerName = passengerName;
        this.passengerPhone = passengerPhone;
        this.passengerEmail = passengerEmail;
        this.tripId = tripId;
        this.routeName = routeName;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.totalSeats = totalSeats;
        this.seatNumbers = seatNumbers;
        this.totalPrice = totalPrice;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.pickupPointName = pickupPointName;
        this.dropoffPointName = dropoffPointName;
        this.reservedAt = reservedAt;
        this.confirmedAt = confirmedAt;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPassengerPhone() {
        return passengerPhone;
    }

    public void setPassengerPhone(String passengerPhone) {
        this.passengerPhone = passengerPhone;
    }

    public String getPassengerEmail() {
        return passengerEmail;
    }

    public void setPassengerEmail(String passengerEmail) {
        this.passengerEmail = passengerEmail;
    }

    public Long getTripId() {
        return tripId;
    }

    public void setTripId(Long tripId) {
        this.tripId = tripId;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public String getSeatNumbers() {
        return seatNumbers;
    }

    public void setSeatNumbers(String seatNumbers) {
        this.seatNumbers = seatNumbers;
    }

    public Long getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Long totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPickupPointName() {
        return pickupPointName;
    }

    public void setPickupPointName(String pickupPointName) {
        this.pickupPointName = pickupPointName;
    }

    public String getDropoffPointName() {
        return dropoffPointName;
    }

    public void setDropoffPointName(String dropoffPointName) {
        this.dropoffPointName = dropoffPointName;
    }

    public String getReservedAt() {
        return reservedAt;
    }

    public void setReservedAt(String reservedAt) {
        this.reservedAt = reservedAt;
    }

    public String getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(String confirmedAt) {
        this.confirmedAt = confirmedAt;
    }
}
