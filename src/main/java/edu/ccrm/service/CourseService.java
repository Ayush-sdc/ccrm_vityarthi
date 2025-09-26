package edu.ccrm.service;

import edu.ccrm.domain.Course;
import edu.ccrm.domain.Semester;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class CourseService {
    private final Map<String, Course> courses = new LinkedHashMap<>();

    public void menu(Scanner sc) {
        while (true) {
            System.out.println("\nCourse Menu\n1. Add Course\n2. List Courses\n3. Search/Filter\n4. Update Course\n5. Deactivate Course\n6. Back");
            System.out.print("Choose> ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> addCourse(sc);
                case "2" -> list();
                case "3" -> search(sc);
                case "4" -> updateCourse(sc);
                case "5" -> deactivate(sc);
                case "6" -> { return; }
                default -> System.out.println("Invalid");
            }
        }
    }

    private void addCourse(Scanner sc) {
        System.out.print("prefix: "); String p = sc.nextLine().trim();
        System.out.print("number: "); String n = sc.nextLine().trim();
        System.out.print("title: "); String title = sc.nextLine().trim();
        System.out.print("credits: "); int credits = Integer.parseInt(sc.nextLine().trim());
        System.out.print("instructor: "); String instr = sc.nextLine().trim();
        System.out.print("semester (SPRING/SUMMER/FALL): "); String sem = sc.nextLine().trim().toUpperCase();
        System.out.print("department: "); String dept = sc.nextLine().trim();
        Semester semester;
        try {
            semester = Semester.valueOf(sem);
        } catch (Exception e) {
            System.out.println("Invalid semester. Defaulting to FALL.");
            semester = Semester.FALL;
        }
        Course course = new Course.Builder(p, n)
                .title(title)
                .credits(credits)
                .instructor(instr)
                .semester(semester)
                .department(dept)
                .build();
        courses.put(course.getCode().toString(), course);
        System.out.println("Added: " + course);
    }

    private void list() {
        courses.values().forEach(System.out::println);
    }

    private void search(Scanner sc) {
        System.out.println("Search by: 1-Instructor 2-Department 3-Semester");
        String opt = sc.nextLine().trim();
        switch (opt) {
            case "1" -> {
                System.out.print("Instructor name substring: "); String q = sc.nextLine().trim();
                courses.values().stream()
                        .filter(c -> c.getInstructor().toLowerCase().contains(q.toLowerCase()))
                        .forEach(System.out::println);
            }
            case "2" -> {
                System.out.print("Department substring: "); String q = sc.nextLine().trim();
                courses.values().stream()
                        .filter(c -> c.getDepartment().toLowerCase().contains(q.toLowerCase()))
                        .forEach(System.out::println);
            }
            case "3" -> {
                System.out.print("Semester (SPRING/SUMMER/FALL): "); String s = sc.nextLine().trim().toUpperCase();
                try {
                    Semester sem = Semester.valueOf(s);
                    courses.values().stream()
                            .filter(c -> c.getSemester() == sem)
                            .forEach(System.out::println);
                } catch (Exception e) { System.out.println("Invalid semester."); }
            }
            default -> System.out.println("Invalid option");
        }
    }

    private void updateCourse(Scanner sc) {
        System.out.print("Enter course code (e.g., CS-101): "); String code = sc.nextLine().trim();
        Course c = courses.get(code);
        if (c == null) { System.out.println("Not found"); return; }
        System.out.print("New title (leave blank to keep): "); String title = sc.nextLine().trim();
        if (!title.isEmpty()) c.setTitle(title);
        System.out.print("New instructor (leave blank): "); String instr = sc.nextLine().trim();
        if (!instr.isEmpty()) c.setInstructor(instr);
        System.out.print("New credits (leave blank): "); String cred = sc.nextLine().trim();
        if (!cred.isEmpty()) c.setCredits(Integer.parseInt(cred));
        System.out.println("Updated: " + c);
    }

    private void deactivate(Scanner sc) {
        System.out.print("Enter course code to deactivate: "); String code = sc.nextLine().trim();
        Course c = courses.get(code);
        if (c==null) { System.out.println("Not found"); return; }
        c.deactivate();
        System.out.println("Deactivated: " + c);
    }

    // helper to expose courses to other services
    public Map<String, Course> getCoursesMap() { return courses; }
}
