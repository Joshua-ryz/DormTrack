import java.util.ArrayList;
import java.util.List;


public class ReportGenerator {
    private static final double EPSILON = 0.005;
    private static final String LINE = "--------------------------------------------------";
    private final DormitoryManager dorm;

    public ReportGenerator(DormitoryManager dorm) { this.dorm = dorm; }

    public void showOccupancyReport() {
        List<Room> rooms = dorm.getRoomManager().getAll();
        int capacity = 0, occupied = 0, available = 0, full = 0, maintenance = 0;
        for (Room r : rooms) {
            capacity += r.getCapacity();
            occupied += r.getCurrentOccupancy();
            if (r.isUnderMaintenance()) { maintenance++; continue; }   // cannot receive students
            available += r.getAvailableSlots();
            if (r.getStatus() == RoomStatus.FULL) full++;
        }
        double rate = capacity == 0 ? 0.0 : occupied * 100.0 / capacity;
        System.out.println("\n" + LINE);
        System.out.println("OCCUPANCY REPORT");
        System.out.println(LINE);
        System.out.println("Total rooms           : " + rooms.size());
        System.out.println("  Full                : " + full);
        System.out.println("  Under maintenance   : " + maintenance);
        System.out.println("Total capacity        : " + capacity);
        System.out.println("Occupied slots        : " + occupied);
        System.out.println("Available slots       : " + available + " (excludes rooms under maintenance)");
        System.out.printf("Occupancy rate        : %.1f%%%n", rate);
        System.out.println(LINE);
    }

    public void showAvailabilityList() {
        List<Room> rooms = dorm.getRoomManager().getAvailableRooms();
        System.out.println("\n" + LINE);
        System.out.println("ROOM AVAILABILITY LIST");
        System.out.println(LINE);
        if (rooms.isEmpty()) System.out.println("No rooms are currently available.");
        for (Room r : rooms)
            System.out.printf(" %-7s %-6s %d slot(s) free of %d   Fee: P%.2f%n",
                    r.getRoomNumber(), r.getRoomType(), r.getAvailableSlots(), r.getCapacity(), r.getSemesterFee());
        System.out.println(LINE);
    }

    public void showResidentList() {
        System.out.println("\n" + LINE);
        System.out.println("CURRENT RESIDENTS");
        System.out.println(LINE);
        int count = 0;
        for (RoomAssignment a : dorm.getAssignmentManager().getAll()) {
            if (!a.isActive()) continue;
            System.out.printf(" %-12s %-25s Room %s%n", a.getStudent().getStudentId(),
                    a.getStudent().getName(), a.getRoom().getRoomNumber());
            count++;
        }
        if (count == 0) System.out.println("No current residents.");
        else System.out.println(count + " resident(s).");
        System.out.println(LINE);
    }

    public void showPaymentSummary() {
        PaymentManager pm = dorm.getPaymentManager();
        double collected = 0;
        for (Payment p : pm.getAllPayments()) collected += p.getAmount();
        int paid = 0, partial = 0, unpaid = 0;
        for (Student s : dorm.getStudentManager().getAllStudents()) {
            if (pm.getAmountDue(s.getStudentId()) <= 0) continue;   // no room fee yet
            switch (pm.getPaymentStatus(s.getStudentId())) {
                case PAID -> paid++;
                case PARTIAL -> partial++;
                default -> unpaid++;
            }
        }
        System.out.println("\n" + LINE);
        System.out.println("PAYMENT SUMMARY");
        System.out.println(LINE);
        System.out.printf("Total collected : P%.2f%n", collected);
        System.out.println("Paid            : " + paid);
        System.out.println("Partial         : " + partial);
        System.out.println("Unpaid          : " + unpaid);
        System.out.println(LINE);
    }

    public void showUnpaidBalances() {
        PaymentManager pm = dorm.getPaymentManager();
        List<String> rows = new ArrayList<>();
        for (Student s : dorm.getStudentManager().getAllStudents()) {
            double remaining = pm.getRemainingBalance(s.getStudentId());
            if (remaining > EPSILON)
                rows.add(String.format(" %-12s %-25s Remaining: P%.2f (%s)", s.getStudentId(),
                        s.getName(), remaining, pm.getPaymentStatus(s.getStudentId())));
        }
        System.out.println("\n" + LINE);
        System.out.println("UNPAID BALANCES");
        System.out.println(LINE);
        if (rows.isEmpty()) System.out.println("No unpaid balances.");
        for (String row : rows) System.out.println(row);
        System.out.println(LINE);
    }
}
