
public enum RoomStatus {
    AVAILABLE("Available"), FULL("Full"), UNDER_MAINTENANCE("Under Maintenance");

    private final String label;
    RoomStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}

