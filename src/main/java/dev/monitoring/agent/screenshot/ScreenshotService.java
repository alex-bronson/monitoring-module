package dev.monitoring.agent.screenshot;

import java.nio.file.Path;
import java.util.List;

public interface ScreenshotService {
    /**
     * Выполняет capture all.
     */
    List<Path> captureAll(String reason);
}
