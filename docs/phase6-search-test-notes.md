# Phase 6 dataset examples for search QA

The following queries are derived from names and identifiers in the supplied 600-record JSON catalogue. Misspellings are deliberate test inputs, not source data changes.

| Search input | Expected company/name | Expected match class |
|---|---|---|
| `Chandika Textiles Private Limited` | Chandika Textiles Private Limited | EXACT_NAME |
| `Chandkia Textiles` | Chandika Textiles Private Limited | FUZZY_NAME |
| `Bluepeka Infra India` | Bluepeak Infra India Limited (and same-name variants where present) | FUZZY_NAME |
| `Kaveriya Tradng India` | Kaveriya Trading India Private Limited | FUZZY_NAME |
| `Quilon Agro India` | Quillon Agro India Private Limited | FUZZY_NAME |
| `Manthan Logistcs` | Manthan Logistics Private Limited | FUZZY_NAME |
| `Everline Foods Pvt Ltd` | Quillon Agro India Private Limited | EXACT_FORMER_NAME |
| `Everlin Foods` | Quillon Agro India Private Limited | FUZZY_FORMER_NAME |
| `U63241UP2023PTC100000` | First source record | EXACT_IDENTIFIER |

The JUnit suite contains these examples. The test cases are written but not executed in this environment because Maven is unavailable.
