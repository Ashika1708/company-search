package com.companysearch.data;

import com.companysearch.model.Company;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Converts the supplied UTF-8 CSV into the runtime JSON catalogue. */
public final class CsvToJsonConverter {
    private static final List<String> REQUIRED_HEADERS = List.of(
            "company_number", "name", "old_name", "state",
            "incorporated", "status", "paid_up_capital_inr");

    private CsvToJsonConverter() {}

    public static void main(String[] args) throws Exception {
        Path input = args.length > 0 ? Path.of(args[0]) : Path.of("../data/source/companies.csv");
        Path output = args.length > 1
                ? Path.of(args[1])
                : Path.of("src/main/resources/data/companies.json");
        convert(input, output);
    }

    public static void convert(Path input, Path output) throws IOException {
        List<Company> companies = new ArrayList<>();
        Set<String> identifiers = new HashSet<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();

        try (BufferedReader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8)) {
            // Strip a UTF-8 BOM before Commons CSV reads the header.
            reader.mark(1);
            if (reader.read() != '\uFEFF') reader.reset();
            try (CSVParser parser = format.parse(reader)) {
            List<String> headers = new ArrayList<>(parser.getHeaderNames());
            if (!headers.containsAll(REQUIRED_HEADERS)) {
                throw new IllegalArgumentException("CSV is missing required headers. Found: " + headers);
            }

            for (CSVRecord row : parser) {
                String companyNumber = value(row, "company_number");
                String companyName = value(row, "name");
                String state = value(row, "state");
                String status = value(row, "status");
                if (companyNumber.isBlank() || companyName.isBlank() || state.isBlank() || status.isBlank()) {
                    throw new IllegalArgumentException("Required value missing at CSV record " + row.getRecordNumber());
                }
                if (!identifiers.add(companyNumber)) {
                    throw new IllegalArgumentException("Duplicate company_number: " + companyNumber);
                }

                LocalDate incorporated;
                try {
                    incorporated = LocalDate.parse(value(row, "incorporated"));
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("Invalid incorporation date at CSV record " + row.getRecordNumber(), ex);
                }

                String oldName = value(row, "old_name");
                List<String> previousNames = oldName.isBlank() ? List.of() : List.of(oldName);
                BigDecimal capital = new BigDecimal(value(row, "paid_up_capital_inr"));

                companies.add(new Company(
                        stableId(companyNumber), companyNumber, companyName,
                        previousNames, state, incorporated, status, capital));
            }
            }
        }

        Files.createDirectories(output.getParent());
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            mapper.writeValue(writer, companies);
        }

        // Read back the generated file and compare counts before reporting success.
        Company[] roundTrip = mapper.readValue(output.toFile(), Company[].class);
        if (roundTrip.length != companies.size()) {
            throw new IllegalStateException("JSON validation failed: source=" + companies.size()
                    + ", JSON=" + roundTrip.length);
        }
        System.out.printf("Conversion validated: %d CSV records -> %d JSON records%n",
                companies.size(), roundTrip.length);
    }

    private static String value(CSVRecord row, String column) {
        return row.isMapped(column) ? row.get(column).trim() : "";
    }

    private static String stableId(String companyNumber) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(companyNumber.getBytes(StandardCharsets.UTF_8));
            return "company-" + HexFormat.of().formatHex(digest).substring(0, 16);
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
