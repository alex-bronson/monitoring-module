package dev.monitoring.agent.profile;

import java.util.List;

public interface EmailClientDetector {
    /**
     * Выполняет detect.
     */
    List<String> detect();
}
