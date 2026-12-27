package model;

public final class BuyAndHoldStrategy implements TradingStrategy {

    private static final String NAME = "Buy & Hold";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public Signal onCandle(Candle current, PortfolioView portfolio) {
        if (current == null || portfolio == null) {
            throw new IllegalArgumentException("Lumanarea si portofoliul nu pot fi null.");
        }

        if (!portfolio.hasPosition()) {
            return Signal.buy(1.0, "Cumparare initiala Buy & Hold");
        }
        return Signal.hold();
    }

    @Override
    public void reset() {
        // Strategia este fara stare interna.
    }
}
