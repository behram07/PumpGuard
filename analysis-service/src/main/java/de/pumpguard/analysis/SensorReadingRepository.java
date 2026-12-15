package de.pumpguard.analysis;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SensorReadingRepository {

    private final JdbcClient jdbc;

    public SensorReadingRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean save(SensorReading r) {
        int rows = jdbc.sql("""
                INSERT INTO sensor_reading (machine_id, ts, vibration, temperature, current, pressure)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (machine_id, ts) DO NOTHING
                """)
                .params(r.machineId(), r.timestamp(), r.vibration(),
                        r.temperature(), r.current(), r.pressure())
                .update();
        return rows == 1;
    }
}
