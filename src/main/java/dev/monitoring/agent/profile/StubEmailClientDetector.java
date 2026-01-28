package dev.monitoring.agent.profile;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class StubEmailClientDetector implements EmailClientDetector {
    /**
     * Выполняет detect.
     */
    @Override
    public List<String> detect() {
        return Collections.emptyList();
    }
}
