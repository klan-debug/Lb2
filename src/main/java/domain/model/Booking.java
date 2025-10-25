package domain.model;

import domain.enums.BookingStatus;
import domain.valueobjects.Money;

import java.time.LocalDateTime;
import java.util.Objects;

public class Booking {
    private Long id;
    private Exhibition exhibition;
    private String visitorName;
    private String visitorEmail;
    private int placeNumber;
    private LocalDateTime bookingTime;
    private BookingStatus status;
    private Money paidAmount;

    public Booking(Long id, Exhibition exhibition, String visitorName,
                   String visitorEmail, int placeNumber, Money paidAmount) {
        this.id = id;
        this.exhibition = Objects.requireNonNull(exhibition);
        this.visitorName = Objects.requireNonNull(visitorName);
        this.visitorEmail = visitorEmail;
        this.placeNumber = validatePlaceNumber(placeNumber);
        this.bookingTime = LocalDateTime.now();
        this.status = BookingStatus.PENDING;
        this.paidAmount = Objects.requireNonNull(paidAmount);
    }

    private int validatePlaceNumber(int placeNumber) {
        if (placeNumber < 1 || placeNumber > exhibition.getCapacity()) {
            throw new IllegalArgumentException("Invalid place number");
        }
        return placeNumber;
    }

    // Бізнес-методи
    public void confirm() {
        if (status != BookingStatus.PENDING) {
            throw new IllegalStateException("Only pending bookings can be confirmed");
        }
        exhibition.bookPlace();
        status = BookingStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == BookingStatus.CONFIRMED) {
            exhibition.cancelBooking();
        }
        status = BookingStatus.CANCELLED;
    }

    public Money calculateChange(Money paymentAmount) {
        Money exhibitionPrice = exhibition.calculatePrice();
        if (paymentAmount.isGreaterThan(exhibitionPrice)) {
            return paymentAmount.subtract(exhibitionPrice);
        }
        return new Money(0, paymentAmount.getCurrency());
    }

    public boolean isPaymentSufficient() {
        Money exhibitionPrice = exhibition.calculatePrice();
        return paidAmount.isGreaterThan(exhibitionPrice) || paidAmount.equals(exhibitionPrice);
    }

    // Getters
    public Long getId() { return id; }
    public Exhibition getExhibition() { return exhibition; }
    public String getVisitorName() { return visitorName; }
    public String getVisitorEmail() { return visitorEmail; }
    public int getPlaceNumber() { return placeNumber; }
    public LocalDateTime getBookingTime() { return bookingTime; }
    public BookingStatus getStatus() { return status; }
    public Money getPaidAmount() { return paidAmount; }
}