package model;

import java.util.ArrayDeque;

public final class DefensiveTrailingStopStrategy extends AbstractTradingStrategy {

    private static final int DEFAULT_TREND_PERIOD = 20;
    private static final double DEFAULT_TRAILING_STOP_PERCENT = 0.1;

    private final int trendPeriod;
    private final double trailingStopPercent;
    private final ArrayDeque<Double> closeHistory;

    private double highestPriceSinceEntry;
    private boolean stoppedOut;

    public DefensiveTrailingStopStrategy() {
        this(DEFAULT_TREND_PERIOD, DEFAULT_TRAILING_STOP_PERCENT);
    }

    public DefensiveTrailingStopStrategy(int trendPeriod, double trailingStopPercent) {
        super("Defensive Trailing SMA " + trendPeriod
                + " with a stop " + trailingStopPercent * 100 + "%");

        if (trendPeriod < 2) {
            throw new IllegalArgumentException(
                    "Perioada de trend trebuie sa fie >= 2."
            );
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

        reset();
    }

    @Override
    protected Signal evaluateCandle(Candle current, PortfolioView portfolio) {
        double close = current.getClose();

        pushToWindow(closeHistory, close, trendPeriod);

        // Verificam daca avem o pozitie activa.
        if (portfolio.hasPosition()) {

            // Actualizam pretul maxim de la intrarea in pozitie.
            if (highestPriceSinceEntry == 0.0) {
                highestPriceSinceEntry = Math.max(
                        portfolio.getAverageEntryPrice(), close
                );
            } else {
                highestPriceSinceEntry = Math.max(
                        highestPriceSinceEntry, close
                );
            }

            // pragul de vanzare.
            double stopPrice = highestPriceSinceEntry
                    * (1.0 - trailingStopPercent);

            if (close <= stopPrice) {
                stoppedOut = true;

                return Signal.sell(1.0, "Trailing stop declansat");
            }

            return Signal.hold();
        }

        // Nu mai avem o pozitie activa.
        highestPriceSinceEntry = 0.0;

        // Asteptam suficiente lumanari pentru calcularea SMA.
        if (closeHistory.size() < trendPeriod) {
            return Signal.hold();
        }

        double sma = calculateMean(closeHistory);

        // Prevenim reintrarea imediata dupa declansarea trailing stop-ului.
        if (stoppedOut) {
            if (close <= sma) {
                stoppedOut = false;
            }

            return Signal.hold();
        }

        // Intram in pozitie daca pretul este peste SMA.
        if (close > sma) {
            return Signal.buy(1.0, "Pretul de inchidere este peste SMA");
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