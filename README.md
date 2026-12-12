# Stock_Arena

A head-to-head trading strategy simulation arena built in 100% Vanilla Java. Multiple distinct trading strategies consume the same OHLCV candle stream from CSV files concurrently with identical initial capital, competing live in a custom Swing and AWT `Graphics2D` interface.

## Technical Constraints

- **100% Vanilla Java**: Standard JDK only — zero external libraries, zero third-party frameworks.
- **UI**: Java Swing with custom rendering via AWT `Graphics2D`.
- **Architecture**: Strict MVC separation with the Strategy Pattern, immutable state objects, and thread-safe isolation between the simulation engine and the Swing Event Dispatch Thread (EDT).

## Architecture (MVC) & Directory Structure

`Stock_Arena` separates domain simulation from presentation using immutable state snapshots:

- **`src/model`**: Domain entities, trading strategy contracts, market data feed, portfolio accounting, and the simulation engine.
- **`src/controller`**: Coordinates user commands (Play/Pause/Step/Reset, playback speed, commission and slippage settings) and dispatches immutable state snapshots to the UI.
- **`src/view`**: Custom Swing components and `Graphics2D` charts (overlaid equity curves, asset price chart, leaderboard, simulation controls) rendered safely on the EDT from immutable snapshots.

```text
Stock_Arena/
├── data/
│   ├── README.md          # Expected CSV format and validation rules
│   └── sample.csv         # Synthetic 10-row OHLCV dataset for quick testing
├── src/
│   ├── model/             # Domain models, strategies, market feed, portfolio, engine
│   ├── controller/        # Simulation controller and thread-safe UI dispatch
│   └── view/              # Custom Swing / Graphics2D panels and controls
├── .gitattributes
├── .gitignore
├── CONTRIBUTING.md
└── README.md
```

## Strategies & Performance Metrics

### Trading Strategies
- **Buy & Hold** — Baseline passive benchmark holding from the first candle.
- **Trend Following (SMA)** — Moving-average crossover trend strategy.
- **Mean Reversion** — Counter-trend entries on deviations from recent price equilibrium.
- **Donchian Breakout** — Channel breakout strategy based on rolling N-period highs and lows.
- **Defensive Trailing Stop** — Trend participation paired with dynamic trailing stop-loss protection.

### Performance Metrics
- **Return %**: Total percentage gain or loss relative to initial capital.
- **Max Drawdown %**: Largest peak-to-trough equity decline over the run.
- **Win Rate**: Percentage of closed trades with positive net PnL.
- **Sharpe Ratio**: Risk-adjusted return computed from periodic equity returns.
- **Live Equity Curves & Friction**: Overlaid real-time equity curves with configurable commission and slippage.

## Build & Run

### Requirements
- Standard JDK (JDK 17+ recommended; project is configured for OpenJDK 27).
- No build tool or external dependencies required.

### IntelliJ IDEA
1. Open the `Stock_Arena` directory in IntelliJ IDEA.
2. Verify `src` is marked as **Sources Root** and the compiler output path is set to `out/`.
3. Select a configured JDK under **Project Structure > Project > SDK**.
4. Run the application entry point (`Main`) directly from the IDE.

### Command Line (`javac` / `java`)

**Linux / macOS:**
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out Main
```

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $sources
java -cp out Main
```

## Documentation

- [CSV Data Format & Sample Dataset](data/README.md)
- [Contributing Guide](CONTRIBUTING.md)