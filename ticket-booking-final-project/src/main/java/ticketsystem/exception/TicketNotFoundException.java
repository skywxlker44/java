package ticketsystem.exception;

public class TicketNotFoundException extends TicketBookingException {
    public TicketNotFoundException(String ticketCode) {
        super("Билет с кодом '" + ticketCode + "' не найден.");
    }
}
