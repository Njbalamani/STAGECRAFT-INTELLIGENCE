package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.domain.entity.Stage;
import com.stagecraft.intelligence.repository.StageLayoutRepository;
import com.stagecraft.intelligence.repository.StageRepository;
import com.stagecraft.intelligence.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StageService {

    private final StageRepository stageRepository;
    private final VenueRepository venueRepository;
    private final StageLayoutRepository layoutRepository;

    @Transactional(readOnly = true)
    public List<Stage> list(UUID venueId) {
        if (venueId == null) {
            return stageRepository.findAll();
        }
        return stageRepository.findByVenueIdOrderByNameAsc(venueId);
    }

    @Transactional(readOnly = true)
    public Stage get(UUID id) {
        return stageRepository.findById(id).orElseThrow(() -> NotFoundException.of("Stage", id));
    }

    @Transactional
    @Audited(action = "CREATE_STAGE", entityType = "Stage")
    public Stage create(Stage stage) {
        stage.setId(null);
        venueRepository.findById(stage.getVenueId())
                .orElseThrow(() -> NotFoundException.of("Venue", stage.getVenueId()));
        validateDimensions(stage);
        return stageRepository.save(stage);
    }

    @Transactional
    @Audited(action = "UPDATE_STAGE", entityType = "Stage")
    public Stage update(UUID id, Stage payload) {
        Stage stage = get(id);
        stage.setName(payload.getName());
        stage.setWidth(payload.getWidth());
        stage.setDepth(payload.getDepth());
        stage.setHeight(payload.getHeight());
        stage.setStageType(payload.getStageType());
        stage.setStatus(payload.getStatus());
        stage.setNotes(payload.getNotes());
        stage.setGridSize(payload.getGridSize());
        stage.setRiggingCapacity(payload.getRiggingCapacity());
        validateDimensions(stage);
        return stageRepository.save(stage);
    }

    @Transactional
    @Audited(action = "DELETE_STAGE", entityType = "Stage")
    public void delete(UUID id) {
        Stage stage = get(id);
        if (layoutRepository.countByStageId(id) > 0) {
            throw new DomainConflictException("Cannot delete a stage that still has saved layouts");
        }
        stageRepository.delete(stage);
    }

    private void validateDimensions(Stage stage) {
        if (stage.getWidth() == null || stage.getWidth() <= 0
                || stage.getDepth() == null || stage.getDepth() <= 0
                || stage.getHeight() == null || stage.getHeight() <= 0) {
            throw new IllegalArgumentException("Stage width, depth and height must be positive");
        }
        if (stage.getGridSize() == null || stage.getGridSize() <= 0) {
            stage.setGridSize(0.5);
        }
        if (stage.getStatus() == null) {
            stage.setStatus(com.stagecraft.intelligence.domain.enums.DomainEnums.StageStatus.ACTIVE);
        }
    }
}
