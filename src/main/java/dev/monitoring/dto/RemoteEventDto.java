package dev.monitoring.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class RemoteEventDto {

    private String eventId;
    private String eventType;
    private Instant timestamp;
    private String computerId;
    private String agentVersion;
    private Map<String, Object> payload;
    private List<RemoteScreenshotDto> screenshots;

    /**
     * Возвращает значение eventId.
     */
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    /**
     * Возвращает значение eventType.
     */
    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    /**
     * Возвращает значение timestamp.
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Возвращает значение computerId.
     */
    public String getComputerId() {
        return computerId;
    }

    public void setComputerId(String computerId) {
        this.computerId = computerId;
    }

    /**
     * Возвращает значение agentVersion.
     */
    public String getAgentVersion() {
        return agentVersion;
    }

    public void setAgentVersion(String agentVersion) {
        this.agentVersion = agentVersion;
    }

    /**
     * Возвращает значение payload.
     */
    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }

    /**
     * Возвращает значение screenshots.
     */
    public List<RemoteScreenshotDto> getScreenshots() {
        return screenshots;
    }

    public void setScreenshots(List<RemoteScreenshotDto> screenshots) {
        this.screenshots = screenshots;
    }
}
