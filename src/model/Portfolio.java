package model;

import java.util.ArrayList;
import java.util.List;

public final class Portfolio {

    private static final double EPSILON = 1e-9;

    // Starea financiara
    private final double initialCapital;
    private double cash;
    private long shares;
    private double averageEntryPrice;

    // Indicatorii de performanta
    private double peakEquity;
    private double maxDrawdownPercent;
    private final List<Double> equityCurve;

    // Statisticile tranzactiilor
    private int tradeCount;
    private int winningTrades;
    private int losingTrades;
    private int closedTrades;
    private double totalCommission;

    // Variabile pentru calcularea Sharpe Ratio
    private int returnCount;
    private double meanReturn;
    private double m2;

    public Portfolio(double initialCapital) {
        if (!Double.isFinite(initialCapital) || initialCapital <= 0) {
            throw new IllegalArgumentException(
                    "Capitalul initial trebuie sa fie finit si strict pozitiv."
            );
        }

        this.initialCapital = initialCapital;
        this.equityCurve = new ArrayList<>();

        reset();
    }

    public void reset() {
        this.cash = initialCapital;
        this.shares = 0;
        this.averageEntryPrice = 0.0;

        this.peakEquity = initialCapital;
        this.maxDrawdownPercent = 0.0;
        this.equityCurve.clear();

        this.tradeCount = 0;
        this.winningTrades = 0;
        this.losingTrades = 0;
        this.closedTrades = 0;
        this.totalCommission = 0.0;

        this.returnCount = 0;
        this.meanReturn = 0.0;
        this.m2 = 0.0;
    }

    public void applySignal(Signal signal,
                            double executionPrice,
                            double commissionRate,
                            double slippageRate) {

        if (signal == null) {
            throw new IllegalArgumentException(
                    "Semnalul nu poate fi null."
            );
        }

        requireValidPrice(executionPrice);

        if (!Double.isFinite(commissionRate)
                || commissionRate < 0
                || commissionRate >= 1) {
            throw new IllegalArgumentException(
                    "Comisionul trebuie sa fie in intervalul [0, 1)."
            );
        }

        if (!Double.isFinite(slippageRate)
                || slippageRate < 0
                || slippageRate >= 1) {
            throw new IllegalArgumentException(
                    "Slippage-ul trebuie sa fie in intervalul [0, 1)."
            );
        }

        switch (signal.getAction()) {
            case BUY -> buy(
                    signal.getAllocation(),
                    executionPrice,
                    commissionRate,
                    slippageRate
            );

            case SELL -> sell(
                    signal.getAllocation(),
                    executionPrice,
                    commissionRate,
                    slippageRate
            );

            case HOLD -> {
                // Nu executam nicio tranzactie.
            }
        }
    }

    private void buy(double allocation, double price, double commissionRate, double slippageRate) {

        if (cash <= EPSILON) {
            return;
        }

        double budget = cash * allocation;

        double buyPrice = price * (1.0 + slippageRate);
        double unitCost = buyPrice * (1.0 + commissionRate);

        requireValidPrice(unitCost);

        long quantity = (long) Math.floor(budget / unitCost);

        if (quantity <= 0) {
            return;
        }

        long newShares = Math.addExact(shares, quantity);

        double transactionValue = quantity * buyPrice;
        double commission = transactionValue * commissionRate;
        double totalCost = transactionValue + commission;

        if (!Double.isFinite(totalCost)
                || totalCost > budget + EPSILON) {
            return;
        }

        double previousCost = shares * averageEntryPrice;

        double newAverageEntryPrice =
                (previousCost + totalCost) / newShares;

        requireValidPrice(newAverageEntryPrice);

        averageEntryPrice = newAverageEntryPrice;
        shares = newShares;
        cash = Math.max(0.0, cash - totalCost);

        if (cash < EPSILON) {
            cash = 0.0;
        }

        totalCommission += commission;
        tradeCount++;
    }

