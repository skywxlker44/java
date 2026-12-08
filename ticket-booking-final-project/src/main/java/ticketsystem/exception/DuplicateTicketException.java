package ticketsystem.exception;

public class DuplicateTicketException extends TicketBookingException {
    public DuplicateTicketException(String ticketCode) {
        super("Билет с кодом '" + ticketCode + "' уже существует в заказе.");
    }
}
