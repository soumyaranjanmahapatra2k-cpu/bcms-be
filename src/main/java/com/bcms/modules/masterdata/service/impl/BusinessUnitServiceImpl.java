package com.bcms.modules.masterdata.service.impl;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.common.util.MasterCodeGenerator;
import com.bcms.modules.masterdata.dto.BusinessUnitRequest;
import com.bcms.modules.masterdata.dto.BusinessUnitResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;
import com.bcms.modules.masterdata.entity.BusinessUnit;
import com.bcms.modules.masterdata.repository.BusinessUnitRepository;
import com.bcms.modules.masterdata.service.BusinessUnitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessUnitServiceImpl implements BusinessUnitService {

    private static final String ENTITY_NAME = "Business Unit";
    private static final String CODE_PREFIX = "BU";

    private final BusinessUnitRepository businessUnitRepository;

    @Override
    @Transactional(readOnly = true)
    public List<BusinessUnitResponse> getActiveBusinessUnits() {
        return businessUnitRepository.findByIsActiveTrueOrderByBusinessUnitNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusinessUnitResponse> getAllBusinessUnits() {
        return businessUnitRepository.findAllByOrderByBusinessUnitNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BusinessUnitResponse getBusinessUnitById(Long id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Override
    @Transactional
    public BusinessUnitResponse createBusinessUnit(BusinessUnitRequest request) {
        String trimmedName = request.name().trim();

        if (businessUnitRepository.existsByBusinessUnitNameIgnoreCase(trimmedName)) {
            throw new BusinessRuleException("Business Unit with name '" + trimmedName + "' already exists");
        }

        String code = MasterCodeGenerator.generateUnique(
                CODE_PREFIX, trimmedName,
                c -> businessUnitRepository.existsByBusinessUnitCodeIgnoreCase(c)
        );

        BusinessUnit entity = BusinessUnit.builder()
                .businessUnitName(trimmedName)
                .businessUnitCode(code)
                .businessUnitDescription(request.description())
                .isActive(true)
                .build();

        BusinessUnit saved = businessUnitRepository.save(entity);
        log.info("Created business unit: id={}, name={}, code={}", saved.getBusinessUnitId(), saved.getBusinessUnitName(), saved.getBusinessUnitCode());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public BusinessUnitResponse updateBusinessUnit(Long id, MasterDataUpdateRequest request) {
        BusinessUnit entity = findByIdOrThrow(id);

        if (request.name() != null && !request.name().isBlank()) {
            String trimmedName = request.name().trim();
            businessUnitRepository.findByBusinessUnitNameIgnoreCase(trimmedName)
                    .filter(existing -> !existing.getBusinessUnitId().equals(id))
                    .ifPresent(existing -> {
                        throw new BusinessRuleException("Business Unit with name '" + trimmedName + "' already exists");
                    });
            entity.setBusinessUnitName(trimmedName);
        }

        if (request.description() != null) {
            entity.setBusinessUnitDescription(request.description().trim());
        }

        if (request.active() != null) {
            entity.setIsActive(request.active());
        }

        if (request.headUserId() != null) {
            entity.setHeadUserId(request.headUserId().isBlank() ? null : request.headUserId().trim());
        }

        BusinessUnit saved = businessUnitRepository.save(entity);
        log.info("Updated business unit: id={}, name={}", saved.getBusinessUnitId(), saved.getBusinessUnitName());
        return toResponse(saved);
    }

    private BusinessUnit findByIdOrThrow(Long id) {
        return businessUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    private BusinessUnitResponse toResponse(BusinessUnit entity) {
        return new BusinessUnitResponse(
                entity.getBusinessUnitId(),
                entity.getBusinessUnitName(),
                entity.getBusinessUnitCode(),
                entity.getBusinessUnitDescription(),
                entity.getIsActive(),
                entity.getHeadUserId()
        );
    }
}
