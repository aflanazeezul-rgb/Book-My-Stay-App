import java.util.*;

// Reservation class representing a confirmed booking
class Reservation {

    private String guestName;
    private String roomType;
    private String roomId;

    public Reservation(String guestName, String roomType, String roomId) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getRoomId() {
        return roomId;
    }

    public void displayReservation() {
        System.out.println("Guest: " + guestName + " | Room: " + roomType + " | Room ID: " + roomId);
    }
}

// Inventory class to manage room availability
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
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) - 1);
    }

    public void increment(String roomType) {
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) + 1);
    }

    public void displayInventory() {
        System.out.println("\nCurrent Inventory:");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue() + " rooms available");
        }
    }
}

// Booking history to maintain confirmed reservations
class BookingHistory {

    private Map<String, Reservation> reservations;

    public BookingHistory() {
        reservations = new HashMap<>();
    }

    public void addReservation(Reservation reservation) {
        reservations.put(reservation.getRoomId(), reservation);
        System.out.println("Reservation confirmed for " + reservation.getGuestName());
    }

    public Reservation getReservation(String roomId) {
        return reservations.get(roomId);
    }

    public boolean removeReservation(String roomId) {
        return reservations.remove(roomId) != null;
    }

    public Collection<Reservation> getAllReservations() {
        return reservations.values();
    }
}

// Cancellation service handling rollback
class CancellationService {

    private RoomInventory inventory;
    private BookingHistory history;
    private Stack<String> rollbackStack; // Tracks released room IDs

    public CancellationService(RoomInventory inventory, BookingHistory history) {
        this.inventory = inventory;
        this.history = history;
        this.rollbackStack = new Stack<>();
    }

    public void cancelBooking(String roomId) {
        Reservation reservation = history.getReservation(roomId);

        if (reservation == null) {
            System.out.println("Cancellation failed: No such reservation with Room ID " + roomId);
            return;
        }

        // Rollback operations
        history.removeReservation(roomId);
        inventory.increment(reservation.getRoomType());
        rollbackStack.push(roomId);

        System.out.println("Booking cancelled for " + reservation.getGuestName() +
                " | Room Type: " + reservation.getRoomType() +
                " | Room ID: " + reservation.getRoomId());
    }

    public void displayRollbackStack() {
        System.out.println("\nRollback Stack (recently cancelled Room IDs): " + rollbackStack);
    }
}

// Main application for Use Case 10
public class UseCase10BookingCancellation {

    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();
        BookingHistory history = new BookingHistory();

        // Sample confirmed reservations
        Reservation r1 = new Reservation("Alice", "Single Room", "S001");
        Reservation r2 = new Reservation("Bob", "Double Room", "D001");
        Reservation r3 = new Reservation("Charlie", "Suite Room", "SU001");

        // Add reservations to history and adjust inventory
        history.addReservation(r1);
        history.addReservation(r2);
        history.addReservation(r3);

        inventory.decrement("Single Room");
        inventory.decrement("Double Room");
        inventory.decrement("Suite Room");

        // Cancellation service
        CancellationService cancellationService = new CancellationService(inventory, history);

        // Cancel bookings
        cancellationService.cancelBooking("D001");
        cancellationService.cancelBooking("SU001");
        cancellationService.cancelBooking("XYZ123"); // Invalid

        inventory.displayInventory();
        cancellationService.displayRollbackStack();
    }
}