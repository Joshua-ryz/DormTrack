
/**
 * Test driver for the Payment module (TC4).
 *
 * Scenario: semester fee of 8,000. Pay 3,000 (Partial, balance 5,000).
 * Try 0, a negative amount, and 6,000 (all rejected). Pay 5,000 (Paid, balance 0).
 *
 * @author Member 4
 */
import java.time.LocalDate;

public class TestPaymentModule {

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

    /** Tries a payment that must be rejected with a PaymentException. */
    private static void expectRejected(PaymentManager pm, String studentId,
                                       double amount, String label) {
        try {
            pm.recordPayment(studentId, amount, LocalDate.now(), "invalid test");
            check(label + " is rejected", false);
        } catch (PaymentException e) {
            check(label + " is rejected: " + e.getMessage(), true);
        } catch (Exception e) {
            check(label + " threw the wrong exception type: " + e, false);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== TC4: Payment Module ===");

        try {
            // ---- Setup: one student assigned to one room with fee 8,000 ----
            StudentManager sm = new StudentManager();
            RoomManager rm = new RoomManager();
            FileManager fm = new FileManager();

            AssignmentManager am = new AssignmentManager(sm, rm, fm);
            PaymentManager pm = new PaymentManager(am, rm);

            String studentId = "2026-00123";

            sm.registerStudent(new Student(
                    studentId, "Juan Dela Cruz",
                    "09171234567", "BSIT", 1
            ));

            rm.addRoom(new Room(
                    "A-101", RoomType.values()[0], 2, 8000.00, false
            ));

            am.assignStudent(
                    "ASSIGN-001",
                    studentId,
                    "A-101",
                    LocalDate.now()
            );

            // ---- Before any payment ----
            check("Amount due equals the room fee (8000)",
                    close(pm.getAmountDue(studentId), 8000.00));

            check("Status is Unpaid before any payment",
                    pm.getPaymentStatus(studentId).name()
                            .equalsIgnoreCase("UNPAID"));

            // ---- Pay 3,000 ----
            pm.recordPayment(studentId, 3000.00,
                    LocalDate.now(), "First payment");

            check("Total paid is 3000",
                    close(pm.getTotalPaid(studentId), 3000.00));

            check("Balance is 5000 after paying 3000",
                    close(pm.getRemainingBalance(studentId), 5000.00));

            check("Status is Partial after paying 3000",
                    pm.getPaymentStatus(studentId).name()
                            .equalsIgnoreCase("PARTIAL"));

            // ---- Invalid amounts ----
            expectRejected(pm, studentId, 0.00, "Amount of 0");
            expectRejected(pm, studentId, -100.00, "Negative amount");
            expectRejected(pm, studentId, 6000.00,
                    "Amount above the balance (6000)");

            check("Balance is still 5000 after rejected payments",
                    close(pm.getRemainingBalance(studentId), 5000.00));

            check("Only one payment is in the history so far",
                    pm.getPaymentHistory(studentId).size() == 1);

            // ---- Final payment of 5,000 ----
            pm.recordPayment(studentId, 5000.00,
                    LocalDate.now(), "Final payment");

            check("Balance is 0 after paying 5000",
                    close(pm.getRemainingBalance(studentId), 0.00));

            check("Status is Paid after the final payment",
                    pm.getPaymentStatus(studentId).name()
                            .equalsIgnoreCase("PAID"));

            check("Payment history has two records",
                    pm.getPaymentHistory(studentId).size() == 2);

            // ---- Paid student must not appear in the unpaid list ----
            boolean stillListed = false;

            for (Student s : pm.getStudentsWithBalance()) {
                if (s.getStudentId().equals(studentId)) {
                    stillListed = true;
                }
            }

            check("Paid student is not in the unpaid balances list",
                    !stillListed);

            // ---- Overpaying a fully paid account must fail ----
            expectRejected(pm, studentId, 1.00,
                    "Payment on a fully paid account");

        } catch (Exception e) {
            check("Setup or payment flow threw an unexpected exception: "
                    + e, false);
            e.printStackTrace();
        }

        System.out.println("\nResults: " + passed
                + " passed, " + failed + " failed");

        System.out.println(failed == 0
                ? "TC4 RESULT: PASS"
                : "TC4 RESULT: FAIL");
    }
}

