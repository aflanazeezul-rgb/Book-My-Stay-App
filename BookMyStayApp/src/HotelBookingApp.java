import java.util.*;

class Reservation {
    String reservationId;
    String guestName;
    String roomType;

    Reservation(String id, String guest, String room) {
        reservationId = id;
        guestName = guest;
        roomType = room;
    }
}

public class HotelBookingApp {

    public static void main(String[] args) {

        List<Reservation> bookingHistory = new ArrayList<>();

        bookingHistory.add(new Reservation("RES101","Alice","Standard"));
        bookingHistory.add(new Reservation("RES102","Bob","Deluxe"));
        bookingHistory.add(new Reservation("RES103","Charlie","Suite"));

        System.out.println("Booking History Report:");

        for(Reservation r : bookingHistory){
            System.out.println(r.reservationId + " | " + r.guestName + " | " + r.roomType);
        }

        System.out.println("Total Bookings: " + bookingHistory.size());
    }
}