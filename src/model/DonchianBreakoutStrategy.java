package model;

import java.util.ArrayDeque;

public final class DonchianBreakoutStrategy extends AbstractTradingStrategy {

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
        super("Donchian Breakout (" + entryPeriod + "/" + exitPeriod + ")");

        if (entryPeriod < 1 || exitPeriod < 1) {
            throw new IllegalArgumentException(
                    "Perioadele Donchian trebuie sa fie >= 1."
            );
        }

        this.entryPeriod = entryPeriod;
        this.exitPeriod = exitPeriod;
        this.recentHighs = new ArrayDeque<>(entryPeriod);
        this.recentLows = new ArrayDeque<>(exitPeriod);

        reset();
    }

    @Override
    protected Signal evaluateCandle(Candle current, PortfolioView portfolio) {
        double close = current.getClose();
        Signal signal = Signal.hold();

        // Evaluam semnalul inainte sa adaugam lumanarea curenta,
        // astfel incat high/low curent sa nu blocheze detectia breakout-ului.
        if (!portfolio.hasPosition() && recentHighs.size() == entryPeriod) {
            double highestHigh = findMax(recentHighs);

            if (close > highestHigh) {
                signal = Signal.buy(1.0, "Breakout peste canalul Donchian");
            }
        } else if (portfolio.hasPosition() && recentLows.size() == exitPeriod) {
            double lowestLow = findMin(recentLows);

            if (close < lowestLow) {
                signal = Signal.sell(1.0, "Breakdown sub canalul Donchian");
            }
        }

        // Actualizam ferestrele cu maximele si minimele lumanarii curente.
        pushToWindow(recentHighs, current.getHigh(), entryPeriod);
        pushToWindow(recentLows, current.getLow(), exitPeriod);

        return signal;
    }

    @Override
    public void reset() {
        recentHighs.clear();
        recentLows.clear();
    }
}
