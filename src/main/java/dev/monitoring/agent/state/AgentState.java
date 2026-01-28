package dev.monitoring.agent.state;

import java.time.Instant;

public class AgentState {

    private String computerId;
    private Instant firstRunAt;
    private boolean lastShutdownGraceful;
    private Instant lastShutdownAt;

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
     * Возвращает значение firstRunAt.
     */
    public Instant getFirstRunAt() {
        return firstRunAt;
    }

    public void setFirstRunAt(Instant firstRunAt) {
        this.firstRunAt = firstRunAt;
    }

    /**
     * Возвращает, установлен ли lastShutdownGraceful.
     */
    public boolean isLastShutdownGraceful() {
        return lastShutdownGraceful;
    }

    public void setLastShutdownGraceful(boolean lastShutdownGraceful) {
        this.lastShutdownGraceful = lastShutdownGraceful;
    }

    /**
     * Возвращает значение lastShutdownAt.
     */
    public Instant getLastShutdownAt() {
        return lastShutdownAt;
    }

    public void setLastShutdownAt(Instant lastShutdownAt) {
        this.lastShutdownAt = lastShutdownAt;
    }
}
