package service;

import domain.model.Exhibition;
import repository.ExhibitionRepository;

import java.util.List;
import java.util.Optional;

public class ExhibitionService {
    private final ExhibitionRepository exhibitionRepository;

    public ExhibitionService(ExhibitionRepository exhibitionRepository) {
        this.exhibitionRepository = exhibitionRepository;
    }

    public List<Exhibition> getAllExhibitions() {
        return exhibitionRepository.findAll();
    }

    public List<Exhibition> getAvailableExhibitions() {
        return exhibitionRepository.findAvailable();
    }

    public Optional<Exhibition> getExhibitionById(Long id) {
        return exhibitionRepository.findById(id);
    }
}