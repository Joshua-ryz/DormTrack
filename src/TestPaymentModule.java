import java.time.LocalDate;
import java.util.List;

public class TestPaymentModule {
    public static void main(String[] args) {
        StudentManager studentManager = new StudentManager() {
            private final List<Student> list = List.of(
                    new Student("2026-00001", "Juan Dela Cruz", "09171234567", "BSCS", 2),
                    new Student("2026-00002", "Maria Santos", "09187654321", "BSIT", 1));

            @Override
            public Student findById(String id) {
                return list.stream().filter(s -> s.getStudentId().equals(id)).findFirst().orElse(null);
            }

            @Override
            public List<Student> getAllStudents() {
                return list;
            }
        };

        RoomManager roomManager = new RoomManager() {
            private final Room r1 = new Room("A-101", RoomType.DOUBLE, 2, 8000.0, false);

            @Override
            public Room findRoom(String roomNumber) {
                return "A-101".equals(roomNumber) ? r1 : null;
            }
        };

        AssignmentManager assignmentManager = new AssignmentManager() {
            @Override
            public RoomAssignment getLatestAssignment(String studentId) {
                Student s = studentManager.findById(studentId);
                Room r = roomManager.findRoom("A-101");
                if (s != null && r != null) {
                    return new RoomAssignment("ASG-001", s, r, LocalDate.of(2026, 11, 1), null, null,
                            AssignmentStatus.ASSIGNED);
                }
                return null;
            }
        };

        PaymentManager pm = new PaymentManager(assignmentManager, roomManager, studentManager);

        try {
            Payment p1 = pm.recordPayment("2026-00001", 3000.0, LocalDate.of(2026, 11, 10), "Initial payment");
            assertEquals(5000.0, pm.getRemainingBalance("2026-00001"), "Balance after P3,000 should be P5,000");
            assertEquals(PaymentManager.PaymentStatus.PARTIAL, pm.getPaymentStatus("2026-00001"),
                    "Status should be PARTIAL");

            assertThrows(() -> pm.recordPayment("2026-00001", 0.0, LocalDate.now(), "Zero"), "Reject P0");
            assertThrows(() -> pm.recordPayment("2026-00001", -500.0, LocalDate.now(), "Negative"), "Reject negative");
            assertThrows(() -> pm.recordPayment("2026-00001", 6000.0, LocalDate.now(), "Overpay"), "Reject P6,000");

            Payment p2 = pm.recordPayment("2026-00001", 5000.0, LocalDate.of(2026, 11, 20), "Final balance");
            assertEquals(0.0, pm.getRemainingBalance("2026-00001"), "Balance after P5,000 should be P0");
            assertEquals(PaymentManager.PaymentStatus.PAID, pm.getPaymentStatus("2026-00001"), "Status should be PAID");

            List<Student> unpaid = pm.getStudentsWithBalance();
            System.out.println("Unpaid count: " + unpaid.size() + " (expected 1 for 2026-00002)");

            String serialized = p1.toFileString();
            Payment deserialized = Payment.fromFileString(serialized);
            System.out.println("Serialized: " + serialized);
            System.out.println("Deserialized: " + deserialized + " | Second pay ID: " + p2.getPaymentId());
            System.out.println("ALL PAYMENT MODULE CHECKS PASSED!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FunctionalInterface
    interface ThrowingAction {
        void run() throws Exception;
    }

    private static void assertThrows(ThrowingAction action, String label) {
        try {
            action.run();
            throw new AssertionError("Expected exception for: " + label);
        } catch (PaymentException expected) {
            System.out.println("Passed [" + label + "]: " + expected.getMessage());
        } catch (Exception e) {
            throw new AssertionError("Unexpected exception for [" + label + "]: " + e.getMessage(), e);
        }
    }

    private static void assertEquals(double expected, double actual, String msg) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError(msg + " | Expected: " + expected + ", Actual: " + actual);
        }
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (!expected.equals(actual)) {
            throw new AssertionError(msg + " | Expected: " + expected + ", Actual: " + actual);
        }
    }
}