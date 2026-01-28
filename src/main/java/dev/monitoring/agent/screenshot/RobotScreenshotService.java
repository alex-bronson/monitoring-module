package dev.monitoring.agent.screenshot;

import dev.monitoring.agent.runtime.AgentRuntimeContext;
import org.springframework.stereotype.Service;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class RobotScreenshotService implements ScreenshotService {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final AgentRuntimeContext runtimeContext;

    public RobotScreenshotService(AgentRuntimeContext runtimeContext) {
        this.runtimeContext = runtimeContext;
    }

    /**
     * Выполняет capture all.
     */
    @Override
    public List<Path> captureAll(String reason) {
        List<Path> paths = new ArrayList<>();
        if (GraphicsEnvironment.isHeadless()) {
            return paths;
        }

        try {
            Path dir = Path.of(runtimeContext.getConfig().getScreenshotDir());
            Files.createDirectories(dir);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice[] screens = ge.getScreenDevices();
            Robot robot = new Robot();

            String ts = LocalDateTime.now().format(TS);
            for (int i = 0; i < screens.length; i++) {
                Rectangle bounds = screens[i].getDefaultConfiguration().getBounds();
                BufferedImage image = robot.createScreenCapture(bounds);
                Path out = dir.resolve("incident_" + reason + "_screen_" + i + "_" + ts + ".jpg");
                writeJpeg(image, out, runtimeContext.getConfig().getScreenshotJpegQuality());
                paths.add(out);
            }

            Rectangle all = new Rectangle();
            for (GraphicsDevice screen : screens) {
                all = all.union(screen.getDefaultConfiguration().getBounds());
            }
            BufferedImage combined = robot.createScreenCapture(all);
            Path out = dir.resolve("incident_" + reason + "_all_" + ts + ".jpg");
            writeJpeg(combined, out, runtimeContext.getConfig().getScreenshotJpegQuality());
            paths.add(out);

        } catch (Exception ignored) {
        }

        return paths;
    }

    /**
     * Выполняет write jpeg.
     */
    private void writeJpeg(BufferedImage image, Path out, float quality) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality);
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(Files.newOutputStream(out))) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
    }
}
