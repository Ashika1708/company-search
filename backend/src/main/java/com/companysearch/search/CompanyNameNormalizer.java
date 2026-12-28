package com.companysearch.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Search-only normalization. Original company names are never modified. */
public final class CompanyNameNormalizer {
    private static final Pattern NON_ALNUM = Pattern.compile("[^\\p{L}\\p{N}]+", Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern SPACES = Pattern.compile("\\s+");
    private static final List<String> LEGAL_SUFFIXES = List.of(
            "private limited", "public limited", "limited liability partnership",
            "pvt ltd", "pvt limited", "private ltd", "public ltd", "pvt", "ltd", "limited", "llp", "incorporated", "inc"
    );

    private CompanyNameNormalizer() { }

    public static String normalize(String value) {
        if (value == null) return "";
        String text = value.toLowerCase(Locale.ROOT).trim();
        text = text.replaceAll("\\bpvt\\.?\\b", "private")
                   .replaceAll("\\bltd\\.?\\b", "limited")
                   .replaceAll("\\bco\\.?\\b", "company")
                   .replace('&', ' ');
        text = NON_ALNUM.matcher(text).replaceAll(" ");
        return SPACES.matcher(text).replaceAll(" ").trim();
    }

    public static String compact(String value) {
        return normalize(value).replace(" ", "");
    }

    /** A secondary comparison form that omits only recognized legal suffix tokens. */
    public static String core(String value) {
        String normalized = normalize(value);
        for (String suffix : LEGAL_SUFFIXES) {
            String normalizedSuffix = normalize(suffix);
            if (normalized.endsWith(" " + normalizedSuffix)) {
                return normalized.substring(0, normalized.length() - normalizedSuffix.length()).trim();
            }
            if (normalized.equals(normalizedSuffix)) return "";
        }
        return normalized;
    }

    public static List<String> fuzzyForms(String value) {
        String full = compact(value);
        String core = compact(core(value));
        List<String> forms = new ArrayList<>();
        if (!full.isEmpty()) forms.add(full);
        if (!core.isEmpty() && !forms.contains(core)) forms.add(core);
        return forms;
    }
}
