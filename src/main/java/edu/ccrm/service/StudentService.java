package edu.ccrm.service;

import edu.ccrm.domain.Student;

import java.util.*;

public class StudentService {
    private final Map<String, Student> students = new LinkedHashMap<>();

    public void menu(Scanner sc) {
        while (true) {
            System.out.println("\nStudent Menu\n1. Add Student\n2. List Students\n3. Back");
            System.out.print("Choose> ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> addStudent(sc);
                case "2" -> list();
                case "3" -> { return; }
                default -> System.out.println("Invalid");
            }
        }
    }

    private void addStudent(Scanner sc) {
        System.out.print("id: "); String id = sc.nextLine().trim();
        System.out.print("regNo: "); String reg = sc.nextLine().trim();
        System.out.print("fullName: "); String name = sc.nextLine().trim();
        System.out.print("email: "); String email = sc.nextLine().trim();
        Student s = new Student(id, reg, name, email);
        students.put(id, s);
        System.out.println("Added: " + s);
    }

    private void list() {
        students.values().forEach(System.out::println);
    }
}
