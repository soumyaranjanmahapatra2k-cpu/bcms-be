package com.bcms.modules.masterdata.dto;

public record MasterItemDto(String id, String name, String code, String description, boolean active) {
    public static MasterItemDto of(String id, String name, boolean active) {
        return new MasterItemDto(id, name, null, null, active);
    }
    public static MasterItemDto of(String id, String name, String description, boolean active) {
        return new MasterItemDto(id, name, null, description, active);
    }
}