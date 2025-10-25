package ui;

import service.BookingService;
import service.ExhibitionService;
import domain.model.Exhibition;
import dto.BookingRequest;
import dto.BookingResult;
import domain.valueobjects.Money;

import java.util.List;

public class BookingController {
    private final BookingService bookingService;
    private final ExhibitionService exhibitionService;

    public BookingController(BookingService bookingService, ExhibitionService exhibitionService) {
        this.bookingService = bookingService;
        this.exhibitionService = exhibitionService;
    }

    public List<Exhibition> getAvailableExhibitions() {
        return exhibitionService.getAvailableExhibitions();
    }

    public BookingResult bookTicket(Long exhibitionId, String visitorName,
                                    String visitorEmail, int placeNumber,
                                    double paymentAmount, String currency) {
        BookingRequest request = new BookingRequest(
                exhibitionId, visitorName, visitorEmail,
                placeNumber, new Money(paymentAmount, currency)
        );
        return bookingService.createBooking(request);
    }

    public boolean cancelBooking(Long bookingId) {
        return bookingService.cancelBooking(bookingId);
    }
}