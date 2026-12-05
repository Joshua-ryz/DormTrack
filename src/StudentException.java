/**
 * Member 1 - Radaza
 * Checked exception for Student Management errors.
 *
 * INTEGRATION NOTE: The planning document specifies that this class should
 * extend the shared DormTrackException written by Member 5. This version
 * extends Exception so this module can be compiled and tested independently.
 * Change the superclass to DormTrackException when the shared class is ready.
 */
public class StudentException extends Exception {
    public StudentException(String message) { super(message); }
    public StudentException(String message, Throwable cause) { super(message, cause); }
}
