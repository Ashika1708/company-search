package com.companysearch.repository;

import com.companysearch.model.Company;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class InMemoryCompanyCatalogue {
    private static final Logger log = LoggerFactory.getLogger(InMemoryCompanyCatalogue.class);
    private final List<Company> companies;

    public InMemoryCompanyCatalogue(ObjectMapper mapper) {
        try (InputStream input = new ClassPathResource("data/companies.json").getInputStream()) {
            List<Company> loaded = mapper.readValue(input, new TypeReference<>() {});
            validate(loaded);
            this.companies = List.copyOf(loaded);
            long uniqueNumbers = loaded.stream().map(Company::companyNumber).filter(v -> v != null && !v.isBlank()).distinct().count();
            long duplicateNumbers = loaded.stream().filter(c -> c.companyNumber() != null && !c.companyNumber().isBlank()).count() - uniqueNumbers;
            log.info("Loaded {} companies into memory; duplicate company numbers: {}", loaded.size(), duplicateNumbers);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load data/companies.json", e);
        }
    }

    private void validate(List<Company> records) {
        if (records == null || records.isEmpty()) throw new IllegalStateException("Company catalogue is empty");
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < records.size(); i++) {
            Company c = records.get(i);
            if (c == null || blank(c.id()) || blank(c.companyName()) || blank(c.companyNumber())) {
                throw new IllegalStateException("Invalid required company fields at record index " + i);
            }
            if (!ids.add(c.id())) throw new IllegalStateException("Duplicate internal company ID: " + c.id());
        }
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
    public List<Company> findAll() { return companies; }
    public int count() { return companies.size(); }
}
