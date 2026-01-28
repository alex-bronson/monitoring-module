package dev.monitoring.agent.id;

import dev.monitoring.agent.util.FingerprintUtil;
import oshi.SystemInfo;
import oshi.hardware.HWDiskStore;
import oshi.hardware.NetworkIF;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ComputerIdService {

    private final SystemInfo systemInfo = new SystemInfo();

    /**
     * Выполняет generate.
     */
    public String generate() {
        List<String> parts = new ArrayList<>();
        parts.add(normalize(systemInfo.getHardware().getComputerSystem().getSerialNumber()));
        parts.add(normalize(systemInfo.getHardware().getComputerSystem().getHardwareUUID()));
        parts.add(normalize(systemInfo.getHardware().getComputerSystem().getBaseboard().getSerialNumber()));
        parts.add(normalize(systemInfo.getHardware().getComputerSystem().getFirmware().getVersion()));
        parts.add(normalize(systemInfo.getHardware().getProcessor().getProcessorIdentifier().getProcessorID()));

        List<String> disks = new ArrayList<>();
        for (HWDiskStore disk : systemInfo.getHardware().getDiskStores()) {
            if (disk.getSerial() != null && !disk.getSerial().isBlank()) {
                disks.add(normalize(disk.getSerial()));
            }
        }
        disks.sort(Comparator.naturalOrder());
        parts.addAll(disks);

        List<String> macs = new ArrayList<>();
        for (NetworkIF net : systemInfo.getHardware().getNetworkIFs()) {
            if (net.getMacaddr() != null && !net.getMacaddr().isBlank()) {
                macs.add(normalize(net.getMacaddr()));
            }
        }
        macs.sort(Comparator.naturalOrder());
        parts.addAll(macs);

        return FingerprintUtil.sha256Hex(parts);
    }

    /**
     * Выполняет normalize.
     */
    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().replaceAll("\\s+", "").toUpperCase();
    }
}
