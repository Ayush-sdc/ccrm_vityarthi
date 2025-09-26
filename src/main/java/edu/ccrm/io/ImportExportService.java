package edu.ccrm.io;

import edu.ccrm.config.DataStore;
import edu.ccrm.domain.Course;
import edu.ccrm.domain.Student;
import edu.ccrm.domain.Semester;

import java.io.IOException;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * CSV importers. Simple parsing with defensive checks.
 */
public class ImportExportService {
    private final DataStore ds = DataStore.getInstance();

    public Stream<Course> importCourses(Path csv) throws IOException {
        return java.nio.file.Files.lines(csv)
                .filter(line -> !line.isBlank())
                .skip(1) // skip header if present
                .map(line -> {
                    String[] parts = line.split(",");
                    String pfx = parts[0].trim();
                    String num = parts[1].trim();
                    String title = parts[2].trim();
                    int credits = Integer.parseInt(parts[3].trim());
                    String instr = parts[4].trim();
                    Semester sem = Semester.valueOf(parts[5].trim().toUpperCase());
                    String dept = parts.length>6?parts[6].trim():"";
                    Course c = new Course.Builder(pfx, num).title(title).credits(credits).instructor(instr).semester(sem).department(dept).build();
                    ds.getCourses().put(c.getCode().toString(), c);
                    return c;
                });
    }

    public Stream<Student> importStudents(Path csv) throws IOException {
        return java.nio.file.Files.lines(csv)
                .filter(line -> !line.isBlank())
                .skip(1)
                .map(line -> {
                    String[] p = line.split(",");
                    String id = p[0].trim();
                    String reg = p[1].trim();
                    String name = p[2].trim();
                    String email = p[3].trim();
                    Student s = new Student(id, reg, name, email);
                    ds.getStudents().put(id, s);
                    return s;
                });
    }

    public void exportAll(Path dir) throws IOException {
        DataStore.getInstance().exportToCsv(dir);
    }
}
