package dto;

import domain.valueobjects.Money;

import java.util.Objects;

public class BookingRequest {
    private Long exhibitionId;
    private String visitorName;
    private String visitorEmail;
    private int placeNumber;
    private Money paymentAmount;

    public BookingRequest(Long exhibitionId, String visitorName,
                          String visitorEmail, int placeNumber, Money paymentAmount) {
        this.exhibitionId = Objects.requireNonNull(exhibitionId);
        this.visitorName = Objects.requireNonNull(visitorName);
        this.visitorEmail = visitorEmail;
        this.placeNumber = placeNumber;
        this.paymentAmount = Objects.requireNonNull(paymentAmount);
    }

    // Getters
    public Long getExhibitionId() { return exhibitionId; }
    public String getVisitorName() { return visitorName; }
    public String getVisitorEmail() { return visitorEmail; }
    public int getPlaceNumber() { return placeNumber; }
    public Money getPaymentAmount() { return paymentAmount; }
}