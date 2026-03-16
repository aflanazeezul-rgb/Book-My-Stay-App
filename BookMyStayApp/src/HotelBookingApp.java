import java.util.*;

// Reservation class representing a guest's booking request
class Reservation {

    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }
}

// Centralized inventory managing room availability
class RoomInventory {

    private Map<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 10);
        inventory.put("Double Room", 5);
        inventory.put("Suite Room", 2);
    }

    public boolean isAvailable(String roomType) {
        return inventory.getOrDefault(roomType, 0) > 0;
    }

    public void decrement(String roomType) {
        if (isAvailable(roomType)) {
            inventory.put(roomType, inventory.get(roomType) - 1);
        }
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    public void displayInventory() {
        System.out.println("\nCurrent Inventory:");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue() + " rooms available");
        }
    }
}

// Booking service to process requests and allocate rooms
class BookingService {

    private Queue<Reservation> requestQueue;
    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms; // roomType -> allocated room IDs
    private int roomIdCounter;

    public BookingService(Queue<Reservation> requestQueue, RoomInventory inventory) {
        this.requestQueue = requestQueue;
        this.inventory = inventory;
        this.allocatedRooms = new HashMap<>();
        this.roomIdCounter = 1;
    }

    public void processBookings() {

        while (!requestQueue.isEmpty()) {
            Reservation reservation = requestQueue.poll();
            String roomType = reservation.getRoomType();

            if (inventory.isAvailable(roomType)) {
                String roomId = generateUniqueRoomId(roomType);

                inventory.decrement(roomType);
                recordAllocation(roomType, roomId);

                System.out.println("Reservation confirmed for " + reservation.getGuestName() +
                        " | Room Type: " + roomType +
                        " | Room ID: " + roomId);
            } else {
                System.out.println("Reservation for " + reservation.getGuestName() +
                        " cannot be confirmed. " + roomType + " unavailable.");
            }
        }
    }

    private String generateUniqueRoomId(String roomType) {
        return roomType.substring(0, 1).toUpperCase() + String.format("%03d", roomIdCounter++);
    }

    private void recordAllocation(String roomType, String roomId) {
        allocatedRooms.putIfAbsent(roomType, new HashSet<>());
        allocatedRooms.get(roomType).add(roomId);
    }

    public void displayAllocatedRooms() {
        System.out.println("\nAllocated Rooms:");
        for (Map.Entry<String, Set<String>> entry : allocatedRooms.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Main application for Use Case 6
public class HotelBookingApp {

    public static void main(String[] args) {

        Queue<Reservation> bookingQueue = new LinkedList<>();

        bookingQueue.offer(new Reservation("Alice", "Single Room"));
        bookingQueue.offer(new Reservation("Bob", "Double Room"));
        bookingQueue.offer(new Reservation("Charlie", "Suite Room"));
        bookingQueue.offer(new Reservation("David", "Suite Room"));
        bookingQueue.offer(new Reservation("Eve", "Suite Room")); // exceeds availability

        RoomInventory inventory = new RoomInventory();

        BookingService bookingService = new BookingService(bookingQueue, inventory);

        bookingService.processBookings();

        inventory.displayInventory();

        bookingService.displayAllocatedRooms();
    }
}