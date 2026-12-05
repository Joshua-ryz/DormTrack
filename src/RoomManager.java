import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class RoomManager {
    private final List<Room> rooms = new ArrayList<>();

    public void addRoom(Room r) throws RoomException {
        if (r == null) throw new RoomException("Room cannot be null.");
        if (findRoom(r.getRoomNumber()) != null)
            throw new RoomException("Room " + r.getRoomNumber() + " already exists.");
        rooms.add(r);
    }

    public Room findRoom(String roomNumber) {
        if (roomNumber == null) return null;
        String key = roomNumber.trim();
        for (Room r : rooms)
            if (r.getRoomNumber().equalsIgnoreCase(key)) return r;
        return null;
    }

    public void updateRoom(String roomNumber, RoomType type, int capacity, double semesterFee)
            throws RoomException {
        Room r = findRoom(roomNumber);
        if (r == null) throw new RoomException("Room " + roomNumber + " was not found.");
        if (type == null) throw new RoomException("Room type is required.");
        if (Double.isNaN(semesterFee) || Double.isInfinite(semesterFee) || semesterFee < 0)
            throw new RoomException("Semester fee cannot be negative.");
        r.setCapacity(capacity);   
        r.setRoomType(type);
        r.setSemesterFee(semesterFee);
    }

    public void deleteRoom(String roomNumber) throws RoomException {
        Room r = findRoom(roomNumber);
        if (r == null) throw new RoomException("Room " + roomNumber + " was not found.");
        rooms.remove(r);
    }

    public List<Room> getAll() { return new ArrayList<>(rooms); }

    public List<Room> getAvailableRooms() {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms)
            if (r.getStatus() == RoomStatus.AVAILABLE) result.add(r);
        return result;
    }

    public void setMaintenance(String roomNumber, boolean underMaintenance) throws RoomException {
        Room r = findRoom(roomNumber);
        if (r == null) throw new RoomException("Room " + roomNumber + " was not found.");
        r.setUnderMaintenance(underMaintenance);
    }

    public List<Room> searchByStatus(RoomStatus status) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) if (r.getStatus() == status) result.add(r);
        return result;
    }

    public List<Room> searchByType(RoomType type) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) if (r.getRoomType() == type) result.add(r);
        return result;
    }

    public List<Room> getAllSorted(Comparator<Room> order) {
        List<Room> copy = new ArrayList<>(rooms);
        Collections.sort(copy, order);
        return copy;
    }

    public int getTotalCapacity() {
        int total = 0;
        for (Room r : rooms) total += r.getCapacity();
        return total;
    }
    public int getTotalOccupied() {
        int total = 0;
        for (Room r : rooms) total += r.getCurrentOccupancy();
        return total;
    }
}

