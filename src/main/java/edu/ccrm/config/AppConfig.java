package edu.ccrm.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class AppConfig {
    private static volatile AppConfig instance;
    private final Path dataFolder;
    private final int maxCreditsPerSemester;

    private AppConfig() {
        this.dataFolder = Paths.get("data");
        this.maxCreditsPerSemester = 24;
    }

    public static AppConfig getInstance() {
        if (instance == null) {
            synchronized (AppConfig.class) {
                if (instance == null) instance = new AppConfig();
            }
        }
        return instance;
    }

    public Path getDataFolder() { return dataFolder; }
    public int getMaxCreditsPerSemester() { return maxCreditsPerSemester; }

    @Override
    public String toString() {
        return "AppConfig{dataFolder=" + dataFolder + ", maxCredits=" + maxCreditsPerSemester + "}";
    }
}
