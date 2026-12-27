package model;

import java.util.ArrayDeque;

public final class SmaCrossoverStrategy implements TradingStrategy {

    private static final String NAME = "Trend Following (SMA)";
    private static final int DEFAULT_SHORT_PERIOD = 5;
    private static final int DEFAULT_LONG_PERIOD = 20;

    private final int shortPeriod;
    private final int longPeriod;
    private final ArrayDeque<Double> closeHistory;

    public SmaCrossoverStrategy() {
        this(DEFAULT_SHORT_PERIOD, DEFAULT_LONG_PERIOD);
    }

    public SmaCrossoverStrategy(int shortPeriod, int longPeriod) {
        if (shortPeriod < 1 || longPeriod <= shortPeriod) {
            throw new IllegalArgumentException(
                    "Perioade SMA invalide: trebuie shortPeriod >= 1 si longPeriod > shortPeriod."
            );
        }
        this.shortPeriod = shortPeriod;
        this.longPeriod = longPeriod;
        this.closeHistory = new ArrayDeque<>(longPeriod);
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

        if (closeHistory.size() == longPeriod) {
            closeHistory.removeFirst();
        }
        closeHistory.addLast(current.getClose());

        if (closeHistory.size() < longPeriod) {
            return Signal.hold();
        }

        double longSum = 0.0;
        double shortSum = 0.0;
        int skipCount = longPeriod - shortPeriod;
        int index = 0;

        for (double close : closeHistory) {
            longSum += close;
            if (index >= skipCount) {
                shortSum += close;
            }
            index++;
        }

        double shortSma = shortSum / shortPeriod;
        double longSma = longSum / longPeriod;

        if (shortSma > longSma && !portfolio.hasPosition()) {
            return Signal.buy(1.0, "SMA scurt peste SMA lung");
        }
        if (shortSma < longSma && portfolio.hasPosition()) {
            return Signal.sell(1.0, "SMA scurt sub SMA lung");
        }
        return Signal.hold();
    }

    @Override
    public void reset() {
        closeHistory.clear();
    }
}
