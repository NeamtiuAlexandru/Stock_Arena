# Market Data Format

`Stock_Arena` reads OHLCV market data from plain CSV files using comma `,` as the field separator and `.` as the decimal separator.

## Expected CSV Schema

The first row must be the exact header:

```text
Timestamp,Open,High,Low,Close,Volume
```

### Column Specification & Validation Rules

All constraints below match `model.Candle` (`src/model/Candle.java`):

| Column | Format / Type | Constraints |
| :--- | :--- | :--- |
| `Timestamp` | ISO-8601 `YYYY-MM-DDTHH:MM:SS` (compatible with `LocalDateTime.parse`) | Non-null; `CsvMarketFeed` deduplicates timestamps and sorts rows chronologically |
| `Open` | Finite floating-point number | `> 0` |
| `High` | Finite floating-point number | `> 0`, `High >= Low`, `High >= max(Open, Close)` |
| `Low` | Finite floating-point number | `> 0`, `Low <= min(Open, Close)` |
| `Close` | Finite floating-point number | `> 0` |
| `Volume` | Non-negative integer (`long`) | `>= 0` |

## Sample Dataset

`data/sample.csv` contains 10 synthetic daily OHLCV rows formatted to pass `Candle` validation immediately. Use it for quick smoke tests of CSV loading, strategy signals, and chart rendering.

For large historical datasets, keep CSV files local — `.gitignore` ignores `data/*.csv` while keeping `data/sample.csv` tracked.
