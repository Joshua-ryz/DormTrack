/**
 * Member 3 - Lariosa
 * Provides the menu for accessing Room Assignment features.
 */
import java.time.LocalDate;
import java.util.Scanner;

public class AssignmentMenu {

    private final Scanner scanner;
    private final AssignmentManager manager;

    public AssignmentMenu(AssignmentManager manager) {
        this.manager = manager;
        this.scanner = new Scanner(System.in);
    }

    public void displayMenu() {

        int choice = 0;

        do {
            System.out.println("\n===== ROOM ASSIGNMENT MENU =====");
            System.out.println("1. Assign Student");
            System.out.println("2. Check In Student");
            System.out.println("3. Check Out Student");
            System.out.println("4. Transfer Student");
            System.out.println("5. View Assignments");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1:
                        assignStudent();
                        break;

                    case 2:
                        checkIn();
                        break;

                    case 3:
                        checkOut();
                        break;

                    case 4:
                        transferStudent();
                        break;

                    case 5:
                        viewAssignments();
                        break;

                    case 6:
                        System.out.println("Exiting Room Assignment Menu.");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");

            } catch (AssignmentException e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (choice != 6);
    }

    private void assignStudent() throws AssignmentException {

        System.out.print("Enter Assignment ID: ");
        String assignmentId = scanner.nextLine();

        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();

        System.out.print("Enter Room ID: ");
        String roomId = scanner.nextLine();

        manager.assignStudent(
                assignmentId,
                studentId,
                roomId,
                LocalDate.now()
        );

        System.out.println("Student successfully assigned.");
    }

    private void checkIn() throws AssignmentException {

        System.out.print("Enter Assignment ID: ");
        String id = scanner.nextLine();

        manager.checkIn(id, LocalDate.now());

        System.out.println("Student successfully checked in.");
    }

    private void checkOut() throws AssignmentException {

        System.out.print("Enter Assignment ID: ");
        String id = scanner.nextLine();

        manager.checkOut(id, LocalDate.now());

        System.out.println("Student successfully checked out.");
    }

    private void transferStudent() throws AssignmentException {

        System.out.print("Enter Old Assignment ID: ");
        String oldId = scanner.nextLine();

        System.out.print("Enter New Assignment ID: ");
        String newId = scanner.nextLine();

        System.out.print("Enter New Room ID: ");
        String newRoomId = scanner.nextLine();

        manager.transferStudent(
                oldId,
                newId,
                newRoomId,
                LocalDate.now()
        );

        System.out.println("Student successfully transferred.");
    }

    private void viewAssignments() {

        System.out.println("\n===== ASSIGNMENT RECORDS =====");

        for (RoomAssignment a : manager.getAssignments()) {

            System.out.println("------------------------------");
            System.out.println("Assignment ID: " + a.getAssignmentId());
            System.out.println("Student ID: " + a.getStudentId());
            System.out.println("Room ID: " + a.getRoomId());
            System.out.println("Assigned Date: " + a.getAssignedDate());
            System.out.println("Check-in Date: " + a.getCheckInDate());
            System.out.println("Check-out Date: " + a.getCheckOutDate());
            System.out.println("Status: " + a.getStatus());
        }
    }
}