package model;

public interface MarketFeed {
    boolean hasNext();

    Candle nextCandle();

    void reset();

    int getTotalCandles();

    String getSourceName();
}
