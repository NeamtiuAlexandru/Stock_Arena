package controller;

import model.ArenaSnapshot;

/**
 * Contractul dintre SimulationController si interfata grafica.
 * Controller-ul apeleaza aceste metode doar pe EDT (prin SwingUtilities.invokeLater),
 * deci implementarea poate modifica direct componentele Swing.
 */
public interface ArenaView {

    /**
     * Afiseaza starea simularii dupa o lumanare (clasament, lumanarea curenta, tick).
     *
     * @param snapshot starea imutabila a arenei; niciodata null
     */
    void showSnapshot(ArenaSnapshot snapshot);

    /**
     * Afiseaza un mesaj de eroare pentru utilizator.
     *
     * @param errorMessage textul erorii; niciodata null
     */
    void showError(String errorMessage);

    /**
     * Anunta daca simularea ruleaza sau nu, ca butoanele Play/Pause/Step sa fie (de)activate.
     *
     * @param running true daca simularea ruleaza automat
     */
    void showRunning(boolean running);

    /**
     * Anunta ca simularea a fost resetata la inceput; graficele si clasamentul trebuie golite.
     */
    void showReset();
}
