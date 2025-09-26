package edu.ccrm.domain;

import java.util.Objects;

public class Course {
    private final CourseCode code;
    private String title;
    private int credits;
    private String instructor;
    private Semester semester;
    private String department;
    private boolean active = true;

    private Course(Builder b) {
        this.code = b.code;
        this.title = b.title;
        this.credits = b.credits;
        this.instructor = b.instructor;
        this.semester = b.semester;
        this.department = b.department;
    }

    public static class CourseCode {
        private final String prefix;
        private final String number;
        public CourseCode(String prefix, String number) {
            this.prefix = prefix;
            this.number = number;
        }
        @Override
        public String toString() { return prefix + "-" + number; }
    }

    public static class Builder {
        private final CourseCode code;
        private String title;
        private int credits;
        private String instructor;
        private Semester semester;
        private String department;

        public Builder(String prefix, String number) {
            this.code = new CourseCode(prefix, number);
        }

        public Builder title(String t){ this.title = t; return this; }
        public Builder credits(int c){ this.credits = c; return this; }
        public Builder instructor(String i){ this.instructor = i; return this; }
        public Builder semester(Semester s){ this.semester = s; return this; }
        public Builder department(String d){ this.department = d; return this; }

        public Course build() {
            Objects.requireNonNull(title, "title required");
            return new Course(this);
        }
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %d credits | %s | %s", code, title, credits, instructor, semester);
    }

    public CourseCode getCode() { return code; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public void deactivate() { this.active = false; }
    public boolean isActive() { return active; }

    public void setTitle(String title) { this.title = title; }
    public void setCredits(int credits) { assert credits>0; this.credits = credits; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    public Semester getSemester() { return semester; }
    public String getDepartment() { return department; }
    public String getInstructor() { return instructor; }
}
