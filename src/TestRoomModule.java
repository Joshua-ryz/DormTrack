
public class TestRoomModule {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + name);
        if (ok) passed++; else failed++;
    }

    public static void main(String[] args) throws Exception {
        RoomManager rm = new RoomManager();
        rm.addRoom(new Room("A-101", RoomType.DOUBLE, 2, 8000.0, false));
        rm.addRoom(new Room("A-102", RoomType.SINGLE, 1, 12000.0, false));
        check("Add rooms", rm.getAll().size() == 2);

        try { rm.addRoom(new Room("a-101", RoomType.SINGLE, 1, 1, false)); check("Duplicate room number rejected (R1)", false); }
        catch (RoomException e) { check("Duplicate room number rejected (R1)", true); }

        try { new Room("X-1", RoomType.SINGLE, 0, 100, false); check("Zero capacity rejected", false); }
        catch (IllegalArgumentException e) { check("Zero capacity rejected", true); }

        Room r = rm.findRoom("A-101");
        check("New room is Available", r.getStatus() == RoomStatus.AVAILABLE);
        r.addOccupant();
        r.addOccupant();
        check("Room Full at capacity", r.getStatus() == RoomStatus.FULL && r.getAvailableSlots() == 0);
        try { r.addOccupant(); check("Overcapacity rejected (R3)", false); }
        catch (RoomException e) { check("Overcapacity rejected (R3)", true); }

        try { rm.updateRoom("A-101", RoomType.DOUBLE, 1, 8000); check("Capacity below occupants rejected (R4)", false); }
        catch (RoomException e) { check("Capacity below occupants rejected (R4)", true); }
        rm.updateRoom("A-101", RoomType.TRIPLE, 3, 9000);
        check("Update room", r.getCapacity() == 3 && r.getRoomType() == RoomType.TRIPLE && r.getStatus() == RoomStatus.AVAILABLE);

        r.removeOccupant(); r.removeOccupant(); r.removeOccupant();
        check("Occupancy never below zero", r.getCurrentOccupancy() == 0);

        rm.setMaintenance("A-102", true);
        check("Maintenance status", rm.findRoom("A-102").getStatus() == RoomStatus.UNDER_MAINTENANCE);
        try { rm.findRoom("A-102").addOccupant(); check("Maintenance room rejects students (R3)", false); }
        catch (RoomException e) { check("Maintenance room rejects students (R3)", true); }
        check("Available list excludes maintenance room", rm.getAvailableRooms().size() == 1);

        Room copy = Room.fromFileString(r.toFileString());
        check("File string round-trip", copy.getRoomNumber().equals("A-101") && copy.getCapacity() == 3
                && copy.getRoomType() == RoomType.TRIPLE && copy.getSemesterFee() == 9000.0);
        try { Room.fromFileString("A-1|BAD|2|100|false"); check("Damaged line rejected", false); }
        catch (IllegalArgumentException e) { check("Damaged line rejected", true); }

        rm.deleteRoom("A-102");
        check("Delete room", rm.findRoom("A-102") == null);
        try { rm.deleteRoom("Z-999"); check("Delete missing room rejected", false); }
        catch (RoomException e) { check("Delete missing room rejected", true); }

        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
    }
}