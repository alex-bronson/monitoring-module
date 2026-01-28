package dev.monitoring.agent.util;

import oshi.SystemInfo;
import oshi.software.os.OSSession;
import oshi.software.os.OperatingSystem;
import org.springframework.stereotype.Service;

import java.util.Comparator;

@Service
public class InteractiveUserResolver {

    private final SystemInfo systemInfo = new SystemInfo();

    /**
     * Выполняет resolve.
     */
    public String resolve() {
        OperatingSystem os = systemInfo.getOperatingSystem();
        return os.getSessions().stream()
                .filter(s -> s.getUserName() != null && !s.getUserName().isBlank())
                .max(Comparator.comparingLong(OSSession::getLoginTime))
                .map(OSSession::getUserName)
                .orElse("unknown");
    }
}
