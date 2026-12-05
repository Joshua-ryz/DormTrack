/**
 * Thrown when a data file cannot be created, read or written.
 * @author Member 5 (Termoso)
 */
public class DataFileException extends DormTrackException {
    public DataFileException(String message) { super(message); }
    public DataFileException(String message, Throwable cause) { super(message, cause); }
}