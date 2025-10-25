package repository;

import domain.model.Booking;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<Long, Booking> bookings = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Optional<Booking> findById(Long id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findAll() {
        return new ArrayList<>(bookings.values());
    }

    @Override
    public List<Booking> findByExhibitionId(Long exhibitionId) {
        return bookings.values().stream()
                .filter(booking -> booking.getExhibition().getId().equals(exhibitionId))
                .collect(Collectors.toList());
    }

    @Override
    public Booking save(Booking booking) {
        if (booking.getId() == null) {
            Long newId = idGenerator.getAndIncrement();
            // Створюємо новий об'єкт з ID
            Booking newBooking = new Booking(
                    newId, booking.getExhibition(), booking.getVisitorName(),
                    booking.getVisitorEmail(), booking.getPlaceNumber(), booking.getPaidAmount()
            );
            bookings.put(newId, newBooking);
            return newBooking;
        } else {
            bookings.put(booking.getId(), booking);
            return booking;
        }
    }

    @Override
    public boolean delete(Long id) {
        return bookings.remove(id) != null;
    }

    @Override
    public boolean existsByPlaceNumberAndExhibitionId(int placeNumber, Long exhibitionId) {
        return bookings.values().stream()
                .anyMatch(booking ->
                        booking.getExhibition().getId().equals(exhibitionId) &&
                                booking.getPlaceNumber() == placeNumber &&
                                booking.getStatus() != domain.enums.BookingStatus.CANCELLED
                );
    }
}