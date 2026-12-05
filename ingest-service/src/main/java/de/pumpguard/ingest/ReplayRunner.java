package de.pumpguard.ingest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ReplayRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ReplayRunner.class);

    private final String dataFile;
    private final String machineId;

    public ReplayRunner(@Value("${pumpguard.data-file}") String dataFile,
                        @Value("${pu") String machineId) {
        this.dataFile = dataFile;
        this.machineId = machineId;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Reading {} as {}", dataFile, machineId);
        try (BufferedReader reader = Files.newBufferedReader(Path.of(dataFile))) {
            reader.readLine();
            String line;
            int count = 0;
            while((line = reader.readLine()) != null) {
                if(line.isBlank()) continue;
                SensorReading reading = SkabCsvParser.parseLine(line, machineId);
                count++;
                if(count <= 5) log.info("{}", reading);
            }
            log.info("Done: {} readings", count);
        }
    }
}
