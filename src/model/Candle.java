package model;
import java.time.LocalDateTime;
import java.util.Objects;

public final class Candle {
    private final LocalDateTime timeStamp;
    private final double open;
    private final double high;
    private final double low;
    private final double close;
    private final double volume;

    public Candle(LocalDateTime timeStamp, double open, double high, double low, double close, double volume) {
        if (timeStamp == null) {
            throw new IllegalArgumentException("Timestamp-ul nu poate fi null.");
        }
        if (!Double.isFinite(open) || !Double.isFinite(high) || !Double.isFinite(low) || !Double.isFinite(close) || !Double.isFinite(volume)) {
            throw new IllegalArgumentException("Valorile numerice trebuie sa fie finite.");
        }
        if (open <= 0 || high <= 0 || low <= 0 || close <= 0 || volume < 0) {
            throw new IllegalArgumentException("Preturile trebuie sa fie > 0, iar volumul >= 0.");
        }
        if (high < low || high < Math.max(open, close) || low > Math.min(open, close)) {
            throw new IllegalArgumentException("Inconsistenta OHLC: high/low nu incadreaza open/close.");
        }
        this.timeStamp = timeStamp;
        this.close = close;
        this.high = high;
        this.open = open;
        this.low = low;
        this.volume = volume;
    }

    public LocalDateTime getTimeStamp() {
        return this.timeStamp;
    }

    public double getOpen() {
        return this.open;
    }

    public double getClose() {
        return this.close;
    }

    public double getHigh() {
        return this.high;
    }

    public double getLow() {
        return this.low;
    }

    public double getVolume() {
        return this.volume;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Candle candle = (Candle) o;
        return Double.compare(open, candle.open) == 0 && Double.compare(high, candle.high) == 0 && Double.compare(low, candle.low) == 0 && Double.compare(close, candle.close) == 0 && Double.compare(volume, candle.volume) == 0 && Objects.equals(timeStamp, candle.timeStamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timeStamp, open, high, low, close, volume);
    }

    @Override
    public String toString() {
        return "Candle{" +
                "timeStamp=" + timeStamp +
                ", open=" + open +
                ", high=" + high +
                ", low=" + low +
                ", close=" + close +
                ", volume=" + volume +
                '}';
    }
}
