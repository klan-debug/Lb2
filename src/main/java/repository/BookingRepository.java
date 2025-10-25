package repository;

import domain.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Optional<Booking> findById(Long id);
    List<Booking> findAll();
    List<Booking> findByExhibitionId(Long exhibitionId);
    Booking save(Booking booking);
    boolean delete(Long id);
    boolean existsByPlaceNumberAndExhibitionId(int placeNumber, Long exhibitionId);
}