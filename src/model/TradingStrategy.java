package model;

/**
 * Un contract comun pe care fiecare strategie din arena il implementeaza.
 * ArenaEngine apeleaza aceste metode pentru fiecare strategie, fara sa stie concret ce strategie este.
 * Strategiile primesc candle-uri unul cate unul, in ordine cronologica, niciodata toate deodata; daca o strategie
 * are nevoie de candle-uri din trecut, le stocheaza ea.
 */
public interface TradingStrategy {

    /**
     * Returneaza numele strategiei pentru afisarea in leaderboard si legenda graficului.
     * Regula: trebuie sa fie unic, niciodata null, si sa nu se schimbe intr-un run.
     *
     * @return   numele (de ex: Mean Reversion)
     */
    String getName();

    /**
     * Primeste cel mai nou candle si snapshot-ul portofoliului strategiei, apoi decide urmatorul semnal.
     * Apelata o singura data per candle, in ordine cronologica.
     * BUY: allocation = procent din cash-ul disponibil (0.5 = 50% din cash).
     * SELL: allocation = procent din actiunile detinute, rotunjit in jos la actiuni intregi (1.0 = vinde tot).
     *
     * @param current     cel mai recent candle (niciodata null)
     * @param portfolio   snapshot read-only al portofoliului corespunzator acestei strategii (niciodata null)
     * @return   decizia, niciodata null; daca nu se face nicio actiune, returneaza {@link Signal#hold()}
     */
    Signal onCandle(Candle current, PortfolioView portfolio);

    /**
     * Reseteaza starea interna a strategiei (buffere de preturi, medii mobile, flag-uri).
     * Apelata cand user-ul incarca un nou CSV sau apasa butonul Reset din UI.
     * Regula: dupa reset(), strategia se comporta identic cu una nou creata.
     */
    void reset();
}
