package dto;

import domain.model.Booking;
import domain.valueobjects.Money;

import java.util.Objects;

public class BookingResult {
    private final boolean success;
    private final String message;
    private final Booking booking;
    private final Money change;

    private BookingResult(boolean success, String message, Booking booking, Money change) {
        this.success = success;
        this.message = Objects.requireNonNull(message);
        this.booking = booking;
        this.change = change;
    }

    public static BookingResult success(Booking booking, Money change) {
        return new BookingResult(true, "Booking confirmed successfully", booking, change);
    }

    public static BookingResult failed(String message) {
        return new BookingResult(false, message, null, null);
    }

    // Getters
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Booking getBooking() { return booking; }
    public Money getChange() { return change; }
}