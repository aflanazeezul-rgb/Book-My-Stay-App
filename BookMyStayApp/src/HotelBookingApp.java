import java.util.*;

class InvalidBookingException extends Exception {
    InvalidBookingException(String message) {
        super(message);
    }
}

public class HotelBookingApp {

    static Map<String, Integer> inventory = new HashMap<>();

    static void validateBooking(String roomType) throws InvalidBookingException {

        if (!inventory.containsKey(roomType))
            throw new InvalidBookingException("Invalid Room Type: " + roomType);

        if (inventory.get(roomType) <= 0)
            throw new InvalidBookingException("No rooms available for " + roomType);
    }

    public static void main(String[] args) {

        inventory.put("Standard", 2);
        inventory.put("Deluxe", 1);
        inventory.put("Suite", 0);

        String[] requests = {"Standard", "Suite", "Premium"};

        for (String room : requests) {

            try {
                validateBooking(room);

                inventory.put(room, inventory.get(room) - 1);
                System.out.println("Booking confirmed for " + room);

            } catch (InvalidBookingException e) {
                System.out.println("Booking failed: " + e.getMessage());
            }
        }
    }
}