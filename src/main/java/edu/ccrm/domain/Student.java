package edu.ccrm.domain;

import java.time.LocalDateTime;
import java.util.*;

public class Student extends Person {
    private String regNo;
    private boolean active = true;
    private final LocalDateTime createdAt;
    private final Set<Enrollment> enrolledCourses = new HashSet<>();

    public Student(String id, String regNo, String fullName, String email) {
        super(id, fullName, email);
        this.regNo = regNo;
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public String profile() {
        return String.format("Student[id=%s, regNo=%s, name=%s, email=%s, active=%b]", id, regNo, fullName, email, active);
    }

    public void enroll(Enrollment e) { enrolledCourses.add(e); }
    public void unenroll(Enrollment e) { enrolledCourses.remove(e); }
    public Set<Enrollment> getEnrolledCourses() { return Collections.unmodifiableSet(enrolledCourses); }
    public void deactivate() { this.active = false; }
    public boolean isActive() { return active; }

    // nested inner class example (non-static)
    public class TranscriptPrinter {
        public String print() {
            StringBuilder sb = new StringBuilder();
            sb.append("Transcript for ").append(fullName).append("\n");
            for (Enrollment e : enrolledCourses) {
                sb.append(e).append("\n");
            }
            return sb.toString();
        }
    }

    @Override
    public String toString() {
        return profile();
    }

    // CSV helper used by DataStore export
    public String toCsv() {
        return String.join(",", id, regNo, fullName, email, String.valueOf(active), createdAt.toString());
    }

    public String getRegNo() { return regNo; }
    public String getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
