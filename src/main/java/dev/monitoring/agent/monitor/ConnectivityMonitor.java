package dev.monitoring.agent.monitor;

import dev.monitoring.agent.detect.ConnectivityDetector;
import dev.monitoring.agent.detect.ConnectivityResult;
import dev.monitoring.agent.events.EventEnvelope;
import dev.monitoring.agent.events.EventType;
import dev.monitoring.agent.events.IncidentSender;
import dev.monitoring.agent.runtime.AgentRuntimeContext;
import dev.monitoring.agent.runtime.AgentVersionProvider;
import dev.monitoring.agent.screenshot.ScreenshotService;
import dev.monitoring.agent.util.InteractiveUserResolver;
import dev.monitoring.agent.util.NetworkInfoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ConnectivityMonitor {

    private final ConnectivityDetector detector;
    private final IncidentSender incidentSender;
    private final ScreenshotService screenshotService;
    private final AgentRuntimeContext runtimeContext;
    private final AgentVersionProvider versionProvider;
    private final NetworkInfoService networkInfoService;
    private final InteractiveUserResolver userResolver;
    private final AtomicBoolean lastOnline = new AtomicBoolean(false);

    public ConnectivityMonitor(ConnectivityDetector detector,
                               IncidentSender incidentSender,
                               ScreenshotService screenshotService,
                               AgentRuntimeContext runtimeContext,
                               AgentVersionProvider versionProvider,
                               NetworkInfoService networkInfoService,
                               InteractiveUserResolver userResolver) {
        this.detector = detector;
        this.incidentSender = incidentSender;
        this.screenshotService = screenshotService;
        this.runtimeContext = runtimeContext;
        this.versionProvider = versionProvider;
        this.networkInfoService = networkInfoService;
        this.userResolver = userResolver;
    }

    /**
     * Выполняет poll.
     */
    @Scheduled(fixedDelayString = "${agent.connectivity.interval-ms:5000}")
    public void poll() {
        if (runtimeContext.getConfig() == null || runtimeContext.getState() == null) {
            return;
        }

        ConnectivityResult result = detector.check();
        boolean previous = lastOnline.getAndSet(result.isOnline());
        if (result.isOnline() && !previous) {
            handleIncident(result);
        }
    }

    /**
     * Выполняет handle incident.
     */
    private void handleIncident(ConnectivityResult result) {
        List<Path> screenshots = List.of();
        if (runtimeContext.getConfig().isCaptureOnIncident()) {
            screenshots = screenshotService.captureAll("internet");
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("method", result.getMethod());
        payload.put("targets", result.getTargets());
        payload.put("matchedTarget", result.getMatchedTarget());
        payload.put("localIp", networkInfoService.getLocalIp());
        payload.put("mac", networkInfoService.getPrimaryMac());
        payload.put("interactiveUser", userResolver.resolve());
        payload.put("screenshots", screenshots.stream().map(Path::toString).toList());

        incidentSender.send(EventEnvelope.create(
                EventType.INTERNET_INCIDENT,
                runtimeContext.getState().getComputerId(),
                versionProvider.getVersion(),
                payload));
    }
}
