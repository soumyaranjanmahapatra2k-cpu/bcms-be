package com.bcms.modules.cases.dto;

import java.util.List;

public record DuplicateCheckResponse(boolean hasDuplicates, List<CaseListItem> matches) {}
