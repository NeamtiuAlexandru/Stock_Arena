# Contributing to Stock_Arena

Workflow and conventions for two-person parallel development on `Stock_Arena`.

## Branching Strategy

- `main`: Integration branch. Must always compile cleanly with `javac`.
- `feature/<short-name>`: New features or modules (e.g., `feature/csv-feed`, `feature/equity-chart`).
- `fix/<short-name>`: Bug fixes (e.g., `fix/drawdown-calc`).

Always branch off `main` and merge back via Pull Request after a quick review by your teammate.

## Commit Guidelines

Use concise, imperative commit messages scoped to the layer being changed:

- `feat(model): add TradingStrategy and Signal contracts`
- `feat(view): implement EquityChartPanel grid and curves`
- `fix(controller): prevent duplicate timer ticks on reset`
- `docs: update CSV validation notes`

Keep commits focused and atomic. Never commit build outputs (`out/`, `*.class`), IDE metadata (`.idea/`, `*.iml`), or large raw datasets.

## Collaboration Workflow (Contract-First)

To minimize merge conflicts when working in parallel across layers:

1. **Define shared `src/model` contracts on `main` first**
   Agree on and merge shared immutable data types and interfaces in `src/model` before splitting engine and UI work.

2. **Develop layers independently**
   Keep simulation and strategy logic (`src/model`) decoupled from Swing rendering (`src/view`) and coordination (`src/controller`) via immutable state snapshots so both sides can progress in parallel.

3. **Verify before merging**
   Ensure the project compiles cleanly with `javac` and validate changes against `data/sample.csv` before opening a Pull Request.

## Technical Guardrails

- **100% Vanilla Java**: Do not introduce external JARs, Maven/Gradle dependencies, or third-party libraries.
- **Thread safety**: Never mutate simulation state from the Swing Event Dispatch Thread (EDT), and never update Swing components directly from the simulation thread. Pass immutable state snapshots across threads.
- **Line endings**: Preserve `LF` (`\n`) line endings as configured in `.gitattributes`.
