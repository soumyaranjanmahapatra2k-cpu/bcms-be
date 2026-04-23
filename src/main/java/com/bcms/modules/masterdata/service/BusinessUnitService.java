package com.bcms.modules.masterdata.service;

import com.bcms.modules.masterdata.dto.BusinessUnitRequest;
import com.bcms.modules.masterdata.dto.BusinessUnitResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;

import java.util.List;

public interface BusinessUnitService {

    List<BusinessUnitResponse> getActiveBusinessUnits();

    List<BusinessUnitResponse> getAllBusinessUnits();

    BusinessUnitResponse getBusinessUnitById(Long id);

    BusinessUnitResponse createBusinessUnit(BusinessUnitRequest request);

    BusinessUnitResponse updateBusinessUnit(Long id, MasterDataUpdateRequest request);
}
