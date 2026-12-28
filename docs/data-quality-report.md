# Company dataset data-quality report

- Source: `companies.csv`
- Source records: 600
- JSON records: 600
- Count validation: PASS
- Unique company numbers: 600
- Duplicate company numbers: 0
- Missing company names: 0
- Companies with former names: 90
- Unique states: 10
- Unique statuses: 4
- Unique registered names: 424
- Repeated-name groups: 132

## Columns

| Source column | Type | Example | Application mapping | Issues |
|---|---|---|---|---|
| `company_number` | String | U63241UP2023PTC100000 | `companyNumber` | 0 missing |
| `name` | String | Chandika Textiles Private Limited | `companyName` | 0 missing |
| `old_name` | String (optional) | Everline Foods Pvt Ltd | `previousNames[]` | 510 missing |
| `state` | String | Uttar Pradesh | `state` | 0 missing |
| `incorporated` | ISO date | 2023-07-22 | `incorporationDate` | 0 missing |
| `status` | String | Strike Off | `status` | 0 missing |
| `paid_up_capital_inr` | Integer | 14200000 | `paidUpCapitalInr` | 0 missing |

## State counts

- Delhi: 70
- Gujarat: 67
- Karnataka: 62
- Kerala: 52
- Maharashtra: 60
- Rajasthan: 65
- Tamil Nadu: 52
- Telangana: 45
- Uttar Pradesh: 70
- West Bengal: 57

## Status counts

- Active: 339
- Amalgamated: 91
- Strike Off: 85
- Under Liquidation: 85

## Interpretation and limitations

- `company_number` is retained as a string. The source does not label it explicitly as CIN or LLPIN.
- No CIN, LLPIN, company type, or registered office columns are present. Do not infer these fields.
- Repeated registered names are retained as separate records; identifiers distinguish them.
- Empty former names are represented as an empty array.
- Original CSV was read only and was not modified.
