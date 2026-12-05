package de.pumpguard.ingest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class ReplayRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ReplayRunner.class);

    private final String dataFile;
    private final String machineId;
    private final double speedFactor;
    private final ReadingPublisher publisher;

    public ReplayRunner(@Value("${pumpguard.data-file}") String dataFile,
                        @Value("${pumpguard.machine-id}") String machineId,
                        @Value("${pumpguard.speed-factor}") double speedFactor,
                        ReadingPublisher publisher) {
        this.dataFile = dataFile;
        this.machineId = machineId;
        this.speedFactor = speedFactor;
        this.publisher = publisher;
    }


    @Override
    public void run(String... args) throws Exception {
        log.info("Reading {} as {}", dataFile, machineId);
        try (BufferedReader reader = Files.newBufferedReader(Path.of(dataFile))) {
            reader.readLine();
            String line;
            int count = 0;
            LocalDateTime previous = null;
            while((line = reader.readLine()) != null) {
                if(line.isBlank()) continue;
                SensorReading reading = SkabCsvParser.parseLine(line, machineId);

                if(previous != null) {
                    long gapMillis = Duration.between(previous, reading.timestamp()).toMillis();
                    if(gapMillis > 0) {
                        Thread.sleep((long) (gapMillis / speedFactor));
                    }
                }
                previous = reading.timestamp();

                count++;
                publisher.publish(reading);
            }
            log.info("Done: {} readings", count);
        }
    }
}
