package dev.monitoring.agent.monitor;

import dev.monitoring.agent.events.EventEnvelope;
import dev.monitoring.agent.events.EventType;
import dev.monitoring.agent.events.IncidentSender;
import dev.monitoring.agent.runtime.AgentRuntimeContext;
import dev.monitoring.agent.runtime.AgentVersionProvider;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class HeartbeatService {

    private final IncidentSender incidentSender;
    private final AgentRuntimeContext runtimeContext;
    private final AgentVersionProvider versionProvider;

    public HeartbeatService(IncidentSender incidentSender,
                            AgentRuntimeContext runtimeContext,
                            AgentVersionProvider versionProvider) {
        this.incidentSender = incidentSender;
        this.runtimeContext = runtimeContext;
        this.versionProvider = versionProvider;
    }

    /**
     * Выполняет heartbeat.
     */
    @Scheduled(fixedDelayString = "${agent.heartbeat.interval-ms:60000}")
    public void heartbeat() {
        if (runtimeContext.getState() == null) {
            return;
        }
        incidentSender.send(EventEnvelope.create(
                EventType.HEARTBEAT,
                runtimeContext.getState().getComputerId(),
                versionProvider.getVersion(),
                Map.of("active", true)));
    }
}
