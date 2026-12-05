package de.pumpguard.ingest;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SkabCsvParser {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static SensorReading parseLine(String line, String machineId) {
        String[] parts = line.split(";");
        return new SensorReading(
                machineId,
                LocalDateTime.parse(parts[0], FORMAT),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[5]),
                Double.parseDouble(parts[3]),
                Double.parseDouble(parts[4]));
    }
}
