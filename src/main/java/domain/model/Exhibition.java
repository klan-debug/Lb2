package domain.model;

import domain.enums.ExhibitionType;
import domain.valueobjects.Money;
import domain.valueobjects.TimeRange;
import java.math.BigDecimal;

import java.util.Objects;

public class Exhibition {
    private Long id;
    private String name;
    private String description;
    private ExhibitionType type;
    private TimeRange schedule;
    private int capacity;
    private int bookedPlaces;
    private Money basePrice;

    public Exhibition(Long id, String name, String description,
                      ExhibitionType type, TimeRange schedule,
                      int capacity, Money basePrice) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.description = description;
        this.type = Objects.requireNonNull(type);
        this.schedule = Objects.requireNonNull(schedule);
        this.capacity = capacity;
        this.basePrice = Objects.requireNonNull(basePrice);
        this.bookedPlaces = 0;
    }

    // Бізнес-методи
    public boolean isAvailable() {
        return bookedPlaces < capacity;
    }

    public boolean canBook() {
        return isAvailable() && schedule.getStart().isAfter(java.time.LocalDateTime.now());
    }

    public void bookPlace() {
        if (!canBook()) {
            throw new IllegalStateException("Cannot book place - exhibition is full or has started");
        }
        bookedPlaces++;
    }

    public void cancelBooking() {
        if (bookedPlaces <= 0) {
            throw new IllegalStateException("No bookings to cancel");
        }
        bookedPlaces--;
    }

    public Money calculatePrice() {
        double multiplier = type.getPriceMultiplier();
        return new Money(basePrice.getAmount().multiply(BigDecimal.valueOf(multiplier)),
                basePrice.getCurrency());
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public ExhibitionType getType() { return type; }
    public TimeRange getSchedule() { return schedule; }
    public int getCapacity() { return capacity; }
    public int getBookedPlaces() { return bookedPlaces; }
    public int getAvailablePlaces() { return capacity - bookedPlaces; }
    public Money getBasePrice() { return basePrice; }
}