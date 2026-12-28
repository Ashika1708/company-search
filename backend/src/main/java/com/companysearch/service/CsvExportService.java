package com.companysearch.service;

import com.companysearch.model.Company;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Exports the supplied catalogue/search result without changing its order or contents. */
@Service
public class CsvExportService {
    private static final String[] HEADERS = {
            "company_number", "name", "old_name", "state", "incorporated", "status", "paid_up_capital_inr"
    };

    public byte[] export(List<Company> companies) {
        try (StringWriter writer = new StringWriter();
             CSVPrinter csv = new CSVPrinter(writer, CSVFormat.DEFAULT.builder().setHeader(HEADERS).get())) {
            for (Company company : companies) {
                csv.printRecord(
                        safeText(company.companyNumber()),
                        safeText(company.companyName()),
                        safeText(String.join(" | ", company.previousNames())),
                        safeText(company.state()),
                        company.incorporationDate() == null ? "" : company.incorporationDate().toString(),
                        safeText(company.status()),
                        company.paidUpCapitalInr() == null ? "" : company.paidUpCapitalInr().toPlainString()
                );
            }
            csv.flush();
            // Excel-compatible UTF-8 BOM. Commons CSV handles commas, quotes and embedded newlines.
            return ("\uFEFF" + writer).getBytes(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to generate CSV export", ex);
        }
    }

    /** Prefix formula-like untrusted text so spreadsheet applications treat it as text. */
    private String safeText(String value) {
        if (value == null || value.isEmpty()) return "";
        String firstNonWhitespace = value.stripLeading();
        if (!firstNonWhitespace.isEmpty() && "=+-@".indexOf(firstNonWhitespace.charAt(0)) >= 0) {
            return "'" + value;
        }
        return value;
    }
}
