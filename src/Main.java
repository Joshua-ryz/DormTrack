/**
 * Program entry point. Run from the project root so that the data/ folder is found.
 * @author Member 5 (Termoso)
 */
public class Main {
    public static void main(String[] args) {
        DormitoryManager dorm = new DormitoryManager();
        try {
            dorm.loadAllData();
            for (String line : dorm.getLoadReport()) System.out.println(line);
        } catch (DataFileException e) {
            System.out.println("WARNING: " + e.getMessage());
            System.out.println("Starting with empty records.");
        }
        new MainMenu(dorm).run();
    }
}