    private void sell(double allocation, double price, double commissionRate, double slippageRate) {

        if (shares == 0) {
            return;
        }

        long quantity = allocation == 1.0 ? shares : (long) Math.floor(shares * allocation);

        if (quantity <= 0) {
            return;
        }

        double sellPrice = price * (1.0 - slippageRate);

        requireValidPrice(sellPrice);

        double transactionValue = quantity * sellPrice;
        double commission = transactionValue * commissionRate;
        double netRevenue = transactionValue - commission;

        double acquisitionCost = quantity * averageEntryPrice;
        double profit = netRevenue - acquisitionCost;

        if (!Double.isFinite(cash + netRevenue)
                || !Double.isFinite(profit)) {
            throw new ArithmeticException(
                    "Rezultat numeric invalid la vanzare."
            );
        }

        cash += netRevenue;
        shares -= quantity;

        totalCommission += commission;
        tradeCount++;
        closedTrades++;

        if (profit > EPSILON) {
            winningTrades++;
        } else if (profit < -EPSILON) {
            losingTrades++;
        }

        if (shares == 0) {
            averageEntryPrice = 0.0;
        }
    }

    public double calculateEquity(double currentPrice) {
        requireValidPrice(currentPrice);

        double equity = cash + shares * currentPrice;

        if (!Double.isFinite(equity)) {
            throw new ArithmeticException(
                    "Valoarea equity nu este finita."
            );
        }

        return equity;
    }

    public void markToMarket(double closePrice) {
        double equity = calculateEquity(closePrice);

        double previousEquity = equityCurve.isEmpty()
                ? initialCapital
                : equityCurve.get(equityCurve.size() - 1);

        if (previousEquity > 0.0) {
            double currentReturn =
                    (equity - previousEquity) / previousEquity;

            updateReturnStatistics(currentReturn);
        }

        equityCurve.add(equity);

        peakEquity = Math.max(peakEquity, equity);

        double currentDrawdown =
                (peakEquity - equity) / peakEquity * 100.0;

        maxDrawdownPercent = Math.max(
                maxDrawdownPercent,
                currentDrawdown
        );
    }

    private void updateReturnStatistics(double currentReturn) {
        if (!Double.isFinite(currentReturn)) {
            throw new ArithmeticException(
                    "Randamentul periodic nu este finit."
            );
        }

        int newCount = returnCount + 1;

        double delta = currentReturn - meanReturn;
        double newMean = meanReturn + delta / newCount;
        double delta2 = currentReturn - newMean;
        double newM2 = m2 + delta * delta2;

        if (!Double.isFinite(newMean) || !Double.isFinite(newM2)) {
            throw new ArithmeticException(
                    "Statisticile randamentelor nu sunt finite."
            );
        }

        returnCount = newCount;
        meanReturn = newMean;
        m2 = newM2;
    }

    private double calculateReturnPercent(double equity) {
        return (equity - initialCapital)
                / initialCapital * 100.0;
    }

    private double calculateWinRate() {
        if (closedTrades == 0) {
            return 0.0;
        }

        return (double) winningTrades / closedTrades * 100.0;
    }

    private double calculateSharpeRatio() {
        if (returnCount < 2) {
            return 0.0;
        }

        double variance = m2 / (returnCount - 1);
        if (!Double.isFinite(variance) || variance <= 0.0) {
            return 0.0;
        }

        double standardDeviation = Math.sqrt(variance);
        double scale = Math.max(1.0, Math.abs(meanReturn));
        if (!Double.isFinite(standardDeviation) || standardDeviation <= EPSILON * scale) {
            return 0.0;
        }

        double sharpeRatio = meanReturn / standardDeviation;
        return Double.isFinite(sharpeRatio) ? sharpeRatio : 0.0;
    }

    public PortfolioView toView() {
        return new PortfolioView(cash, shares, averageEntryPrice);
    }

    public StrategyStats toStats(String strategyName) {
        if (equityCurve.isEmpty()) {
            return new StrategyStats(strategyName, initialCapital, 0.0, 0.0,
                             0.0, 0.0, 0, List.of(initialCapital));
        }

        double equity = equityCurve.get(equityCurve.size() - 1);

        return new StrategyStats(strategyName, equity, calculateReturnPercent(equity), maxDrawdownPercent,
                calculateWinRate(), calculateSharpeRatio(), tradeCount, equityCurve
        );
    }

    private static void requireValidPrice(double price) {
        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException(
                    "Pretul trebuie sa fie finit si strict pozitiv."
            );
        }
    }

    public double getInitialCapital() {
        return initialCapital;
    }

    public double getTotalCommission() {
        return totalCommission;
    }

    public int getWinningTrades() {
        return winningTrades;
    }

    public int getLosingTrades() {
        return losingTrades;
    }

    public int getClosedTrades() {
        return closedTrades;
    }

    public int getTradeCount() {
        return tradeCount;
    }
}
