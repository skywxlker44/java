package service;

import exception.TicketBookingException;
import model.EventTicket;
import model.StandardTicket;
import model.TicketCategory;
import model.TicketOrder;
import model.TicketSnapshot;
import model.VipTicket;

import java.util.ArrayList;
import java.util.List;

public class TicketBookingService {

    public EventTicket issueTicket(
            String code,
            String eventName,
            double basePrice,
            TicketCategory category,
            String zoneOrLounge,
            double extraValue
    ) {
        if (category == TicketCategory.VIP) {
            return new VipTicket(code, eventName, basePrice, zoneOrLounge, extraValue);
        }
        return new StandardTicket(code, eventName, basePrice, category, zoneOrLounge, extraValue);
    }

    public void bookTicketIntoOrder(TicketOrder order, EventTicket ticket) throws TicketBookingException {
        order.add(ticket);
    }

    public List<TicketSnapshot> buildSortedSnapshots(TicketOrder order) {
        List<TicketSnapshot> snapshots = new ArrayList<>();
        for (EventTicket ticket : order.sortedTickets()) {
            snapshots.add(ticket.toSnapshot());
        }
        return snapshots;
    }
}
