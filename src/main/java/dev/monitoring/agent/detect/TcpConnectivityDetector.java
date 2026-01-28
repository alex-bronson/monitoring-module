package dev.monitoring.agent.detect;

import dev.monitoring.agent.runtime.AgentRuntimeContext;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;

@Service
public class TcpConnectivityDetector implements ConnectivityDetector {

    private final AgentRuntimeContext runtimeContext;

    public TcpConnectivityDetector(AgentRuntimeContext runtimeContext) {
        this.runtimeContext = runtimeContext;
    }

    /**
     * Выполняет check.
     */
    @Override
    public ConnectivityResult check() {
        List<String> targets = runtimeContext.getConfig().getConnectivityTargets();
        if (targets == null || targets.isEmpty()) {
            return new ConnectivityResult(false, "tcp_connect", List.of(), null);
        }
        int timeout = runtimeContext.getConfig().getConnectTimeoutMs();
        for (String target : targets) {
            String[] parts = target.split(":");
            if (parts.length != 2) {
                continue;
            }
            String host = parts[0];
            int port = Integer.parseInt(parts[1]);
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(host, port), timeout);
                return new ConnectivityResult(true, "tcp_connect", targets, target);
            } catch (Exception ignored) {
            }
        }
        return new ConnectivityResult(false, "tcp_connect", targets, null);
    }
}
