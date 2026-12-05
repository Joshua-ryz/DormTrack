import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Login, main menu loop, routing to the module menus, and the Search and Sort submenu.
 * @author Member 5 (Termoso)
 */
public class MainMenu {
    private static final int MAX_ATTEMPTS = 3;
    private static final String LINE = "==================================================";

    private final DormitoryManager dorm;
    private final StudentMenu studentMenu;
    private final RoomMenu roomMenu;
    private final AssignmentMenu assignmentMenu;
    private final PaymentMenu paymentMenu;
    private final ReportGenerator reports;

    public MainMenu(DormitoryManager dorm) {
        this.dorm = dorm;
        this.studentMenu = new StudentMenu(dorm);
        this.roomMenu = new RoomMenu(dorm);
        this.assignmentMenu = new AssignmentMenu(dorm);
        this.paymentMenu = new PaymentMenu(dorm);
        this.reports = new ReportGenerator(dorm);
    }

    /** Logs in (three attempts) and then shows the menu until the administrator exits. */
    public void run() {
        if (!login()) {
            System.out.println("Too many failed attempts. Exiting.");
            return;
        }
        boolean running = true;
        while (running) {
            showMenu();
            int choice = InputHelper.readInt("Select an option: ");
            switch (choice) {
                case 1 -> studentMenu.show();
                case 2 -> roomMenu.show();
                case 3 -> assignmentMenu.show();
                case 4 -> paymentMenu.show();
                case 5 -> searchAndSortMenu();
                case 6 -> reportsMenu();
                case 7 -> save();
                case 8 -> running = !exit();
                default -> System.out.println("Invalid choice. Please enter a number from 1 to 8.");
            }
        }
    }

    // ---------- login / exit / save ----------

