package de.pumpguard.analysis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PushControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void clearTable() {
        jdbc.sql("DELETE FROM sensor_reading").update();
    }

    @Test
    void savesSameMessageOnlyOnce() throws Exception {
        push(reading("2020-03-01T15:44:06"));
        push(reading("2020-03-01T15:44:06"));

        assertEquals(1, countRows());
    }

    @Test
    void savesReadingsWithDifferentTimestamps() throws Exception {
        push(reading("2020-03-01T15:44:06"));
        push(reading("2020-03-01T15:44:07"));

        assertEquals(2, countRows());
    }

    @Test
    void acknowledgesMalformedMessageWithoutSaving() throws Exception {
        push("this is not json");

        assertEquals(0, countRows());
    }

    private void push(String payload) throws Exception {
        String data = Base64.getEncoder()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String body = """
                {"message": {"data": "%s", "messageId": "1"}, "subscription": "test"}
                """.formatted(data);

        mockMvc.perform(post("/pubsub/push")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());
    }

    private String reading(String timestamp) {
        return """
                {"machineId": "pump-1", "timestamp": "%s", "vibration": 0.08,
                 "temperature": 92.25, "current": 1.27, "pressure": 0.05}
                """.formatted(timestamp);
    }

    private int countRows() {
        return jdbc.sql("SELECT count(*) FROM sensor_reading")
                .query(Integer.class)
                .single();
    }
}