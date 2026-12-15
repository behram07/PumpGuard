package de.pumpguard.analysis;

import java.time.LocalDateTime;

public record SensorReading(
        String machineId,
        LocalDateTime timestamp,
        double vibration,
        double temperature,
        double current,
        double pressure) {
}
