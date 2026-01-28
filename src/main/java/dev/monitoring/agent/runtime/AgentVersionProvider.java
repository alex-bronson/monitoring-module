package dev.monitoring.agent.runtime;

import org.springframework.stereotype.Component;

@Component
public class AgentVersionProvider {

    /**
     * Возвращает значение version.
     */
    public String getVersion() {
        String value = System.getProperty("agent.version");
        if (value != null && !value.isBlank()) {
            return value;
        }
        return "0.1.0";
    }
}
