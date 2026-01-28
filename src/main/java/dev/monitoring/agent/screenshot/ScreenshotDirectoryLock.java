package dev.monitoring.agent.screenshot;

import dev.monitoring.agent.config.AgentConfig;
import dev.monitoring.agent.config.AgentProperties;
import dev.monitoring.agent.config.ConfigService;
import dev.monitoring.agent.runtime.AgentRuntimeContext;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Component
public class ScreenshotDirectoryLock {

    private final AgentRuntimeContext runtimeContext;
    private final ConfigService configService;
    private final AgentProperties properties;
    private FileChannel channel;
    private FileLock lock;

    public ScreenshotDirectoryLock(AgentRuntimeContext runtimeContext,
                                   ConfigService configService,
                                   AgentProperties properties) {
        this.runtimeContext = runtimeContext;
        this.configService = configService;
        this.properties = properties;
    }

    /**
     * Выполняет lock directory.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void lockDirectory() {
        if (!properties.getScreenshots().isLockEnabled()) {
            return;
        }

        AgentConfig cfg = runtimeContext.getConfig();
        if (cfg == null) {
            cfg = configService.loadOrCreate();
        }

        String dirPath = cfg.getScreenshotDir();
        if (dirPath == null || dirPath.isBlank()) {
            return;
        }

        try {
            Path dir = Path.of(dirPath);
            Files.createDirectories(dir);
            Path lockFile = dir.resolve(".agent.lock");
            channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            lock = channel.lock();
        } catch (Exception ignored) {
        }
    }

    /**
     * Выполняет release lock.
     */
    @PreDestroy
    public void releaseLock() {
        try {
            if (lock != null && lock.isValid()) {
                lock.release();
            }
        } catch (Exception ignored) {
        }

        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
        } catch (Exception ignored) {
        }
    }
}
