package com.bcms.modules.masterdata.service;

import com.bcms.modules.masterdata.dto.IdeaCategoryRequest;
import com.bcms.modules.masterdata.dto.IdeaCategoryResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;

import java.util.List;

public interface IdeaCategoryService {

    List<IdeaCategoryResponse> getActiveCategories();

    List<IdeaCategoryResponse> getAllCategories();

    IdeaCategoryResponse getCategoryById(Long id);

    IdeaCategoryResponse createCategory(IdeaCategoryRequest request);

    IdeaCategoryResponse updateCategory(Long id, MasterDataUpdateRequest request);
}
