package com.companysearch.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Company fields mapped only from columns present in the supplied CSV. */
public record Company(
        String id,
        String companyNumber,
        String companyName,
        List<String> previousNames,
        String state,
        LocalDate incorporationDate,
        String status,
        BigDecimal paidUpCapitalInr
) {
    public Company {
        previousNames = previousNames == null ? List.of() : List.copyOf(previousNames);
    }
}
