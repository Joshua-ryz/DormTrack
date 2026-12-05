import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Central coordinator (facade). Creates the four managers and the FileManager,
 * and enforces the rules that involve more than one module. It contains
 * coordination code only; module rules stay in the module managers.
 * @author Member 5 (Termoso)
 */
public class DormitoryManager {
    private final StudentManager studentManager;
    private final RoomManager roomManager;
    private final AssignmentManager assignmentManager;
    private final PaymentManager paymentManager;
    private final FileManager fileManager;
    private final Admin admin;
    private final List<String> loadReport = new ArrayList<>();

    public DormitoryManager() { this("data"); }

    /** @param dataFolder folder that holds the four data files (tests use a separate one). */
    public DormitoryManager(String dataFolder) {
        studentManager    = new StudentManager();
        roomManager       = new RoomManager();
        assignmentManager = new AssignmentManager(studentManager, roomManager);
        paymentManager    = new PaymentManager(assignmentManager, roomManager);
        fileManager       = new FileManager(dataFolder);
        admin             = new Admin("Dormitory Administrator", "09000000000", "admin", "admin123");
    }

    // ---------- login ----------

    public boolean login(String username, String password) {
        return admin.authenticate(username, password);
    }

    // ---------- file loading and saving ----------

    /** Loads rooms, students, assignments, payments (in that order), then rebuilds occupancy. */
    public void loadAllData() throws DataFileException {
        loadReport.clear();
        fileManager.clearWarnings();
        fileManager.ensureDataFiles();

        int rooms = 0, students = 0, assignments = 0, payments = 0;

        for (Room r : fileManager.loadRooms()) {
            try { roomManager.addRoom(r); rooms++; }
            catch (Exception e) { fileManager.addWarning("rooms.txt record skipped: " + e.getMessage()); }
        }
        for (Student s : fileManager.loadStudents()) {
            try { studentManager.registerStudent(s); students++; }
            catch (Exception e) { fileManager.addWarning("students.txt record skipped: " + e.getMessage()); }
        }
        for (RoomAssignment a : fileManager.loadAssignments(studentManager, roomManager)) {
            try { assignmentManager.addLoadedAssignment(a); assignments++; }
            catch (Exception e) { fileManager.addWarning("assignments.txt record skipped: " + e.getMessage()); }
        }
        assignmentManager.rebuildOccupancy();   // occupancy is never stored
        for (Payment p : fileManager.loadPayments()) {
            try { paymentManager.addLoadedPayment(p); payments++; }
            catch (Exception e) { fileManager.addWarning("payments.txt record skipped: " + e.getMessage()); }
        }

        loadReport.add("Loaded " + rooms + " room(s), " + students + " student(s), "
                + assignments + " assignment(s), " + payments + " payment(s).");
        if (!fileManager.getWarnings().isEmpty()) {
            loadReport.add(fileManager.getWarnings().size() + " damaged line(s) skipped:");
            for (String w : fileManager.getWarnings()) loadReport.add("  ! " + w);
        }
    }

    /** Rewrites all four data files. */
    public void saveAllData() throws DataFileException {
        fileManager.ensureDataFiles();
        fileManager.saveStudents(studentManager.getAll());
        fileManager.saveRooms(roomManager.getAll());
        fileManager.saveAssignments(assignmentManager.getAll());
        fileManager.savePayments(paymentManager.getAll());
    }

    /** @return human-readable summary of the last load, including skipped lines. */
    public List<String> getLoadReport() { return loadReport; }

    // ---------- cross-module rules (R5) ----------

    public void deleteStudent(String studentId) throws DormTrackException {
        if (studentManager.findById(studentId) == null)
            throw new DormTrackException("Student " + studentId + " was not found.");
        if (!assignmentManager.getHistoryByStudent(studentId).isEmpty())
            throw new DormTrackException("Student " + studentId
                    + " has assignment records and cannot be deleted (history is preserved).");
        studentManager.deleteStudent(studentId);
    }

    public void deleteRoom(String roomNumber) throws DormTrackException {
        if (roomManager.findRoom(roomNumber) == null)
            throw new DormTrackException("Room " + roomNumber + " was not found.");
        if (!assignmentManager.getHistoryByRoom(roomNumber).isEmpty())
            throw new DormTrackException("Room " + roomNumber
                    + " has assignment records and cannot be deleted (history is preserved).");
        roomManager.deleteRoom(roomNumber);
    }

    // ---------- getters ----------

    public StudentManager getStudentManager()       { return studentManager; }
    public RoomManager getRoomManager()             { return roomManager; }
    public AssignmentManager getAssignmentManager() { return assignmentManager; }
    public PaymentManager getPaymentManager()       { return paymentManager; }
    public FileManager getFileManager()             { return fileManager; }
}