import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

abstract class EventTicket implements Comparable<EventTicket> {
    private final String ticketCode;
    private final String eventName;
    private final double basePrice;

    EventTicket(String ticketCode, String eventName, double basePrice) {
        if (ticketCode == null || ticketCode.isBlank()) {
            throw new IllegalArgumentException("Ticket code must not be blank");
        }
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException("Event name must not be blank");
        }
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price must not be negative");
        }
        this.ticketCode = ticketCode.trim();
        this.eventName = eventName.trim();
        this.basePrice = basePrice;
    }

    String getTicketCode() {
        return ticketCode;
    }

    String getEventName() {
        return eventName;
    }

    double getBasePrice() {
        return basePrice;
    }

    abstract double finalPrice();

    abstract String getSummary();

    @Override
    public int compareTo(EventTicket other) {
        int priceCmp = Double.compare(this.finalPrice(), other.finalPrice());
        if (priceCmp != 0) {
            return priceCmp;
        }
        return this.ticketCode.compareTo(other.ticketCode);
    }

    @Override
    public String toString() {
        return getSummary();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EventTicket that = (EventTicket) o;
        return Double.compare(that.basePrice, basePrice) == 0
                && Objects.equals(ticketCode, that.ticketCode)
                && Objects.equals(eventName, that.eventName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), ticketCode, eventName, basePrice);
    }
}

class StandardTicket extends EventTicket {
    private final String sector;
    private final double discountPercent;

    StandardTicket(String ticketCode, String eventName, double basePrice,
                   String sector, double discountPercent) {
        super(ticketCode, eventName, basePrice);
        if (sector == null || sector.isBlank()) {
            throw new IllegalArgumentException("Sector must not be blank");
        }
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }
        this.sector = sector.trim();
        this.discountPercent = discountPercent;
    }

    @Override
    double finalPrice() {
        return getBasePrice() * (1.0 - discountPercent / 100.0);
    }

    @Override
    String getSummary() {
        return String.format("Standard[%s] event='%s', sector=%s, discount=%.1f%%, finalPrice=%.2f",
                getTicketCode(), getEventName(), sector, discountPercent, finalPrice());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        StandardTicket that = (StandardTicket) o;
        return Double.compare(that.discountPercent, discountPercent) == 0
                && Objects.equals(sector, that.sector);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), sector, discountPercent);
    }
}

class VipTicket extends EventTicket {
    private final String loungeAccess;
    private final double serviceSurcharge;

    VipTicket(String ticketCode, String eventName, double basePrice,
              String loungeAccess, double serviceSurcharge) {
        super(ticketCode, eventName, basePrice);
        if (loungeAccess == null || loungeAccess.isBlank()) {
            throw new IllegalArgumentException("Lounge access must not be blank");
        }
        if (serviceSurcharge < 0) {
            throw new IllegalArgumentException("Service surcharge must not be negative");
        }
        this.loungeAccess = loungeAccess.trim();
        this.serviceSurcharge = serviceSurcharge;
    }

    @Override
    double finalPrice() {
        return getBasePrice() + serviceSurcharge;
    }

    @Override
    String getSummary() {
        return String.format("VIP[%s] event='%s', lounge=%s, surcharge=%.2f, finalPrice=%.2f",
                getTicketCode(), getEventName(), loungeAccess, serviceSurcharge, finalPrice());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        VipTicket that = (VipTicket) o;
        return Double.compare(that.serviceSurcharge, serviceSurcharge) == 0
                && Objects.equals(loungeAccess, that.loungeAccess);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), loungeAccess, serviceSurcharge);
    }
}

class TicketOrder implements Iterable<EventTicket> {
    private final List<EventTicket> tickets = new ArrayList<>();

    void add(EventTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket must not be null");
        }
        tickets.add(ticket);
    }

    void sortByFinalPrice() {
        Collections.sort(tickets);
    }

    @Override
    public Iterator<EventTicket> iterator() {
        return Collections.unmodifiableList(tickets).iterator();
    }
}

public class TicketSystemPractice5 {
    public static void main(String[] args) {
        EventTicket featured = new VipTicket("VIP-01", "Winter Symphony", 90.0, "Gold Lounge", 30.0);
        System.out.println("Featured ticket (abstract ref): " + featured.getSummary());

        TicketOrder order = new TicketOrder();
        order.add(featured);
        order.add(new StandardTicket("STD-02", "Winter Symphony", 60.0, "B", 0.0));
        order.add(new StandardTicket("STD-01", "Winter Symphony", 60.0, "A", 15.0));
        order.add(new VipTicket("VIP-02", "Winter Symphony", 110.0, "Platinum Lounge", 40.0));

        System.out.println("\nBefore sorting:");
        double total = 0.0;
        for (EventTicket ticket : order) {
            System.out.println(ticket);
            total += ticket.finalPrice();
        }
        System.out.println("Total order price: " + String.format("%.2f", total));

        order.sortByFinalPrice();

        System.out.println("\nAfter sorting by finalPrice:");
        for (EventTicket ticket : order) {
            System.out.println(ticket);
        }
    }
}