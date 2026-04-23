package com.bcms.modules.masterdata.service;

import com.bcms.modules.masterdata.dto.CaseTypeRequest;
import com.bcms.modules.masterdata.dto.CaseTypeResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;

import java.util.List;

public interface CaseTypeService {

    List<CaseTypeResponse> getActiveCaseTypes();

    List<CaseTypeResponse> getAllCaseTypes();

    CaseTypeResponse getCaseTypeById(Long id);

    CaseTypeResponse createCaseType(CaseTypeRequest request);

    CaseTypeResponse updateCaseType(Long id, MasterDataUpdateRequest request);
}
