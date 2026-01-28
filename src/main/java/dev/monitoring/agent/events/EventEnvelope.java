package dev.monitoring.agent.events;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class EventEnvelope {

    private String eventId;
    private EventType eventType;
    private Instant timestamp;
    private String computerId;
    private String agentVersion;
    private Map<String, Object> payload;

    /**
     * Выполняет create.
     */
    public static EventEnvelope create(EventType type, String computerId, String agentVersion, Map<String, Object> payload) {
        EventEnvelope envelope = new EventEnvelope();
        envelope.eventId = UUID.randomUUID().toString();
        envelope.eventType = type;
        envelope.timestamp = Instant.now();
        envelope.computerId = computerId;
        envelope.agentVersion = agentVersion;
        envelope.payload = payload;
        return envelope;
    }

    /**
     * Возвращает значение eventId.
     */
    public String getEventId() {
        return eventId;
    }

    /**
     * Возвращает значение eventType.
     */
    public EventType getEventType() {
        return eventType;
    }

    /**
     * Возвращает значение timestamp.
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Возвращает значение computerId.
     */
    public String getComputerId() {
        return computerId;
    }

    /**
     * Возвращает значение agentVersion.
     */
    public String getAgentVersion() {
        return agentVersion;
    }

    /**
     * Возвращает значение payload.
     */
    public Map<String, Object> getPayload() {
        return payload;
    }
}
