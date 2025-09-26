package edu.ccrm.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Enrollment {
    private final String id = UUID.randomUUID().toString();
    private final String studentId;
    private final Course.CourseCode courseCode;
    private final LocalDateTime enrolledAt;
    private Grade grade; // can be null until recorded

    public Enrollment(String studentId, Course.CourseCode courseCode) {
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.enrolledAt = LocalDateTime.now();
    }

    public void setGrade(Grade g) { this.grade = g; }
    public Grade getGrade(){ return grade; }

    @Override
    public String toString() {
        return courseCode + " enrolledAt=" + enrolledAt + " grade=" + (grade==null?"N/A":grade);
    }

    public Course.CourseCode getCourseCode(){ return courseCode; }
    public String getStudentId(){ return studentId; }
    public String getId(){ return id; }
    public LocalDateTime getEnrolledAt(){ return enrolledAt; }

    public String toCsv() {
        return String.join(",", id, studentId, courseCode.toString(), enrolledAt.toString(), grade==null?"":grade.name());
    }
}
