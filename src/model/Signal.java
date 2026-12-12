package model;

import java.util.Objects;

public final class Signal {
    public enum Action {
        BUY,
        SELL,
        HOLD
    }

    private final Action action;
    private final double allocation;
    private final String reason;

    public Signal(Action action, double allocation, String reason) {
        if (action == null) {
            throw new IllegalArgumentException("Actiunea nu poate fi null.");
        }
        if (!Double.isFinite(allocation) || allocation < 0.0 || allocation > 1.0) {
            throw new IllegalArgumentException("Alocarea trebuie sa fie intre 0.0 si 1.0.");
        }
        if (action == Action.HOLD && allocation != 0.0) {
            throw new IllegalArgumentException("Pentru HOLD alocarea trebuie sa fie 0.0.");
        }
        if ((action == Action.BUY || action == Action.SELL) && allocation == 0.0) {
            throw new IllegalArgumentException("nu putem vinde(cumpara) 0 actiuni");
        }
        this.allocation = allocation;
        if (reason == null) {
            this.reason = "";
        } else {
            this.reason = reason;
        }
        this.action = action;
    }

    public static Signal hold() {
        return new Signal(Action.HOLD, 0.0, "");
    }

    public static Signal buy(double allocation, String reason) {
        return new Signal(Action.BUY, allocation, reason);
    }

    public static Signal sell(double allocation, String reason) {
        return new Signal(Action.SELL, allocation, reason);
    }

    public String getReason() {
        return reason;
    }

    public double getAllocation() {
        return allocation;
    }

    public Action getAction() {
        return action;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Signal signal = (Signal) o;
        return Double.compare(allocation, signal.allocation) == 0 && action == signal.action && Objects.equals(reason, signal.reason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(action, allocation, reason);
    }

    @Override
    public String toString() {
        return "Signal{" +
                "action=" + action +
                ", allocation=" + allocation +
                ", reason='" + reason + '\'' +
                '}';
    }
}
