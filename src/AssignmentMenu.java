
/**
 * Member 3 - Lariosa
 * Provides the menu for accessing Room Assignment features.
 */

import java.time.LocalDate;
import java.util.Scanner;

public class AssignmentMenu {

    private final AssignmentManager manager;
    private final Scanner scanner;

    public AssignmentMenu(AssignmentManager manager) {
        this.manager = manager;
        this.scanner = new Scanner(System.in);
    }

    public void run() {

        boolean running = true;

        while (running) {

            System.out.println("\n===== ROOM ASSIGNMENT MENU =====");
            System.out.println("1. Assign Student");
            System.out.println("2. Check In");
            System.out.println("3. Check Out");
            System.out.println("4. Transfer Student");
            System.out.println("5. View Assignments");
            System.out.println("6. Save Assignments");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {

                    case "1":
                        assignStudent();
                        break;

                    case "2":
                        checkIn();
                        break;

                    case "3":
                        checkOut();
                        break;

                    case "4":
                        transferStudent();
                        break;

                    case "5":
                        viewAssignments();
                        break;

                    case "6":
                        manager.saveAssignments();
                        System.out.println("Assignments saved successfully.");
                        break;

                    case "0":
                        running = false;
                        System.out.println("Exiting Room Assignment Menu.");
                        break;

                    default:
                        System.out.println("Invalid option. Please try again.");
                }

            } catch (AssignmentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void assignStudent() throws AssignmentException {

        System.out.print("Enter Assignment ID: ");
        String assignmentId = scanner.nextLine();

        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();

        System.out.print("Enter Room Number: ");
        String roomNumber = scanner.nextLine();

        System.out.print("Enter Assignment Date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(scanner.nextLine());

        manager.assignStudent(assignmentId, studentId, roomNumber, date);

        System.out.println("Student assigned successfully.");
    }

    private void checkIn() throws AssignmentException {

        System.out.print("Enter Assignment ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter Check-in Date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(scanner.nextLine());

        manager.checkIn(id, date);

        System.out.println("Student checked in successfully.");
    }

    private void checkOut() throws AssignmentException {

        System.out.print("Enter Assignment ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter Check-out Date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(scanner.nextLine());

        manager.checkOut(id, date);

        System.out.println("Student checked out successfully.");
    }

    private void transferStudent() throws AssignmentException {

        System.out.print("Enter New Assignment ID: ");
        String newId = scanner.nextLine();

        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();

        System.out.print("Enter Destination Room Number: ");
        String roomNumber = scanner.nextLine();

        System.out.print("Enter Transfer Date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(scanner.nextLine());

        manager.transferStudent(newId, studentId, roomNumber, date);

        System.out.println("Student transferred successfully.");
    }

    private void viewAssignments() {

        System.out.println("\n===== ASSIGNMENT RECORDS =====");

        if (manager.getAssignments().isEmpty()) {
            System.out.println("No assignment records found.");
            return;
        }

        for (RoomAssignment assignment : manager.getAssignments()) {
            System.out.println(assignment);
        }
    }
}
