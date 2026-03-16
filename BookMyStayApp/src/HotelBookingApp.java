import java.io.*;
import java.util.*;

// Serializable Reservation class
class Reservation implements Serializable {

    private static final long serialVersionUID = 1L;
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

// Serializable RoomInventory class
class RoomInventory implements Serializable {

    private static final long serialVersionUID = 1L;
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

    public Map<String, Integer> getInventoryMap() {
        return inventory;
    }

    public void setInventoryMap(Map<String, Integer> map) {
        inventory = map;
    }
}

// BookingHistory class
class BookingHistory implements Serializable {

    private static final long serialVersionUID = 1L;
    private List<Reservation> reservations;

    public BookingHistory() {
        reservations = new ArrayList<>();
    }

    public void addReservation(Reservation r) {
        reservations.add(r);
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void displayAllReservations() {
        System.out.println("\nBooking History:");
        for (Reservation r : reservations) {
            r.displayReservation();
        }
    }
}

// Persistence service
class PersistenceService {

    private static final String FILE_NAME = "booking_data.ser";

    public static void saveData(RoomInventory inventory, BookingHistory history) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(inventory);
            oos.writeObject(history);
            System.out.println("System state saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving system state: " + e.getMessage());
        }
    }

    public static Object[] loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            RoomInventory inventory = (RoomInventory) ois.readObject();
            BookingHistory history = (BookingHistory) ois.readObject();
            System.out.println("System state loaded successfully.");
            return new Object[]{inventory, history};
        } catch (FileNotFoundException e) {
            System.out.println("No previous data found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading system state: " + e.getMessage());
        }
        return null;
    }
}

// Main application
public class HotelBookingApp {

    public static void main(String[] args) {

        RoomInventory inventory;
        BookingHistory history;

        // Attempt to load previous state
        Object[] loadedData = PersistenceService.loadData();
        if (loadedData != null) {
            inventory = (RoomInventory) loadedData[0];
            history = (BookingHistory) loadedData[1];
        } else {
            inventory = new RoomInventory();
            history = new BookingHistory();
        }

        // Simulate some bookings
        if (inventory.isAvailable("Single Room")) {
            Reservation r1 = new Reservation("Alice", "Single Room", "S001");
            history.addReservation(r1);
            inventory.decrement("Single Room");
        }

        if (inventory.isAvailable("Double Room")) {
            Reservation r2 = new Reservation("Bob", "Double Room", "D001");
            history.addReservation(r2);
            inventory.decrement("Double Room");
        }

        // Display current state
        inventory.displayInventory();
        history.displayAllReservations();

        // Persist current state before shutdown
        PersistenceService.saveData(inventory, history);
    }
}