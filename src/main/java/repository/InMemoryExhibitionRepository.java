package repository;

import domain.model.Exhibition;
import domain.enums.ExhibitionType;
import domain.valueobjects.Money;
import domain.valueobjects.TimeRange;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class InMemoryExhibitionRepository implements ExhibitionRepository {
    private final Map<Long, Exhibition> exhibitions = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public InMemoryExhibitionRepository() {
        System.out.println("Initializing InMemoryExhibitionRepository...");
        initializeSampleData();
        System.out.println("Initialized with " + exhibitions.size() + " exhibitions");
    }

    private void initializeSampleData() {
        try {
            // Виставка 1
            Exhibition exhibition1 = new Exhibition(
                    idGenerator.getAndIncrement(),
                    "Art Exhibition 2024",
                    "Modern art exhibition featuring contemporary artists",
                    ExhibitionType.STANDARD,
                    new TimeRange(
                            LocalDateTime.now().plusDays(1),
                            LocalDateTime.now().plusDays(30)
                    ),
                    50,
                    new Money(100, "UAH")
            );
            exhibitions.put(exhibition1.getId(), exhibition1);
            System.out.println("Added exhibition: " + exhibition1.getName());

            // Виставка 2
            Exhibition exhibition2 = new Exhibition(
                    idGenerator.getAndIncrement(),
                    "History of Ukraine",
                    "Historical artifacts from ancient times to modern days",
                    ExhibitionType.PREMIUM,
                    new TimeRange(
                            LocalDateTime.now().plusDays(1),
                            LocalDateTime.now().plusDays(45)
                    ),
                    30,
                    new Money(150, "UAH")
            );
            exhibitions.put(exhibition2.getId(), exhibition2);
            System.out.println("Added exhibition: " + exhibition2.getName());

            // Виставка 3
            Exhibition exhibition3 = new Exhibition(
                    idGenerator.getAndIncrement(),
                    "VIP Science Expo",
                    "Exclusive science exhibition with interactive exhibits",
                    ExhibitionType.VIP,
                    new TimeRange(
                            LocalDateTime.now().plusDays(1),
                            LocalDateTime.now().plusDays(60)
                    ),
                    20,
                    new Money(200, "UAH")
            );
            exhibitions.put(exhibition3.getId(), exhibition3);
            System.out.println("Added exhibition: " + exhibition3.getName());

        } catch (Exception e) {
            System.err.println("Error initializing sample data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Exhibition> findById(Long id) {
        return Optional.ofNullable(exhibitions.get(id));
    }

    @Override
    public List<Exhibition> findAll() {
        return new ArrayList<>(exhibitions.values());
    }

    @Override
    public List<Exhibition> findAvailable() {
        return exhibitions.values().stream()
                .filter(Exhibition::canBook)
                .collect(Collectors.toList());
    }

    @Override
    public Exhibition save(Exhibition exhibition) {
        if (exhibition.getId() == null) {
            Long newId = idGenerator.getAndIncrement();
            Exhibition newExhibition = new Exhibition(
                    newId, exhibition.getName(), exhibition.getDescription(),
                    exhibition.getType(), exhibition.getSchedule(),
                    exhibition.getCapacity(), exhibition.getBasePrice()
            );
            exhibitions.put(newId, newExhibition);
            return newExhibition;
        } else {
            exhibitions.put(exhibition.getId(), exhibition);
            return exhibition;
        }
    }

    @Override
    public boolean delete(Long id) {
        return exhibitions.remove(id) != null;
    }
}