/**
 * Member 3 - Lariosa
 * Tests the main functionalities and validation rules
 * of the Room Assignment Module.
 */
import java.time.LocalDate;

public class TestAssignmentModule {

    public static void run(
            AssignmentManager manager,
            String student1Id,
            String student2Id,
            String student3Id,
            String roomId,
            String secondRoomId) {

        System.out.println("===== ROOM ASSIGNMENT TEST =====");

        LocalDate today = LocalDate.now();

        // Test 1: Assign first student
        try {
            manager.assignStudent(
                    "A001", student1Id, roomId, today);

            System.out.println("Test 1 PASSED: First student assigned.");

        } catch (AssignmentException e) {
            System.out.println("Test 1 FAILED: " + e.getMessage());
        }

        // Test 2: Assign second student
        try {
            manager.assignStudent(
                    "A002", student2Id, roomId, today);

            System.out.println("Test 2 PASSED: Second student assigned.");

        } catch (AssignmentException e) {
            System.out.println("Test 2 FAILED: " + e.getMessage());
        }

        // Test 3: Try assigning third student to full room
        try {
            manager.assignStudent(
                    "A003", student3Id, roomId, today);

            System.out.println(
                    "Test 3 FAILED: Overcapacity was allowed.");

        } catch (AssignmentException e) {
            System.out.println(
                    "Test 3 PASSED: Full room assignment rejected.");
        }

        // Test 4: Try assigning first student again
        try {
            manager.assignStudent(
                    "A004", student1Id, secondRoomId, today);

            System.out.println(
                    "Test 4 FAILED: Duplicate assignment was allowed.");

        } catch (AssignmentException e) {
            System.out.println(
                    "Test 4 PASSED: Duplicate active assignment rejected.");
        }

        // Test 5: Transfer first student
        try {
            manager.transferStudent(
                    "A001", "A005", secondRoomId, today);

            System.out.println(
                    "Test 5 PASSED: Student successfully transferred.");

        } catch (AssignmentException e) {
            System.out.println("Test 5 FAILED: " + e.getMessage());
        }

        // Test 6: Check out second student
        try {
            manager.checkOut("A002", today);

            System.out.println(
                    "Test 6 PASSED: Student successfully checked out.");

        } catch (AssignmentException e) {
            System.out.println("Test 6 FAILED: " + e.getMessage());
        }

        System.out.println("\n===== TEST FINISHED =====");
    }
}