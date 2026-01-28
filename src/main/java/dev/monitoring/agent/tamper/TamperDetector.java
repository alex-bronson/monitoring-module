package dev.monitoring.agent.tamper;

import dev.monitoring.agent.state.AgentState;

public interface TamperDetector {
    /**
     * Выполняет on startup.
     */
    void onStartup(AgentState state);
    /**
     * Выполняет on shutdown.
     */
    void onShutdown(AgentState state);
}
