package ticketsystem.service;

import ticketsystem.exception.TicketBookingException;
import ticketsystem.exception.TicketNotFoundException;
import ticketsystem.model.EventTicket;
import ticketsystem.model.GroupTicket;
import ticketsystem.model.StandardTicket;
import ticketsystem.model.TicketCategory;
import ticketsystem.model.TicketOrder;
import ticketsystem.model.TicketSnapshot;
import ticketsystem.model.VipTicket;
import ticketsystem.util.ValidationUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class TicketBookingService {

    public EventTicket createStandardTicket(
            String code,
            String eventName,
            double basePrice,
            TicketCategory category,
            String section,
            double discountPercent
    ) {
        return new StandardTicket(code, eventName, basePrice, category, section, discountPercent);
    }

    public EventTicket createVipTicket(
            String code,
            String eventName,
            double basePrice,
            String loungeName,
            double loungeSurcharge
    ) {
        return new VipTicket(code, eventName, basePrice, loungeName, loungeSurcharge);
    }

    public EventTicket createGroupTicket(
            String code,
            String eventName,
            double basePricePerPerson,
            int groupSize
    ) {
        return new GroupTicket(code, eventName, basePricePerPerson, groupSize);
    }

    public void bookTicket(TicketOrder order, EventTicket ticket) throws TicketBookingException {
        ValidationUtils.requireNonNull(order, "order");
        order.add(ticket);
    }

    public void cancelTicket(TicketOrder order, String ticketCode) throws TicketNotFoundException {
        ValidationUtils.requireNonNull(order, "order");
        order.removeByCode(ticketCode);
    }

    public EventTicket findTicketOrThrow(TicketOrder order, String ticketCode) throws TicketNotFoundException {
        ValidationUtils.requireNonNull(order, "order");
        return order.findByCode(ticketCode)
                .orElseThrow(() -> new TicketNotFoundException(ticketCode));
    }

    public List<EventTicket> filterTickets(TicketOrder order, Predicate<EventTicket> condition) {
        ValidationUtils.requireNonNull(order, "order");
        ValidationUtils.requireNonNull(condition, "condition");
        List<EventTicket> result = new ArrayList<>();
        for (EventTicket ticket : order) {
            if (condition.test(ticket)) {
                result.add(ticket);
            }
        }
        return result;
    }

    public double calculateTotalRevenue(TicketOrder order) {
        ValidationUtils.requireNonNull(order, "order");
        double sum = 0.0;
        for (EventTicket ticket : order) {
            sum += ticket.calculateFinalPrice();
        }
        return sum;
    }

    public List<TicketSnapshot> createSortedSnapshots(TicketOrder order) {
        ValidationUtils.requireNonNull(order, "order");
        List<TicketSnapshot> snapshots = new ArrayList<>();
        for (EventTicket ticket : order.getSortedTickets()) {
            snapshots.add(ticket.toSnapshot());
        }
        return snapshots;
    }
}
