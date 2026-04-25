package com.screensnapper.core;

import com.screensnapper.config.NamingStrategy;
import com.screensnapper.config.Settings;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

public class ScreenshotEngine {
    private final Settings settings;

    public ScreenshotEngine(Settings settings) {
        this.settings = settings;
    }

    public void takeScreenshot() {
        try {
            Robot robot = new Robot();
            Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
            BufferedImage screenFullImage = robot.createScreenCapture(screenRect);

            Path savePath = Paths.get(settings.getSaveDirectory());
            if (!Files.exists(savePath)) {
                Files.createDirectories(savePath);
            }

            String fileName = formatFileName(savePath);
            File outputFile = new File(savePath.toFile(), fileName + ".png");
            ImageIO.write(screenFullImage, "png", outputFile);
            System.out.println("Screenshot saved to: " + outputFile.getAbsolutePath());
        } catch (AWTException | IOException ex) {
            System.err.println("Error capturing screenshot: " + ex.getMessage());
        }
    }

    private String formatFileName(Path savePath) {
        if (settings.getNamingStrategy() == NamingStrategy.TIMESTAMP) {
            return formatTimestamp();
        } else {
            return formatTemplate(savePath);
        }
    }

    private String formatTimestamp() {
        String pattern = settings.getNamingConvention();
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return LocalDateTime.now().format(formatter);
        } catch (Exception e) {
            return "Screenshot_" + System.currentTimeMillis();
        }
    }

    private String formatTemplate(Path savePath) {
        String template = settings.getNamingTemplate(); // e.g. "Shot_{n}"
        if (!template.contains("{n}")) {
            return template + "_" + System.currentTimeMillis();
        }

        // Escape template for regex, but replace {n} with a capturing group for digits
        String regex = Pattern.quote(template).replace("{n}", "\\E(\\d+)\\Q") + "\\.png$";
        Pattern pattern = Pattern.compile("^" + regex);

        int maxIndex = 0;
        try (Stream<Path> files = Files.list(savePath)) {
            maxIndex = files
                .map(p -> p.getFileName().toString())
                .map(pattern::matcher)
                .filter(Matcher::find)
                .mapToInt(m -> Integer.parseInt(m.group(1)))
                .max()
                .orElse(0);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return template.replace("{n}", String.valueOf(maxIndex + 1));
    }
}
