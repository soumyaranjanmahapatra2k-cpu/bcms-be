package com.bcms.modules.masterdata.dto;

public record CategoryDto(String id, String name, String sourceType, boolean adminOverride, boolean active, String keywords) {}
