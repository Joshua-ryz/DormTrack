import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;

/**
 * Test Case 5 driver: save, restart, reload, then damage a line and reload again.
 * Uses its own folder (data_test) so the real data/ folder is never touched.
 * Run from the project root: java -cp out TestFilePersistence
 * @author Member 5 (Termoso)
 */
public class TestFilePersistence {
    private static final String FOLDER = "data_test";
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + name);
        if (ok) passed++; else failed++;
    }

    public static void main(String[] args) throws Exception {
        cleanFolder();

        // 1. No files at all: must not crash, files get created.
        DormitoryManager empty = new DormitoryManager(FOLDER);
        empty.loadAllData();
        check("Missing files are created and load as empty",
              Files.exists(Paths.get(FOLDER, "students.txt")) && empty.getStudentManager().getAll().isEmpty());

        // 2. Add data and save.
        DormitoryManager d1 = new DormitoryManager(FOLDER);
        d1.getStudentManager().registerStudent(new Student("2026-00123", "Juan Dela Cruz", "09171234567", "BSCS", 2));
        d1.getRoomManager().addRoom(new Room("A-101", RoomType.DOUBLE, 2, 8000.0, false));
        d1.getAssignmentManager().assignStudent("2026-00123", "A-101");
        d1.getPaymentManager().recordPayment("2026-00123", 3000.0, LocalDate.of(2026, 11, 29), "First payment");
        d1.saveAllData();
        check("Data files written after saving", Files.size(Paths.get(FOLDER, "assignments.txt")) > 0
              && Files.size(Paths.get(FOLDER, "payments.txt")) > 0);

        // 3. "Restart": brand new objects, load from the files.
        DormitoryManager d2 = new DormitoryManager(FOLDER);
        d2.loadAllData();
        check("Student reloaded", d2.getStudentManager().findById("2026-00123") != null);
        check("Room reloaded", d2.getRoomManager().findRoom("A-101") != null);
        check("Assignment reloaded", d2.getAssignmentManager().getAll().size() == 1);
        check("Payment reloaded", d2.getPaymentManager().getAll().size() == 1);
        check("Room occupancy rebuilt from assignments",
              d2.getRoomManager().findRoom("A-101").getAvailableSlots() == 1);
        check("No warnings on a clean load", d2.getFileManager().getWarnings().isEmpty());

        // 4. Damage one line, restart again.
        Files.write(Paths.get(FOLDER, "students.txt"),
                ("this is a damaged line" + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.APPEND);
        DormitoryManager d3 = new DormitoryManager(FOLDER);
        d3.loadAllData();
        check("Damaged line is skipped with a warning", d3.getFileManager().getWarnings().size() == 1);
        check("Good records still load after a damaged line", d3.getStudentManager().getAll().size() == 1);

        // 5. Login and cross-module delete rules.
        check("Correct login accepted", d3.login("admin", "admin123"));
        check("Wrong password rejected", !d3.login("admin", "wrong"));
        try { d3.deleteStudent("2026-00123"); check("Delete student blocked when assignments exist", false); }
        catch (DormTrackException e) { check("Delete student blocked when assignments exist", true); }
        try { d3.deleteRoom("A-101"); check("Delete room blocked when assignments exist", false); }
        catch (DormTrackException e) { check("Delete room blocked when assignments exist", true); }

        System.out.println("\nResult: " + passed + " passed, " + failed + " failed.");
        cleanFolder();
        if (failed > 0) System.exit(1);
    }

    private static void cleanFolder() throws IOException {
        Path dir = Paths.get(FOLDER);
        if (!Files.exists(dir)) return;
        try (var s = Files.list(dir)) { for (Path p : (Iterable<Path>) s::iterator) Files.delete(p); }
        Files.delete(dir);
    }
}