package de.pumpguard.ingest;

import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ReadingPublisher {

    private static final Logger log = LoggerFactory.getLogger(ReadingPublisher.class);

    private final PubSubTemplate pubSubTemplate;
    private final JsonMapper jsonMapper;
    private final String topic;

    public ReadingPublisher(PubSubTemplate pubSubTemplate,
                            JsonMapper jsonMapper,
                            @Value("${pumpguard.topic}") String topic) {
        this.pubSubTemplate = pubSubTemplate;
        this.jsonMapper = jsonMapper;
        this.topic = topic;
    }

    public void publish(SensorReading reading) {
        String json = jsonMapper.writeValueAsString(reading);;
        String messageId = pubSubTemplate.publish(topic, json).join();
        log.info("Published {} -> {}", messageId, json);
    }
}
