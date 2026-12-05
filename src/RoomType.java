//dif dormitory rooms
public enum RoomType {
    SINGLE, DOUBLE, TRIPLE, QUAD;
    public static RoomType parse(String text) {
        if (text == null) throw new IllegalArgumentException("Room type is required.");
        try {
            return valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown room type '" + text.trim()
                    + "'. Use SINGLE, DOUBLE, TRIPLE or QUAD.");
        }
    }
}
