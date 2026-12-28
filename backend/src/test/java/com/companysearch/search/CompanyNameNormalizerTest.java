package com.companysearch.search;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CompanyNameNormalizerTest {
    @Test void ignoresCaseAndPunctuation() {
        assertEquals(CompanyNameNormalizer.normalize("ABC Pvt. Ltd."),
                CompanyNameNormalizer.normalize("abc private limited"));
    }

    @Test void coreComparisonOmitsRecognizedLegalSuffixOnlyForSearch() {
        assertEquals("chandika textiles", CompanyNameNormalizer.core("Chandika Textiles Private Limited"));
        assertEquals("chandika textiles private", CompanyNameNormalizer.normalize("Chandika Textiles Private Limited"));
    }

    @Test void preservesDistinctWords() {
        assertNotEquals(CompanyNameNormalizer.normalize("Bluepeak Infra"),
                CompanyNameNormalizer.normalize("Bluepeak Infra India"));
    }
}
