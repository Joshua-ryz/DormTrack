/**
 * Test driver for the Student module (TC1).
 * @author Member 1
 */
public class TestStudentModule {

    private static int passed = 0;
    private static int failed = 0;

    // Prints PASS or FAIL and keeps count
    private static void check(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + description);
        } else {
            failed++;
            System.out.println("FAIL: " + description);
        }
    }

    public static void main(String[] args) {
        StudentManager manager = new StudentManager();

        // 1. Valid student should be saved
        try {
            manager.registerStudent(new Student("2026-00123", "Juan Dela Cruz",
                    "09171234567", "BSIT", 1));
            check("Valid student is registered", manager.findById("2026-00123") != null);
        } catch (Exception e) {
            check("Valid student is registered (threw " + e.getMessage() + ")", false);
        }

        // 2. Duplicate ID should be rejected
        try {
            manager.registerStudent(new Student("2026-00123", "Maria Santos",
                    "09181234567", "BSCS", 2));
            check("Duplicate ID is rejected", false);   // no exception = fail
        } catch (StudentException e) {
            check("Duplicate ID is rejected: " + e.getMessage(), true);
        } catch (Exception e) {
            check("Duplicate ID threw the wrong exception type", false);
        }

        // 3. Invalid ID format should be rejected
        check("isValidStudentId accepts 2026-00123", Student.isValidStudentId("2026-00123"));
        check("isValidStudentId rejects 12345", !Student.isValidStudentId("12345"));
        check("isValidStudentId rejects abc-xyz", !Student.isValidStudentId("abc-xyz"));

        // Summary
        System.out.println("\nResults: " + passed + " passed, " + failed + " failed");
    }
}