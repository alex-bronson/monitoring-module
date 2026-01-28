package dev.monitoring.agent.profile;

import oshi.SystemInfo;
import oshi.software.os.OSSession;
import oshi.software.os.OperatingSystem;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class UserResolver {

    private UserResolver() {
    }

    /**
     * Выполняет resolve all users.
     */
    public static List<String> resolveAllUsers(SystemInfo systemInfo) {
        Set<String> users = new HashSet<>();
        OperatingSystem os = systemInfo.getOperatingSystem();
        for (OSSession session : os.getSessions()) {
            if (session.getUserName() != null && !session.getUserName().isBlank()) {
                users.add(session.getUserName());
            }
        }

        String family = os.getFamily().toLowerCase();
        if (family.contains("windows")) {
            users.addAll(readUsersFromCommand("net user"));
        } else if (family.contains("linux")) {
            users.addAll(readUsersFromPasswd());
        }

        return new ArrayList<>(users);
    }

    /**
     * Выполняет read users from command.
     */
    private static List<String> readUsersFromCommand(String command) {
        List<String> users = new ArrayList<>();
        try {
            Process process = Runtime.getRuntime().exec(command);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                boolean inList = false;
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("---")) {
                        inList = true;
                        continue;
                    }
                    if (!inList) {
                        continue;
                    }
                    if (line.toLowerCase().contains("command completed")) {
                        break;
                    }
                    String[] parts = line.trim().split("\\s+");
                    for (String part : parts) {
                        if (!part.isBlank()) {
                            users.add(part.trim());
                        }
                    }
                }
            }
            process.waitFor();
        } catch (Exception ignored) {
        }
        return users;
    }

    /**
     * Выполняет read users from passwd.
     */
    private static List<String> readUsersFromPasswd() {
        List<String> users = new ArrayList<>();
        try {
            Path passwd = Path.of("/etc/passwd");
            if (!Files.exists(passwd)) {
                return users;
            }
            for (String line : Files.readAllLines(passwd)) {
                if (line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(":");
                if (parts.length > 0 && !parts[0].isBlank()) {
                    users.add(parts[0].trim());
                }
            }
        } catch (Exception ignored) {
        }
        return users;
    }
}
