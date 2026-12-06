import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Member 1 - Radaza
 * Stores and manages student records. Does not depend on other managers.
 */
public class StudentManager {
    private final List<Student> students = new ArrayList<>();

    public void registerStudent(Student student) throws StudentException {
        if (student == null) throw new StudentException("Student record cannot be null.");
        if (findById(student.getStudentId()) != null)
            throw new StudentException("A student with ID " + student.getStudentId() + " already exists.");
        students.add(student);
    }

    public Student findById(String studentId) {
        if (studentId == null) return null;
        for (Student student : students)
            if (student.getStudentId().equalsIgnoreCase(studentId.trim())) return student;
        return null;
    }

    public List<Student> searchByName(String keyword) {
        List<Student> matches = new ArrayList<>();
        if (keyword == null) return matches;
        String query = keyword.trim().toLowerCase();
        for (Student student : students)
            if (student.getName().toLowerCase().contains(query)) matches.add(student);
        return matches;
    }

    public void updateStudent(String id, String name, String contact,
                              String course, int yearLevel) throws StudentException {
        Student student = findById(id);
        if (student == null) throw new StudentException("Student not found: " + id);
        try {
            // Validate all supplied values before changing the existing record.
            Student checked = new Student(student.getStudentId(), name, contact, course, yearLevel);
            student.setName(checked.getName());
            student.setContactNumber(checked.getContactNumber());
            student.setCourse(checked.getCourse());
            student.setYearLevel(checked.getYearLevel());
        } catch (IllegalArgumentException ex) {
            throw new StudentException(ex.getMessage(), ex);
        }
    }

    /**
     * Basic module-level deletion. During full integration, DormitoryManager
     * must first check that the student has no assignment records.
     */
    public void deleteStudent(String studentId) throws StudentException {
        Student student = findById(studentId);
        if (student == null) throw new StudentException("Student not found: " + studentId);
        students.remove(student);
    }

    public List<Student> getAllSorted(Comparator<Student> order) {
        List<Student> result = new ArrayList<>(students);
        if (order != null) result.sort(order);
        return result;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public List<Student> getAll() {
        return getAllStudents();
    }

    public int size() { return students.size(); }
}
