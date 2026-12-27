package model;

import java.util.ArrayDeque;

public final class DefensiveTrailingStopStrategy implements TradingStrategy {

    private static final String NAME = "Defensive Trailing Stop";
    private static final int DEFAULT_TREND_PERIOD = 15;
    private static final double DEFAULT_TRAILING_STOP_PERCENT = 0.05;

    private final int trendPeriod;
    private final double trailingStopPercent;
    private final ArrayDeque<Double> closeHistory;
    private double highestPriceSinceEntry;
    private boolean stoppedOut;

    public DefensiveTrailingStopStrategy() {
        this(DEFAULT_TREND_PERIOD, DEFAULT_TRAILING_STOP_PERCENT);
    }

    public DefensiveTrailingStopStrategy(int trendPeriod, double trailingStopPercent) {
        if (trendPeriod < 2) {
            throw new IllegalArgumentException("Perioada de trend trebuie sa fie >= 2.");
        }
        if (!Double.isFinite(trailingStopPercent)
                || trailingStopPercent <= 0.0
                || trailingStopPercent >= 1.0) {
            throw new IllegalArgumentException(
                    "Procentul de trailing stop trebuie sa fie finit si in intervalul (0, 1)."
            );
        }
        this.trendPeriod = trendPeriod;
        this.trailingStopPercent = trailingStopPercent;
        this.closeHistory = new ArrayDeque<>(trendPeriod);
        this.highestPriceSinceEntry = 0.0;
        this.stoppedOut = false;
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
        if (closeHistory.size() == trendPeriod) {
            closeHistory.removeFirst();
        }
        closeHistory.addLast(close);

        double sma = 0.0;
        boolean hasEnoughHistory = closeHistory.size() == trendPeriod;
        if (hasEnoughHistory) {
            double sum = 0.0;
            for (double value : closeHistory) {
                sum += value;
            }
            sma = sum / trendPeriod;
        }

        if (portfolio.hasPosition()) {
            if (highestPriceSinceEntry == 0.0) {
                highestPriceSinceEntry = Math.max(portfolio.getAverageEntryPrice(), close);
            } else {
                highestPriceSinceEntry = Math.max(highestPriceSinceEntry, close);
            }

            if (close <= highestPriceSinceEntry * (1.0 - trailingStopPercent)) {
                highestPriceSinceEntry = 0.0;
                stoppedOut = true;
                return Signal.sell(1.0, "Trailing stop declansat");
            }
            return Signal.hold();
        }

        highestPriceSinceEntry = 0.0;

        if (!hasEnoughHistory) {
            return Signal.hold();
        }

        if (stoppedOut) {
            if (close <= sma) {
                stoppedOut = false;
            }
            return Signal.hold();
        }

        if (close > sma) {
            highestPriceSinceEntry = close;
            return Signal.buy(1.0, "Intrare pe trend ascendent cu trailing stop");
        }

        return Signal.hold();
    }

    @Override
    public void reset() {
        closeHistory.clear();
        highestPriceSinceEntry = 0.0;
        stoppedOut = false;
    }
}
