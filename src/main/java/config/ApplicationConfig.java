package config;

import repository.BookingRepository;
import repository.ExhibitionRepository;
import repository.InMemoryBookingRepository;
import repository.InMemoryExhibitionRepository;
import service.BookingService;
import service.ExhibitionService;
import ui.BookingController;

public class ApplicationConfig {
    private static ApplicationConfig instance;

    private final ExhibitionRepository exhibitionRepository;
    private final BookingRepository bookingRepository;
    private final ExhibitionService exhibitionService;
    private final BookingService bookingService;
    private final BookingController bookingController;

    private ApplicationConfig() {
        this.exhibitionRepository = new InMemoryExhibitionRepository();
        this.bookingRepository = new InMemoryBookingRepository();
        this.exhibitionService = new ExhibitionService(exhibitionRepository);
        this.bookingService = new BookingService(exhibitionRepository, bookingRepository);
        this.bookingController = new BookingController(bookingService, exhibitionService);
    }

    public static ApplicationConfig getInstance() {
        if (instance == null) {
            instance = new ApplicationConfig();
        }
        return instance;
    }

    public BookingController getBookingController() {
        return bookingController;
    }
}