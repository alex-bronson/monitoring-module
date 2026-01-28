package dev.monitoring.agent.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.monitoring.agent.config.AgentConfig;
import dev.monitoring.agent.runtime.AgentRuntimeContext;
import dev.monitoring.dto.RemoteEventDto;
import dev.monitoring.dto.RemoteScreenshotDto;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class RemoteIncidentSender implements IncidentSender {

    private final AgentRuntimeContext runtimeContext;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public RemoteIncidentSender(AgentRuntimeContext runtimeContext,
                                ObjectMapper objectMapper) {
        this.runtimeContext = runtimeContext;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Выполняет send.
     */
    @Override
    public void send(EventEnvelope event) {
        AgentConfig cfg = runtimeContext.getConfig();
        if (cfg == null) {
            return;
        }
        String url = cfg.getServerUrl();
        if (url == null || url.isBlank()) {
            return;
        }

        try {
            RemoteEventDto dto = toDto(event);
            String json = objectMapper.writeValueAsString(dto);
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));

            if (cfg.getJwtToken() != null && !cfg.getJwtToken().isBlank()) {
                builder.header("Authorization", "Bearer " + cfg.getJwtToken());
            }

            httpClient.send(builder.build(), HttpResponse.BodyHandlers.discarding());
        } catch (Exception ignored) {
        }
    }

    /**
     * Выполняет to dto.
     */
    private RemoteEventDto toDto(EventEnvelope event) {
        RemoteEventDto dto = new RemoteEventDto();
        dto.setEventId(event.getEventId());
        dto.setEventType(event.getEventType().name());
        dto.setTimestamp(event.getTimestamp());
        dto.setComputerId(event.getComputerId());
        dto.setAgentVersion(event.getAgentVersion());
        dto.setPayload(event.getPayload());
        dto.setScreenshots(extractScreenshots(event.getPayload()));
        return dto;
    }

    /**
     * Выполняет extract screenshots.
     */
    private List<RemoteScreenshotDto> extractScreenshots(Map<String, Object> payload) {
        if (payload == null) {
            return List.of();
        }

        Object value = payload.get("screenshots");
        if (!(value instanceof List<?> items)) {
            return List.of();
        }

        List<RemoteScreenshotDto> result = new ArrayList<>();
        for (Object item : items) {
            if (item == null) {
                continue;
            }
            Path path = Path.of(item.toString());
            if (!Files.exists(path)) {
                continue;
            }
            try {
                byte[] bytes = Files.readAllBytes(path);
                RemoteScreenshotDto shot = new RemoteScreenshotDto();
                shot.setFileName(path.getFileName().toString());
                shot.setPath(path.toString());
                shot.setContentType("image/jpeg");
                shot.setBase64(Base64.getEncoder().encodeToString(bytes));
                shot.setSizeBytes(bytes.length);
                result.add(shot);
            } catch (Exception ignored) {
            }
        }
        return result;
    }
}
