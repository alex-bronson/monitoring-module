package dev.monitoring.agent.detect;

import java.util.List;

public class ConnectivityResult {

    private final boolean online;
    private final String method;
    private final List<String> targets;
    private final String matchedTarget;

    public ConnectivityResult(boolean online, String method, List<String> targets, String matchedTarget) {
        this.online = online;
        this.method = method;
        this.targets = targets;
        this.matchedTarget = matchedTarget;
    }

    /**
     * Возвращает, установлен ли online.
     */
    public boolean isOnline() {
        return online;
    }

    /**
     * Возвращает значение method.
     */
    public String getMethod() {
        return method;
    }

    /**
     * Возвращает значение targets.
     */
    public List<String> getTargets() {
        return targets;
    }

    /**
     * Возвращает значение matchedTarget.
     */
    public String getMatchedTarget() {
        return matchedTarget;
    }
}
