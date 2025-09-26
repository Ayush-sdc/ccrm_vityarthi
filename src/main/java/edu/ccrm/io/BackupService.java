package edu.ccrm.io;

import edu.ccrm.config.AppConfig;
import java.io.IOException;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.stream.Stream;

public class BackupService {
    private final Path base = AppConfig.getInstance().getDataFolder();

    public Path backup(Path... filesToBackup) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path destDir = base.resolve("backups").resolve(timestamp);
        Files.createDirectories(destDir);
        for (Path p : filesToBackup) {
            Path dest = destDir.resolve(p.getFileName());
            Files.copy(p, dest, StandardCopyOption.COPY_ATTRIBUTES);
        }
        return destDir;
    }

    public long recursiveSize(Path dir) throws IOException {
        try (Stream<Path> s = Files.walk(dir)) {
            return s.filter(Files::isRegularFile)
                    .mapToLong(p -> {
                        try { return Files.size(p); } catch (IOException e) { return 0L; }
                    }).sum();
        }
    }
}
