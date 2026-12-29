package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ArenaEngine {

    private final MarketFeed marketFeed;
    private final List<Participant> participants;
    private int tick;
    private final double commissionRate;
    private final double slippageRate;

    public ArenaEngine(MarketFeed marketFeed, List<Participant> participants, double commissionRate, double slippageRate) {

        if (marketFeed == null) {
            throw new IllegalArgumentException("Sursa de date nu poate fi null.");
        }
        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("Lista de participanti nu poate fi null sau goala.");
        }
        if (!Double.isFinite(commissionRate) || commissionRate < 0.0 || commissionRate >= 1.0) {
            throw new IllegalArgumentException("Comisionul trebuie sa fie in intervalul [0, 1).");
        }
        if (!Double.isFinite(slippageRate) || slippageRate < 0.0 || slippageRate >= 1.0) {
            throw new IllegalArgumentException("Slippage-ul trebuie sa fie in intervalul [0, 1).");
        }

        // fiecare participant este valid si are un nume de strategie unic.
        Set<String> seenNames = new HashSet<>();
        for (Participant participant : participants) {
            if (participant == null) {
                throw new IllegalArgumentException("Participantul nu poate fi null.");
            }
            if (!seenNames.add(participant.getName())) {
                throw new IllegalArgumentException(
                        "Exista deja o strategie cu numele: " + participant.getName()
                );
            }
        }

        this.marketFeed = marketFeed;
        this.participants = List.copyOf(participants);
        this.tick = 0;
        this.commissionRate = commissionRate;
        this.slippageRate = slippageRate;
    }

    public ArenaSnapshot step() {
        // Oprim avansarea simularii daca nu mai exista lumanari disponibile.
        if (!marketFeed.hasNext()) {
            throw new IllegalStateException("Simularea s-a terminat. Nu mai exista lumanari disponibile.");
        }

        // Extragem urmatoarea lumanare din fluxul de date.
        Candle currentCandle = marketFeed.nextCandle();

        // Executam semnalele anterioare la Open pentru a evita look-ahead bias.
        for (Participant participant : participants) {
            participant.getPortfolio().applySignal(participant.getLastSignal(), currentCandle.getOpen(), commissionRate, slippageRate);
        }

        // Actualizam valoarea fiecarui portofoliu la pretul Close al lumanarii curente.
        for (Participant participant : participants) {
            participant.getPortfolio().markToMarket(currentCandle.getClose());
        }

        // Solicitam noile semnale si le salvam in Participant pentru lumanarea urmatoare.
        for (Participant participant : participants) {
            TradingStrategy strategy = participant.getStrategy();
            Signal nextSignal = strategy.onCandle(currentCandle, participant.getPortfolioView());
            if (nextSignal == null) {
                throw new IllegalStateException(
                        "Strategia " + strategy.getName() + " a returnat un semnal null."
                );
            }
            participant.setLastSignal(nextSignal);
        }

        // Incrementam pasul simularii si returnam snapshot-ul actualizat.
        tick++;
        return buildSnapshot(currentCandle);
    }

    public void reset() {
        // Readucem sursa de date, toti participantii si contorul de pasi la starea initiala.
        marketFeed.reset();
        for (Participant participant : participants) {
            participant.reset();
        }
        tick = 0;
    }

    public boolean isFinished() {
        return !marketFeed.hasNext();
    }

    public int getCurrentTick() {
        return tick;
    }

    public int getTotalCandles() {
        return marketFeed.getTotalCandles();
    }

    // Construieste snapshot-ul curent cu statisticile sortate ale participantilor.
    private ArenaSnapshot buildSnapshot(Candle currentCandle) {
        List<StrategyStats> leaderboard = new ArrayList<>(participants.size());
        for (Participant participant : participants) {
            leaderboard.add(participant.getStats());
        }

        sortLeaderboard(leaderboard);

        return new ArenaSnapshot(tick, currentCandle, isFinished(), leaderboard);
    }

    // Sorteaza clasamentul descrescator dupa returnPercent, apoi alfabetic dupa numele strategiei.
    private static void sortLeaderboard(List<StrategyStats> leaderboard) {
        leaderboard.sort(new Comparator<StrategyStats>() {
            @Override
            public int compare(StrategyStats first, StrategyStats second) {
                int returnComparison = Double.compare(
                        second.getReturnPercent(),
                        first.getReturnPercent()
                );
                if (returnComparison != 0) {
                    return returnComparison;
                }
                return first.getStrategyName().compareTo(second.getStrategyName());
            }
        });
    }
}
