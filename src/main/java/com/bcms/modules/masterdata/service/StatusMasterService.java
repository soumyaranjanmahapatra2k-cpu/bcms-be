package com.bcms.modules.masterdata.service;

import com.bcms.modules.masterdata.dto.StatusMasterResponse;

import java.util.List;

public interface StatusMasterService {

    List<StatusMasterResponse> getActiveStatuses();

    List<StatusMasterResponse> getAllStatuses();

    StatusMasterResponse getStatusById(Long id);

    StatusMasterResponse getStatusByCode(String code);
}
