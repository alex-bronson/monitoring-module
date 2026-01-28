package dev.monitoring.agent.profile;

import java.util.ArrayList;
import java.util.List;

public class ComputerProfile {

    private String osName;
    private String osVersion;
    private String cpuName;
    private long totalMemoryBytes;
    private List<DiskInfo> disks = new ArrayList<>();
    private List<String> gpus = new ArrayList<>();
    private List<String> macs = new ArrayList<>();
    private List<String> users = new ArrayList<>();
    private String installedBy;
    private List<String> emailClients = new ArrayList<>();

    /**
     * Возвращает значение osName.
     */
    public String getOsName() {
        return osName;
    }

    public void setOsName(String osName) {
        this.osName = osName;
    }

    /**
     * Возвращает значение osVersion.
     */
    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    /**
     * Возвращает значение cpuName.
     */
    public String getCpuName() {
        return cpuName;
    }

    public void setCpuName(String cpuName) {
        this.cpuName = cpuName;
    }

    /**
     * Возвращает значение totalMemoryBytes.
     */
    public long getTotalMemoryBytes() {
        return totalMemoryBytes;
    }

    public void setTotalMemoryBytes(long totalMemoryBytes) {
        this.totalMemoryBytes = totalMemoryBytes;
    }

    /**
     * Возвращает значение disks.
     */
    public List<DiskInfo> getDisks() {
        return disks;
    }

    public void setDisks(List<DiskInfo> disks) {
        this.disks = disks;
    }

    /**
     * Возвращает значение gpus.
     */
    public List<String> getGpus() {
        return gpus;
    }

    public void setGpus(List<String> gpus) {
        this.gpus = gpus;
    }

    /**
     * Возвращает значение macs.
     */
    public List<String> getMacs() {
        return macs;
    }

    public void setMacs(List<String> macs) {
        this.macs = macs;
    }

    /**
     * Возвращает значение users.
     */
    public List<String> getUsers() {
        return users;
    }

    public void setUsers(List<String> users) {
        this.users = users;
    }

    /**
     * Возвращает значение installedBy.
     */
    public String getInstalledBy() {
        return installedBy;
    }

    public void setInstalledBy(String installedBy) {
        this.installedBy = installedBy;
    }

    /**
     * Возвращает значение emailClients.
     */
    public List<String> getEmailClients() {
        return emailClients;
    }

    public void setEmailClients(List<String> emailClients) {
        this.emailClients = emailClients;
    }

    public static class DiskInfo {
        private String name;
        private String model;
        private long sizeBytes;
        private String type;

        /**
         * Возвращает значение name.
         */
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        /**
         * Возвращает значение model.
         */
        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        /**
         * Возвращает значение sizeBytes.
         */
        public long getSizeBytes() {
            return sizeBytes;
        }

        public void setSizeBytes(long sizeBytes) {
            this.sizeBytes = sizeBytes;
        }

        /**
         * Возвращает значение type.
         */
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }
}
