import java.io.IOException;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reads and writes the four data files. It only deals with lines of text: each
 * entity converts itself with toFileString() / fromFileString().
 * Damaged lines are skipped and recorded as warnings instead of crashing (Rule R8).
 * @author Member 5 (Termoso)
 */
public class FileManager {
    public static final String STUDENTS_FILE    = "students.txt";
    public static final String ROOMS_FILE       = "rooms.txt";
    public static final String ASSIGNMENTS_FILE = "assignments.txt";
    public static final String PAYMENTS_FILE    = "payments.txt";
    private static final String[] ALL_FILES =
        { STUDENTS_FILE, ROOMS_FILE, ASSIGNMENTS_FILE, PAYMENTS_FILE };

    private final String dataFolder;
    private final List<String> warnings = new ArrayList<>();

    public FileManager() { this("data"); }

    public FileManager(String dataFolder) { this.dataFolder = dataFolder; }

    /** Parses one line into an object; any exception marks the line as damaged. */
    private interface LineParser<T> { T parse(String line) throws Exception; }

    // ---------- setup ----------

    /** Creates the data folder and any missing file instead of crashing. */
    public void ensureDataFiles() throws DataFileException {
        try {
            Files.createDirectories(Paths.get(dataFolder));
            for (String name : ALL_FILES) {
                Path p = Paths.get(dataFolder, name);
                if (!Files.exists(p)) Files.createFile(p);
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot prepare the data folder '" + dataFolder + "': " + e.getMessage(), e);
        }
    }

    // ---------- warnings ----------

    public List<String> getWarnings() { return Collections.unmodifiableList(warnings); }
    public void clearWarnings() { warnings.clear(); }
    public void addWarning(String message) { warnings.add(message); }

    // ---------- save ----------

    public void saveStudents(List<Student> list) throws DataFileException { writeLines(STUDENTS_FILE, list); }
    public void saveRooms(List<Room> list) throws DataFileException { writeLines(ROOMS_FILE, list); }
    public void saveAssignments(List<RoomAssignment> list) throws DataFileException { writeLines(ASSIGNMENTS_FILE, list); }
    public void savePayments(List<Payment> list) throws DataFileException { writeLines(PAYMENTS_FILE, list); }

    // ---------- load ----------

    public List<Student> loadStudents() throws DataFileException {
        return loadFile(STUDENTS_FILE, Student::fromFileString);
    }

    public List<Room> loadRooms() throws DataFileException {
        return loadFile(ROOMS_FILE, Room::fromFileString);
    }

    /** Assignments refer to students and rooms, so those managers must already be loaded. */
    public List<RoomAssignment> loadAssignments(StudentManager sm, RoomManager rm) throws DataFileException {
        return loadFile(ASSIGNMENTS_FILE, line -> RoomAssignment.fromFileString(line, sm, rm));
    }

    public List<Payment> loadPayments() throws DataFileException {
        return loadFile(PAYMENTS_FILE, Payment::fromFileString);
    }

    // ---------- private helpers ----------

    private <T> List<T> loadFile(String fileName, LineParser<T> parser) throws DataFileException {
        List<T> result = new ArrayList<>();
        List<String> lines = readLines(fileName);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) continue;
            try {
                result.add(parser.parse(line));
            } catch (Exception e) {
                warnings.add(fileName + " line " + (i + 1) + " skipped (" + describe(e) + "): " + line);
            }
        }
        return result;
    }

    private String describe(Exception e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    private List<String> readLines(String fileName) throws DataFileException {
        Path p = Paths.get(dataFolder, fileName);
        if (!Files.exists(p)) return new ArrayList<>();   // a missing file is an empty file
        try {
            return Files.readAllLines(p, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataFileException("Cannot read " + p + ": " + e.getMessage(), e);
        }
    }

    /** Writes to a temporary file first so a failed save cannot destroy the old data. */
    private void writeLines(String fileName, List<? extends Storable> items) throws DataFileException {
        Path target = Paths.get(dataFolder, fileName);
        Path temp = Paths.get(dataFolder, fileName + ".tmp");
        try {
            Files.createDirectories(Paths.get(dataFolder));
            try (BufferedWriter w = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (Storable item : items) {
                    w.write(item.toFileString());
                    w.newLine();
                }
            }
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataFileException("Cannot write " + target + ": " + e.getMessage(), e);
        }
    }
}