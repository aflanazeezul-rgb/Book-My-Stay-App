import java.util.*;
import java.util.concurrent.*;

// Reservation class
class Reservation {
    private String guestName;
    private String roomType;
    private String roomId;

    public Reservation(String guestName, String roomType, String roomId) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }

    public void displayReservation() {
        System.out.println("Guest: " + guestName + " | Room: " + roomType + " | Room ID: " + roomId);
    }
}

// Thread-safe inventory
class RoomInventory {

    private Map<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 10);
        inventory.put("Double Room", 5);
        inventory.put("Suite Room", 2);
    }

    // synchronized methods for thread safety
    public synchronized boolean isAvailable(String roomType) {
        return inventory.getOrDefault(roomType, 0) > 0;
    }

    public synchronized void decrement(String roomType) {
        inventory.put(roomType, inventory.get(roomType) - 1);
    }

    public synchronized void increment(String roomType) {
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) + 1);
    }

    public synchronized void displayInventory() {
        System.out.println("\nCurrent Inventory:");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue() + " rooms available");
        }
    }
}

// Booking service with thread-safe allocation
class BookingService {

    private RoomInventory inventory;
    private int roomIdCounter = 1;
    private List<Reservation> confirmedBookings = Collections.synchronizedList(new ArrayList<>());

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public Reservation bookRoom(String guestName, String roomType) {
        synchronized (inventory) { // critical section
            if (!inventory.isAvailable(roomType)) {
                System.out.println("Booking failed for " + guestName + ": No availability for " + roomType);
                return null;
            }
            inventory.decrement(roomType);
            String roomId = roomType.substring(0,1).toUpperCase() + String.format("%03d", roomIdCounter++);
            Reservation reservation = new Reservation(guestName, roomType, roomId);
            confirmedBookings.add(reservation);
            System.out.println("Booking confirmed for " + guestName + " | Room: " + roomType + " | Room ID: " + roomId);
            return reservation;
        }
    }

    public List<Reservation> getConfirmedBookings() {
        return new ArrayList<>(confirmedBookings);
    }
}

// Runnable task for concurrent booking
class BookingTask implements Runnable {

    private BookingService bookingService;
    private String guestName;
    private String roomType;

    public BookingTask(BookingService bookingService, String guestName, String roomType) {
        this.bookingService = bookingService;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    @Override
    public void run() {
        bookingService.bookRoom(guestName, roomType);
    }
}

// Main application for Use Case 11
public class HotelBookingApp {

    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();
        BookingService bookingService = new BookingService(inventory);

        // Simulate multiple guests booking concurrently
        String[] guests = {"Alice", "Bob", "Charlie", "David", "Eve", "Frank", "Grace"};
        String[] roomTypes = {"Single Room", "Double Room", "Suite Room", "Single Room", "Double Room", "Suite Room", "Single Room"};

        ExecutorService executor = Executors.newFixedThreadPool(5);

        for (int i = 0; i < guests.length; i++) {
            executor.execute(new BookingTask(bookingService, guests[i], roomTypes[i]));
        }

        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            System.out.println("Booking simulation interrupted.");
        }

        inventory.displayInventory();

        System.out.println("\nConfirmed Bookings:");
        for (Reservation r : bookingService.getConfirmedBookings()) {
            r.displayReservation();
        }
    }
}