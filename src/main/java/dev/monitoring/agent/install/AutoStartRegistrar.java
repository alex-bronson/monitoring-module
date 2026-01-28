package dev.monitoring.agent.install;

import dev.monitoring.agent.config.AgentProperties;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class AutoStartRegistrar {

    private static final String STARTUP_CMD = "monitoring-agent.cmd";

    private final AgentProperties properties;

    public AutoStartRegistrar(AgentProperties properties) {
        this.properties = properties;
    }

    /**
     * Выполняет register.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void register() {
        if (!properties.getInstall().isAutoStartEnabled()) {
            return;
        }
        if (!isWindows()) {
            return;
        }

        String command = properties.getInstall().getAutoStartCommand();
        if (command == null || command.isBlank()) {
            command = buildCommandFromRuntime();
        }
        if (command == null || command.isBlank()) {
            return;
        }

        String appData = System.getenv("APPDATA");
        if (appData == null || appData.isBlank()) {
            return;
        }

        try {
            Path startupDir = Path.of(appData, "Microsoft", "Windows", "Start Menu", "Programs", "Startup");
            Files.createDirectories(startupDir);
            Path cmdFile = startupDir.resolve(STARTUP_CMD);
            String content = "@echo off" + System.lineSeparator() + command + System.lineSeparator();
            if (Files.exists(cmdFile)) {
                String existing = Files.readString(cmdFile, StandardCharsets.UTF_8);
                if (existing.equals(content)) {
                    return;
                }
            }
            Files.writeString(cmdFile, content, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    /**
     * Выполняет build command from runtime.
     */
    private String buildCommandFromRuntime() {
        String raw = System.getProperty("sun.java.command", "");
        if (raw == null || raw.isBlank()) {
            return null;
        }

        String[] parts = raw.trim().split("\\s+");
        if (parts.length == 0) {
            return null;
        }

        String main = parts[0];
        if (!main.endsWith(".jar")) {
            return null;
        }

        Path jarPath = Path.of(main);
        if (!jarPath.isAbsolute()) {
            jarPath = Path.of(System.getProperty("user.dir")).resolve(jarPath);
        }

        String javaw = resolveJavaw();
        String args = raw.substring(main.length()).trim();
        StringBuilder command = new StringBuilder();
        command.append("\"").append(javaw).append("\" -jar \"").append(jarPath.toAbsolutePath()).append("\"");
        if (!args.isBlank()) {
            command.append(" ").append(args);
        }
        return command.toString();
    }

    /**
     * Выполняет resolve javaw.
     */
    private String resolveJavaw() {
        Path candidate = Path.of(System.getProperty("java.home"), "bin", "javaw.exe");
        if (Files.exists(candidate)) {
            return candidate.toAbsolutePath().toString();
        }
        return "javaw";
    }

    /**
     * Возвращает, установлен ли windows.
     */
    private boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
}
