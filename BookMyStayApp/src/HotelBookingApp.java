import java.util.*;

// Service class representing an add-on service
class Service {

    private String serviceName;
    private double cost;

    public Service(String serviceName, double cost) {
        this.serviceName = serviceName;
        this.cost = cost;
    }

    public String getServiceName() {
        return serviceName;
    }

    public double getCost() {
        return cost;
    }

    public void displayService() {
        System.out.println("Service: " + serviceName + " | Cost: $" + cost);
    }
}

// Reservation class with a unique room ID
class Reservation {

    private String guestName;
    private String roomType;
    private String roomId;

    public Reservation(String guestName, String roomType, String roomId) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
    }

    public String getReservationId() {
        return roomId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public void displayReservation() {
        System.out.println("Guest: " + guestName + " | Room: " + roomType + " | Room ID: " + roomId);
    }
}

// Add-On Service Manager
class AddOnServiceManager {

    private Map<String, List<Service>> reservationServices;

    public AddOnServiceManager() {
        reservationServices = new HashMap<>();
    }

    public void addServiceToReservation(String reservationId, Service service) {
        reservationServices.putIfAbsent(reservationId, new ArrayList<>());
        reservationServices.get(reservationId).add(service);
        System.out.println("Added service " + service.getServiceName() + " to reservation " + reservationId);
    }

    public double calculateTotalCost(String reservationId) {
        double total = 0;
        List<Service> services = reservationServices.getOrDefault(reservationId, new ArrayList<>());
        for (Service s : services) {
            total += s.getCost();
        }
        return total;
    }

    public void displayServices(String reservationId) {
        List<Service> services = reservationServices.getOrDefault(reservationId, new ArrayList<>());
        if (services.isEmpty()) {
            System.out.println("No add-on services for reservation " + reservationId);
            return;
        }
        System.out.println("Add-on services for reservation " + reservationId + ":");
        for (Service s : services) {
            s.displayService();
        }
    }
}

public class HotelBookingApp {

    public static void main(String[] args) {

        // Example reservations
        Reservation r1 = new Reservation("Alice", "Single Room", "S001");
        Reservation r2 = new Reservation("Bob", "Double Room", "D001");

        // Add-On Service Manager
        AddOnServiceManager serviceManager = new AddOnServiceManager();

        // Available services
        Service breakfast = new Service("Breakfast", 15);
        Service airportPickup = new Service("Airport Pickup", 30);
        Service spaAccess = new Service("Spa Access", 50);

        // Guests select services
        serviceManager.addServiceToReservation(r1.getReservationId(), breakfast);
        serviceManager.addServiceToReservation(r1.getReservationId(), spaAccess);

        serviceManager.addServiceToReservation(r2.getReservationId(), airportPickup);

        // Display reservations and associated services
        r1.displayReservation();
        serviceManager.displayServices(r1.getReservationId());
        System.out.println("Total Add-On Cost: $" + serviceManager.calculateTotalCost(r1.getReservationId()));
        System.out.println();

        r2.displayReservation();
        serviceManager.displayServices(r2.getReservationId());
        System.out.println("Total Add-On Cost: $" + serviceManager.calculateTotalCost(r2.getReservationId()));
    }
}