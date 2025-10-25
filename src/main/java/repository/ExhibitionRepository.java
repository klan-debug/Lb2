package repository;

import domain.model.Exhibition;

import java.util.List;
import java.util.Optional;

public interface ExhibitionRepository {
    Optional<Exhibition> findById(Long id);
    List<Exhibition> findAll();
    List<Exhibition> findAvailable();
    Exhibition save(Exhibition exhibition);
    boolean delete(Long id);
}