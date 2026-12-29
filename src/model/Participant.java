package model;

public final class Participant {

    private final TradingStrategy strategy;
    private final Portfolio portfolio;
    private Signal lastSignal;

    public Participant(TradingStrategy strategy, double initialCapital) {
        this(requireValidStrategy(strategy), new Portfolio(initialCapital));
    }

    public Participant(TradingStrategy strategy, Portfolio portfolio) {
        this.strategy = requireValidStrategy(strategy);
        if (portfolio == null) {
            throw new IllegalArgumentException("Portofoliul nu poate fi null.");
        }
        this.portfolio = portfolio;
        this.lastSignal = Signal.hold();
    }

    private static TradingStrategy requireValidStrategy(TradingStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Strategia nu poate fi null.");
        }
        String name = strategy.getName();
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Numele strategiei nu poate fi null sau gol.");
        }
        return strategy;
    }

    public Signal processCandle(Candle candle, double commissionRate, double slippageRate) {
        if (candle == null) {
            throw new IllegalArgumentException("Lumanarea nu poate fi null.");
        }
        if (!Double.isFinite(commissionRate) || commissionRate < 0.0 || commissionRate >= 1.0) {
            throw new IllegalArgumentException("Comisionul trebuie sa fie in intervalul [0, 1).");
        }
        if (!Double.isFinite(slippageRate) || slippageRate < 0.0 || slippageRate >= 1.0) {
            throw new IllegalArgumentException("Slippage-ul trebuie sa fie in intervalul [0, 1).");
        }

        Signal signal = strategy.onCandle(candle, portfolio.toView());
        if (signal == null) {
            throw new IllegalStateException(
                    "Strategia " + strategy.getName() + " a returnat un semnal null."
            );
        }

        double closePrice = candle.getClose();
        portfolio.applySignal(signal, closePrice, commissionRate, slippageRate);
        portfolio.markToMarket(closePrice);
        this.lastSignal = signal;
        return signal;
    }

    public void reset() {
        strategy.reset();
        portfolio.reset();
        this.lastSignal = Signal.hold();
    }

    public String getName() {
        return strategy.getName();
    }

    public TradingStrategy getStrategy() {
        return strategy;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public PortfolioView getPortfolioView() {
        return portfolio.toView();
    }

    public StrategyStats getStats() {
        return portfolio.toStats(strategy.getName());
    }

    public Signal getLastSignal() {
        return lastSignal;
    }

    // Actualizeaza semnalul aflat in asteptare pentru urmatoarea lumanare.
    public void setLastSignal(Signal signal) {
        if (signal == null) {
            throw new IllegalArgumentException("Semnalul nu poate fi null.");
        }
        this.lastSignal = signal;
    }

    @Override
    public String toString() {
        return "Participant{" +
                "name='" + strategy.getName() + '\'' +
                ", lastSignal=" + lastSignal +
                ", portfolio=" + portfolio.toView() +
                '}';
    }
}
