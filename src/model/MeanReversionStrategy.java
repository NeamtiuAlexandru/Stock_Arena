package model;

import java.util.ArrayDeque;

public final class MeanReversionStrategy implements TradingStrategy {

    private static final String NAME = "Mean Reversion";
    private static final int DEFAULT_PERIOD = 20;
    private static final double DEFAULT_STD_DEV_MULTIPLIER = 2.0;
    private static final double EPSILON = 1e-9;

    private final int period;
    private final double stdDevMultiplier;
    private final ArrayDeque<Double> closeHistory;

    public MeanReversionStrategy() {
        this(DEFAULT_PERIOD, DEFAULT_STD_DEV_MULTIPLIER);
    }

    public MeanReversionStrategy(int period, double stdDevMultiplier) {
        if (period < 2) {
            throw new IllegalArgumentException("Perioada trebuie sa fie >= 2.");
        }
        if (!Double.isFinite(stdDevMultiplier) || stdDevMultiplier <= 0.0) {
            throw new IllegalArgumentException(
                    "Multiplicatorul deviatiei standard trebuie sa fie finit si > 0."
            );
        }
        this.period = period;
        this.stdDevMultiplier = stdDevMultiplier;
        this.closeHistory = new ArrayDeque<>(period);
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
        if (closeHistory.size() == period) {
            closeHistory.removeFirst();
        }
        closeHistory.addLast(close);

        if (closeHistory.size() < period) {
            return Signal.hold();
        }

        double sum = 0.0;
        for (double value : closeHistory) {
            sum += value;
        }
        double mean = sum / period;

        double varianceSum = 0.0;
        for (double value : closeHistory) {
            double diff = value - mean;
            varianceSum += diff * diff;
        }
        double stdDev = Math.sqrt(varianceSum / period);
        if (stdDev <= EPSILON) {
            return Signal.hold();
        }

        double lowerBand = mean - stdDevMultiplier * stdDev;

        if (!portfolio.hasPosition() && close <= lowerBand) {
            return Signal.buy(1.0, "Pret sub banda inferioara (Mean Reversion)");
        }
        if (portfolio.hasPosition() && close >= mean) {
            return Signal.sell(1.0, "Pret revenit la medie (Mean Reversion)");
        }
        return Signal.hold();
    }

    @Override
    public void reset() {
        closeHistory.clear();
    }
}
