package com.bcms.modules.masterdata.service.impl;

import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.modules.masterdata.dto.StatusMasterResponse;
import com.bcms.modules.masterdata.entity.StatusMaster;
import com.bcms.modules.masterdata.repository.StatusMasterRepository;
import com.bcms.modules.masterdata.service.StatusMasterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatusMasterServiceImpl implements StatusMasterService {

    private static final String ENTITY_NAME = "Status";

    private final StatusMasterRepository statusMasterRepository;

    @Override
    @Transactional(readOnly = true)
    public List<StatusMasterResponse> getActiveStatuses() {
        return statusMasterRepository.findByIsActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StatusMasterResponse> getAllStatuses() {
        return statusMasterRepository.findAllByOrderByDisplayOrderAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StatusMasterResponse getStatusById(Long id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public StatusMasterResponse getStatusByCode(String code) {
        return toResponse(statusMasterRepository.findByStatusCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, code)));
    }

    private StatusMaster findByIdOrThrow(Long id) {
        return statusMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    private StatusMasterResponse toResponse(StatusMaster entity) {
        return new StatusMasterResponse(
                entity.getStatusId(),
                entity.getStatusCode(),
                entity.getDisplayName(),
                entity.getDescription(),
                entity.getIsTerminal(),
                entity.getDisplayOrder(),
                entity.getIsActive()
        );
    }
}
