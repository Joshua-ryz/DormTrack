import java.util.Comparator;
import java.util.List;
//menu
public class RoomMenu {
    private static final String LINE = "==================================================";
    private final DormitoryManager dorm;
    private final RoomManager roomManager;

    public RoomMenu(DormitoryManager dorm) {
        this.dorm = dorm;
        this.roomManager = dorm.getRoomManager();
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println(LINE);
            System.out.println("                ROOM MANAGEMENT");
            System.out.println(LINE);
            System.out.println("[1] Add room");
            System.out.println("[2] View all rooms");
            System.out.println("[3] View one room");
            System.out.println("[4] View available rooms");
            System.out.println("[5] Update room");
            System.out.println("[6] Delete room");
            System.out.println("[7] Set / clear maintenance");
            System.out.println("[8] Sort rooms");
            System.out.println("[9] Search rooms");
            System.out.println("[0] Back to main menu");
            System.out.println(LINE);
            try {
                switch (InputHelper.readInt("Select an option: ")) {
                    case 1 -> addRoom();
                    case 2 -> printRooms(roomManager.getAll());
                    case 3 -> viewOne();
                    case 4 -> printRooms(roomManager.getAvailableRooms());
                    case 5 -> updateRoom();
                    case 6 -> deleteRoom();
                    case 7 -> maintenance();
                    case 8 -> sortRooms();
                    case 9 -> searchRooms();
                    case 0 -> back = true;
                    default -> System.out.println("Invalid choice. Please enter a number from 0 to 9.");
                }
            } catch (DormTrackException | IllegalArgumentException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void addRoom() throws RoomException {
        String number = InputHelper.readText("Room number (e.g. A-101): ");
        if (number.contains("|")) throw new RoomException("Room number cannot contain the '|' character.");
        if (roomManager.findRoom(number) != null)
            throw new RoomException("Room " + number.trim() + " already exists.");
        RoomType type = readType();
        int capacity = InputHelper.readInt("Capacity: ");
        double fee = InputHelper.readDouble("Semester fee: ");
        Room room = new Room(number, type, capacity, fee, false);
        roomManager.addRoom(room);
        System.out.println("Room added: " + room);
    }

    private void viewOne() {
        Room r = roomManager.findRoom(InputHelper.readText("Room number: "));
        if (r == null) System.out.println("No room found.");
        else System.out.println(r);
    }

    private void updateRoom() throws RoomException {
        String number = InputHelper.readText("Room number to update: ");
        Room r = roomManager.findRoom(number);
        if (r == null) throw new RoomException("Room " + number.trim() + " was not found.");
        System.out.println("Current: " + r);
        System.out.println("(Capacity cannot go below the current " + r.getCurrentOccupancy() + " occupant(s).)");
        RoomType type = readType();
        int capacity = InputHelper.readInt("New capacity: ");
        double fee = InputHelper.readDouble("New semester fee: ");
        roomManager.updateRoom(r.getRoomNumber(), type, capacity, fee);
        System.out.println("Room updated: " + r);
    }

    private void deleteRoom() throws DormTrackException {
        String number = InputHelper.readText("Room number to delete: ");
        if (roomManager.findRoom(number) == null)
            throw new RoomException("Room " + number.trim() + " was not found.");
        if (!InputHelper.readYesNo("Delete room " + number.trim() + "? (y/n): ")) {
            System.out.println("Cancelled.");
            return;
        }
        dorm.deleteRoom(number.trim());   // blocked when assignment records exist (R5)
        System.out.println("Room deleted.");
    }

    private void maintenance() throws RoomException {
        String number = InputHelper.readText("Room number: ");
        Room r = roomManager.findRoom(number);
        if (r == null) throw new RoomException("Room " + number.trim() + " was not found.");
        boolean target = !r.isUnderMaintenance();
        if (!InputHelper.readYesNo((target ? "Mark room " + r.getRoomNumber() + " as UNDER MAINTENANCE? (y/n): "
                                           : "Clear maintenance for room " + r.getRoomNumber() + "? (y/n): "))) {
            System.out.println("Cancelled.");
            return;
        }
        roomManager.setMaintenance(r.getRoomNumber(), target);
        System.out.println(r);
    }

    private void sortRooms() {
        System.out.println("[1] By room number  [2] By capacity  [3] By available slots");
        switch (InputHelper.readInt("Select an option: ")) {
            case 1 -> printRooms(roomManager.getAllSorted(Comparator.comparing(Room::getRoomNumber, String.CASE_INSENSITIVE_ORDER)));
            case 2 -> printRooms(roomManager.getAllSorted(Comparator.comparingInt(Room::getCapacity)));
            case 3 -> printRooms(roomManager.getAllSorted(Comparator.comparingInt(Room::getAvailableSlots)));
            default -> System.out.println("Invalid choice.");
        }
    }

    private void searchRooms() {
        System.out.println("[1] By room number  [2] By status  [3] By type");
        switch (InputHelper.readInt("Select an option: ")) {
            case 1 -> viewOne();
            case 2 -> {
                System.out.println("[1] Available  [2] Full  [3] Under Maintenance");
                switch (InputHelper.readInt("Select status: ")) {
                    case 1 -> printRooms(roomManager.searchByStatus(RoomStatus.AVAILABLE));
                    case 2 -> printRooms(roomManager.searchByStatus(RoomStatus.FULL));
                    case 3 -> printRooms(roomManager.searchByStatus(RoomStatus.UNDER_MAINTENANCE));
                    default -> System.out.println("Invalid choice.");
                }
            }
            case 3 -> printRooms(roomManager.searchByType(readType()));
            default -> System.out.println("Invalid choice.");
        }
    }
    private RoomType readType() {
        while (true) {
            String text = InputHelper.readText("Room type (SINGLE / DOUBLE / TRIPLE / QUAD): ");
            try {
                return RoomType.parse(text);
            } catch (IllegalArgumentException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }
    private void printRooms(List<Room> rooms) {
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
            return;
        }
        for (Room r : rooms) System.out.println(" - " + r);
        System.out.println(rooms.size() + " room(s).");
    }
}