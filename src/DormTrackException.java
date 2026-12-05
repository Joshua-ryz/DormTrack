/**
 * Base (checked) exception of DormTrack. Each module extends it with its own subclass.
 * Managers throw it, menus catch it and show the message (Rule R8).
 * @author Member 5 (Termoso)
 */
public class DormTrackException extends Exception {
    public DormTrackException(String message) { super(message); }
    public DormTrackException(String message, Throwable cause) { super(message, cause); }
}