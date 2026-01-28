package dev.monitoring.agent.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;

public final class FingerprintUtil {

    private FingerprintUtil() {
    }

    /**
     * Выполняет sha256 hex.
     */
    public static String sha256Hex(List<String> parts) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String joined = String.join("|", parts);
            byte[] hash = digest.digest(joined.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Fingerprint hashing failed", e);
        }
    }
}
