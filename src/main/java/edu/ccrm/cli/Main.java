package edu.ccrm.cli;

import edu.ccrm.config.AppConfig;
import edu.ccrm.config.DataStore;
import edu.ccrm.domain.Course;
import edu.ccrm.domain.Grade;
import edu.ccrm.io.BackupService;
import edu.ccrm.io.ImportExportService;
import edu.ccrm.service.CourseService;
import edu.ccrm.service.EnrollmentService;
import edu.ccrm.service.StudentService;
import edu.ccrm.util.RecursionUtils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AppConfig cfg = AppConfig.getInstance();
        System.out.println("Welcome to CCRM — config: " + cfg);

        Scanner sc = new Scanner(System.in);
        StudentService studentService = new StudentService();
        CourseService courseService = new CourseService();
        EnrollmentService enrollmentService = new EnrollmentService();
        ImportExportService io = new ImportExportService();
        BackupService backup = new BackupService();

        MAIN_LOOP:
        while (true) {
            System.out.println("\nMain Menu\n1. Manage Students\n2. Manage Courses\n3. Enrollment/Grades\n4. Import/Export Data\n5. Backup & Show Backup Size\n6. Reports\n7. Exit");
            System.out.print("Choose> ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> studentService.menu(sc);
                case "2" -> courseService.menu(sc);
                case "3" -> enrollmentMenu(sc, enrollmentService);
                case "4" -> importExportMenu(sc, io);
                case "5" -> {
                    try {
                        Path exported = Paths.get("data/exports");
                        DataStore.getInstance().exportToCsv(exported);
                        Path backupDir = backup.backup(exported.resolve("students_export.csv"), exported.resolve("courses_export.csv"), exported.resolve("enrollments_export.csv"));
                        System.out.println("Backup created at: " + backupDir);
                        long size = RecursionUtils.totalSize(backupDir);
                        System.out.println("Total backup size (bytes): " + size);
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
                case "6" -> reports(sc);
                case "7" -> { System.out.println("Exiting..."); break MAIN_LOOP; }
                default -> System.out.println("Not implemented yet."); 
            }
        }
        sc.close();
    }

    private static void enrollmentMenu(Scanner sc, EnrollmentService svc) {
        while (true) {
            System.out.println("\nEnrollment Menu\n1. Enroll Student\n2. Unenroll Student\n3. Record Grade\n4. Print Transcript\n5. Back");
            System.out.print("Choose> ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> {
                    try {
                        System.out.print("studentId: "); String sid = sc.nextLine().trim();
                        System.out.print("courseCode (e.g., CS-101): "); String code = sc.nextLine().trim();
                        String[] parts = code.split("-") ;
                        svc.enrollStudent(sid, new Course.CourseCode(parts[0], parts[1]));
                        System.out.println("Enrolled."); 
                    } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
                }
                case "2" -> {
                    System.out.print("studentId: "); String sid = sc.nextLine().trim();
                    System.out.print("courseCode: "); String code = sc.nextLine().trim();
                    svc.unenrollStudent(sid, code);
                    System.out.println("Unenrolled (if existed).");
                }
                case "3" -> {
                    System.out.print("studentId: "); String sid = sc.nextLine().trim();
                    System.out.print("courseCode: "); String code = sc.nextLine().trim();
                    System.out.print("grade (S/A/B/C/D/E/F): "); String g = sc.nextLine().trim().toUpperCase();
                    Grade grade = Grade.valueOf(g);
                    svc.recordGrade(sid, code, grade);
                    System.out.println("Recorded grade."); 
                }
                case "4" -> {
                    System.out.print("studentId: "); String sid = sc.nextLine().trim();
                    System.out.println(svc.printTranscript(sid));
                }
                case "5" -> { return; }
                default -> System.out.println("Invalid"); 
            }
        }
    }

    private static void importExportMenu(Scanner sc, ImportExportService io) {
        System.out.println("\nImport/Export\n1. Import Courses from CSV\n2. Import Students from CSV\n3. Export All to data/exports\n4. Back");
        System.out.print("Choose> ");
        String c = sc.nextLine().trim();
        try {
            switch (c) {
                case "1" -> {
                    System.out.print("Path to courses CSV: "); String p = sc.nextLine().trim();
                    io.importCourses(Paths.get(p)).forEach(System.out::println);
                }
                case "2" -> {
                    System.out.print("Path to students CSV: "); String p2 = sc.nextLine().trim();
                    io.importStudents(Paths.get(p2)).forEach(System.out::println);
                }
                case "3" -> {
                    io.exportAll(Paths.get("data/exports"));
                    System.out.println("Exported to data/exports"); 
                }
                case "4" -> { return; }
                default -> System.out.println("Invalid"); 
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static void reports(Scanner sc) {
        System.out.println("Reports: top students by GPA or GPA distribution not yet implemented (stub).");
    }
}
