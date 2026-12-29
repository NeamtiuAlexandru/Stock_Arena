package model;

import java.util.ArrayDeque;

public final class SmaCrossoverStrategy extends AbstractTradingStrategy {

    private static final int DEFAULT_SHORT_PERIOD = 20;
    private static final int DEFAULT_LONG_PERIOD = 50;

    private final int shortPeriod;
    private final int longPeriod;
    private final ArrayDeque<Double> closeHistory;

    private double previousShortSma;
    private double previousLongSma;
    private boolean initialized;

    public SmaCrossoverStrategy() {
        this(DEFAULT_SHORT_PERIOD, DEFAULT_LONG_PERIOD);
    }

    public SmaCrossoverStrategy(int shortPeriod, int longPeriod) {
        super("Trend Following (SMA " + shortPeriod + "/" + longPeriod + ")");

        if (shortPeriod < 1 || longPeriod <= shortPeriod) {
            throw new IllegalArgumentException(
                    "Perioade SMA invalide: shortPeriod >= 1 si longPeriod > shortPeriod."
            );
        }

        this.shortPeriod = shortPeriod;
        this.longPeriod = longPeriod;
        this.closeHistory = new ArrayDeque<>(longPeriod);

        reset();
    }

    @Override
    protected Signal evaluateCandle(Candle current, PortfolioView portfolio) {
        pushToWindow(closeHistory, current.getClose(), longPeriod);

        // Asteptam suficiente lumanari pentru calcularea mediilor.
        if (closeHistory.size() < longPeriod) {
            return Signal.hold();
        }

        double shortSma = calculateRecentMean(closeHistory, shortPeriod);
        double longSma = calculateMean(closeHistory);

        // Initializam prima pereche de medii mobile valide.
        if (!initialized) {
            previousShortSma = shortSma;
            previousLongSma = longSma;
            initialized = true;

            return Signal.hold();
        }

        Signal signal = Signal.hold();

        // Intersectare ascendenta - BUY
        if (previousShortSma <= previousLongSma && shortSma > longSma && !portfolio.hasPosition()) {

            signal = Signal.buy(1.0, "Short SMA crossed above Long SMA");
        }

        // Intersectare descendenta - SELL
        else if (previousShortSma >= previousLongSma && shortSma < longSma && portfolio.hasPosition()) {

            signal = Signal.sell(1.0, "Short SMA crossed below Long SMA");
        }

        // Memoram mediile pentru urmatoarea lumanare.
        previousShortSma = shortSma;
        previousLongSma = longSma;

        return signal;
    }

    @Override
    public void reset() {
        closeHistory.clear();
        previousShortSma = 0.0;
        previousLongSma = 0.0;
        initialized = false;
    }
}