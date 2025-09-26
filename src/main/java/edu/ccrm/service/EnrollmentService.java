package edu.ccrm.service;

import edu.ccrm.config.AppConfig;
import edu.ccrm.config.DataStore;
import edu.ccrm.domain.Course;
import edu.ccrm.domain.Enrollment;
import edu.ccrm.domain.Grade;
import edu.ccrm.domain.Student;
import edu.ccrm.exceptions.DuplicateEnrollmentException;
import edu.ccrm.exceptions.MaxCreditLimitExceededException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * EnrollmentService: enroll/unenroll, record grades, compute GPA
 */
public class EnrollmentService {
    private final DataStore ds = DataStore.getInstance();
    private final AppConfig cfg = AppConfig.getInstance();

    public void enrollStudent(String studentId, Course.CourseCode courseCode) throws DuplicateEnrollmentException {
        Map<String, Student> students = ds.getStudents();
        Map<String, Course> courses = ds.getCourses();
        Optional<Student> sOpt = Optional.ofNullable(students.get(studentId));
        if (sOpt.isEmpty()) throw new IllegalArgumentException("Student not found: " + studentId);
        Course c = courses.get(courseCode.toString());
        if (c==null) throw new IllegalArgumentException("Course not found: " + courseCode);

        // duplicate check
        boolean already = ds.getEnrollments().values().stream()
                .anyMatch(e -> e.getStudentId().equals(studentId) && e.getCourseCode().toString().equals(courseCode.toString()));
        if (already) throw new DuplicateEnrollmentException("Student already enrolled in course: " + courseCode);

        // business rule: max credits per semester
        int max = cfg.getMaxCreditsPerSemester();
        int currentCredits = ds.getEnrollments().values().stream()
                .filter(e -> e.getStudentId().equals(studentId))
                .mapToInt(e -> {
                    Course cc = courses.get(e.getCourseCode().toString());
                    return cc==null?0:cc.getCredits();
                }).sum();
        if (currentCredits + c.getCredits() > max) {
            throw new MaxCreditLimitExceededException("Enrolling exceeds max credits: " + max);
        }

        Enrollment en = new Enrollment(studentId, courseCode);
        ds.getEnrollments().put(en.getId(), en);
        // associate in student record
        Student st = students.get(studentId);
        st.enroll(en);
    }

    public void unenrollStudent(String studentId, String courseCodeStr) {
        var entries = ds.getEnrollments().entrySet().stream()
                .filter(e -> e.getValue().getStudentId().equals(studentId) && e.getValue().getCourseCode().toString().equals(courseCodeStr))
                .collect(Collectors.toList());
        for (var en : entries) {
            ds.getEnrollments().remove(en.getKey());
            Student s = ds.getStudents().get(studentId);
            if (s!=null) s.unenroll(en.getValue());
        }
    }

    public void recordGrade(String studentId, String courseCodeStr, Grade grade) {
        ds.getEnrollments().values().stream()
                .filter(e -> e.getStudentId().equals(studentId) && e.getCourseCode().toString().equals(courseCodeStr))
                .findFirst()
                .ifPresent(e -> e.setGrade(grade));
    }

    public double computeGPA(String studentId) {
        Map<String, Course> courses = ds.getCourses();
        List<Enrollment> graded = ds.getEnrollments().values().stream()
                .filter(e -> e.getStudentId().equals(studentId) && e.getGrade()!=null)
                .collect(Collectors.toList());
        double totalPoints = graded.stream().mapToDouble(e -> {
            Course c = courses.get(e.getCourseCode().toString());
            return (c==null?0.0: c.getCredits() * e.getGrade().getPoints());
        }).sum();
        int totalCredits = graded.stream().mapToInt(e -> {
            Course c = courses.get(e.getCourseCode().toString());
            return c==null?0: c.getCredits();
        }).sum();
        if (totalCredits==0) return 0.0;
        return totalPoints / totalCredits;
    }

    public String printTranscript(String studentId) {
        Student s = ds.getStudents().get(studentId);
        if (s==null) throw new IllegalArgumentException("Student not found"); 
        StringBuilder sb = new StringBuilder();
        sb.append("Transcript for: ").append(s.getFullName()).append("\n");
        ds.getEnrollments().values().stream()
            .filter(e -> e.getStudentId().equals(studentId))
            .forEach(e -> sb.append(e.toString()).append("\n"));
        sb.append(String.format("GPA: %.2f", computeGPA(studentId)));
        return sb.toString();
    }
}
