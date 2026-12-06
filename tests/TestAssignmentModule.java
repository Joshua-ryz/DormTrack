
/**
 * Member 3 - Lariosa
 * Tests the main functionalities and validation rules
 * of the Room Assignment Module.
 */

import java.time.LocalDate;

public class TestAssignmentModule {

    public static void main(String[] args) throws Exception {

        // Create the required managers
        StudentManager studentManager = new StudentManager();
        RoomManager roomManager = new RoomManager();
        FileManager fileManager = new FileManager();

        AssignmentManager assignmentManager =
                new AssignmentManager(studentManager, roomManager, fileManager);

        // Register three test students
        studentManager.registerStudent(
                new Student("2026-00001", "Student One", "09111111111", "BSCS", 1));

        studentManager.registerStudent(
                new Student("2026-00002", "Student Two", "09222222222", "BSCS", 1));

        studentManager.registerStudent(
                new Student("2026-00003", "Student Three", "09333333333", "BSCS", 1));

        // Create two rooms
        roomManager.addRoom(
                new Room("R101", RoomType.DOUBLE, 2, 5000, false));

        roomManager.addRoom(
                new Room("R102", RoomType.DOUBLE, 2, 5000, false));

        LocalDate date = LocalDate.of(2026, 12, 5);

        System.out.println("===== ROOM ASSIGNMENT MODULE TEST =====");

        // TEST 1: Assign first student
        assignmentManager.assignStudent(
                "A001", "2026-00001", "R101", date);

        System.out.println("[PASS] First student assigned.");

        // TEST 2: Assign second student
        assignmentManager.assignStudent(
                "A002", "2026-00002", "R101", date);

        System.out.println("[PASS] Second student assigned.");

        // TEST 3: Prevent room overcapacity
        try {
            assignmentManager.assignStudent(
                    "A003", "2026-00003", "R101", date);

            System.out.println("[FAIL] Room overcapacity was not prevented.");

        } catch (AssignmentException e) {
            System.out.println("[PASS] Room overcapacity prevented.");
        }

        // TEST 4: Prevent duplicate active assignment
        try {
            assignmentManager.assignStudent(
                    "A004", "2026-00001", "R102", date);

            System.out.println("[FAIL] Duplicate assignment was not prevented.");

        } catch (AssignmentException e) {
            System.out.println("[PASS] Duplicate assignment prevented.");
        }

        // TEST 5: Check in first student
        assignmentManager.checkIn(
                "A001", date.plusDays(1));

        System.out.println("[PASS] Student checked in.");

        // TEST 6: Transfer first student to another room
        assignmentManager.transferStudent(
                "A005",
                "2026-00001",
                "R102",
                date.plusDays(2));

        System.out.println("[PASS] Student transferred.");

        // TEST 7: Check out second student
        assignmentManager.checkOut(
                "A002", date.plusDays(3));

        System.out.println("[PASS] Student checked out.");

        // Display final room occupancy
        System.out.println("\n===== FINAL ROOM OCCUPANCY =====");

        for (Room room : roomManager.getAll()) {
            System.out.println(room);
        }

        // Display assignment history
        System.out.println("\n===== ASSIGNMENT HISTORY =====");

        for (RoomAssignment assignment : assignmentManager.getAssignments()) {
            System.out.println(assignment);
        }

        System.out.println("\n===== TESTING COMPLETED =====");
    }
}
