import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import repository.InMemoryExhibitionRepository;
import repository.InMemoryBookingRepository;
import dto.BookingRequest;
import dto.BookingResult;
import domain.valueobjects.Money;
import service.BookingService;

class BookingServiceTest {

    private BookingService bookingService;
    private InMemoryExhibitionRepository exhibitionRepository;
    private InMemoryBookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        exhibitionRepository = new InMemoryExhibitionRepository();
        bookingRepository = new InMemoryBookingRepository();
        bookingService = new BookingService(exhibitionRepository, bookingRepository);
    }

    @Test
    @DisplayName("TC1: Виставка недоступна - має повернути помилку")
    void whenExhibitionNotAvailable_thenShouldReturnError() {
        // Given
        BookingRequest request = new BookingRequest(
                999L, // Неіснуюча виставка
                "John Doe",
                "john@test.com",
                1,
                new Money(150, "UAH")
        );

        // When
        BookingResult result = bookingService.createBooking(request);

        // Then
        assertFalse(result.isSuccess(), "Має повернути помилку коли виставка не знайдена");
        assertTrue(result.getMessage().toLowerCase().contains("not found"),
                "Повідомлення має вказувати що виставка не знайдена");
    }

    @Test
    @DisplayName("TC5: Всі умови виконані - має підтвердити бронювання")
    void whenAllConditionsMet_thenShouldConfirmBooking() {
        // Given
        var exhibitions = exhibitionRepository.findAll();
        var exhibition = exhibitions.get(0);

        BookingRequest request = new BookingRequest(
                exhibition.getId(),
                "John Doe",
                "john@test.com",
                1,
                new Money(150, "UAH")
        );

        // When
        BookingResult result = bookingService.createBooking(request);

        // Then
        assertTrue(result.isSuccess(), "Має успішно підтвердити бронювання");
        assertNotNull(result.getBooking(), "Має повернути об'єкт бронювання");
    }
}