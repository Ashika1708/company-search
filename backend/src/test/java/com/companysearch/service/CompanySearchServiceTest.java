package com.companysearch.service;

import com.companysearch.dto.CompanyResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CompanySearchServiceTest {
    @Autowired private CompanySearchService searchService;

    @Test void exactRegisteredNameSearchUsesActualDataset() {
        var response = searchService.search("Chandika Textiles Private Limited", null, null, 0, 20);
        assertTrue(response.items().stream().anyMatch(r -> r.company().companyName().equals("Chandika Textiles Private Limited")
                && r.matchType().equals("EXACT_NAME")));
    }

    @Test void misspellingFindsRegisteredCompany() {
        var response = searchService.search("Chandkia Textiles", null, null, 0, 20);
        assertTrue(response.items().stream().anyMatch(r -> r.company().companyName().equals("Chandika Textiles Private Limited")
                && r.matchType().equals("FUZZY_NAME")), "Expected misspelt query to find Chandika Textiles");
    }

    @ParameterizedTest
    @CsvSource({
            "Chandkia Textiles,Chandika Textiles Private Limited",
            "Bluepeka Infra India,Bluepeak Infra India Limited",
            "Kaveriya Tradng India,Kaveriya Trading India Private Limited",
            "Quilon Agro India,Quillon Agro India Private Limited",
            "Manthan Logistcs,Manthan Logistics Private Limited"
    })
    void fiveDatasetMisspellingsFindTheirRegisteredNames(String query, String expectedName) {
        var response = searchService.search(query, null, null, 0, 100);
        assertTrue(response.items().stream().anyMatch(r -> r.company().companyName().equals(expectedName)
                && r.matchType().equals("FUZZY_NAME")), "Expected fuzzy match for: " + query);
    }


    @ParameterizedTest
    @CsvSource({
            "Chandika Textiles Private Limited,Chandika Textiles Private Limited",
            "Bluepeak Infra India Limited,Bluepeak Infra India Limited",
            "Kaveriya Trading India Private Limited,Kaveriya Trading India Private Limited",
            "Quillon Agro India Private Limited,Quillon Agro India Private Limited",
            "Parvatiya Trading Private Limited,Parvatiya Trading Private Limited"
    })
    void fiveExactRegisteredNameQueriesFindExpectedRecords(String query, String expectedName) {
        var response = searchService.search(query, null, null, 0, 100);
        assertTrue(response.items().stream().anyMatch(r -> r.company().companyName().equals(expectedName)
                && r.matchType().equals("EXACT_NAME")), "Expected exact result for: " + query);
    }

    @ParameterizedTest
    @CsvSource({
            "Everline Foods Pvt Ltd,Quillon Agro India Private Limited",
            "Harbourly Electricals Private Limited,Manthan Logistics Private Limited",
            "Udayan Healthcare Limited,Vasundhra Packaging Limited",
            "Udayan Electricals Limited,Rangoliya Trading Limited",
            "Vasundhra Trading Private Limited,Chandika Infra Private Limited"
    })
    void fiveFormerNameQueriesFindTheirCurrentRegisteredRecords(String query, String expectedName) {
        var response = searchService.search(query, null, null, 0, 100);
        assertTrue(response.items().stream().anyMatch(r -> r.company().companyName().equals(expectedName)
                && r.matchType().equals("EXACT_FORMER_NAME")), "Expected former-name result for: " + query);
    }

    @ParameterizedTest
    @CsvSource({
            "U63241UP2023PTC100000,Chandika Textiles Private Limited",
            "U26441RJ1988PLC100137,Bluepeak Infra India Limited",
            "U63583TN2003PTC100274,Kaveriya Trading India Private Limited",
            "U91543WB1991PTC100411,Quillon Agro India Private Limited",
            "U77625KA1992PTC100548,Parvatiya Trading Private Limited"
    })
    void fiveExactIdentifierQueriesFindExpectedRecords(String identifier, String expectedName) {
        var response = searchService.search(identifier, null, null, 0, 20);
        assertFalse(response.items().isEmpty());
        assertEquals("EXACT_IDENTIFIER", response.items().get(0).matchType());
        assertEquals(expectedName, response.items().get(0).company().companyName());
    }

    @Test void fuzzyFormerNameIsDistinguishedFromRegisteredName() {
        var response = searchService.search("Everlin Foods", null, null, 0, 100);
        assertTrue(response.items().stream().anyMatch(r -> r.company().companyName().equals("Quillon Agro India Private Limited")
                && r.matchType().equals("FUZZY_FORMER_NAME")));
    }

    @Test void exactFormerNameFindsCurrentRegisteredCompany() {
        var response = searchService.search("Everline Foods Pvt Ltd", null, null, 0, 20);
        assertTrue(response.items().stream().anyMatch(r -> r.company().companyName().equals("Quillon Agro India Private Limited")
                && r.matchType().equals("EXACT_FORMER_NAME")));
    }

    @Test void exactCompanyNumberHasHighestPriority() {
        var response = searchService.search("U63241UP2023PTC100000", null, null, 0, 20);
        assertFalse(response.items().isEmpty());
        assertEquals("EXACT_IDENTIFIER", response.items().get(0).matchType());
        assertEquals("U63241UP2023PTC100000", response.items().get(0).company().companyNumber());
    }

    @Test void exactNameRanksAheadOfSimilarRegisteredNames() {
        var response = searchService.search("Kaveriya Trading Private Limited", null, null, 0, 100);
        assertFalse(response.items().isEmpty());
        assertEquals("Kaveriya Trading Private Limited", response.items().get(0).company().companyName());
        assertEquals("EXACT_NAME", response.items().get(0).matchType());
    }

    @Test void similarRegisteredNamesAreNotMerged() {
        var response = searchService.search("Kaveriya Trading Private Limited", null, null, 0, 0 + 100);
        List<CompanyResult> sameName = response.items().stream()
                .filter(r -> r.company().companyName().equals("Kaveriya Trading Private Limited")).toList();
        assertTrue(sameName.size() >= 2, "All distinct records with the same name must remain visible");
    }


    @Test void registeredNameSearchIsCaseInsensitiveAndIgnoresPunctuation() {
        var response = searchService.search("CHANDIKA!!! TEXTILES", null, null, 0, 20);
        assertTrue(response.items().stream().anyMatch(r ->
                r.company().companyName().equals("Chandika Textiles Private Limited")));
    }

    @Test void partialCompanyNumberFindsTheSameRecordWithoutFuzzyMatching() {
        var response = searchService.search("PTC100000", null, null, 0, 20);
        assertTrue(response.items().stream().anyMatch(r ->
                r.company().companyNumber().equals("U63241UP2023PTC100000")
                        && r.matchType().equals("PARTIAL_IDENTIFIER")));
    }

    @Test void numericQueryDoesNotCauseAnUnboundedSearch() {
        var response = searchService.search("2023", null, null, 0, 20);
        assertNotNull(response);
        assertTrue(response.items().stream().noneMatch(r -> r.matchType().startsWith("FUZZY")));
    }

    @Test void shortQueriesDoNotTriggerFuzzyMatching() {
        var response = searchService.search("Chn", null, null, 0, 100);
        assertTrue(response.items().stream().noneMatch(r -> r.matchType().startsWith("FUZZY")));
    }
}
