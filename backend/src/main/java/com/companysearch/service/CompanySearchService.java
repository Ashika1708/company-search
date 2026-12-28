package com.companysearch.service;

import com.companysearch.dto.AppliedFilters;
import com.companysearch.dto.CompanyResult;
import com.companysearch.dto.CompanySearchResponse;
import com.companysearch.model.Company;
import com.companysearch.repository.InMemoryCompanyCatalogue;
import com.companysearch.search.CompanyNameNormalizer;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CompanySearchService {
    private static final int FUZZY_MIN_QUERY_LENGTH = 5;
    private static final JaroWinklerSimilarity JARO_WINKLER = new JaroWinklerSimilarity();
    private static final LevenshteinDistance LEVENSHTEIN = new LevenshteinDistance();

    private final InMemoryCompanyCatalogue catalogue;
    private final CompanyFilterService filterService;

    public CompanySearchService(InMemoryCompanyCatalogue catalogue, CompanyFilterService filterService) {
        this.catalogue = catalogue;
        this.filterService = filterService;
    }

    public CompanySearchResponse search(String query, String state, String status, int page, int size) {
        String q = query == null ? "" : query.trim();
        List<CompanyResult> matches = catalogue.findAll().stream()
                .map(company -> match(company, q))
                .filter(result -> result != null)
                .sorted(Comparator.comparingInt((CompanyResult r) -> priority(r.matchType()))
                        .thenComparing(CompanyResult::matchScore, Comparator.reverseOrder()))
                .toList();

        List<Company> filteredCompanies = filterService.apply(
                matches.stream().map(CompanyResult::company).toList(), state, status);
        Set<String> filteredIds = filteredCompanies.stream().map(Company::id).collect(Collectors.toSet());
        List<CompanyResult> filtered = matches.stream()
                .filter(result -> filteredIds.contains(result.company().id())).toList();

        long total = filtered.size();
        int from = (int) Math.min((long) page * size, total);
        int to = Math.min(from + size, filtered.size());
        int pages = (int) Math.ceil((double) total / size);
        return new CompanySearchResponse(filtered.subList(from, to), total, page, size, pages,
                page + 1 < pages, page > 0 && total > 0,
                new AppliedFilters(emptyToNull(q), emptyToNull(state), emptyToNull(status)));
    }

    public List<Company> findForExport(String query, String state, String status) {
        String q = query == null ? "" : query.trim();
        List<CompanyResult> ranked = catalogue.findAll().stream().map(c -> match(c, q))
                .filter(r -> r != null)
                .sorted(Comparator.comparingInt((CompanyResult r) -> priority(r.matchType()))
                        .thenComparing(CompanyResult::matchScore, Comparator.reverseOrder())).toList();
        return filterService.apply(ranked.stream().map(CompanyResult::company).toList(), state, status);
    }

    private CompanyResult match(Company company, String query) {
        if (query.isEmpty()) return result(company, "BROWSE", null, null, 1.0);

        String normalizedQuery = CompanyNameNormalizer.normalize(query);
        String compactQuery = CompanyNameNormalizer.compact(query);
        String number = CompanyNameNormalizer.compact(company.companyNumber());

        // Identifiers are strictly exact/substring matched. They are never fuzzy matched.
        if (!compactQuery.isEmpty() && number.equals(compactQuery))
            return result(company, "EXACT_IDENTIFIER", "companyNumber", company.companyNumber(), 1.0);

        String registered = CompanyNameNormalizer.normalize(company.companyName());
        if (registered.equals(normalizedQuery))
            return result(company, "EXACT_NAME", "companyName", company.companyName(), 1.0);

        for (String previous : company.previousNames()) {
            if (CompanyNameNormalizer.normalize(previous).equals(normalizedQuery))
                return result(company, "EXACT_FORMER_NAME", "previousNames", previous, 1.0);
        }

        if (registered.startsWith(normalizedQuery))
            return result(company, "NAME_PREFIX", "companyName", company.companyName(), 1.0);

        for (String previous : company.previousNames()) {
            if (CompanyNameNormalizer.normalize(previous).startsWith(normalizedQuery))
                return result(company, "FORMER_NAME_PREFIX", "previousNames", previous, 1.0);
        }

        if (registered.contains(normalizedQuery))
            return result(company, "PARTIAL_NAME", "companyName", company.companyName(), 1.0);

        for (String previous : company.previousNames()) {
            if (CompanyNameNormalizer.normalize(previous).contains(normalizedQuery))
                return result(company, "PARTIAL_FORMER_NAME", "previousNames", previous, 1.0);
        }

        if (compactQuery.length() >= 3 && number.contains(compactQuery))
            return result(company, "PARTIAL_IDENTIFIER", "companyNumber", company.companyNumber(), 1.0);

        double bestScore = 0.0;
        String bestField = null;
        String bestValue = null;
        if (compactQuery.length() >= FUZZY_MIN_QUERY_LENGTH) {
            List<String> registeredForms = CompanyNameNormalizer.fuzzyForms(company.companyName());
            for (String candidate : registeredForms) {
                double score = fuzzyScore(compactQuery, candidate);
                if (score > bestScore) {
                    bestScore = score;
                    bestField = "companyName";
                    bestValue = company.companyName();
                }
            }
            for (String previous : company.previousNames()) {
                for (String candidate : CompanyNameNormalizer.fuzzyForms(previous)) {
                    double score = fuzzyScore(compactQuery, candidate);
                    if (score > bestScore) {
                        bestScore = score;
                        bestField = "previousNames";
                        bestValue = previous;
                    }
                }
            }
        }

        double threshold = thresholdFor(compactQuery.length());
        if (bestScore >= threshold) {
            String type = "previousNames".equals(bestField) ? "FUZZY_FORMER_NAME" : "FUZZY_NAME";
            return result(company, type, bestField, bestValue, bestScore);
        }
        return null;
    }

    private double fuzzyScore(String query, String candidate) {
        double best = similarity(query, candidate);
        // Compare query to same-length windows so a misspelt partial name can match
        // a longer registered name without making short queries overly permissive.
        int min = Math.max(4, query.length() - 1);
        int max = Math.min(candidate.length(), query.length() + 1);
        for (int length = min; length <= max; length++) {
            for (int start = 0; start + length <= candidate.length(); start++) {
                best = Math.max(best, similarity(query, candidate.substring(start, start + length)));
            }
        }
        return best;
    }

    private double similarity(String left, String right) {
        if (left.equals(right)) return 1.0;
        double jaro = JARO_WINKLER.apply(left, right);
        int distance = LEVENSHTEIN.apply(left, right);
        double edit = 1.0 - ((double) distance / Math.max(left.length(), right.length()));
        // Jaro-Winkler handles transpositions; edit similarity prevents weak prefix-only matches.
        return Math.min(jaro, edit + 0.08);
    }

    private double thresholdFor(int length) {
        if (length <= 5) return 0.94;
        if (length <= 8) return 0.91;
        if (length <= 12) return 0.89;
        return 0.87;
    }

    private int priority(String matchType) {
        return switch (matchType) {
            case "EXACT_IDENTIFIER" -> 0;
            case "EXACT_NAME" -> 1;
            case "EXACT_FORMER_NAME" -> 2;
            case "NAME_PREFIX" -> 3;
            case "FORMER_NAME_PREFIX" -> 4;
            case "PARTIAL_NAME" -> 5;
            case "PARTIAL_FORMER_NAME" -> 6;
            case "PARTIAL_IDENTIFIER" -> 7;
            case "FUZZY_NAME" -> 8;
            case "FUZZY_FORMER_NAME" -> 9;
            default -> 10;
        };
    }

    private CompanyResult result(Company company, String type, String field, String value, double score) {
        return new CompanyResult(company, type, field, value, score);
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
