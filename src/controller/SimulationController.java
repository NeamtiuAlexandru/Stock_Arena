package controller;

import model.ArenaEngine;
import model.ArenaSnapshot;
import model.CsvMarketFeed;
import model.MarketFeed;
import model.Participant;
import model.TradingStrategy;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Leaga modelul (ArenaEngine) de interfata grafica (ArenaView).
 * Toate operatiile asupra motorului ruleaza pe un singur thread de fundal (executor),
 * deci se executa una cate una, in ordine, iar interfata nu se blocheaza niciodata.
 * Rezultatele sunt trimise catre View doar pe EDT, prin SwingUtilities.invokeLater.
 */
public final class SimulationController {

    private static final int DEFAULT_DELAY_MS = 100;

    // Campurile de mai jos sunt folosite DOAR pe thread-ul executor-ului.
    private ArenaEngine engine;
    private MarketFeed marketFeed;
    private ScheduledFuture<?> simulationTask;
    private int delay;

    private final ArenaView view;
    private final ScheduledExecutorService executor;

    // Scris pe thread-ul executor-ului, citit pe EDT => volatile.
    private volatile boolean running;

    public SimulationController(ArenaView view) {
        if (view == null) {
            throw new IllegalArgumentException("View-ul nu poate fi null.");
        }

        this.view = view;
        this.executor = Executors.newSingleThreadScheduledExecutor();
        this.engine = null;
        this.marketFeed = null;
        this.simulationTask = null;
        this.delay = DEFAULT_DELAY_MS;
        this.running = false;
    }

    public void loadCsv(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Calea catre fisierul CSV nu poate fi null.");
        }
        if (running) {
            reportError("Opreste simularea inainte de a incarca un fisier nou.");
            return;
        }

        executor.execute(() -> {
            try {
                marketFeed = new CsvMarketFeed(path);
                engine = null;
            } catch (IOException e) {
                reportError("Fisierul nu a putut fi citit: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                reportError("Fisier CSV invalid: " + e.getMessage());
            }
        });
    }

    public void initializeArena(List<TradingStrategy> strategies,
                                double initialCapital,
                                double commissionRate,
                                double slippageRate) {
        if (strategies == null || strategies.isEmpty()) {
            throw new IllegalArgumentException("Trebuie selectata cel putin o strategie.");
        }
        if (running) {
            reportError("Opreste simularea inainte de a reinitializa arena.");
            return;
        }

        List<TradingStrategy> selectedStrategies = List.copyOf(strategies);

        executor.execute(() -> {
            if (marketFeed == null) {
                reportError("Incarca mai intai un fisier CSV.");
                return;
            }
            try {
                List<Participant> participants = new ArrayList<>(selectedStrategies.size());
                for (TradingStrategy strategy : selectedStrategies) {
                    participants.add(new Participant(strategy, initialCapital));
                }

                engine = new ArenaEngine(marketFeed, participants, commissionRate, slippageRate);
                engine.reset();
                SwingUtilities.invokeLater(view::showReset);
            } catch (IllegalArgumentException e) {
                engine = null;
                reportError("Arena nu a putut fi initializata: " + e.getMessage());
            }
        });
    }

    /** Porneste sau reia simularea automata, cate o lumanare la fiecare {@code delay} ms. */
    public void play() {
        executor.execute(() -> {
            if (!canAdvance()) {
                return;
            }
            // O singura simulare activa la un moment dat.
            if (simulationTask != null) {
                return;
            }
            simulationTask = executor.scheduleWithFixedDelay(this::tick, 0, delay, TimeUnit.MILLISECONDS);
            setRunning(true);
        });
    }

    /** Suspenda simularea automata; poate fi reluata cu play(). */
    public void pause() {
        executor.execute(this::stopSimulation);
    }

    /** Avanseaza manual cu o singura lumanare (doar cand simularea nu ruleaza automat). */
    public void step() {
        executor.execute(() -> {
            if (simulationTask != null || !canAdvance()) {
                return;
            }
            tick();
        });
    }

    /** Opreste simularea si readuce arena la prima lumanare, cu portofoliile initiale. */
    public void reset() {
        executor.execute(() -> {
            stopSimulation();
            if (engine != null) {
                engine.reset();
            }
            SwingUtilities.invokeLater(view::showReset);
        });
    }

    /**
     * Modifica viteza de redare.
     *
     * @param delayMs pauza dintre doua lumanari, in milisecunde; trebuie sa fie &gt; 0
     */
    public void setSpeed(int delayMs) {
        if (delayMs <= 0) {
            throw new IllegalArgumentException("Intervalul dintre tick-uri trebuie sa fie > 0 ms.");
        }

        executor.execute(() -> {
            delay = delayMs;
            // Perioada unei sarcini programate nu se poate schimba, deci o reprogramam.
            if (simulationTask != null) {
                simulationTask.cancel(false);
                simulationTask = executor.scheduleWithFixedDelay(this::tick, delay, delay, TimeUnit.MILLISECONDS);
            }
        });
    }

    /** Opreste definitiv thread-ul de fundal; se apeleaza la inchiderea aplicatiei. */
    public void shutdown() {
        running = false;
        executor.shutdownNow();
    }

    // Avanseaza o lumanare si trimite rezultatul catre View. Ruleaza pe thread-ul executor-ului.
    private void tick() {
        try {
            if (engine == null || engine.isFinished()) {
                stopSimulation();
                return;
            }

            ArenaSnapshot snapshot = engine.step();
            updateView(snapshot);

            // Oprire automata la epuizarea lumanarilor.
            if (snapshot.isFinished()) {
                stopSimulation();
            }
        } catch (RuntimeException e) {
            // Fara acest catch, executor-ul ar anula in tacere toate rularile urmatoare.
            stopSimulation();
            reportError("Eroare in timpul simularii: " + e.getMessage());
        }
    }

    private boolean canAdvance() {
        if (engine == null) {
            reportError("Initializeaza mai intai arena (CSV + strategii).");
            return false;
        }
        if (engine.isFinished()) {
            reportError("Simularea s-a terminat. Apasa Reset pentru a o lua de la capat.");
            return false;
        }
        return true;
    }

    private void stopSimulation() {
        if (simulationTask != null) {
            simulationTask.cancel(false);
            simulationTask = null;
        }
        setRunning(false);
    }

    private void setRunning(boolean isRunning) {
        running = isRunning;
        SwingUtilities.invokeLater(() -> view.showRunning(isRunning));
    }

    private void updateView(ArenaSnapshot snapshot) {
        SwingUtilities.invokeLater(() -> view.showSnapshot(snapshot));
    }

    private void reportError(String message) {
        SwingUtilities.invokeLater(() -> view.showError(message));
    }
}
