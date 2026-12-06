import java.util.Comparator;
import java.util.List;

/**
 * Member 1 - Radaza
 * Console submenu for Student Management.
 */
public class StudentMenu {
    private final StudentManager manager;
    private final DormitoryManager dormitoryManager;

    public StudentMenu(DormitoryManager dormitoryManager) {
        this.dormitoryManager = dormitoryManager;
        this.manager = dormitoryManager.getStudentManager();
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n===== STUDENT MANAGEMENT =====");
            System.out.println("1. Register student");
            System.out.println("2. View all students");
            System.out.println("3. View one student");
            System.out.println("4. Update student");
            System.out.println("5. Delete student");
            System.out.println("6. Search by ID or name");
            System.out.println("7. Sort by ID");
            System.out.println("8. Sort by name");
            System.out.println("0. Back");
            int choice = InputHelper.readInt("Select: ");

            try {
                switch (choice) {
                    case 1: register(); break;
                    case 2: display(manager.getAllStudents()); break;
                    case 3: viewOne(); break;
                    case 4: update(); break;
                    case 5: delete(); break;
                    case 6: search(); break;
                    case 7: display(manager.getAllSorted(Comparator.naturalOrder())); break;
                    case 8: display(manager.getAllSorted(Comparator.comparing(
                            Student::getName, String.CASE_INSENSITIVE_ORDER))); break;
                    case 0: running = false; break;
                    default: System.out.println("Invalid menu choice.");
                }
            } catch (StudentException | IllegalArgumentException ex) {
                System.out.println("Unable to complete operation: " + ex.getMessage());
            }
        }
    }

    private void register() throws StudentException {
        String id = InputHelper.readText("Student ID (YYYY-NNNNN): ");
        String name = InputHelper.readText("Full name: ");
        String contact = InputHelper.readText("Contact number: ");
        String course = InputHelper.readText("Course: ");
        int year = InputHelper.readInt("Year level: ");
        manager.registerStudent(new Student(id, name, contact, course, year));
        System.out.println("Student registered successfully.");
    }

    private void viewOne() {
        String id = InputHelper.readText("Student ID: ");
        Student student = manager.findById(id);
        System.out.println(student == null ? "Student not found." : student.getDisplayInfo());
    }

    private void update() throws StudentException {
        String id = InputHelper.readText("Student ID to update: ");
        manager.updateStudent(id,
                InputHelper.readText("New full name: "),
                InputHelper.readText("New contact number: "),
                InputHelper.readText("New course: "),
                InputHelper.readInt("New year level: "));
        System.out.println("Student updated. Student ID remains unchanged.");
    }

        private void delete() {
        String id = InputHelper.readText("Student ID to delete: ");
        if (InputHelper.readYesNo("Confirm deletion")) {
            try {
                dormitoryManager.deleteStudent(id);
                System.out.println("Student deleted.");
            } catch (DormTrackException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void search() {
        String query = InputHelper.readText("Enter student ID or name: ");
        Student byId = manager.findById(query);
        if (byId != null) System.out.println(byId.getDisplayInfo());
        else display(manager.searchByName(query));
    }

    private void display(List<Student> students) {
        if (students.isEmpty()) { System.out.println("No student records found."); return; }
        for (Student student : students) System.out.println(student.getDisplayInfo());
    }
}
