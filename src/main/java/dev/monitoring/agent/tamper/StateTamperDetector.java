package dev.monitoring.agent.tamper;

import dev.monitoring.agent.events.EventEnvelope;
import dev.monitoring.agent.events.EventType;
import dev.monitoring.agent.events.IncidentSender;
import dev.monitoring.agent.runtime.AgentVersionProvider;
import dev.monitoring.agent.state.AgentState;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class StateTamperDetector implements TamperDetector {

    private final IncidentSender incidentSender;
    private final AgentVersionProvider versionProvider;

    public StateTamperDetector(IncidentSender incidentSender,
                               AgentVersionProvider versionProvider) {
        this.incidentSender = incidentSender;
        this.versionProvider = versionProvider;
    }

    /**
     * Выполняет on startup.
     */
    @Override
    public void onStartup(AgentState state) {
        if (state.isLastShutdownGraceful()) {
            return;
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reason", "unexpected_shutdown");
        payload.put("lastShutdownAt", state.getLastShutdownAt());
        incidentSender.send(EventEnvelope.create(
                EventType.TAMPER,
                state.getComputerId(),
                versionProvider.getVersion(),
                payload));
    }

    /**
     * Выполняет on shutdown.
     */
    @Override
    public void onShutdown(AgentState state) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reason", "service_stopping");
        incidentSender.send(EventEnvelope.create(
                EventType.TAMPER,
                state.getComputerId(),
                versionProvider.getVersion(),
                payload));
    }
}
