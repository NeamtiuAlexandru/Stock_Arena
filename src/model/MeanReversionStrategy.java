package model;

import java.util.ArrayDeque;

public final class MeanReversionStrategy extends AbstractTradingStrategy {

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
        super("Mean Reversion (SMA " + period + ", " + stdDevMultiplier + "x StdDev)");

        if (period < 2) {
            throw new IllegalArgumentException(
                    "Perioada trebuie sa fie >= 2."
            );
        }

        if (!Double.isFinite(stdDevMultiplier) || stdDevMultiplier <= 0.0) {
            throw new IllegalArgumentException(
                    "Multiplicatorul deviatiei standard trebuie sa fie finit si > 0."
            );
        }

        this.period = period;
        this.stdDevMultiplier = stdDevMultiplier;
        this.closeHistory = new ArrayDeque<>(period);

        reset();
    }

    @Override
    protected Signal evaluateCandle(Candle current, PortfolioView portfolio) {
        double close = current.getClose();

        pushToWindow(closeHistory, close, period);

        // Asteptam suficiente lumanari pentru calcularea mediei si deviatiei standard.
        if (closeHistory.size() < period) {
            return Signal.hold();
        }

        double mean = calculateMean(closeHistory);
        double stdDev = calculateStdDev(closeHistory, mean);

        // Ignoram pietele complet plate pentru a evita semnale false.
        if (stdDev <= EPSILON) {
            return Signal.hold();
        }

        double lowerBand = mean - stdDevMultiplier * stdDev;

        // Cumparam cand pretul scade sub banda inferioara.
        if (!portfolio.hasPosition() && close <= lowerBand) {
            return Signal.buy(1.0, "Pret sub banda inferioara (Mean Reversion)");
        }

        // Vindem cand pretul revine la medie.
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
