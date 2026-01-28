package dev.monitoring.agent.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.monitoring.agent.config.AgentProperties;
import dev.monitoring.agent.config.AppPaths;
import dev.monitoring.agent.crypto.CryptoService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;

@Service
public class EncryptedLogIncidentSender implements IncidentSender {

    private final CryptoService cryptoService;
    private final Path logPath;
    private final ObjectMapper objectMapper;

    public EncryptedLogIncidentSender(CryptoService cryptoService,
                                      AgentProperties properties,
                                      AppPaths appPaths,
                                      ObjectMapper objectMapper) {
        this.cryptoService = cryptoService;
        this.logPath = appPaths.resolve(properties.getLogs().getEventLog());
        this.objectMapper = objectMapper;
    }

    /**
     * Выполняет send.
     */
    @Override
    public synchronized void send(EventEnvelope event) {
        try {
            Files.createDirectories(logPath.getParent());
            byte[] json = objectMapper.writeValueAsBytes(event);
            byte[] enc = cryptoService.encrypt(json);
            String line = "v1:" + Base64.getEncoder().encodeToString(enc) + System.lineSeparator();
            Files.writeString(logPath, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to write encrypted event log", e);
        }
    }
}
