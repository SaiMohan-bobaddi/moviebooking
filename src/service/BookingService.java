package service;

import model.Booking;
import model.Movie;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BookingService {

    // Thread-safe list to handle concurrent reads and writes safely
    private static final List<Booking> bookingList = new CopyOnWriteArrayList<>();

    // Adds a booking safely
    public static void addBooking(Booking booking) {
        if (booking != null) {
            bookingList.add(booking);
        }
    }

    // Returns an unmodifiable snapshot copy to protect the internal data
    public static List<Booking> getBookings() {
        return new ArrayList<>(bookingList);
    }

    // Safely removes a booking by ID
    public static void cancelBooking(int bookingId) {
        bookingList.removeIf(b -> b.getBookingId() == bookingId);
    }

    // Synchronized to prevent overbooking when multiple users book tickets simultaneously
    public static synchronized boolean bookTicket(Movie movie, Booking booking) {
        if (movie == null || booking == null) {
            return false;
        }

        int availableSeats = movie.getAvailableSeats();
        int requestedTickets = booking.getTickets();

        if (availableSeats >= requestedTickets) {
            movie.setAvailableSeats(availableSeats - requestedTickets);
            bookingList.add(booking);
            return true;
        }

        return false;
    }
}