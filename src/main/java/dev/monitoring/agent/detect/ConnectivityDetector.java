package dev.monitoring.agent.detect;

public interface ConnectivityDetector {
    /**
     * Выполняет check.
     */
    ConnectivityResult check();
}
