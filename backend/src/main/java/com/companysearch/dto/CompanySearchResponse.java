package com.companysearch.dto;

import java.util.List;

public record CompanySearchResponse(
        List<CompanyResult> items,
        long totalRecords,
        int page,
        int size,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious,
        AppliedFilters appliedFilters
) { }
