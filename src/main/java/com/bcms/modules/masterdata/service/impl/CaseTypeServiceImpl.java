package com.bcms.modules.masterdata.service.impl;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.common.util.MasterCodeGenerator;
import com.bcms.modules.masterdata.dto.CaseTypeRequest;
import com.bcms.modules.masterdata.dto.CaseTypeResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;
import com.bcms.modules.masterdata.entity.CaseType;
import com.bcms.modules.masterdata.repository.CaseTypeRepository;
import com.bcms.modules.masterdata.service.CaseTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaseTypeServiceImpl implements CaseTypeService {

    private static final String ENTITY_NAME = "Case Type";
    private static final String CODE_PREFIX = "CT";

    private final CaseTypeRepository caseTypeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CaseTypeResponse> getActiveCaseTypes() {
        return caseTypeRepository.findByIsActiveTrueOrderByTypeNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CaseTypeResponse> getAllCaseTypes() {
        return caseTypeRepository.findAllByOrderByTypeNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CaseTypeResponse getCaseTypeById(Long id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Override
    @Transactional
    public CaseTypeResponse createCaseType(CaseTypeRequest request) {
        String trimmedName = request.name().trim();

        if (caseTypeRepository.existsByTypeNameIgnoreCase(trimmedName)) {
            throw new BusinessRuleException("Case Type with name '" + trimmedName + "' already exists");
        }

        String code = MasterCodeGenerator.generateUnique(
                CODE_PREFIX, trimmedName,
                c -> caseTypeRepository.existsByTypeCodeIgnoreCase(c)
        );

        CaseType entity = CaseType.builder()
                .typeName(trimmedName)
                .typeCode(code)
                .description(request.description())
                .isActive(true)
                .build();

        CaseType saved = caseTypeRepository.save(entity);
        log.info("Created case type: id={}, name={}, code={}", saved.getCaseTypeId(), saved.getTypeName(), saved.getTypeCode());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public CaseTypeResponse updateCaseType(Long id, MasterDataUpdateRequest request) {
        CaseType entity = findByIdOrThrow(id);

        if (request.name() != null && !request.name().isBlank()) {
            String trimmedName = request.name().trim();
            caseTypeRepository.findByTypeNameIgnoreCase(trimmedName)
                    .filter(existing -> !existing.getCaseTypeId().equals(id))
                    .ifPresent(existing -> {
                        throw new BusinessRuleException("Case Type with name '" + trimmedName + "' already exists");
                    });
            entity.setTypeName(trimmedName);
        }

        if (request.description() != null) {
            entity.setDescription(request.description().trim());
        }

        if (request.active() != null) {
            entity.setIsActive(request.active());
        }

        if (request.functionalTeamRole() != null) {
            entity.setFunctionalTeamRole(request.functionalTeamRole().isBlank() ? null : request.functionalTeamRole().trim());
        }

        CaseType saved = caseTypeRepository.save(entity);
        log.info("Updated case type: id={}, name={}", saved.getCaseTypeId(), saved.getTypeName());
        return toResponse(saved);
    }

    private CaseType findByIdOrThrow(Long id) {
        return caseTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    private CaseTypeResponse toResponse(CaseType entity) {
        return new CaseTypeResponse(
                entity.getCaseTypeId(),
                entity.getTypeName(),
                entity.getTypeCode(),
                entity.getDescription(),
                entity.getIsActive(),
                entity.getFunctionalTeamRole()
        );
    }
}
