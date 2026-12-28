package com.companysearch.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryCompanyCatalogueTest {
    @Test void loadsAllPackagedRecords() {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        var catalogue = new InMemoryCompanyCatalogue(mapper);
        assertEquals(600, catalogue.count());
        assertEquals(600, catalogue.findAll().stream().map(c -> c.id()).distinct().count());
        assertEquals(600, catalogue.findAll().stream().map(c -> c.companyNumber()).distinct().count());
        assertTrue(catalogue.findAll().stream().allMatch(c -> c.companyName() != null && !c.companyName().isBlank()));
        assertTrue(catalogue.findAll().stream().allMatch(c -> c.companyNumber() != null && !c.companyNumber().isBlank()));
        assertTrue(catalogue.findAll().stream().allMatch(c -> c.state() != null && !c.state().isBlank()));
        assertTrue(catalogue.findAll().stream().allMatch(c -> c.status() != null && !c.status().isBlank()));
        assertTrue(catalogue.findAll().stream().allMatch(c -> c.incorporationDate() != null));
        assertTrue(catalogue.findAll().stream().allMatch(c -> c.paidUpCapitalInr() != null));
    }
}
