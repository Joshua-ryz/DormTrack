import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;

public final class Payment implements Storable, Comparable<Payment> {
    private final String paymentId;
    private final String studentId;
    private final double amount;
    private final LocalDate paymentDate;
    private final String remarks;

    public Payment(String paymentId, String studentId, double amount, LocalDate paymentDate, String remarks) {
        this.paymentId = Objects.requireNonNull(paymentId, "Payment ID cannot be null").trim();
        this.studentId = Objects.requireNonNull(studentId, "Student ID cannot be null").trim();
        this.amount = amount;
        this.paymentDate = Objects.requireNonNull(paymentDate, "Payment date cannot be null");
        this.remarks = remarks == null ? "" : remarks.trim();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getRemarks() {
        return remarks;
    }

    @Override
    public String toFileString() {
        String safeRemarks = remarks.replace("|", "/");
        return String.join("|",
                paymentId,
                studentId,
                String.format(Locale.US, "%.2f", amount),
                paymentDate.toString(),
                safeRemarks);
    }

    public static Payment fromFileString(String line) throws IllegalArgumentException {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty payment line.");
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5) {
            throw new IllegalArgumentException("Invalid payment record format: " + line);
        }

        String id = parts[0].trim();
        String studId = parts[1].trim();
        if (id.isEmpty() || studId.isEmpty()) {
            throw new IllegalArgumentException("Missing payment ID or student ID.");
        }

        double parsedAmount;
        try {
            parsedAmount = Double.parseDouble(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount in payment record: " + parts[2], e);
        }

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(parts[3].trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date in payment record: " + parts[3], e);
        }

        String rem = parts[4].trim();
        return new Payment(id, studId, parsedAmount, parsedDate, rem);
    }

    @Override
    public int compareTo(Payment other) {
        int dateCmp = this.paymentDate.compareTo(other.paymentDate);
        if (dateCmp != 0) {
            return dateCmp;
        }
        return this.paymentId.compareTo(other.paymentId);
    }

    @Override
    public String toString() {
        return String.format("[%s] Student: %s | Amount: P%.2f | Date: %s | Remarks: %s",
                paymentId, studentId, amount, paymentDate, remarks.isEmpty() ? "-" : remarks);
    }
}