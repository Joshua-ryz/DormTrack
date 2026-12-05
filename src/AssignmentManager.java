/**
 * Member 3 - Lariosa
 * Manages student room assignments, validation,
 * room transfers, check-in, check-out, and assignment records.
 */
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AssignmentManager {

    private final List<RoomAssignment> assignments;

    private final StudentManager studentManager;
    private final RoomManager roomManager;
    private final FileManager fileManager;

    public AssignmentManager(
            StudentManager studentManager,
            RoomManager roomManager,
            FileManager fileManager) {

        this.studentManager = studentManager;
        this.roomManager = roomManager;
        this.fileManager = fileManager;

        this.assignments = new ArrayList<>();
    }

    // Assign a student to a room
    public void assignStudent(
            String assignmentId,
            String studentId,
            String roomId,
            LocalDate date) throws AssignmentException {

        Student student = studentManager.findById(studentId);
        Room room = roomManager.findRoom(roomId);

        if (student == null) {
            throw new AssignmentException("Student not found.");
        }

        if (room == null) {
            throw new AssignmentException("Room not found.");
        }

        // Prevent duplicate assignment IDs
        for (RoomAssignment a : assignments) {
            if (a.getAssignmentId().equalsIgnoreCase(assignmentId)) {
                throw new AssignmentException(
                        "Assignment ID already exists.");
            }

            // Prevent multiple active assignments
            if (a.isActive()
                    && a.getStudentId().equalsIgnoreCase(studentId)) {
                throw new AssignmentException(
                        "Student already has an active assignment.");
            }
        }

        // Check room condition and capacity
        if (room.getStatus().toString()
                .equalsIgnoreCase("Under Maintenance")) {
            throw new AssignmentException(
                    "Room is under maintenance.");
        }

        if (!room.hasSpace()) {
            throw new AssignmentException("Room is full.");
        }

        RoomAssignment assignment = new RoomAssignment(
                assignmentId, student, room, date);

        room.addOccupant();
        assignments.add(assignment);

        saveAssignments();
    }

    // Check in a student
    public void checkIn(
            String assignmentId,
            LocalDate date) throws AssignmentException {

        RoomAssignment assignment = findAssignment(assignmentId);

        try {
            assignment.checkIn(date);
            saveAssignments();

        } catch (IllegalStateException e) {
            throw new AssignmentException(e.getMessage(), e);
        }
    }

    // Check out a student
    public void checkOut(
            String assignmentId,
            LocalDate date) throws AssignmentException {

        RoomAssignment assignment = findAssignment(assignmentId);

        try {
            assignment.checkOut(date);
            assignment.getRoom().removeOccupant();

            saveAssignments();

        } catch (IllegalStateException e) {
            throw new AssignmentException(e.getMessage(), e);
        }
    }

    // Transfer a student to another room
    public void transferStudent(
            String oldAssignmentId,
            String newAssignmentId,
            String newRoomId,
            LocalDate date) throws AssignmentException {

        RoomAssignment oldAssignment =
                findAssignment(oldAssignmentId);

        if (!oldAssignment.isActive()) {
            throw new AssignmentException(
                    "The existing assignment is not active.");
        }

        Room newRoom = roomManager.findRoom(newRoomId);

        if (newRoom == null) {
            throw new AssignmentException("New room not found.");
        }

        if (oldAssignment.getRoomId().equalsIgnoreCase(newRoomId)) {
            throw new AssignmentException(
                    "Student is already assigned to this room.");
        }

        for (RoomAssignment a : assignments) {
            if (a.getAssignmentId().equalsIgnoreCase(newAssignmentId)) {
                throw new AssignmentException(
                        "New assignment ID already exists.");
            }
        }

        if (newRoom.getStatus().toString()
                .equalsIgnoreCase("Under Maintenance")) {
            throw new AssignmentException(
                    "New room is under maintenance.");
        }

        if (!newRoom.hasSpace()) {
            throw new AssignmentException("New room is full.");
        }

        try {
            // Close the previous assignment
            oldAssignment.markTransferred(date);
            oldAssignment.getRoom().removeOccupant();

            // Create the new assignment
            RoomAssignment newAssignment = new RoomAssignment(
                    newAssignmentId,
                    oldAssignment.getStudent(),
                    newRoom,
                    date
            );

            newRoom.addOccupant();
            assignments.add(newAssignment);

            saveAssignments();

        } catch (IllegalStateException e) {
            throw new AssignmentException(e.getMessage(), e);
        }
    }

    // Find assignment using its ID
    public RoomAssignment findAssignment(String assignmentId)
            throws AssignmentException {

        for (RoomAssignment a : assignments) {
            if (a.getAssignmentId().equalsIgnoreCase(assignmentId)) {
                return a;
            }
        }

        throw new AssignmentException("Assignment not found.");
    }

    // Return all assignment records
    public List<RoomAssignment> getAssignments() {
        return new ArrayList<>(assignments);
    }

    // Load assignment records from file
    public void loadAssignments() throws AssignmentException {
        try {
            assignments.clear();

            assignments.addAll(
                    fileManager.loadAssignments(
                            studentManager, roomManager));

        } catch (Exception e) {
            throw new AssignmentException(
                    "Unable to load assignment records.", e);
        }
    }

    // Save assignment records to file
    public void saveAssignments() throws AssignmentException {
        try {
            fileManager.saveAssignments(assignments);

        } catch (Exception e) {
            throw new AssignmentException(
                    "Unable to save assignment records.", e);
        }
    }
}