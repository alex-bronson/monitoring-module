package dev.monitoring.agent.state;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.monitoring.agent.config.AgentProperties;
import dev.monitoring.agent.config.AppPaths;
import dev.monitoring.agent.crypto.CryptoService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Service
public class FileStateService implements StateService {

    private final AgentProperties properties;
    private final AppPaths appPaths;
    private final CryptoService cryptoService;
    private final ObjectMapper objectMapper;

    public FileStateService(AgentProperties properties,
                            AppPaths appPaths,
                            CryptoService cryptoService,
                            ObjectMapper objectMapper) {
        this.properties = properties;
        this.appPaths = appPaths;
        this.cryptoService = cryptoService;
        this.objectMapper = objectMapper;
    }

    /**
     * Выполняет load or create.
     */
    @Override
    public AgentState loadOrCreate() {
        Path statePath = appPaths.resolve(properties.getInstall().getStateFile());
        if (!Files.exists(statePath)) {
            AgentState state = new AgentState();
            save(state);
            return state;
        }
        try {
            String line = Files.readString(statePath, StandardCharsets.UTF_8).trim();
            byte[] enc = Base64.getDecoder().decode(line);
            byte[] json = cryptoService.decrypt(enc);
            return objectMapper.readValue(json, AgentState.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read state file", e);
        }
    }

    /**
     * Выполняет save.
     */
    @Override
    public void save(AgentState state) {
        Path statePath = appPaths.resolve(properties.getInstall().getStateFile());
        try {
            Files.createDirectories(statePath.getParent());
            byte[] json = objectMapper.writeValueAsBytes(state);
            byte[] enc = cryptoService.encrypt(json);
            String line = Base64.getEncoder().encodeToString(enc);
            Files.writeString(statePath, line, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to write state file", e);
        }
    }
}
