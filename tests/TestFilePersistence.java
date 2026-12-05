/**
 * Test driver for file saving and loading (TC5).
 *
 * Scenario: add data, save, "restart" (create a new DormitoryManager and load),
 * then damage one line in a data file and load again.
 *
 * Run from the project root so the relative data/ folder is found.
 * The test backs up your data/ files first and restores them at the end.
 *
 * @author Member 5
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;

public class TestFilePersistence {

    private static final String DATA_FOLDER = "data";
    private static final String[] FILES = {
        "students.txt", "rooms.txt", "assignments.txt", "payments.txt"
    };

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + description);
        } else {
            failed++;
            System.out.println("FAIL: " + description);
        }
    }

    private static boolean close(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    // ---------- Backup helpers ----------

    private static void backupData() throws IOException {
        Files.createDirectories(Paths.get(DATA_FOLDER));
        for (String name : FILES) {
            Path file = Paths.get(DATA_FOLDER, name);
            Path backup = Paths.get(DATA_FOLDER, name + ".bak");
            if (Files.exists(file)) {
                Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.deleteIfExists(backup);
            }
        }
    }

    private static void clearData() throws IOException {
        for (String name : FILES) {
            Files.write(Paths.get(DATA_FOLDER, name), new byte[0]);
        }
    }

    private static void restoreData() throws IOException {
        for (String name : FILES) {
            Path file = Paths.get(DATA_FOLDER, name);
            Path backup = Paths.get(DATA_FOLDER, name + ".bak");
            if (Files.exists(backup)) {
                Files.copy(backup, file, StandardCopyOption.REPLACE_EXISTING);
                Files.delete(backup);
            } else {
                Files.deleteIfExists(file);
            }
        }
    }

    // ---------- Test ----------

    public static void main(String[] args) {
        System.out.println("=== TC5: File Persistence ===");

        try {
            backupData();
            clearData();
        } catch (IOException e) {
            System.out.println("Could not prepare the data folder: " + e);
            return;
        }

        String studentId = "2026-00123";

        try {
            // ---- Part 1: start with empty files (must not crash) ----
            DormitoryManager dm0 = new DormitoryManager();
            try {
                dm0.loadAllData();
                check("Loading empty files does not crash", true);
            } catch (Exception e) {
                check("Loading empty files does not crash (threw " + e + ")", false);
            }

            // ---- Part 2: add data and save ----
            DormitoryManager dm1 = new DormitoryManager();
            dm1.loadAllData();

            dm1.getRoomManager().addRoom(
                    new Room("A-101", RoomType.values()[0], 2, 8000.00));
            dm1.getStudentManager().registerStudent(
                    new Student(studentId, "Juan Dela Cruz", "09171234567", "BSIT", 1));
            dm1.getAssignmentManager().assignStudent(studentId, "A-101");
            dm1.getPaymentManager().recordPayment(
                    studentId, 3000.00, LocalDate.of(2026, 11, 27), "First payment");

            dm1.saveAllData();
            check("Data saved without an exception", true);

            for (String name : FILES) {
                check(name + " exists after saving",
                        Files.exists(Paths.get(DATA_FOLDER, name)));
            }

            // ---- Part 3: "restart" and check everything loaded unchanged ----
            DormitoryManager dm2 = new DormitoryManager();
            dm2.loadAllData();

            Student s = dm2.getStudentManager().findById(studentId);
            check("Student was loaded", s != null);
            if (s != null) {
                check("Student name is unchanged", "Juan Dela Cruz".equals(s.getName()));
            }

            Room r = dm2.getRoomManager().findRoom("A-101");
            check("Room was loaded", r != null);
            if (r != null) {
                check("Room occupancy was rebuilt from assignments (1 of 2 used)",
                        r.getAvailableSlots() == 1);
            }

            check("Active assignment was loaded",
                    dm2.getAssignmentManager().hasActiveAssignment(studentId));
            check("Payment was loaded",
                    dm2.getPaymentManager().getPaymentHistory(studentId).size() == 1);
            check("Remaining balance is still 5000 after reload",
                    close(dm2.getPaymentManager().getRemainingBalance(studentId), 5000.00));

            // ---- Part 4: damage one line, then reload ----
            Files.write(Paths.get(DATA_FOLDER, "students.txt"),
                    "this is a damaged line without the correct fields\n".getBytes(),
                    StandardOpenOption.APPEND);

            DormitoryManager dm3 = new DormitoryManager();
            try {
                dm3.loadAllData();
                check("Damaged line does not crash the program", true);
            } catch (Exception e) {
                check("Damaged line does not crash the program (threw " + e + ")", false);
            }
            check("Valid student is still loaded next to the damaged line",
                    dm3.getStudentManager().findById(studentId) != null);

            // ---- Part 5: missing file is recreated ----
            Files.deleteIfExists(Paths.get(DATA_FOLDER, "payments.txt"));
            DormitoryManager dm4 = new DormitoryManager();
            try {
                dm4.loadAllData();
                check("Missing payments.txt does not crash the program", true);
            } catch (Exception e) {
                check("Missing payments.txt does not crash the program (threw " + e + ")", false);
            }

        } catch (Exception e) {
            check("Unexpected exception during the persistence test: " + e, false);
            e.printStackTrace();
        } finally {
            try {
                restoreData();
                System.out.println("(Original data files restored)");
            } catch (IOException e) {
                System.out.println("WARNING: could not restore data files: " + e);
                System.out.println("Your originals are the *.bak files in " + DATA_FOLDER + "/");
            }
        }

        System.out.println("\nResults: " + passed + " passed, " + failed + " failed");
        System.out.println(failed == 0 ? "TC5 RESULT: PASS" : "TC5 RESULT: FAIL");
    }
}