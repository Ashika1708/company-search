package com.companysearch.service;

import com.companysearch.model.Company;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CompanyFilterServiceTest {
    private Company company(String id, String state, String status) {
        return new Company(id, "U12345TN2020PTC123456", "Example Private Limited", List.of(), state, LocalDate.of(2020,1,1), status, BigDecimal.TEN);
    }
    @Test void appliesStateAndStatusTogetherCaseInsensitively() {
        var service = new CompanyFilterService();
        var records = List.of(company("1", "Tamil Nadu", "Active"), company("2", "Delhi", "Active"), company("3", "Tamil Nadu", "Strike Off"));
        var result = service.apply(records, "tamil nadu", "active");
        assertEquals(1, result.size());
        assertEquals("1", result.get(0).id());
    }
    @Test void derivesDistinctSortedFilterOptions() {
        var service = new CompanyFilterService();
        var records = List.of(company("1", "Tamil Nadu", "Active"), company("2", "Delhi", "Active"));
        assertEquals(List.of("Delhi", "Tamil Nadu"), service.states(records));
        assertEquals(List.of("Active"), service.statuses(records));
    }

    @Test void filterOptionsAreDistinctIgnoringCaseAndWhitespace() {
        var service = new CompanyFilterService();
        var records = List.of(company("1", "Tamil Nadu", "Active"),
                company("2", " tamil nadu ", "active"));
        assertEquals(List.of("Tamil Nadu"), service.states(records));
        assertEquals(List.of("Active"), service.statuses(records));
    }

    @Test void supportsStateOnlyAndStatusOnlyFilters() {
        var service = new CompanyFilterService();
        var records = List.of(company("1", "Tamil Nadu", "Active"),
                company("2", "Delhi", "Active"), company("3", "Tamil Nadu", "Strike Off"));
        assertEquals(List.of("1", "3"), service.apply(records, "Tamil Nadu", null)
                .stream().map(Company::id).toList());
        assertEquals(List.of("1", "2"), service.apply(records, null, "Active")
                .stream().map(Company::id).toList());
    }

    @Test void noMatchingFilterReturnsEmptyList() {
        var service = new CompanyFilterService();
        assertTrue(service.apply(List.of(company("1", "Delhi", "Active")), "Kerala", null).isEmpty());
    }
}
