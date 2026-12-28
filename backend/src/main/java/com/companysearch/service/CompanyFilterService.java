package com.companysearch.service;

import com.companysearch.model.Company;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CompanyFilterService {
    public List<Company> apply(List<Company> companies, String state, String status) {
        return companies.stream()
                .filter(c -> state == null || state.isBlank() || equalsIgnoreCase(c.state(), state))
                .filter(c -> status == null || status.isBlank() || equalsIgnoreCase(c.status(), status))
                .toList();
    }

    public List<String> states(List<Company> companies) {
        return distinctCaseInsensitive(companies.stream().map(Company::state).toList());
    }

    public List<String> statuses(List<Company> companies) {
        return distinctCaseInsensitive(companies.stream().map(Company::status).toList());
    }

    private List<String> distinctCaseInsensitive(List<String> values) {
        Map<String, String> unique = new LinkedHashMap<>();
        values.stream().filter(v -> v != null && !v.isBlank())
                .map(String::trim)
                .forEach(v -> unique.putIfAbsent(v.toLowerCase(Locale.ROOT), v));
        return unique.values().stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    private boolean equalsIgnoreCase(String a, String b) {
        return a != null && b != null
                && a.trim().toLowerCase(Locale.ROOT).equals(b.trim().toLowerCase(Locale.ROOT));
    }
}
