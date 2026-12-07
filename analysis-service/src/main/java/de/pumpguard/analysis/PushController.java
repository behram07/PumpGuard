package de.pumpguard.analysis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RestController
public class PushController {

    private static final Logger log = LoggerFactory.getLogger(PushController.class);

    private final JsonMapper jsonMapper;
    private final SensorReadingRepository repository;

    public PushController(JsonMapper jsonMapper, SensorReadingRepository repository) {
        this.jsonMapper = jsonMapper;
        this.repository = repository;
    }

    @PostMapping("/pubsub/push")
    public ResponseEntity<Void> receive(@RequestBody PushRequest request) {
        byte[] bytes = Base64.getDecoder().decode(request.message().data());
        String json = new String(bytes, StandardCharsets.UTF_8);
        SensorReading reading = jsonMapper.readValue(json, SensorReading.class);

        boolean inserted = repository.save(reading);
        if(inserted) {
            log.info("Saved {} {} (msg {})", reading.machineId(),
                    reading.timestamp(), request.message().messageId());
        } else {
            log.info("Duplicate ignored {} {} (msg {})", reading.machineId(),
                    reading.timestamp(), request.message().messageId());
        }
        return ResponseEntity.noContent().build();
    }

}
