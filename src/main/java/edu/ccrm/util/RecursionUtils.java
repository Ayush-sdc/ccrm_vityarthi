package edu.ccrm.util;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

/**
 * Recursion utilities: recursively compute total size and list files by depth.
 */
public class RecursionUtils {
    public static long totalSize(Path dir) throws IOException {
        try (Stream<Path> s = Files.walk(dir)) {
            return s.filter(Files::isRegularFile).mapToLong(p -> {
                try { return Files.size(p); } catch (IOException ex) { return 0L; }
            }).sum();
        }
    }

    public static void listByDepth(Path dir, int maxDepth) throws IOException {
        try (Stream<Path> s = Files.walk(dir, maxDepth)) {
            s.forEach(System.out::println);
        }
    }
}
