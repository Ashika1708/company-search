# Phase 6 implementation report — Advanced search

## Delivered

- Search-only name normalization for case, punctuation, repeated whitespace, and common legal suffix abbreviations.
- Registered-name and former-name matching.
- Exact and partial company-number matching without approximate identifier matching.
- Fuzzy matching using Apache Commons Text Jaro-Winkler and Levenshtein similarity.
- Conservative minimum query length and length-dependent thresholds.
- Stable ranking by the documented match priority, then descending similarity score within fuzzy tiers.
- Explicit match explanation fields (`matchType`, `matchedField`, `matchedValue`, `matchScore`).
- JUnit tests covering exact name, former name, exact identifier, five typo examples, fuzzy former-name matching, short-query safeguards, normalization, and repeated-name preservation.

## Data safeguards

- No source company names, previous names, identifiers, or other dataset values are rewritten.
- Legal suffix removal is used only as a secondary fuzzy comparison form.
- CIN/LLPIN/company-number fields are never sent through fuzzy matching. The supplied field remains named `companyNumber` because the CSV does not explicitly label it CIN or LLPIN.
- Repeated company names remain separate records and are ranked independently.

## Verification status

- The 600-record JSON catalogue was re-read and its record count confirmed.
- Dataset-derived expected examples were checked for presence in the actual JSON catalogue.
- Maven/JUnit execution and Java compilation were **not run**: Maven is not installed/available in the execution environment, and the attempted package installation timed out.
- Fuzzy thresholds are documented as initial conservative thresholds. They are not claimed to be statistically calibrated; precision/recall tuning requires executing a labelled QA set against the Java implementation.

## Remaining before acceptance

1. Install Maven 3.9.x on the developer machine.
2. Run `mvn clean test` from `backend/`.
3. Fix any compile/test failures and rerun.
4. Review false positives and false negatives with a labelled set of actual company queries.
