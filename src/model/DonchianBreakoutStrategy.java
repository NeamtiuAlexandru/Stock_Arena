package model;

import java.util.ArrayDeque;

public final class DonchianBreakoutStrategy implements TradingStrategy {

    private static final String NAME = "Donchian Breakout";
    private static final int DEFAULT_ENTRY_PERIOD = 20;
    private static final int DEFAULT_EXIT_PERIOD = 10;

    private final int entryPeriod;
    private final int exitPeriod;
    private final ArrayDeque<Double> recentHighs;
    private final ArrayDeque<Double> recentLows;

    public DonchianBreakoutStrategy() {
        this(DEFAULT_ENTRY_PERIOD, DEFAULT_EXIT_PERIOD);
    }

    public DonchianBreakoutStrategy(int entryPeriod, int exitPeriod) {
        if (entryPeriod < 1 || exitPeriod < 1) {
            throw new IllegalArgumentException(
                    "Perioadele Donchian trebuie sa fie >= 1."
            );
        }
        this.entryPeriod = entryPeriod;
        this.exitPeriod = exitPeriod;
        this.recentHighs = new ArrayDeque<>(entryPeriod);
        this.recentLows = new ArrayDeque<>(exitPeriod);
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public Signal onCandle(Candle current, PortfolioView portfolio) {
        if (current == null || portfolio == null) {
            throw new IllegalArgumentException("Lumanarea si portofoliul nu pot fi null.");
        }

        double close = current.getClose();
        Signal signal = Signal.hold();

        if (!portfolio.hasPosition() && recentHighs.size() == entryPeriod) {
            double highestHigh = Double.NEGATIVE_INFINITY;
            for (double high : recentHighs) {
                if (high > highestHigh) {
                    highestHigh = high;
                }
            }
            if (close > highestHigh) {
                signal = Signal.buy(1.0, "Breakout peste canalul Donchian");
            }
        } else if (portfolio.hasPosition() && recentLows.size() == exitPeriod) {
            double lowestLow = Double.POSITIVE_INFINITY;
            for (double low : recentLows) {
                if (low < lowestLow) {
                    lowestLow = low;
                }
            }
            if (close < lowestLow) {
                signal = Signal.sell(1.0, "Breakdown sub canalul Donchian");
            }
        }

        if (recentHighs.size() == entryPeriod) {
            recentHighs.removeFirst();
        }
        recentHighs.addLast(current.getHigh());

        if (recentLows.size() == exitPeriod) {
            recentLows.removeFirst();
        }
        recentLows.addLast(current.getLow());

        return signal;
    }

    @Override
    public void reset() {
        recentHighs.clear();
        recentLows.clear();
    }
}
