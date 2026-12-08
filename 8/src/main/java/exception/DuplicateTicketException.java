package exception;

public class DuplicateTicketException extends TicketBookingException {
    public DuplicateTicketException(String ticketCode) {
        super("Ticket with code '" + ticketCode + "' already exists in the order");
    }
}
