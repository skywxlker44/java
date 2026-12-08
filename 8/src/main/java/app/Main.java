package app;

import exception.TicketBookingException;
import model.EventTicket;
import model.TicketCategory;
import model.TicketSnapshot;
import service.TicketBookingService;
import service.TicketStorageService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final Path STORAGE_FILE = Path.of("data", "tickets.json");

    public static void main(String[] args) {
        TicketBookingService bookingService = new TicketBookingService();
        TicketStorageService storageService = new TicketStorageService(STORAGE_FILE);

        try {
            List<TicketSnapshot> snapshots = storageService.loadSnapshots();
            int nextIndex = snapshots.size() + 1;

            EventTicket nextTicket = switch (nextIndex % 3) {
                case 1 -> bookingService.issueTicket(
                        "T-" + (100 + nextIndex),
                        "Opera Night",
                        100.0,
                        TicketCategory.VIP,
                        "Velvet Lounge",
                        45.0
                );
                case 2 -> bookingService.issueTicket(
                        "T-" + (100 + nextIndex),
                        "Chamber Concert",
                        50.0,
                        TicketCategory.STUDENT,
                        "Balcony",
                        0.0
                );
                default -> bookingService.issueTicket(
                        "T-" + (100 + nextIndex),
                        "Chamber Concert",
                        60.0,
                        TicketCategory.REGULAR,
                        "Parterre",
                        0.0
                );
            };

            snapshots.add(nextTicket.toSnapshot());
            storageService.saveSnapshots(snapshots);

            System.out.println("Saved total snapshots: " + snapshots.size());
            System.out.println("File location: " + STORAGE_FILE.toAbsolutePath());
            for (TicketSnapshot snap : snapshots) {
                System.out.println("  " + snap);
            }
        } catch (IOException e) {
            System.err.println("JSON persistence error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Validation error: " + e.getMessage());
        }
    }
}
