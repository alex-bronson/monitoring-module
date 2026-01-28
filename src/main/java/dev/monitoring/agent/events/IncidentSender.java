package dev.monitoring.agent.events;

public interface IncidentSender {
    /**
     * Выполняет send.
     */
    void send(EventEnvelope event);
}
