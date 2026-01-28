package dev.monitoring.agent.crypto;

import dev.monitoring.agent.config.AgentProperties;
import dev.monitoring.agent.config.AppPaths;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class KeyFileService {

    private final AgentProperties properties;
    private final AppPaths appPaths;

    public KeyFileService(AgentProperties properties, AppPaths appPaths) {
        this.properties = properties;
        this.appPaths = appPaths;
    }

    /**
     * Выполняет load or create key.
     */
    public SecretKey loadOrCreateKey() {
        Path keyPath = appPaths.resolve(properties.getInstall().getMasterKeyFile());
        try {
            if (Files.exists(keyPath)) {
                String line = Files.readString(keyPath, StandardCharsets.UTF_8).trim();
                byte[] raw = Base64.getDecoder().decode(line);
                return new SecretKeySpec(raw, "AES");
            }

            Files.createDirectories(keyPath.getParent());
            byte[] raw = new byte[32];
            new SecureRandom().nextBytes(raw);
            String line = Base64.getEncoder().encodeToString(raw);
            Files.writeString(keyPath, line, StandardCharsets.UTF_8);
            return new SecretKeySpec(raw, "AES");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load or create master key", e);
        }
    }
}
