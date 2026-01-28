package dev.monitoring.agent.profile;

import oshi.SystemInfo;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HWDiskStore;
import oshi.hardware.NetworkIF;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OshiComputerProfiler implements ComputerProfiler {

    private final SystemInfo systemInfo = new SystemInfo();
    private final EmailClientDetector emailClientDetector;

    public OshiComputerProfiler(EmailClientDetector emailClientDetector) {
        this.emailClientDetector = emailClientDetector;
    }

    /**
     * Выполняет collect.
     */
    @Override
    public ComputerProfile collect() {
        ComputerProfile profile = new ComputerProfile();
        profile.setOsName(systemInfo.getOperatingSystem().getFamily());
        profile.setOsVersion(systemInfo.getOperatingSystem().getVersionInfo().getVersion());
        profile.setCpuName(systemInfo.getHardware().getProcessor().getProcessorIdentifier().getName());
        profile.setTotalMemoryBytes(systemInfo.getHardware().getMemory().getTotal());
        profile.setDisks(readDisks());
        profile.setGpus(readGpus());
        profile.setMacs(readMacs());
        profile.setUsers(UserResolver.resolveAllUsers(systemInfo));
        profile.setInstalledBy(System.getProperty("user.name", "unknown"));
        profile.setEmailClients(emailClientDetector.detect());
        return profile;
    }

    private List<ComputerProfile.DiskInfo> readDisks() {
        List<ComputerProfile.DiskInfo> disks = new ArrayList<>();
        for (HWDiskStore disk : systemInfo.getHardware().getDiskStores()) {
            ComputerProfile.DiskInfo info = new ComputerProfile.DiskInfo();
            info.setName(disk.getName());
            info.setModel(disk.getModel());
            info.setSizeBytes(disk.getSize());
            info.setType(classifyDiskType(disk.getModel()));
            disks.add(info);
        }
        return disks;
    }

    /**
     * Выполняет read gpus.
     */
    private List<String> readGpus() {
        List<String> gpus = new ArrayList<>();
        for (GraphicsCard card : systemInfo.getHardware().getGraphicsCards()) {
            if (card.getName() != null && !card.getName().isBlank()) {
                gpus.add(card.getName());
            }
        }
        return gpus;
    }

    /**
     * Выполняет read macs.
     */
    private List<String> readMacs() {
        List<String> macs = new ArrayList<>();
        for (NetworkIF net : systemInfo.getHardware().getNetworkIFs()) {
            String mac = net.getMacaddr();
            if (mac != null && !mac.isBlank()) {
                macs.add(mac);
            }
        }
        return macs;
    }

    /**
     * Выполняет classify disk type.
     */
    private String classifyDiskType(String model) {
        if (model == null) {
            return "UNKNOWN";
        }
        String value = model.toLowerCase();
        if (value.contains("ssd") || value.contains("nvme") || value.contains("solid")) {
            return "SSD";
        }
        if (value.contains("hdd") || value.contains("hard") || value.contains("sata")) {
            return "HDD";
        }
        return "UNKNOWN";
    }
}
