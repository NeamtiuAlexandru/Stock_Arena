package model;

public final class BuyAndHoldStrategy extends AbstractTradingStrategy {

    public BuyAndHoldStrategy() {
        super("Buy and Hold");
    }

    @Override
    protected Signal evaluateCandle(Candle current, PortfolioView portfolio) {
        if (!portfolio.hasPosition()) {
            return Signal.buy(1.0, "Buy and Hold");
        }
        return Signal.hold();
    }

    @Override
    public void reset() {
    }
}
