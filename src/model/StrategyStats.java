package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class StrategyStats {

    private final String strategyName;
    private final double equity;
    private final double returnPercent;
    private final double maxDrawdownPercent;
    private final double winRate;
    private final double sharpeRatio;
    private final int tradeCount;
    private final List<Double> equityCurve;

    public StrategyStats(String strategyName,
                         double equity,
                         double returnPercent,
                         double maxDrawdownPercent,
                         double winRate,
                         double sharpeRatio,
                         int tradeCount,
                         List<Double> equityCurve) {

        if (strategyName == null || strategyName.isBlank()) {
            throw new IllegalArgumentException(
                    "Numele strategiei nu poate fi null sau gol."
            );
        }

        if (!Double.isFinite(equity) || equity < 0) {
            throw new IllegalArgumentException(
                    "Equity trebuie sa fie finit si pozitiv sau zero."
            );
        }

        if (!Double.isFinite(returnPercent)) {
            throw new IllegalArgumentException(
                    "Randamentul procentual trebuie sa fie finit."
            );
        }

        if (!Double.isFinite(maxDrawdownPercent)
                || maxDrawdownPercent < 0
                || maxDrawdownPercent > 100) {
            throw new IllegalArgumentException(
                    "Max Drawdown trebuie sa fie intre 0 si 100."
            );
        }

        if (!Double.isFinite(winRate)
                || winRate < 0
                || winRate > 100) {
            throw new IllegalArgumentException(
                    "Win Rate trebuie sa fie intre 0 si 100."
            );
        }

        if (!Double.isFinite(sharpeRatio)) {
            throw new IllegalArgumentException(
                    "Sharpe Ratio trebuie sa fie finit."
            );
        }

        if (tradeCount < 0) {
            throw new IllegalArgumentException(
                    "Numarul de tranzactii nu poate fi negativ."
            );
        }

        if (equityCurve == null || equityCurve.isEmpty()) {
            throw new IllegalArgumentException(
                    "Istoricul equity nu poate fi null sau gol."
            );
        }

        double normalizedEquity = normalizeZero(equity);
        List<Double> normalizedCurve = new ArrayList<>(equityCurve.size());
        for (Double value : equityCurve) {
            if (value == null || !Double.isFinite(value) || value < 0.0) {
                throw new IllegalArgumentException(
                        "Istoricul equity trebuie sa contina doar valori finite si nenegative."
                );
            }
            normalizedCurve.add(normalizeZero(value));
        }

        if (Double.compare(normalizedCurve.get(normalizedCurve.size() - 1), normalizedEquity) != 0) {
            throw new IllegalArgumentException(
                    "Ultima valoare din istoric trebuie sa corespunda equity-ului curent."
            );
        }

        this.strategyName = strategyName;
        this.equity = normalizedEquity;
        this.returnPercent = normalizeZero(returnPercent);
        this.maxDrawdownPercent = normalizeZero(maxDrawdownPercent);
        this.winRate = normalizeZero(winRate);
        this.sharpeRatio = normalizeZero(sharpeRatio);
        this.tradeCount = tradeCount;
        this.equityCurve = List.copyOf(normalizedCurve);
    }

    private static double normalizeZero(double value) {
        return value + 0.0;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public double getEquity() {
        return equity;
    }

    public double getReturnPercent() {
        return returnPercent;
    }

    public double getMaxDrawdownPercent() {
        return maxDrawdownPercent;
    }

    public double getWinRate() {
        return winRate;
    }

    public double getSharpeRatio() {
        return sharpeRatio;
    }

    public int getTradeCount() {
        return tradeCount;
    }

    public List<Double> getEquityCurve() {
        return equityCurve;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        StrategyStats that = (StrategyStats) o;

        return Double.compare(equity, that.equity) == 0
                && Double.compare(returnPercent, that.returnPercent) == 0
                && Double.compare(maxDrawdownPercent, that.maxDrawdownPercent) == 0
                && Double.compare(winRate, that.winRate) == 0
                && Double.compare(sharpeRatio, that.sharpeRatio) == 0
                && tradeCount == that.tradeCount
                && Objects.equals(strategyName, that.strategyName)
                && Objects.equals(equityCurve, that.equityCurve);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                strategyName,
                equity,
                returnPercent,
                maxDrawdownPercent,
                winRate,
                sharpeRatio,
                tradeCount,
                equityCurve
        );
    }

    @Override
    public String toString() {
        return "StrategyStats{" +
                "strategyName='" + strategyName + '\'' +
                ", equity=" + equity +
                ", returnPercent=" + returnPercent +
                ", maxDrawdownPercent=" + maxDrawdownPercent +
                ", winRate=" + winRate +
                ", sharpeRatio=" + sharpeRatio +
                ", tradeCount=" + tradeCount +
                ", equityCurveSize=" + equityCurve.size() +
                '}';
    }
}
