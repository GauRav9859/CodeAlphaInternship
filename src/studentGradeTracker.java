import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class studentGradeTracker {

    static class Student {
        private final String name;
        private final double grade;

        Student(String name, double grade) {
            this.name = name;
            this.grade = grade;
        }

        public String getName() {
            return name;
        }

        public double getGrade() {
            return grade;
        }
    }

    private static final List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Student Grade Tracker =====");
            System.out.println("1. Add Student Grade");
            System.out.println("2. Show Summary Report");
            System.out.println("3. Show All Students");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = readInt(sc);

            switch (choice) {
                case 1 -> addStudent(sc);
                case 2 -> showSummary();
                case 3 -> showAllStudents();
                case 4 -> {
                    System.out.println("Exiting program...");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void addStudent(Scanner sc) {
        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();
        while (name.isEmpty()) {
            System.out.print("Name cannot be empty. Enter student name again: ");
            name = sc.nextLine().trim();
        }

        System.out.print("Enter grade (0 to 100): ");
        double grade = readDouble(sc);

        while (grade < 0 || grade > 100) {
            System.out.print("Invalid grade. Enter grade between 0 and 100: ");
            grade = readDouble(sc);
        }

        students.add(new Student(name, grade));
        System.out.println("Student grade added successfully.");
    }

    private static void showSummary() {
        if (students.isEmpty()) {
            System.out.println("No student data available.");
            return;
        }

        double total = 0;
        double highest = students.get(0).getGrade();
        double lowest = students.get(0).getGrade();
        String highestStudent = students.get(0).getName();
        String lowestStudent = students.get(0).getName();

        for (Student s : students) {
            total += s.getGrade();

            if (s.getGrade() > highest) {
                highest = s.getGrade();
                highestStudent = s.getName();
            }

            if (s.getGrade() < lowest) {
                lowest = s.getGrade();
                lowestStudent = s.getName();
            }
        }

        double average = total / students.size();

        System.out.println("\n===== Summary Report =====");
        System.out.println("Total Students : " + students.size());
        System.out.printf("Average Grade  : %.2f%n", average);
        System.out.println("Highest Grade  : " + highest + " (" + highestStudent + ")");
        System.out.println("Lowest Grade   : " + lowest + " (" + lowestStudent + ")");
    }

    private static void showAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No student data available.");
            return;
        }

        System.out.println("\n===== All Students =====");
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            System.out.println((i + 1) + ". " + s.getName() + " - " + s.getGrade());
        }
    }

    private static int readInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine(); // clear buffer
        return value;
    }

    private static double readDouble(Scanner sc) {
        while (!sc.hasNextDouble()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        double value = sc.nextDouble();
        sc.nextLine(); // clear buffer
        return value;
    }
}