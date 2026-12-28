package com.companysearch.controller;

import com.companysearch.dto.*;
import com.companysearch.model.Company;
import com.companysearch.repository.InMemoryCompanyCatalogue;
import com.companysearch.service.CompanyFilterService;
import com.companysearch.service.CompanySearchService;
import com.companysearch.service.CsvExportService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class CompanyController {
    private final CompanySearchService searchService;
    private final CompanyFilterService filterService;
    private final CsvExportService csvService;
    private final InMemoryCompanyCatalogue catalogue;

    public CompanyController(CompanySearchService searchService, CompanyFilterService filterService,
                             CsvExportService csvService, InMemoryCompanyCatalogue catalogue) {
        this.searchService = searchService;
        this.filterService = filterService;
        this.csvService = csvService;
        this.catalogue = catalogue;
    }

    @GetMapping("/health")
    public HealthResponse health() { return new HealthResponse("UP", catalogue.count()); }

    @GetMapping("/companies/filters")
    public FilterOptionsResponse filters() {
        return new FilterOptionsResponse(filterService.states(catalogue.findAll()), filterService.statuses(catalogue.findAll()));
    }

    @GetMapping("/companies/search")
    public CompanySearchResponse search(
            @RequestParam(defaultValue = "") @Size(max = 200, message = "Query must not exceed 200 characters") String query,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return searchService.search(query, state, status, page, size);
    }

    @GetMapping(value = "/companies/export.csv", produces = "text/csv")
    public ResponseEntity<byte[]> export(
            @RequestParam(defaultValue = "all") String scope,
            @RequestParam(defaultValue = "") @Size(max = 200) String query,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String status) {
        List<Company> records;
        if ("all".equalsIgnoreCase(scope)) records = catalogue.findAll();
        else if ("filtered".equalsIgnoreCase(scope)) records = searchService.findForExport(query, state, status);
        else throw new IllegalArgumentException("scope must be 'all' or 'filtered'");
        byte[] body = csvService.export(records);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=companies-" + scope.toLowerCase() + ".csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .contentLength(body.length).body(body);
    }
}
