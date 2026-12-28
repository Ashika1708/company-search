package com.companysearch;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.HttpHeaders;

@SpringBootTest
@AutoConfigureMockMvc
class CompanySearchApiTest {
    @Autowired MockMvc mvc;

    @Test void healthReportsLoadedCatalogue() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.companyCount").value(600));
    }

    @Test void searchCanBrowseAndPaginate() throws Exception {
        mvc.perform(get("/api/companies/search").param("page", "0").param("size", "20"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(600))
                .andExpect(jsonPath("$.items.length()").value(20));
    }

    @Test void rejectsInvalidPageSize() throws Exception {
        mvc.perform(get("/api/companies/search").param("size", "101"))
                .andExpect(status().isBadRequest());
    }

    @Test void filtersAreDerivedFromCatalogue() throws Exception {
        mvc.perform(get("/api/companies/filters")).andExpect(status().isOk())
                .andExpect(jsonPath("$.states.length()").value(10))
                .andExpect(jsonPath("$.statuses.length()").value(4));
    }

    @Test void stateFilterAloneReturnsCorrectCount() throws Exception {
        mvc.perform(get("/api/companies/search").param("state", "Tamil Nadu").param("size", "100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(52))
                .andExpect(jsonPath("$.items.length()").value(52));
    }

    @Test void statusFilterAloneReturnsCorrectCount() throws Exception {
        mvc.perform(get("/api/companies/search").param("status", "Active").param("size", "100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(339));
    }

    @Test void combinedStateAndStatusFiltersReturnCorrectCount() throws Exception {
        mvc.perform(get("/api/companies/search").param("state", "Tamil Nadu")
                        .param("status", "Active").param("size", "100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(35))
                .andExpect(jsonPath("$.items.length()").value(35));
    }

    @Test void searchAndBothFiltersCanBeCombined() throws Exception {
        mvc.perform(get("/api/companies/search").param("query", "Chandika")
                        .param("state", "Uttar Pradesh").param("status", "Strike Off"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(1))
                .andExpect(jsonPath("$.items[0].company.companyName").value("Chandika Textiles Private Limited"));
    }

    @Test void filterMatchingIsCaseInsensitive() throws Exception {
        mvc.perform(get("/api/companies/search").param("state", "tamil nadu")
                        .param("status", "active").param("size", "100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(35));
    }

    @Test void filteredPaginationUsesFilteredTotalAndKeepsPageSize() throws Exception {
        mvc.perform(get("/api/companies/search").param("state", "Tamil Nadu")
                        .param("page", "1").param("size", "20"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(52))
                .andExpect(jsonPath("$.items.length()").value(20))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.hasPrevious").value(true))
                .andExpect(jsonPath("$.hasNext").value(true));
    }

    @Test void finalPageContainsRemainingRecords() throws Exception {
        mvc.perform(get("/api/companies/search").param("state", "Tamil Nadu")
                        .param("page", "2").param("size", "20"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(52))
                .andExpect(jsonPath("$.items.length()").value(12))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test void emptySearchCanBrowseWithFilters() throws Exception {
        mvc.perform(get("/api/companies/search").param("state", "Tamil Nadu")
                        .param("status", "Strike Off").param("size", "100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(5));
    }

    @Test void unmatchedFiltersReturnAccurateEmptyResponse() throws Exception {
        mvc.perform(get("/api/companies/search").param("state", "Atlantis"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(0))
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }


    @Test void rejectsSearchQueryLongerThanDocumentedLimit() throws Exception {
        mvc.perform(get("/api/companies/search").param("query", "x".repeat(1000)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("200 characters")));
    }

    @Test void acceptsExactlyTwoHundredSearchCharactersWithoutServerError() throws Exception {
        mvc.perform(get("/api/companies/search").param("query", "x".repeat(200)))
                .andExpect(status().isOk());
    }

    @Test void whitespaceOnlyQueryBehavesLikeBrowse() throws Exception {
        mvc.perform(get("/api/companies/search").param("query", "   ").param("size", "100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(600));
    }


    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "Tamil Nadu,Active,35",
            "Tamil Nadu,Strike Off,5",
            "Delhi,Active,42",
            "Uttar Pradesh,Amalgamated,13",
            "Kerala,Under Liquidation,5"
    })
    void fiveRealDatasetFilterCombinationsReturnExpectedCounts(String state, String status, int count) throws Exception {
        mvc.perform(get("/api/companies/search").param("state", state).param("status", status).param("size", "100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRecords").value(count));
    }

    @Test void rejectsNegativePageAndZeroPageSize() throws Exception {
        mvc.perform(get("/api/companies/search").param("page", "-1"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/companies/search").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test void exportsCompleteDatasetAsUtf8Csv() throws Exception {
        mvc.perform(get("/api/companies/export.csv").param("scope", "all"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=companies-all.csv"))
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
                    org.junit.jupiter.api.Assertions.assertTrue(body.startsWith("\uFEFF"));
                    org.junit.jupiter.api.Assertions.assertEquals(600,
                            body.lines().count() - 1); // Source data contains no embedded newlines.
                });
    }

    @Test void exportsExactlyTheFilteredDataset() throws Exception {
        mvc.perform(get("/api/companies/export.csv").param("scope", "filtered")
                        .param("state", "Tamil Nadu").param("status", "Active"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
                    org.junit.jupiter.api.Assertions.assertEquals(35, body.lines().count() - 1);
                });
    }

    @Test void filteredExportWithNoMatchesContainsOnlyHeader() throws Exception {
        mvc.perform(get("/api/companies/export.csv").param("scope", "filtered").param("state", "Atlantis"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
                    org.junit.jupiter.api.Assertions.assertEquals(1, body.lines().count());
                });
    }

    @Test void rejectsUnknownExportScope() throws Exception {
        mvc.perform(get("/api/companies/export.csv").param("scope", "unknown"))
                .andExpect(status().isBadRequest());
    }

    @Test void paginationDoesNotChangeSearchRanking() throws Exception {
        mvc.perform(get("/api/companies/search").param("query", "Manthan Logistics")
                        .param("page", "0").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].matchType").value("EXACT_NAME"));
        mvc.perform(get("/api/companies/search").param("query", "Manthan Logistics")
                        .param("page", "1").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].matchType").value("EXACT_NAME"));
    }
}
