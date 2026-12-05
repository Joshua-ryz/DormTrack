/**
 * Member 1 - Radaza
 * Represents a student registered in DormTrack.
 */
public class Student extends Person implements Comparable<Student>, Storable {
    private final String studentId;
    private String course;
    private int yearLevel;

    public Student(String studentId, String name, String contactNumber,
                   String course, int yearLevel) {
        super(name, contactNumber);
        if (!isValidStudentId(studentId))
            throw new IllegalArgumentException("Student ID must follow YYYY-NNNNN (example: 2026-00123).");
        this.studentId = studentId.trim();
        setCourse(course);
        setYearLevel(yearLevel);
    }

    public String getStudentId() { return studentId; }
    public String getCourse() { return course; }
    public int getYearLevel() { return yearLevel; }

    public void setCourse(String course) {
        if (course == null || course.trim().isEmpty() || course.contains("|"))
            throw new IllegalArgumentException("Course cannot be empty or contain '|'.");
        this.course = course.trim();
    }

    public void setYearLevel(int yearLevel) {
        if (yearLevel < 1 || yearLevel > 6)
            throw new IllegalArgumentException("Year level must be from 1 to 6.");
        this.yearLevel = yearLevel;
    }

    public static boolean isValidStudentId(String id) {
        return id != null && id.trim().matches("\\d{4}-\\d{5}");
    }

    @Override
    public String getRole() { return "Student"; }

    @Override
    public String getDisplayInfo() {
        return String.format("ID: %s | Name: %s | Contact: %s | Course: %s | Year: %d",
                studentId, getName(), getContactNumber(), course, yearLevel);
    }

    /**
     * File format: studentId|name|contactNumber|course|yearLevel
     * Pipe characters are excluded from text fields by validation.
     */
    public String toFileString() {
        return String.join("|", studentId, getName(), getContactNumber(),
                course, Integer.toString(yearLevel));
    }

    public static Student fromFileString(String line) {
        if (line == null) throw new IllegalArgumentException("Student data line is null.");
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) throw new IllegalArgumentException("Invalid student data format.");
        try {
            return new Student(parts[0], parts[1], parts[2], parts[3],
                    Integer.parseInt(parts[4]));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid year level in student data.", ex);
        }
    }

    @Override
    public int compareTo(Student other) {
        return this.studentId.compareToIgnoreCase(other.studentId);
    }
}
