package com.bcms.modules.masterdata.service.impl;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.common.util.MasterCodeGenerator;
import com.bcms.modules.masterdata.dto.IdeaCategoryRequest;
import com.bcms.modules.masterdata.dto.IdeaCategoryResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;
import com.bcms.modules.masterdata.entity.IdeaCategory;
import com.bcms.modules.masterdata.repository.IdeaCategoryRepository;
import com.bcms.modules.masterdata.service.IdeaCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdeaCategoryServiceImpl implements IdeaCategoryService {

    private static final String ENTITY_NAME = "Idea Category";
    private static final String CODE_PREFIX = "CAT";

    private final IdeaCategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<IdeaCategoryResponse> getActiveCategories() {
        return categoryRepository.findByIsActiveTrueOrderByCategoryNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<IdeaCategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderByCategoryNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public IdeaCategoryResponse getCategoryById(Long id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Override
    @Transactional
    public IdeaCategoryResponse createCategory(IdeaCategoryRequest request) {
        String trimmedName = request.name().trim();

        if (categoryRepository.existsByCategoryNameIgnoreCase(trimmedName)) {
            throw new BusinessRuleException("Category with name '" + trimmedName + "' already exists");
        }

        String code = MasterCodeGenerator.generateUnique(
                CODE_PREFIX, trimmedName,
                c -> categoryRepository.existsByCategoryCodeIgnoreCase(c)
        );

        String sourceType = (request.sourceType() != null && !request.sourceType().isBlank())
                ? request.sourceType().trim() : "Manual";

        IdeaCategory entity = IdeaCategory.builder()
                .categoryName(trimmedName)
                .categoryCode(code)
                .categoryDescription(request.description())
                .sourceType(sourceType)
                .isActive(true)
                .keywords(request.keywords())
                .build();

        IdeaCategory saved = categoryRepository.save(entity);
        log.info("Created category: id={}, name={}, code={}", saved.getCategoryId(), saved.getCategoryName(), saved.getCategoryCode());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public IdeaCategoryResponse updateCategory(Long id, MasterDataUpdateRequest request) {
        IdeaCategory entity = findByIdOrThrow(id);

        if (request.name() != null && !request.name().isBlank()) {
            String trimmedName = request.name().trim();
            categoryRepository.findByCategoryNameIgnoreCase(trimmedName)
                    .filter(existing -> !existing.getCategoryId().equals(id))
                    .ifPresent(existing -> {
                        throw new BusinessRuleException("Category with name '" + trimmedName + "' already exists");
                    });
            entity.setCategoryName(trimmedName);
        }

        if (request.description() != null) {
            entity.setCategoryDescription(request.description().trim());
        }

        if (request.keywords() != null) {
            entity.setKeywords(request.keywords().trim());
        }

        if (request.sourceType() != null && !request.sourceType().isBlank()) {
            entity.setSourceType(request.sourceType().trim());
        }

        if (request.active() != null) {
            entity.setIsActive(request.active());
        }

        if (request.functionalTeamRole() != null) {
            entity.setFunctionalTeamRole(request.functionalTeamRole().isBlank() ? null : request.functionalTeamRole().trim());
        }

        IdeaCategory saved = categoryRepository.save(entity);
        log.info("Updated category: id={}, name={}", saved.getCategoryId(), saved.getCategoryName());
        return toResponse(saved);
    }

    private IdeaCategory findByIdOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    private IdeaCategoryResponse toResponse(IdeaCategory entity) {
        return new IdeaCategoryResponse(
                entity.getCategoryId(),
                entity.getCategoryName(),
                entity.getCategoryCode(),
                entity.getCategoryDescription(),
                entity.getSourceType(),
                entity.getIsActive(),
                entity.getKeywords(),
                entity.getFunctionalTeamRole()
        );
    }
}
