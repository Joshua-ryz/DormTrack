/**
 * Member 3 - Lariosa
 * Represents a student's room assignment in DormTrack.
 * Handles assignment details, check-in, check-out, and transfers.
 */
import java.time.LocalDate;

public class RoomAssignment implements Storable {

    public enum AssignmentStatus {
        ASSIGNED,
        CHECKED_IN,
        CHECKED_OUT,
        TRANSFERRED
    }

    private String assignmentId;
    private String studentId;
    private String roomId;

    private Student student;
    private Room room;

    private LocalDate assignedDate;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;

    private AssignmentStatus status;

    public RoomAssignment(
            String assignmentId,
            Student student,
            Room room,
            LocalDate assignedDate) {

        if (assignmentId == null || assignmentId.trim().isEmpty()
                || student == null || room == null || assignedDate == null) {
            throw new IllegalArgumentException(
                    "Assignment information cannot be empty.");
        }

        this.assignmentId = assignmentId.trim();
        this.student = student;
        this.room = room;
        this.studentId = student.getStudentId();
        this.roomId = room.getRoomId();
        this.assignedDate = assignedDate;
        this.status = AssignmentStatus.ASSIGNED;
    }

    public void checkIn(LocalDate date) {
        if (status != AssignmentStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Only assigned students can check in.");
        }

        checkInDate = date;
        status = AssignmentStatus.CHECKED_IN;
    }

    public void checkOut(LocalDate date) {
        if (!isActive()) {
            throw new IllegalStateException(
                    "This assignment is not active.");
        }

        checkOutDate = date;
        status = AssignmentStatus.CHECKED_OUT;
    }

    public void markTransferred(LocalDate date) {
        if (!isActive()) {
            throw new IllegalStateException(
                    "Only active assignments can be transferred.");
        }

        checkOutDate = date;
        status = AssignmentStatus.TRANSFERRED;
    }

    public boolean isActive() {
        return status == AssignmentStatus.ASSIGNED
                || status == AssignmentStatus.CHECKED_IN;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getRoomId() {
        return roomId;
    }

    public Student getStudent() {
        return student;
    }

    public Room getRoom() {
        return room;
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

    @Override
    public String toFileString() {
        return assignmentId + "|"
                + studentId + "|"
                + roomId + "|"
                + assignedDate + "|"
                + (checkInDate == null ? "-" : checkInDate) + "|"
                + (checkOutDate == null ? "-" : checkOutDate) + "|"
                + status;
    }

    public static RoomAssignment fromFileString(
            String line,
            StudentManager sm,
            RoomManager rm) {

        if (line == null) {
            throw new IllegalArgumentException(
                    "Assignment data cannot be null.");
        }

        String[] data = line.split("\\|", -1);

        if (data.length != 7) {
            throw new IllegalArgumentException(
                    "Invalid assignment data format.");
        }

        Student student = sm.findById(data[1]);
        Room room = rm.findRoom(data[2]);

        if (student == null || room == null) {
            throw new IllegalArgumentException(
                    "Student or room record could not be found.");
        }

        RoomAssignment assignment = new RoomAssignment(
                data[0],
                student,
                room,
                LocalDate.parse(data[3])
        );

        if (!data[4].equals("-")) {
            assignment.checkInDate = LocalDate.parse(data[4]);
        }

        if (!data[5].equals("-")) {
            assignment.checkOutDate = LocalDate.parse(data[5]);
        }

        assignment.status = AssignmentStatus.valueOf(data[6]);

        return assignment;
    }
}