package dev.monitoring.agent.lifecycle;

import dev.monitoring.agent.config.AgentConfig;
import dev.monitoring.agent.config.ConfigService;
import dev.monitoring.agent.events.EventEnvelope;
import dev.monitoring.agent.events.EventType;
import dev.monitoring.agent.events.IncidentSender;
import dev.monitoring.agent.id.ComputerIdService;
import dev.monitoring.agent.profile.ComputerProfile;
import dev.monitoring.agent.profile.ComputerProfiler;
import dev.monitoring.agent.runtime.AgentRuntimeContext;
import dev.monitoring.agent.runtime.AgentVersionProvider;
import dev.monitoring.agent.state.AgentState;
import dev.monitoring.agent.state.StateService;
import dev.monitoring.agent.tamper.TamperDetector;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class AgentLifecycle {

    private final ConfigService configService;
    private final StateService stateService;
    private final ComputerIdService computerIdService;
    private final ComputerProfiler computerProfiler;
    private final IncidentSender incidentSender;
    private final AgentRuntimeContext runtimeContext;
    private final AgentVersionProvider versionProvider;
    private final TamperDetector tamperDetector;

    public AgentLifecycle(ConfigService configService,
                          StateService stateService,
                          ComputerIdService computerIdService,
                          ComputerProfiler computerProfiler,
                          IncidentSender incidentSender,
                          AgentRuntimeContext runtimeContext,
                          AgentVersionProvider versionProvider,
                          TamperDetector tamperDetector) {
        this.configService = configService;
        this.stateService = stateService;
        this.computerIdService = computerIdService;
        this.computerProfiler = computerProfiler;
        this.incidentSender = incidentSender;
        this.runtimeContext = runtimeContext;
        this.versionProvider = versionProvider;
        this.tamperDetector = tamperDetector;
    }

    /**
     * Выполняет on ready.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        AgentConfig cfg = configService.loadOrCreate();
        runtimeContext.setConfig(cfg);

        AgentState state = stateService.loadOrCreate();
        boolean firstRun = state.getComputerId() == null || state.getComputerId().isBlank();
        if (firstRun) {
            state.setComputerId(computerIdService.generate());
            state.setFirstRunAt(Instant.now());
        }

        runtimeContext.setState(state);

        if (!firstRun && !state.isLastShutdownGraceful()) {
            tamperDetector.onStartup(state);
        }

        if (firstRun) {
            sendInstallEvent(state.getComputerId());
        }

        incidentSender.send(EventEnvelope.create(
                EventType.STARTUP,
                state.getComputerId(),
                versionProvider.getVersion(),
                Map.of("firstRun", firstRun)));

        state.setLastShutdownGraceful(false);
        stateService.save(state);
    }

    /**
     * Выполняет on shutdown.
     */
    @PreDestroy
    public void onShutdown() {
        AgentState state = runtimeContext.getState();
        if (state == null) {
            return;
        }
        state.setLastShutdownGraceful(true);
        state.setLastShutdownAt(Instant.now());
        stateService.save(state);
        tamperDetector.onShutdown(state);
        incidentSender.send(EventEnvelope.create(
                EventType.STOPPING,
                state.getComputerId(),
                versionProvider.getVersion(),
                Map.of()));
    }

    /**
     * Выполняет send install event.
     */
    private void sendInstallEvent(String computerId) {
        ComputerProfile profile = computerProfiler.collect();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("osName", profile.getOsName());
        payload.put("osVersion", profile.getOsVersion());
        payload.put("cpuName", profile.getCpuName());
        payload.put("totalMemoryBytes", profile.getTotalMemoryBytes());
        payload.put("disks", profile.getDisks());
        payload.put("gpus", profile.getGpus());
        payload.put("macs", profile.getMacs());
        payload.put("users", profile.getUsers());
        payload.put("installedBy", profile.getInstalledBy());
        payload.put("emailClients", profile.getEmailClients());
        incidentSender.send(EventEnvelope.create(
                EventType.INSTALL,
                computerId,
                versionProvider.getVersion(),
                payload));
    }
}
