package model;

import java.util.Objects;

/**
 * Un snapshot imutabil, read-only, al portofoliului unei strategii la un moment dat, creat de motorul de simulare ArenaEngine.
 * Toate atributele sunt finite si >= 0; daca nu exista nicio pozitie activa, atunci averageEntryPrice = 0.
 * Este transmis fiecarei strategii prin
 * {@link TradingStrategy#onCandle} pentru a decide urmatorul {@link Signal}.
 */
public final class PortfolioView {
    private final double cash;
    private final double shares;
    private final double averageEntryPrice;

    /**
     * Creeaza un snapshot nou al portofoliului si valideaza toate valorile primite.
     * Valorile de -0.0 sunt normalizate la +0.0.
     *
     * @param cash              banii disponibili; finit si >= 0
     * @param shares            cantitatea detinuta din activ; finita si >= 0 (poate fi fractionara, ex. 0.25 AAPL)
     * @param averageEntryPrice pretul mediu platit pe unitate pentru pozitia curenta;
     *                          0 daca shares = 0, altfel > 0
     * @throws IllegalArgumentException daca o valoare nu este finita sau este negativa,
     *                                  sau daca averageEntryPrice nu respecta regula fata de shares
     */
    public PortfolioView(double cash, double shares, double averageEntryPrice) {
        if (!(Double.isFinite(cash) && Double.isFinite(shares) && Double.isFinite(averageEntryPrice))) {
            throw new IllegalArgumentException("Valorile trebuie sa fie finite.");
        }
        if (cash < 0 || shares < 0 || averageEntryPrice < 0) {
            throw new IllegalArgumentException("Valorile nu pot fi < 0.");
        }
        if (shares == 0 && averageEntryPrice != 0) {
            throw new IllegalArgumentException("Pentru shares = 0, averageEntryPrice trebuie sa fie 0.");
        }
        if (shares != 0 && averageEntryPrice == 0) {
            throw new IllegalArgumentException("Pentru shares > 0, averageEntryPrice trebuie sa fie > 0");
        }

        this.cash = normalizeZero(cash);
        this.shares = normalizeZero(shares);
        this.averageEntryPrice = normalizeZero(averageEntryPrice);
    }

    private static double normalizeZero(double x) {
        return x + 0.0;   //transformam valorile de -0.0 in +0.0 pentru a nu avea inconsistente
    }

    public double getCash() {
        return cash;
    }

    public double getShares() {
        return shares;
    }

    public double getAverageEntryPrice() {
        return averageEntryPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PortfolioView that = (PortfolioView) o;
        return Double.compare(cash, that.cash) == 0 && Double.compare(shares, that.shares) == 0 && Double.compare(averageEntryPrice, that.averageEntryPrice) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cash, shares, averageEntryPrice);
    }

    @Override
    public String toString() {
        return "PortfolioView{" +
                "cash=" + cash +
                ", shares=" + shares +
                ", averageEntryPrice=" + averageEntryPrice +
                '}';
    }

    private static void requireValidPrice(double currentPrice) {
        if (!Double.isFinite(currentPrice) || currentPrice <= 0) {
            throw new IllegalArgumentException("Pretul nu este valid: " + currentPrice + ".");
        }
    }

    public boolean hasPosition() {
        return shares > 0;
    }

    /**
     * Returneaza valoarea pozitiei curente la pretul dat
     *
     * @param currentPrice variabila care indica pretul curent al activului
     * @return             valoarea pozitiei; 0 daca nu exista niciuna
     * @throws IllegalArgumentException daca currentPrice este invalid (infinit, NaN sau <= 0)
     */
    public double getPositionValue(double currentPrice) {
        requireValidPrice(currentPrice);
        return shares * currentPrice;
    }

    /**
     * Returneaza valoarea totala a portofoliului relativa la pretul curent
     *
     * @param currentPrice variabila care indica pretul curent al activului
     * @return             cash + valoarea pozitiei
     * @throws IllegalArgumentException daca currentPrice este invalid (infinit, NaN sau <= 0)
     */
    public double getTotalEquity(double currentPrice) {
        requireValidPrice(currentPrice);
        return cash + this.getPositionValue(currentPrice);
    }
}
