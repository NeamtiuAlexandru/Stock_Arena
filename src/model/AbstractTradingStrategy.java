package model;

import java.util.ArrayDeque;


public abstract class AbstractTradingStrategy implements TradingStrategy {

    private final String name;
    protected AbstractTradingStrategy(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Numele strategiei nu poate fi null sau gol.");
        }
        this.name = name;
    }

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public final Signal onCandle(Candle current, PortfolioView portfolio) {
        if (current == null || portfolio == null) {
            throw new IllegalArgumentException("Lumanarea si portofoliul nu pot fi null.");
        }

        Signal signal = evaluateCandle(current, portfolio);
        if (signal == null) {
            throw new IllegalStateException("Strategia " + name + " a returnat un semnal null.");
        }
        return signal;
    }

    protected abstract Signal evaluateCandle(Candle current, PortfolioView portfolio);


    @Override
    public abstract void reset();


    protected static void pushToWindow(ArrayDeque<Double> window, double value, int maxSize) {
        if(!Double.isFinite(value)){
            throw new IllegalArgumentException("Valorile nu sunt finite");
        }
        if (window == null) {
            throw new IllegalArgumentException("Fereastra nu poate fi null.");
        }
        if (maxSize < 1) {
            throw new IllegalArgumentException("Dimensiunea maxima a ferestrei trebuie sa fie >= 1.");
        }
        while (window.size() >= maxSize) {
            window.removeFirst();
        }
        window.addLast(value);
    }


    protected static double calculateMean(ArrayDeque<Double> values) {
        requireNonEmpty(values);
        double sum = 0.0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.size();
    }

    protected static double calculateRecentMean(ArrayDeque<Double> values, int count) {
        requireNonEmpty(values);
        if (count < 1 || count > values.size()) {
            throw new IllegalArgumentException(
                    "Numarul de valori recente trebuie sa fie intre 1 si dimensiunea ferestrei."
            );
        }
        int skipCount = values.size() - count;
        int index = 0;
        double sum = 0.0;
        for (double value : values) {
            if (index >= skipCount) {
                sum += value;
            }
            index++;
        }
        return sum / count;
    }

    protected static double calculateStdDev(ArrayDeque<Double> values, double mean) {
        requireNonEmpty(values);
        double varianceSum = 0.0;
        for (double value : values) {
            double diff = value - mean;
            varianceSum += diff * diff;
        }
        return Math.sqrt(varianceSum / values.size());
    }

    protected static double findMax(ArrayDeque<Double> values) {
        requireNonEmpty(values);
        double max = Double.NEGATIVE_INFINITY;
        for (double value : values) {
            if (value > max) {
                max = value;
            }
        }
        return max;
    }


    protected static double findMin(ArrayDeque<Double> values) {
        requireNonEmpty(values);
        double min = Double.POSITIVE_INFINITY;
        for (double value : values) {
            if (value < min) {
                min = value;
            }
        }
        return min;
    }

    private static void requireNonEmpty(ArrayDeque<Double> values) {
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Fereastra de valori nu poate fi null sau goala.");
        }
    }
}
