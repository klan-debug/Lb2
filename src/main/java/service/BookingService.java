package service;

import dto.BookingRequest;
import dto.BookingResult;
import domain.model.Booking;
import domain.model.Exhibition;
import repository.BookingRepository;
import repository.ExhibitionRepository;
import domain.valueobjects.Money;

import java.util.Optional;

public class BookingService {
    private final ExhibitionRepository exhibitionRepository;
    private final BookingRepository bookingRepository;

    public BookingService(ExhibitionRepository exhibitionRepository,
                          BookingRepository bookingRepository) {
        this.exhibitionRepository = exhibitionRepository;
        this.bookingRepository = bookingRepository;
    }

    public BookingResult createBooking(BookingRequest request) {
        try {
            // Знаходимо виставку
            Optional<Exhibition> exhibitionOpt = exhibitionRepository.findById(request.getExhibitionId());
            if (exhibitionOpt.isEmpty()) {
                return BookingResult.failed("Exhibition not found");
            }

            Exhibition exhibition = exhibitionOpt.get();

            // Перевіряємо доступність
            if (!exhibition.canBook()) {
                return BookingResult.failed("Exhibition is not available for booking");
            }

            // Перевіряємо чи місце вже зайняте
            if (bookingRepository.existsByPlaceNumberAndExhibitionId(
                    request.getPlaceNumber(), request.getExhibitionId())) {
                return BookingResult.failed("Place is already booked");
            }

            // Перевіряємо номер місця
            if (request.getPlaceNumber() < 1 || request.getPlaceNumber() > exhibition.getCapacity()) {
                return BookingResult.failed("Invalid place number");
            }

            // Створюємо бронювання
            Booking booking = new Booking(
                    null, exhibition, request.getVisitorName(),
                    request.getVisitorEmail(), request.getPlaceNumber(),
                    request.getPaymentAmount()
            );

            // Перевіряємо оплату
            if (!booking.isPaymentSufficient()) {
                return BookingResult.failed("Insufficient payment amount");
            }

            // Підтверджуємо бронювання
            booking.confirm();

            // Зберігаємо
            Booking savedBooking = bookingRepository.save(booking);
            Money change = booking.calculateChange(request.getPaymentAmount());

            return BookingResult.success(savedBooking, change);

        } catch (Exception e) {
            return BookingResult.failed("Booking failed: " + e.getMessage());
        }
    }

    public boolean cancelBooking(Long bookingId) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
            if (bookingOpt.isEmpty()) {
                return false;
            }

            Booking booking = bookingOpt.get();
            booking.cancel();
            bookingRepository.save(booking);
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}