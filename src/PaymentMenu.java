import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class PaymentMenu {
    private final PaymentManager paymentManager;
    private final Scanner scanner;

    public PaymentMenu(PaymentManager paymentManager) {
        this(paymentManager, new Scanner(System.in));
    }

    public PaymentMenu(PaymentManager paymentManager, Scanner scanner) {
        this.paymentManager = paymentManager;
        this.scanner = scanner;
    }

    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n==========================================");
            System.out.println("           PAYMENT MANAGEMENT");
            System.out.println("==========================================");
            System.out.println("[1] Record Payment");
            System.out.println("[2] View Student Balance & Status");
            System.out.println("[3] View Student Payment History");
            System.out.println("[4] List Students with Unpaid Balances");
            System.out.println("[5] Sort Payments (By Date or Amount)");
            System.out.println("[0] Back to Main Menu");
            System.out.println("==========================================");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleRecordPayment();
                    break;
                case "2":
                    handleViewBalance();
                    break;
                case "3":
                    handleViewPaymentHistory();
                    break;
                case "4":
                    handleListUnpaidBalances();
                    break;
                case "5":
                    handleSortPayments();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid selection. Please try again.");
            }
        }
    }

    private void handleRecordPayment() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine().trim();

        System.out.printf("Current Amount Due: P%.2f | Total Paid: P%.2f | Remaining Balance: P%.2f%n",
                paymentManager.getAmountDue(studentId),
                paymentManager.getTotalPaid(studentId),
                paymentManager.getRemainingBalance(studentId));

        System.out.print("Enter payment amount: ");
        String amountInput = scanner.nextLine().trim();
        double amount;
        try {
            amount = Double.parseDouble(amountInput);
        } catch (NumberFormatException e) {
            System.out.println("Error: Amount must be a valid number.");
            return;
        }

        System.out.print("Enter payment date (yyyy-MM-dd) or press Enter for today: ");
        String dateInput = scanner.nextLine().trim();
        LocalDate date;
        if (dateInput.isEmpty()) {
            date = LocalDate.now();
        } else {
            try {
                date = LocalDate.parse(dateInput);
            } catch (DateTimeParseException e) {
                System.out.println("Error: Invalid date format. Use yyyy-MM-dd.");
                return;
            }
        }

        System.out.print("Enter remarks (optional): ");
        String remarks = scanner.nextLine().trim();

        try {
            Payment created = paymentManager.recordPayment(studentId, amount, date, remarks);
            double newBalance = paymentManager.getRemainingBalance(studentId);
            PaymentManager.PaymentStatus status = paymentManager.getPaymentStatus(studentId);
            System.out.println("Payment recorded successfully: " + created);
            System.out.printf("Updated Balance: P%.2f | Status: %s%n", newBalance, status);
        } catch (PaymentException e) {
            System.out.println("Payment rejected: " + e.getMessage());
        }
    }

    private void handleViewBalance() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine().trim();

        double due = paymentManager.getAmountDue(studentId);
        double paid = paymentManager.getTotalPaid(studentId);
        double balance = paymentManager.getRemainingBalance(studentId);
        PaymentManager.PaymentStatus status = paymentManager.getPaymentStatus(studentId);

        System.out.println("\n--- Payment Summary for " + studentId + " ---");
        System.out.printf("Amount Due      : P%.2f%n", due);
        System.out.printf("Total Paid      : P%.2f%n", paid);
        System.out.printf("Remaining Bal.  : P%.2f%n", balance);
        System.out.println("Payment Status  : " + status);
    }

    private void handleViewPaymentHistory() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine().trim();

        List<Payment> history = paymentManager.getPaymentHistory(studentId);
        System.out.println("\n--- Payment History for " + studentId + " ---");
        if (history.isEmpty()) {
            System.out.println("No payment records found.");
            return;
        }
        for (Payment p : history) {
            System.out.println(p);
        }
    }

    private void handleListUnpaidBalances() {
        List<Student> debtors = paymentManager.getStudentsWithBalance();
        System.out.println("\n--- Students with Unpaid Balances ---");
        if (debtors.isEmpty()) {
            System.out.println("No students currently have unpaid balances.");
            return;
        }
        for (Student s : debtors) {
            String sid = s.getStudentId();
            System.out.printf("%s | %s | Due: P%.2f | Paid: P%.2f | Balance: P%.2f | %s%n",
                    sid,
                    s.getName(),
                    paymentManager.getAmountDue(sid),
                    paymentManager.getTotalPaid(sid),
                    paymentManager.getRemainingBalance(sid),
                    paymentManager.getPaymentStatus(sid));
        }
    }

    private void handleSortPayments() {
        System.out.println("Sort by: [1] Date [2] Amount");
        System.out.print("Choice: ");
        String fieldChoice = scanner.nextLine().trim();

        System.out.println("Order: [1] Ascending [2] Descending");
        System.out.print("Choice: ");
        String orderChoice = scanner.nextLine().trim();
        boolean ascending = !"2".equals(orderChoice);

        List<Payment> sorted;
        if ("2".equals(fieldChoice)) {
            sorted = paymentManager.getSortedPaymentsByAmount(ascending);
        } else {
            sorted = paymentManager.getSortedPaymentsByDate(ascending);
        }

        System.out.println("\n--- Sorted Payments ---");
        if (sorted.isEmpty()) {
            System.out.println("No payments available.");
            return;
        }
        for (Payment p : sorted) {
            System.out.println(p);
        }
    }
}