package ticketsystem.model;

import ticketsystem.exception.DuplicateTicketException;
import ticketsystem.exception.TicketBookingException;
import ticketsystem.exception.TicketNotFoundException;
import ticketsystem.util.ValidationUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public class TicketOrder implements Iterable<EventTicket> {
    private final int maxCapacity;
    private final List<EventTicket> tickets = new ArrayList<>();

    public TicketOrder(int maxCapacity) {
        this.maxCapacity = ValidationUtils.requireInRange(maxCapacity, 1, 1000, "maxCapacity");
    }

    public void add(EventTicket ticket) throws TicketBookingException {
        ValidationUtils.requireNonNull(ticket, "ticket");
        if (tickets.size() >= maxCapacity) {
            throw new TicketBookingException("Достигнут лимит мест в заказе (" + maxCapacity + ").");
        }
        if (findByCode(ticket.getTicketCode()).isPresent()) {
            throw new DuplicateTicketException(ticket.getTicketCode());
        }
        tickets.add(ticket);
    }

    public void removeByCode(String ticketCode) throws TicketNotFoundException {
        String normalizedCode = ValidationUtils.requireNonBlank(ticketCode, "ticketCode");
        boolean removed = tickets.removeIf(t -> t.getTicketCode().equalsIgnoreCase(normalizedCode));
        if (!removed) {
            throw new TicketNotFoundException(normalizedCode);
        }
    }

    public Optional<EventTicket> findByCode(String ticketCode) {
        if (ticketCode == null || ticketCode.isBlank()) {
            return Optional.empty();
        }
        String trimmed = ticketCode.trim();
        for (EventTicket ticket : tickets) {
            if (ticket.getTicketCode().equalsIgnoreCase(trimmed)) {
                return Optional.of(ticket);
            }
        }
        return Optional.empty();
    }

    public List<EventTicket> getAllTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public List<EventTicket> getSortedTickets() {
        List<EventTicket> copy = new ArrayList<>(tickets);
        Collections.sort(copy);
        return copy;
    }

    public int size() {
        return tickets.size();
    }

    public boolean isEmpty() {
        return tickets.isEmpty();
    }

    @Override
    public Iterator<EventTicket> iterator() {
        return Collections.unmodifiableList(tickets).iterator();
    }
}
