# Phase 6 — Advanced company search

## Implementation

- Search-only normalization lowercases text, normalizes punctuation/spacing, and expands common legal abbreviations (`Pvt` → `Private`, `Ltd` → `Limited`). Original source values remain unchanged.
- The registered company name and every former name are searched independently.
- Company identifiers are compared only by exact or substring matching. No similarity algorithm is applied to identifiers.
- Apache Commons Text `JaroWinklerSimilarity` and `LevenshteinDistance` are combined for fuzzy company-name comparisons.
- Fuzzy comparison also checks short windows of the normalized name. A secondary comparison form removes a recognized legal suffix for matching only; it never alters displayed data.
- Queries shorter than five alphanumeric characters do not use fuzzy matching.

## Ranking

1. Exact identifier
2. Exact registered name
3. Exact former name
4. Registered-name prefix
5. Former-name prefix
6. Partial registered name
7. Partial former name
8. Partial identifier
9. Fuzzy registered name
10. Fuzzy former name

Within a fuzzy tier, higher similarity scores rank first. Equal-ranked records retain source order. Similar or repeated company names are not merged.

## Thresholds

| Query length (alphanumeric characters) | Minimum score |
|---|---:|
| 5 | 0.94 |
| 6–8 | 0.91 |
| 9–12 | 0.89 |
| 13+ | 0.87 |

The thresholds are conservative starting values, not a claim of statistically validated precision/recall. They must be calibrated using labelled real-dataset query examples during QA. Queries shorter than five characters use exact/prefix/substring matching only.

## Result explanation

`CompanyResult` includes `matchType`, `matchedField`, `matchedValue`, and `matchScore` (0–1). Non-fuzzy matches have score 1.0. Match types distinguish registered name, former name, identifier, and fuzzy matching.

## Validation status

JUnit tests have been added for exact registered names, former names, identifiers, fuzzy spelling, short-query safeguards, normalization, and preservation of similarly named records. They have not been executed in this environment because Maven is not installed/available. Threshold tuning remains pending execution against a labelled query set.
