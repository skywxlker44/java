package app;

import exception.DuplicateTicketException;
import exception.TicketBookingException;
import model.EventTicket;
import model.TicketCategory;
import model.TicketOrder;
import model.TicketSnapshot;
import service.TicketBookingService;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        TicketBookingService service = new TicketBookingService();
        TicketOrder order = new TicketOrder(5);

        try {
            EventTicket t1 = service.issueTicket("T-103", "Opera Night", 100.0, TicketCategory.VIP, "Velvet Lounge", 45.0);
            EventTicket t2 = service.issueTicket("T-101", "Chamber Concert", 50.0, TicketCategory.STUDENT, "Balcony", 0.0);
            EventTicket t3 = service.issueTicket("T-102", "Chamber Concert", 60.0, TicketCategory.REGULAR, "Parterre", 0.0);

            service.bookTicketIntoOrder(order, t1);
            service.bookTicketIntoOrder(order, t2);
            service.bookTicketIntoOrder(order, t3);

            System.out.println("Tickets in order:");
            for (EventTicket ticket : order) {
                System.out.println("  " + ticket);
            }

            System.out.println("\nSorted snapshots:");
            List<TicketSnapshot> snapshots = service.buildSortedSnapshots(order);
            for (TicketSnapshot snap : snapshots) {
                System.out.println("  " + snap);
            }

            // Проверка обработки дубликата
            EventTicket duplicate = service.issueTicket("T-101", "Chamber Concert", 50.0, TicketCategory.STUDENT, "Balcony", 0.0);
            service.bookTicketIntoOrder(order, duplicate);

        } catch (DuplicateTicketException e) {
            System.out.println("\nCaught duplicate error: " + e.getMessage());
        } catch (TicketBookingException e) {
            System.out.println("\nBooking error: " + e.getMessage());
        }
    }
}
