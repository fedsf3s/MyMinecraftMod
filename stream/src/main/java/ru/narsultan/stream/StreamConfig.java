package ru.narsultan.stream;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Properties;

final class StreamConfig {
    final Path path;
    volatile boolean enabled;
    volatile String channel, oauth;
    volatile int cooldownSeconds, anvilHeight;
    volatile boolean enableAnvil;
    volatile double centerX, centerY, centerZ;
    volatile Set<String> allowedCommands;
    private StreamConfig(Path path) { this.path = path; reload(); }
    static StreamConfig load(Path path) { return new StreamConfig(path); }
    synchronized void reload() {
        Properties p = new Properties();
        try {
            Files.createDirectories(path.getParent());
            if (Files.notExists(path)) {
                p.setProperty("enabled", "false"); p.setProperty("channel", "your_channel"); p.setProperty("oauth", "oauth:PUT_TOKEN_HERE");
                p.setProperty("cooldown_seconds", "15"); p.setProperty("enable_anvil", "true"); p.setProperty("anvil_height", "5");
                p.setProperty("center_x", "0"); p.setProperty("center_y", "64"); p.setProperty("center_z", "0");
                p.setProperty("allowed_commands", "!яблоко,!еда,!наковальня");
                try (var out = Files.newOutputStream(path)) { p.store(out, "NAR SULTAN STREAM - keep your OAuth token private"); }
            }
            try (var in = Files.newInputStream(path)) { p.load(in); }
        } catch (IOException e) { throw new IllegalStateException("Cannot read NAR SULTAN STREAM config", e); }
        enabled = Boolean.parseBoolean(p.getProperty("enabled", "false"));
        channel = p.getProperty("channel", "").replace("#", "").trim(); oauth = p.getProperty("oauth", "").trim();
        cooldownSeconds = Math.max(1, Math.min(3600, Integer.parseInt(p.getProperty("cooldown_seconds", "15"))));
        enableAnvil = Boolean.parseBoolean(p.getProperty("enable_anvil", "false")); anvilHeight = Math.max(3, Math.min(12, Integer.parseInt(p.getProperty("anvil_height", "5"))));
        centerX = Double.parseDouble(p.getProperty("center_x", "0")); centerY = Double.parseDouble(p.getProperty("center_y", "64")); centerZ = Double.parseDouble(p.getProperty("center_z", "0"));
        allowedCommands = Arrays.stream(p.getProperty("allowed_commands", "!яблоко,!еда").split(",")).map(String::trim).collect(Collectors.toUnmodifiableSet());
    }
}
