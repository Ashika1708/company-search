package com.companysearch.service;

import com.companysearch.model.Company;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvExportServiceTest {
    private final CsvExportService service = new CsvExportService();

    @Test
    void exportsUtf8BomAndAllSourceColumns() {
        byte[] bytes = service.export(List.of(company("Normal Company Private Limited", List.of(), "Tamil Nadu")));
        String csv = new String(bytes, StandardCharsets.UTF_8);
        assertTrue(csv.startsWith("\uFEFF"));
        assertTrue(csv.contains("company_number,name,old_name,state,incorporated,status,paid_up_capital_inr"));
    }

    @Test
    void escapesCommasQuotesAndEmbeddedNewlines() throws Exception {
        Company company = company("Acme, \"India\" Limited\nSouth", List.of("Old, \"Name\""), "Tamil Nadu");
        List<org.apache.commons.csv.CSVRecord> rows = parse(service.export(List.of(company)));
        assertEquals(1, rows.size());
        assertEquals("Acme, \"India\" Limited\nSouth", rows.get(0).get("name"));
        assertEquals("Old, \"Name\"", rows.get(0).get("old_name"));
    }

    @Test
    void neutralizesFormulaLikeUntrustedText() throws Exception {
        Company company = company(" =HYPERLINK(\"https://bad.example\")", List.of("+SUM(1,2)", "-cmd", "@formula"), "Tamil Nadu");
        List<org.apache.commons.csv.CSVRecord> rows = parse(service.export(List.of(company)));
        assertTrue(rows.get(0).get("name").startsWith("'"));
        assertTrue(rows.get(0).get("old_name").contains("'+SUM(1,2)"));
        assertTrue(rows.get(0).get("old_name").contains("'-cmd"));
        assertTrue(rows.get(0).get("old_name").contains("'@formula"));
    }

    @Test
    void preservesIdentifiersAsTextAndDoesNotAlterNumericCapital() throws Exception {
        Company company = company("Company", List.of(), "Tamil Nadu");
        List<org.apache.commons.csv.CSVRecord> rows = parse(service.export(List.of(company)));
        assertEquals("U12345TN2020PTC123456", rows.get(0).get("company_number"));
        assertEquals("14200000", rows.get(0).get("paid_up_capital_inr"));
    }

    @Test
    void emptyResultsStillProduceHeaderOnlyCsv() throws Exception {
        List<org.apache.commons.csv.CSVRecord> rows = parse(service.export(List.of()));
        assertTrue(rows.isEmpty());
    }

    private List<org.apache.commons.csv.CSVRecord> parse(byte[] bytes) throws Exception {
        String csv = new String(bytes, StandardCharsets.UTF_8).substring(1); // remove UTF-8 BOM
        try (CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(new StringReader(csv))) {
            return parser.getRecords();
        }
    }

    private Company company(String name, List<String> oldNames, String state) {
        return new Company("id-1", "U12345TN2020PTC123456", name, oldNames, state,
                LocalDate.of(2020, 1, 1), "Active", new BigDecimal("14200000"));
    }
}
