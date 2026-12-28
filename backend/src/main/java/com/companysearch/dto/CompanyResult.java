package com.companysearch.dto;

import com.companysearch.model.Company;

/** matchScore is a 0..1 name similarity score; exact and substring matches score 1. */
public record CompanyResult(Company company, String matchType, String matchedField,
                            String matchedValue, double matchScore) { }