    private boolean login() {
        System.out.println(LINE);
        System.out.println("  DORMTRACK - Administrator Login");
        System.out.println(LINE);
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String user = InputHelper.readText("Username: ");
            String pass = InputHelper.readText("Password: ");
            if (dorm.login(user, pass)) {
                System.out.println("Login successful. Welcome!");
                return true;
            }
            System.out.println("Wrong username or password. Attempts left: " + (MAX_ATTEMPTS - attempt));
        }
        return false;
    }

    private boolean save() {
        try {
            dorm.saveAllData();
            System.out.println("Data saved successfully.");
            return true;
        } catch (DataFileException e) {
            System.out.println("ERROR: " + e.getMessage());
            return false;
        }
    }

    /** @return true when the program should end. */
    private boolean exit() {
        if (!InputHelper.readYesNo("Are you sure you want to exit? (y/n): ")) return false;
        while (!save()) {
            if (!InputHelper.readYesNo("Saving failed. Try again? (y = retry, n = exit without saving): ")) break;
        }
        System.out.println("Goodbye! Thank you for using DormTrack.");
        return true;
    }

    // ---------- menus ----------

    private void showMenu() {
        System.out.println();
        System.out.println(LINE);
        System.out.println("                    DORMTRACK");
        System.out.println("        University Dormitory Management System");
        System.out.println(LINE);
        System.out.println("[1] Student Management");
        System.out.println("[2] Room Management");
        System.out.println("[3] Room Assignment");
        System.out.println("[4] Payment Management");
        System.out.println("[5] Search and Sort Records");
        System.out.println("[6] Reports and Monitoring");
        System.out.println("[7] Save Data");
        System.out.println("[8] Exit");
        System.out.println(LINE);
    }

    private void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Reports and Monitoring ---");
            System.out.println("[1] Occupancy report");
            System.out.println("[2] Room availability list");
            System.out.println("[3] Current residents list");
            System.out.println("[4] Payment summary");
            System.out.println("[5] Unpaid balances");
            System.out.println("[0] Back");
            switch (InputHelper.readInt("Select an option: ")) {
                case 1 -> reports.showOccupancyReport();
                case 2 -> reports.showAvailabilityList();
                case 3 -> reports.showResidentList();
                case 4 -> reports.showPaymentSummary();
                case 5 -> reports.showUnpaidBalances();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- search and sort ----------

    private void searchAndSortMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Search and Sort Records ---");
            System.out.println("[1] Students");
            System.out.println("[2] Rooms");
            System.out.println("[3] Payments");
            System.out.println("[0] Back");
            switch (InputHelper.readInt("Select record type: ")) {
                case 1 -> studentSearchSort();
                case 2 -> roomSearchSort();
                case 3 -> paymentSearchSort();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void studentSearchSort() {
        StudentManager sm = dorm.getStudentManager();
        System.out.println("[1] Search by ID  [2] Search by name  [3] Sort by ID  [4] Sort by name");
        switch (InputHelper.readInt("Select an option: ")) {
            case 1 -> {
                Student s = sm.findById(InputHelper.readText("Student ID: "));
                if (s == null) System.out.println("No student found.");
                else System.out.println(s.getDisplayInfo());
            }
            case 2 -> printList(sm.searchByName(InputHelper.readText("Name (partial): ")));
            case 3 -> printList(sm.getAllSorted(Comparator.comparing(Student::getStudentId)));
            case 4 -> printList(sm.getAllSorted(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER)));
            default -> System.out.println("Invalid choice.");
        }
    }

    private void roomSearchSort() {
        RoomManager rm = dorm.getRoomManager();
        System.out.println("[1] Search by number  [2] Search by status  [3] Search by type");
        System.out.println("[4] Sort by number  [5] Sort by capacity  [6] Sort by available slots");
        switch (InputHelper.readInt("Select an option: ")) {
            case 1 -> {
                Room r = rm.findRoom(InputHelper.readText("Room number: "));
                if (r == null) System.out.println("No room found.");
                else System.out.println(r);
            }
            case 2 -> {
                String status = InputHelper.readText("Status (Available / Full / Under Maintenance): ");
                List<Room> found = new ArrayList<>();
                for (Room r : rm.getAll())
                    if (r.getStatus().toString().replace('_', ' ').equalsIgnoreCase(status.trim())) found.add(r);
                printList(found);
            }
            case 3 -> {
                String type = InputHelper.readText("Room type: ");
                List<Room> found = new ArrayList<>();
                for (Room r : rm.getAll())
                    if (r.getRoomType().toString().equalsIgnoreCase(type.trim())) found.add(r);
                printList(found);
            }
            case 4 -> printList(sortedRooms(Comparator.comparing(Room::getRoomNumber)));
            case 5 -> printList(sortedRooms(Comparator.comparingInt(Room::getCapacity)));
            case 6 -> printList(sortedRooms(Comparator.comparingInt(Room::getAvailableSlots)));
            default -> System.out.println("Invalid choice.");
        }
    }

    private List<Room> sortedRooms(Comparator<Room> order) {
        List<Room> copy = new ArrayList<>(dorm.getRoomManager().getAll());
        copy.sort(order);
        return copy;
    }

    private void paymentSearchSort() {
        PaymentManager pm = dorm.getPaymentManager();
        System.out.println("[1] Search by student ID  [2] Sort by date  [3] Sort by amount");
        switch (InputHelper.readInt("Select an option: ")) {
            case 1 -> printList(pm.getPaymentHistory(InputHelper.readText("Student ID: ")));
            case 2 -> printList(sortedPayments(Comparator.comparing(Payment::getPaymentDate)));
            case 3 -> printList(sortedPayments(Comparator.comparingDouble(Payment::getAmount)));
            default -> System.out.println("Invalid choice.");
        }
    }

    private List<Payment> sortedPayments(Comparator<Payment> order) {
        List<Payment> copy = new ArrayList<>(dorm.getPaymentManager().getAll());
        copy.sort(order);
        return copy;
    }

    private void printList(List<?> items) {
        if (items.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Object o : items) System.out.println(" - " + o);
        System.out.println(items.size() + " record(s).");
    }
}