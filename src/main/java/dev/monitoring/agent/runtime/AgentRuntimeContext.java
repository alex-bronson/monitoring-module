package dev.monitoring.agent.runtime;

import dev.monitoring.agent.config.AgentConfig;
import dev.monitoring.agent.state.AgentState;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicReference;

@Component
public class AgentRuntimeContext {

    private final AtomicReference<AgentConfig> config = new AtomicReference<>();
    private final AtomicReference<AgentState> state = new AtomicReference<>();

    /**
     * Возвращает значение config.
     */
    public AgentConfig getConfig() {
        return config.get();
    }

    public void setConfig(AgentConfig cfg) {
        this.config.set(cfg);
    }

    /**
     * Возвращает значение state.
     */
    public AgentState getState() {
        return state.get();
    }

    public void setState(AgentState st) {
        this.state.set(st);
    }
}
