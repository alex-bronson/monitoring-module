package dev.monitoring.agent.state;

public interface StateService {
    /**
     * Выполняет load or create.
     */
    AgentState loadOrCreate();
    /**
     * Выполняет save.
     */
    void save(AgentState state);
}
