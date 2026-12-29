package model;

import java.util.List;
import java.util.Objects;

public final class ArenaSnapshot {

    private final int tick;
    private final Candle currentCandle;
    private final boolean finished;
    private final List<StrategyStats> leaderboard;

    public ArenaSnapshot(int tick, Candle currentCandle, boolean finished, List<StrategyStats> leaderboard) {

        if (tick < 0) {
            throw new IllegalArgumentException("Tick-ul nu poate fi negativ.");
        }
        if (currentCandle == null) {
            throw new IllegalArgumentException("Lumanarea curenta nu poate fi null.");
        }
        if (leaderboard == null || leaderboard.isEmpty()) {
            throw new IllegalArgumentException("Clasamentul nu poate fi null sau gol.");
        }
        for (StrategyStats stats : leaderboard) {
            if (stats == null) {
                throw new IllegalArgumentException("Clasamentul nu poate contine elemente null.");
            }
        }

        this.tick = tick;
        this.currentCandle = currentCandle;
        this.finished = finished;
        // Facem o copie imutabila ca sa prevenim modificarea clasamentului din exterior.
        this.leaderboard = List.copyOf(leaderboard);
    }

    public int getTick() {
        return tick;
    }

    public Candle getCurrentCandle() {
        return currentCandle;
    }

    public boolean isFinished() {
        return finished;
    }

    public List<StrategyStats> getLeaderboard() {
        return leaderboard;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArenaSnapshot that = (ArenaSnapshot) o;
        return tick == that.tick
                && finished == that.finished
                && Objects.equals(currentCandle, that.currentCandle)
                && Objects.equals(leaderboard, that.leaderboard);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tick, currentCandle, finished, leaderboard);
    }

    @Override
    public String toString() {
        return "ArenaSnapshot{" +
                "tick=" + tick +
                ", currentCandle=" + currentCandle +
                ", finished=" + finished +
                ", leaderboard=" + leaderboard +
                '}';
    }
}
