package de.pumpguard.ingest;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SkabCsvParserTest {

    @Test
    void parsesSkabLine() {
        String line = "2020-03-01 15:44:06;0.0820647;0.133521;1.27794;0.054711;92.2562;22.2577;209.639;76.0197;0.0;0.0";

        SensorReading reading = SkabCsvParser.parseLine(line, "pump-1");

        assertEquals("pump-1", reading.machineId());
        assertEquals(LocalDateTime.of(2020, 3, 1, 15, 44, 6), reading.timestamp());
        assertEquals(0.0820647, reading.vibration(), 1e-9);
        assertEquals(92.2562, reading.temperature(), 1e-9);
        assertEquals(1.27794, reading.current(), 1e-9);
        assertEquals(0.054711, reading.pressure(), 1e-9);
    }

    @Test
    void parsesAnomalyFreeLineWithoutLabelColumns() {
        String line = "2020-02-08 13:30:47;0.20603;0.277924;1.81019;0.382638;90.174;26.776;228.208;121.664";

        SensorReading reading = SkabCsvParser.parseLine(line, "pump-1");

        assertEquals(90.174, reading.temperature(), 1e-9);
    }
}
