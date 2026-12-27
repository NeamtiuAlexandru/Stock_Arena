package model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class CsvMarketFeed implements MarketFeed {

    private static final String EXPECTED_HEADER =
            "Timestamp,Open,High,Low,Close,Volume";

    private final List<Candle> candles;
    private final String sourceName;
    private int index;
    private int ignoredLines;

    public CsvMarketFeed(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException(
                    "Calea catre fisierul CSV nu poate fi null."
            );
        }

        this.candles = new ArrayList<>();
        this.sourceName = path.getFileName() != null
                ? path.getFileName().toString()
                : path.toString();
        this.index = 0;
        this.ignoredLines = 0;

        loadCsv(path);

        if (candles.isEmpty()) {
            throw new IllegalArgumentException(
                    "Fisierul CSV nu contine nicio lumanare valida!"
            );
        }

        candles.sort(Comparator.comparing(Candle::getTimeStamp));
    }

    private void loadCsv(Path path) throws IOException {
        Set<LocalDateTime> timestamps = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String header = reader.readLine();

            if (header == null) {
                throw new IllegalArgumentException(
                        "Fisierul CSV este gol!"
                );
            }

            if (!header.trim().equalsIgnoreCase(EXPECTED_HEADER)) {
                throw new IllegalArgumentException(
                        "Antet CSV invalid! Format asteptat: " + EXPECTED_HEADER
                );
            }

            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                try {
                    Candle candle = parseLine(line);

                    if (timestamps.add(candle.getTimeStamp())) {
                        candles.add(candle);
                    } else {
                        ignoredLines++;
                    }

                } catch (IllegalArgumentException | DateTimeParseException e) {
                    ignoredLines++;
                }
            }
        }
    }

    private static Candle parseLine(String line) {
        String[] columns = line.split(",", -1);

        if (columns.length != 6) {
            throw new IllegalArgumentException(
                    "Numar invalid de coloane!"
            );
        }

        LocalDateTime timestamp = LocalDateTime.parse(columns[0].trim());
        double open = Double.parseDouble(columns[1].trim());
        double high = Double.parseDouble(columns[2].trim());
        double low = Double.parseDouble(columns[3].trim());
        double close = Double.parseDouble(columns[4].trim());
        long volume = Long.parseLong(columns[5].trim());

        return new Candle(timestamp, open, high, low, close, volume);
    }

    @Override
    public boolean hasNext() {
        return index < candles.size();
    }

    @Override
    public Candle nextCandle() {
        if (!hasNext()) {
            throw new NoSuchElementException(
                    "Nu mai exista lumanari!"
            );
        }

        return candles.get(index++);
    }

    @Override
    public void reset() {
        this.index = 0;
    }

    @Override
    public int getTotalCandles() {
        return candles.size();
    }

    @Override
    public String getSourceName() {
        return sourceName;
    }

    public int getIgnoredLines() {
        return ignoredLines;
    }
}