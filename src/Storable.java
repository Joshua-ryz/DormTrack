/**
 * File persistence contract. Implemented by Student, Room, RoomAssignment and Payment.
 * @author Member 5 (Termoso)
 */
public interface Storable {
    /** @return one record as a single line, fields separated by '|' (see Section 4.5). */
    String toFileString();
}