package model;

import exception.DuplicateTicketException;
import exception.TicketBookingException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class TicketOrder implements Iterable<EventTicket> {
    private final int maxCapacity;
    private final List<EventTicket> tickets = new ArrayList<>();

    public TicketOrder(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Max capacity must be positive");
        }
        this.maxCapacity = maxCapacity;
    }

    public void add(EventTicket ticket) throws TicketBookingException {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket must not be null");
        }
        if (tickets.size() >= maxCapacity) {
            throw new TicketBookingException("Order capacity (" + maxCapacity + ") reached");
        }
        for (EventTicket existing : tickets) {
            if (existing.getTicketCode().equalsIgnoreCase(ticket.getTicketCode())) {
                throw new DuplicateTicketException(ticket.getTicketCode());
            }
        }
        tickets.add(ticket);
    }

    public int size() {
        return tickets.size();
    }

    public List<EventTicket> sortedTickets() {
        List<EventTicket> copy = new ArrayList<>(tickets);
        Collections.sort(copy);
        return copy;
    }

    @Override
    public Iterator<EventTicket> iterator() {
        return tickets.iterator();
    }
}
