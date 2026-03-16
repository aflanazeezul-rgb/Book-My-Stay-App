import java.util.HashMap;
import java.util.Map;

// Room domain model
abstract class Room {

    protected String type;
    protected double price;
    protected String amenities;

    public Room(String type, double price, String amenities) {
        this.type = type;
        this.price = price;
        this.amenities = amenities;
    }

    public String getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public String getAmenities() {
        return amenities;
    }

    public void displayDetails() {
        System.out.println("Room Type: " + type);
        System.out.println("Price: $" + price);
        System.out.println("Amenities: " + amenities);
    }
}

// Concrete room types
class SingleRoom extends Room {
    public SingleRoom() {
        super("Single Room", 80, "1 Bed, Free WiFi");
    }
}

class DoubleRoom extends Room {
    public DoubleRoom() {
        super("Double Room", 120, "2 Beds, Free WiFi, TV");
    }
}

class SuiteRoom extends Room {
    public SuiteRoom() {
        super("Suite Room", 250, "King Bed, Living Area, Free WiFi, TV");
    }
}

// Inventory (state holder)
class RoomInventory {

    private HashMap<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 10);
        inventory.put("Double Room", 5);
        inventory.put("Suite Room", 0); // unavailable example
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    public Map<String, Integer> getAllInventory() {
        return inventory;
    }
}

// Search service (read-only access)
class RoomSearchService {

    private RoomInventory inventory;
    private HashMap<String, Room> roomCatalog;

    public RoomSearchService(RoomInventory inventory) {
        this.inventory = inventory;

        roomCatalog = new HashMap<>();
        roomCatalog.put("Single Room", new SingleRoom());
        roomCatalog.put("Double Room", new DoubleRoom());
        roomCatalog.put("Suite Room", new SuiteRoom());
    }

    public void searchAvailableRooms() {

        System.out.println("Available Rooms:\n");

        for (String roomType : inventory.getAllInventory().keySet()) {

            int available = inventory.getAvailability(roomType);

            if (available > 0) { // filter unavailable rooms
                Room room = roomCatalog.get(roomType);

                room.displayDetails();
                System.out.println("Available: " + available);
                System.out.println("----------------------");
            }
        }
    }
}

// Main class
public class HotelBookingApp {

    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();

        RoomSearchService searchService = new RoomSearchService(inventory);

        searchService.searchAvailableRooms();
    }
}