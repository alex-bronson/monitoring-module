package dev.monitoring.agent.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@ConditionalOnProperty(prefix = "agent.logs", name = "console-enabled", havingValue = "true")
public class ConsoleIncidentSender implements IncidentSender {

    private final ObjectMapper objectMapper;

    public ConsoleIncidentSender(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Выполняет send.
     */
    @Override
    public void send(EventEnvelope event) {
        try {
            byte[] json = objectMapper.writeValueAsBytes(event);
            System.out.println(new String(json, StandardCharsets.UTF_8));
        } catch (Exception e) {
            System.out.println("{\"eventType\":\"LOG_ERROR\",\"error\":\"console_log_failed\"}");
        }
    }
}
