import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class PaymentManager {
    public enum PaymentStatus {
        PAID,
        PARTIAL,
        UNPAID
    }

    private static final double EPSILON = 0.005;

    private final List<Payment> payments;
    private final AssignmentManager assignmentManager;
    private final RoomManager roomManager;
    private final StudentManager studentManager;
    private final AtomicInteger idSequence;

    public PaymentManager(AssignmentManager assignmentManager, RoomManager roomManager) {
        this(assignmentManager, roomManager, null);
    }

    public PaymentManager(AssignmentManager assignmentManager, RoomManager roomManager, StudentManager studentManager) {
        this.payments = new ArrayList<>();
        this.assignmentManager = assignmentManager;
        this.roomManager = roomManager;
        this.studentManager = studentManager;
        this.idSequence = new AtomicInteger(1);
    }

    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }

    public void setPayments(List<Payment> loadedPayments) {
        payments.clear();
        int maxNum = 0;
        if (loadedPayments != null) {
            for (Payment p : loadedPayments) {
                if (p != null) {
                    payments.add(p);
                    int num = extractSequenceNumber(p.getPaymentId());
                    if (num > maxNum) {
                        maxNum = num;
                    }
                }
            }
        }
        idSequence.set(maxNum + 1);
    }

    private int extractSequenceNumber(String paymentId) {
        if (paymentId == null) {
            return 0;
        }
        String digits = paymentId.replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String generatePaymentId() {
        String candidate;
        do {
            candidate = String.format("PAY-%04d", idSequence.getAndIncrement());
        } while (existsPaymentId(candidate));
        return candidate;
    }

    private boolean existsPaymentId(String id) {
        for (Payment p : payments) {
            if (p.getPaymentId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    public Payment recordPayment(String studentId, double amount, LocalDate date, String remarks)
            throws PaymentException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new PaymentException("Student ID is required.");
        }
        String cleanStudentId = studentId.trim();

        if (studentManager != null && studentManager.findById(cleanStudentId) == null) {
            throw new PaymentException("Student ID '" + cleanStudentId + "' does not exist.");
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0.0) {
            throw new PaymentException("Payment amount must be greater than zero.");
        }

        if (date == null) {
            throw new PaymentException("Payment date is required.");
        }

        if (remarks != null && remarks.contains("|")) {
            throw new PaymentException("Remarks cannot contain the '|' character.");
        }

        double amountDue = getAmountDue(cleanStudentId);
        if (amountDue <= 0.0) {
            throw new PaymentException("Student '" + cleanStudentId + "' has no room fee due.");
        }

        double remainingBalance = getRemainingBalance(cleanStudentId);
        if (remainingBalance <= EPSILON) {
            throw new PaymentException("Student '" + cleanStudentId + "' has already paid in full.");
        }

        if (amount > remainingBalance + EPSILON) {
            throw new PaymentException(String.format(
                    "Payment amount (P%.2f) exceeds remaining balance (P%.2f).",
                    amount, remainingBalance));
        }

        String paymentId = generatePaymentId();
        Payment payment = new Payment(paymentId, cleanStudentId, amount, date, remarks);
        payments.add(payment);
        return payment;
    }

    public double getAmountDue(String studentId) {
        if (studentId == null || studentId.trim().isEmpty() || assignmentManager == null || roomManager == null) {
            return 0.0;
        }
        String cleanId = studentId.trim();
        RoomAssignment latestAssignment = assignmentManager.getLatestAssignment(cleanId);
        if (latestAssignment == null || latestAssignment.getRoom() == null) {
            return 0.0;
        }
        Room room = roomManager.findRoom(latestAssignment.getRoom().getRoomNumber());
        if (room == null) {
            room = latestAssignment.getRoom();
        }
        return Math.max(0.0, room.getSemesterFee());
    }

    public double getTotalPaid(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return 0.0;
        }
        String cleanId = studentId.trim();
        double total = 0.0;
        for (Payment p : payments) {
            if (p.getStudentId().equalsIgnoreCase(cleanId)) {
                total += p.getAmount();
            }
        }
        return total;
    }

    public double getRemainingBalance(String studentId) {
        double due = getAmountDue(studentId);
        double paid = getTotalPaid(studentId);
        double balance = due - paid;
        return balance <= EPSILON ? 0.0 : balance;
    }

    public PaymentStatus getPaymentStatus(String studentId) {
        double due = getAmountDue(studentId);
        double paid = getTotalPaid(studentId);
        double remaining = getRemainingBalance(studentId);

        if (due > 0.0 && remaining <= EPSILON) {
            return PaymentStatus.PAID;
        }
        if (paid > EPSILON) {
            return PaymentStatus.PARTIAL;
        }
        return PaymentStatus.UNPAID;
    }

    public List<Payment> getPaymentHistory(String studentId) {
        List<Payment> history = new ArrayList<>();
        if (studentId == null || studentId.trim().isEmpty()) {
            return history;
        }
        String cleanId = studentId.trim();
        for (Payment p : payments) {
            if (p.getStudentId().equalsIgnoreCase(cleanId)) {
                history.add(p);
            }
        }
        Collections.sort(history);
        return history;
    }

    public List<Payment> searchPaymentsByStudentId(String studentId) {
        return getPaymentHistory(studentId);
    }

    public List<Payment> getSortedPaymentsByDate(boolean ascending) {
        List<Payment> sorted = new ArrayList<>(payments);
        Comparator<Payment> byDate = Comparator.comparing(Payment::getPaymentDate)
                .thenComparing(Payment::getPaymentId);
        if (!ascending) {
            byDate = byDate.reversed();
        }
        Collections.sort(sorted, byDate);
        return sorted;
    }

    public List<Payment> getSortedPaymentsByAmount(boolean ascending) {
        List<Payment> sorted = new ArrayList<>(payments);
        Comparator<Payment> byAmount = Comparator.comparingDouble(Payment::getAmount)
                .thenComparing(Payment::getPaymentDate);
        if (!ascending) {
            byAmount = byAmount.reversed();
        }
        Collections.sort(sorted, byAmount);
        return sorted;
    }

    public List<Student> getStudentsWithBalance() {
        List<Student> debtors = new ArrayList<>();
        if (studentManager == null) {
            return debtors;
        }
        for (Student s : studentManager.getAllStudents()) {
            if (getRemainingBalance(s.getStudentId()) > EPSILON) {
                debtors.add(s);
            }
        }
        return debtors;
    }

    public List<Payment> getAll() {
        return new ArrayList<>(payments);
    }

    public void addLoadedPayment(Payment payment) {
        if (payment != null) {
            payments.add(payment);
        }
    }
}