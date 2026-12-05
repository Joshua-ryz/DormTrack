import java.util.Locale;

public class Room implements Storable {
    private final String roomNumber;
    private RoomType roomType;
    private int capacity;
    private double semesterFee;
    private boolean underMaintenance;
    private int currentOccupancy;

    public Room(String roomNumber, RoomType roomType, int capacity, double semesterFee, boolean underMaintenance) {
        if (roomNumber == null || roomNumber.trim().isEmpty())
            throw new IllegalArgumentException("Room number cannot be empty.");
        if (roomNumber.contains("|"))
            throw new IllegalArgumentException("Room number cannot contain the '|' character.");
        if (roomType == null)
            throw new IllegalArgumentException("Room type is required.");
        if (capacity < 1)
            throw new IllegalArgumentException("Capacity must be at least 1.");
        if (Double.isNaN(semesterFee) || Double.isInfinite(semesterFee) || semesterFee < 0)
            throw new IllegalArgumentException("Semester fee cannot be negative.");
        this.roomNumber = roomNumber.trim();
        this.roomType = roomType;
        this.capacity = capacity;
        this.semesterFee = semesterFee;
        this.underMaintenance = underMaintenance;
        this.currentOccupancy = 0;
    }

    public String getRoomNumber()        { return roomNumber; }
    public RoomType getRoomType()        { return roomType; }
    public int getCapacity()             { return capacity; }
    public double getSemesterFee()       { return semesterFee; }
    public boolean isUnderMaintenance()  { return underMaintenance; }
    public int getCurrentOccupancy()     { return currentOccupancy; }

    public void setRoomType(RoomType roomType) {
        if (roomType == null) throw new IllegalArgumentException("Room type is required.");
        this.roomType = roomType;
    }
    public void setCapacity(int newCapacity) throws RoomException {
        if (newCapacity < 1)
            throw new RoomException("Capacity must be at least 1.");
        if (newCapacity < currentOccupancy)
            throw new RoomException("Capacity cannot be lower than the current number of occupants ("
                    + currentOccupancy + ").");
        this.capacity = newCapacity;
    }

    public void setSemesterFee(double fee) {
        if (Double.isNaN(fee) || Double.isInfinite(fee) || fee < 0)
            throw new IllegalArgumentException("Semester fee cannot be negative.");
        this.semesterFee = fee;
    }

    public void setUnderMaintenance(boolean underMaintenance) { this.underMaintenance = underMaintenance; }

    public boolean hasSpace() { return !underMaintenance && currentOccupancy < capacity; }

    public int getAvailableSlots() { return Math.max(0, capacity - currentOccupancy); }

    public void addOccupant() throws RoomException {
        if (underMaintenance)
            throw new RoomException("Room " + roomNumber + " is under maintenance.");
        if (currentOccupancy >= capacity)
            throw new RoomException("Room " + roomNumber + " is full.");
        currentOccupancy++;
    }
    public void removeOccupant() {
        if (currentOccupancy > 0) currentOccupancy--;
    }

    public void resetOccupancy() { currentOccupancy = 0; }

    public RoomStatus getStatus() {
        if (underMaintenance) return RoomStatus.UNDER_MAINTENANCE;
        if (currentOccupancy >= capacity) return RoomStatus.FULL;
        return RoomStatus.AVAILABLE;
    }

    @Override
    public String toFileString() {
        return String.join("|", roomNumber, roomType.name(), String.valueOf(capacity),
                String.format(Locale.US, "%.2f", semesterFee), String.valueOf(underMaintenance));
    }

    public static Room fromFileString(String line) {
        if (line == null || line.trim().isEmpty())
            throw new IllegalArgumentException("Empty room line.");
        String[] p = line.split("\\|", -1);
        if (p.length < 5)
            throw new IllegalArgumentException("Invalid room record (expected 5 fields).");
        try {
            String flag = p[4].trim();
            if (!flag.equalsIgnoreCase("true") && !flag.equalsIgnoreCase("false"))
                throw new IllegalArgumentException("Invalid maintenance flag '" + flag + "'.");
            return new Room(p[0].trim(), RoomType.parse(p[1]), Integer.parseInt(p[2].trim()),
                    Double.parseDouble(p[3].trim()), Boolean.parseBoolean(flag));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number in room record.", e);
        }
    }

    @Override
    public String toString() {
        return String.format("Room %-7s | %-6s | Occupied: %d/%d | Fee: P%.2f | %s",
                roomNumber, roomType, currentOccupancy, capacity, semesterFee, getStatus().getLabel());
    }
}
