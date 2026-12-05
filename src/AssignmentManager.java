
/**
 * Member 3 - Lariosa
 * Manages student room assignments, validation,
 * room transfers, check-in, check-out, and assignment records.
 */

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AssignmentManager {

    private final List<RoomAssignment> assignments = new ArrayList<>();

    private final StudentManager studentManager;
    private final RoomManager roomManager;
    private final FileManager fileManager;

    public AssignmentManager(StudentManager studentManager,
                             RoomManager roomManager,
                             FileManager fileManager) {

        if (studentManager == null || roomManager == null || fileManager == null)
            throw new IllegalArgumentException("Required managers cannot be null.");

        this.studentManager = studentManager;
        this.roomManager = roomManager;
        this.fileManager = fileManager;
    }

    public RoomAssignment assignStudent(String assignmentId,
                                        String studentId,
                                        String roomNumber,
                                        LocalDate date)
            throws AssignmentException {

        if (assignmentId == null || assignmentId.trim().isEmpty())
            throw new AssignmentException("Assignment ID cannot be empty.");

        if (findAssignment(assignmentId) != null)
            throw new AssignmentException("Assignment ID already exists.");

        Student student = studentManager.findById(studentId);

        if (student == null)
            throw new AssignmentException("Student was not found.");

        Room room = roomManager.findRoom(roomNumber);

        if (room == null)
            throw new AssignmentException("Room was not found.");

        if (hasActiveAssignment(studentId))
            throw new AssignmentException("Student already has an active room assignment.");

        if (room.getStatus() == RoomStatus.UNDER_MAINTENANCE)
            throw new AssignmentException("Room is under maintenance.");

        if (!room.hasSpace())
            throw new AssignmentException("Room is already full.");

        try {
            room.addOccupant();

            RoomAssignment assignment =
                    new RoomAssignment(assignmentId, student, room, date);

            assignments.add(assignment);

            return assignment;

        } catch (RoomException | IllegalArgumentException e) {
            throw new AssignmentException("Could not assign student: " + e.getMessage(), e);
        }
    }

    public void checkIn(String assignmentId, LocalDate date)
            throws AssignmentException {

        RoomAssignment assignment = findAssignment(assignmentId);

        if (assignment == null)
            throw new AssignmentException("Assignment was not found.");

        assignment.checkIn(date);
    }

    public void checkOut(String assignmentId, LocalDate date)
            throws AssignmentException {

        RoomAssignment assignment = findAssignment(assignmentId);

        if (assignment == null)
            throw new AssignmentException("Assignment was not found.");

        assignment.checkOut(date);
        assignment.getRoom().removeOccupant();
    }

    public RoomAssignment transferStudent(String newAssignmentId,
                                          String studentId,
                                          String newRoomNumber,
                                          LocalDate date)
            throws AssignmentException {

        if (newAssignmentId == null || newAssignmentId.trim().isEmpty())
            throw new AssignmentException("New assignment ID cannot be empty.");

        if (findAssignment(newAssignmentId) != null)
            throw new AssignmentException("Assignment ID already exists.");

        RoomAssignment oldAssignment = findActiveAssignment(studentId);

        if (oldAssignment == null)
            throw new AssignmentException("Student has no active assignment to transfer.");

        Room newRoom = roomManager.findRoom(newRoomNumber);

        if (newRoom == null)
            throw new AssignmentException("Destination room was not found.");

        if (oldAssignment.getRoom() == newRoom)
            throw new AssignmentException("Student is already assigned to this room.");

        if (newRoom.getStatus() == RoomStatus.UNDER_MAINTENANCE)
            throw new AssignmentException("Destination room is under maintenance.");

        if (!newRoom.hasSpace())
            throw new AssignmentException("Destination room is full.");

        try {
            newRoom.addOccupant();

            try {
                oldAssignment.markTransferred(date);
            } catch (AssignmentException e) {
                newRoom.removeOccupant();
                throw e;
            }

            oldAssignment.getRoom().removeOccupant();

            RoomAssignment newAssignment = new RoomAssignment(
                    newAssignmentId,
                    oldAssignment.getStudent(),
                    newRoom,
                    date
            );

            assignments.add(newAssignment);

            return newAssignment;

        } catch (RoomException e) {
            throw new AssignmentException("Transfer failed: " + e.getMessage(), e);
        }
    }

    public RoomAssignment findAssignment(String assignmentId) {

        if (assignmentId == null)
            return null;

        for (RoomAssignment assignment : assignments) {
            if (assignment.getAssignmentId().equalsIgnoreCase(assignmentId.trim()))
                return assignment;
        }

        return null;
    }

    private boolean hasActiveAssignment(String studentId) {
        return findActiveAssignment(studentId) != null;
    }

    private RoomAssignment findActiveAssignment(String studentId) {

        if (studentId == null)
            return null;

        for (RoomAssignment assignment : assignments) {
            if (assignment.getStudentId().equalsIgnoreCase(studentId.trim())
                    && assignment.isActive()) {
                return assignment;
            }
        }

        return null;
    }

    public List<RoomAssignment> getAssignments() {
        return Collections.unmodifiableList(new ArrayList<>(assignments));
    }

    public void saveAssignments() throws AssignmentException {
        try {
            fileManager.saveAssignments(assignments);
        } catch (Exception e) {
            throw new AssignmentException("Could not save assignments.", e);
        }
    }

    public void loadAssignments() throws AssignmentException {

        try {
            List<RoomAssignment> loaded =
                    fileManager.loadAssignments(studentManager, roomManager);

            for (Room room : roomManager.getAll())
                room.resetOccupancy();

            assignments.clear();

            for (RoomAssignment assignment : loaded) {
                if (assignment.isActive()) {
                    assignment.getRoom().addOccupant();
                }

                assignments.add(assignment);
            }

        } catch (Exception e) {
            throw new AssignmentException("Could not load assignments.", e);
        }
    }

    public void addLoadedAssignment(RoomAssignment assignment) {
        if (assignment != null) {
            assignments.add(assignment);
        }
    }

    public void rebuildOccupancy() {
        for (Room room : roomManager.getAll()) {
            room.resetOccupancy();
        }
        for (RoomAssignment assignment : assignments) {
            if (assignment.isActive()) {
                try {
                    assignment.getRoom().addOccupant();
                } catch (RoomException ignored) {
                    // Occupancy already validated on load; ignore if inconsistent
                }
            }
        }
    }

    public List<RoomAssignment> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(assignments));
    }

    public List<RoomAssignment> getHistoryByStudent(String studentId) {
        List<RoomAssignment> history = new ArrayList<>();
        if (studentId == null) return history;
        String cleanId = studentId.trim();
        for (RoomAssignment a : assignments) {
            if (a.getStudentId().equalsIgnoreCase(cleanId)) {
                history.add(a);
            }
        }
        return history;
    }

    public List<RoomAssignment> getHistoryByRoom(String roomNumber) {
        List<RoomAssignment> history = new ArrayList<>();
        if (roomNumber == null) return history;
        String cleanNum = roomNumber.trim();
        for (RoomAssignment a : assignments) {
            if (a.getRoom() != null && a.getRoom().getRoomNumber().equalsIgnoreCase(cleanNum)) {
                history.add(a);
            }
        }
        return history;
    }

    public RoomAssignment getLatestAssignment(String studentId) {
        if (studentId == null) return null;
        String cleanId = studentId.trim();
        RoomAssignment latest = null;
        for (RoomAssignment a : assignments) {
            if (a.getStudentId().equalsIgnoreCase(cleanId)) {
                if (latest == null || a.getAssignedDate().isAfter(latest.getAssignedDate())) {
                    latest = a;
                }
            }
        }
        return latest;
    }
}
