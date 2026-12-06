
/**
 * Member 3 - Lariosa
 * Represents a student's room assignment in DormTrack.
 * Handles assignment details, check-in, check-out, and transfers.
 */

import java.time.LocalDate;

public class RoomAssignment implements Storable {

    private static boolean isBlankDate(String s) {
        return s == null || s.trim().isEmpty() || s.trim().equals("-");
    }

    public enum AssignmentStatus {
        ASSIGNED,
        CHECKED_IN,
        CHECKED_OUT,
        TRANSFERRED
    }

    private final String assignmentId;
    private final Student student;
    private final Room room;
    private final LocalDate assignedDate;

    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private AssignmentStatus status;

    public RoomAssignment(String assignmentId, Student student,
                          Room room, LocalDate assignedDate) {

        if (assignmentId == null || assignmentId.trim().isEmpty())
            throw new IllegalArgumentException("Assignment ID cannot be empty.");

        if (student == null)
            throw new IllegalArgumentException("Student is required.");

        if (room == null)
            throw new IllegalArgumentException("Room is required.");

        if (assignedDate == null)
            throw new IllegalArgumentException("Assignment date is required.");

        this.assignmentId = assignmentId.trim();
        this.student = student;
        this.room = room;
        this.assignedDate = assignedDate;
        this.status = AssignmentStatus.ASSIGNED;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public Student getStudent() {
        return student;
    }

    public Room getRoom() {
        return room;
    }

    public String getStudentId() {
        return student.getStudentId();
    }

    public String getRoomNumber() {
        return room.getRoomNumber();
    }

    public LocalDate getAssignedDate() {
        return assignedDate;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == AssignmentStatus.ASSIGNED
                || status == AssignmentStatus.CHECKED_IN;
    }

    public void checkIn(LocalDate date) throws AssignmentException {
        if (date == null)
            throw new AssignmentException("Check-in date is required.");

        if (status != AssignmentStatus.ASSIGNED)
            throw new AssignmentException("Only assigned students can check in.");

        if (date.isBefore(assignedDate))
            throw new AssignmentException("Check-in date cannot be before assignment date.");

        checkInDate = date;
        status = AssignmentStatus.CHECKED_IN;
    }

    public void checkOut(LocalDate date) throws AssignmentException {
        if (date == null)
            throw new AssignmentException("Check-out date is required.");

        if (!isActive())
            throw new AssignmentException("This assignment is not active.");

        if (checkInDate != null && date.isBefore(checkInDate))
            throw new AssignmentException("Check-out date cannot be before check-in date.");

        if (date.isBefore(assignedDate))
            throw new AssignmentException("Check-out date cannot be before assignment date.");

        checkOutDate = date;
        status = AssignmentStatus.CHECKED_OUT;
    }

    public void markTransferred(LocalDate date) throws AssignmentException {
        if (date == null)
            throw new AssignmentException("Transfer date is required.");

        if (!isActive())
            throw new AssignmentException("Only active assignments can be transferred.");

        if (date.isBefore(assignedDate))
            throw new AssignmentException("Transfer date cannot be before assignment date.");

        if (checkInDate != null && date.isBefore(checkInDate))
            throw new AssignmentException("Transfer date cannot be before check-in date.");

        checkOutDate = date;
        status = AssignmentStatus.TRANSFERRED;
    }

    @Override
    public String toFileString() {
        return assignmentId + "|"
                + getStudentId() + "|"
                + getRoomNumber() + "|"
                + assignedDate + "|"
                + (checkInDate == null ? "-" : checkInDate) + "|"
                + (checkOutDate == null ? "-" : checkOutDate) + "|"
                + status.name();
    }

    public static RoomAssignment fromFileString(
            String line, StudentManager sm, RoomManager rm) {

        if (line == null || sm == null || rm == null)
            throw new IllegalArgumentException("Invalid assignment data.");

        String[] data = line.split("\\|", -1);

        if (data.length != 7)
            throw new IllegalArgumentException("Invalid assignment record.");

        Student student = sm.findById(data[1]);
        Room room = rm.findRoom(data[2]);

        if (student == null)
            throw new IllegalArgumentException("Student not found: " + data[1]);

        if (room == null)
            throw new IllegalArgumentException("Room not found: " + data[2]);

        try {
            RoomAssignment assignment = new RoomAssignment(
                    data[0],
                    student,
                    room,
                    LocalDate.parse(data[3])
            );

            if (!isBlankDate(data[4]))
                assignment.checkInDate = LocalDate.parse(data[4].trim());

            if (!isBlankDate(data[5]))
                assignment.checkOutDate = LocalDate.parse(data[5].trim());

            assignment.status = AssignmentStatus.valueOf(data[6]);

            return assignment;

        } catch (Exception e) {
            throw new IllegalArgumentException("Could not read assignment record.", e);
        }
    }

    @Override
    public String toString() {
        return "Assignment ID: " + assignmentId
                + " | Student: " + getStudentId()
                + " | Room: " + getRoomNumber()
                + " | Status: " + status;
    }
}
