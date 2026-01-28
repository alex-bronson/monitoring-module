package dev.monitoring.agent.util;

import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;

@Service
public class NetworkInfoService {

    /**
     * Возвращает значение localIp.
     */
    public String getLocalIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "unknown";
        }
    }

    /**
     * Возвращает значение primaryMac.
     */
    public String getPrimaryMac() {
        try {
            for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nic.isUp() || nic.isLoopback() || nic.getHardwareAddress() == null) {
                    continue;
                }
                byte[] mac = nic.getHardwareAddress();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < mac.length; i++) {
                    sb.append(String.format("%02X", mac[i]));
                    if (i < mac.length - 1) {
                        sb.append(":");
                    }
                }
                return sb.toString();
            }
        } catch (Exception ignored) {
        }
        return "00:00:00:00:00:00";
    }
}
