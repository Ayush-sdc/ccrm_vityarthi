package edu.ccrm.config;

import edu.ccrm.domain.Course;
import edu.ccrm.domain.Enrollment;
import edu.ccrm.domain.Student;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collection;

/**
 * Simple in-memory datastore singleton. Provides export helpers.
 */
public class DataStore {
    private static volatile DataStore instance;
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final Map<String, Enrollment> enrollments = new LinkedHashMap<>();

    private DataStore() {}

    public static DataStore getInstance() {
        if (instance==null) {
            synchronized (DataStore.class) {
                if (instance==null) instance = new DataStore();
            }
        }
        return instance;
    }

    public Map<String, Student> getStudents() { return students; }
    public Map<String, Course> getCourses() { return courses; }
    public Map<String, Enrollment> getEnrollments() { return enrollments; }

    public void exportToCsv(Path dir) throws IOException {
        Files.createDirectories(dir);
        Path sfile = dir.resolve("students_export.csv");
        Path cfile = dir.resolve("courses_export.csv");
        Path efile = dir.resolve("enrollments_export.csv");

        // students
        StringBuilder sb = new StringBuilder("id,regNo,fullName,email,active,createdAt\n");
        for (Student s : students.values()) {
            sb.append(s.toCsv()).append("\n");
        }
        Files.writeString(sfile, sb.toString());

        // courses
        StringBuilder cb = new StringBuilder("code,title,credits,instructor,semester,department,active\n");
        for (Course c : courses.values()) {
            cb.append(c.getCode()).append(",").append(c.getTitle()).append(",").append(c.getCredits())
              .append(",").append(c.getInstructor()).append(",").append(c.getSemester())
              .append(",").append(c.getDepartment()).append(",").append(c.isActive()).append("\n");
        }
        Files.writeString(cfile, cb.toString());

        // enrollments
        StringBuilder eb = new StringBuilder("id,studentId,courseCode,enrolledAt,grade\n");
        for (Enrollment e : enrollments.values()) {
            eb.append(e.toCsv()).append("\n");
        }
        Files.writeString(efile, eb.toString());
    }
}
