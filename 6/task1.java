import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

enum TicketCategory {
    REGULAR(0.0),
    STUDENT(15.0),
    VIP(0.0);

    private final double defaultDiscountPercent;

    TicketCategory(double defaultDiscountPercent) {
        if (defaultDiscountPercent < 0.0 || defaultDiscountPercent > 100.0) {
            throw new IllegalArgumentException("Default discount must be between 0 and 100");
        }
        this.defaultDiscountPercent = defaultDiscountPercent;
    }

    double getDefaultDiscountPercent() {
        return defaultDiscountPercent;
    }
}

record TicketSnapshot(String ticketCode, String eventName, TicketCategory category, double finalPrice)
        implements Comparable<TicketSnapshot> {

    TicketSnapshot {
        if (ticketCode == null || ticketCode.isBlank()) {
            throw new IllegalArgumentException("Ticket code must not be blank");
        }
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException("Event name must not be blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null");
        }
        if (finalPrice < 0.0) {
            throw new IllegalArgumentException("Final price must not be negative");
        }
        ticketCode = ticketCode.trim();
        eventName = eventName.trim();
    }

    @Override
    public int compareTo(TicketSnapshot other) {
        int byPrice = Double.compare(this.finalPrice, other.finalPrice);
        if (byPrice != 0) {
            return byPrice;
        }
        return this.ticketCode.compareTo(other.ticketCode);
    }
}

abstract class EventTicket implements Comparable<EventTicket> {
    private final String ticketCode;
    private final String eventName;
    private final double basePrice;
    private final TicketCategory category;

    EventTicket(String ticketCode, String eventName, double basePrice, TicketCategory category) {
        if (ticketCode == null || ticketCode.isBlank()) {
            throw new IllegalArgumentException("Ticket code must not be blank");
        }
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException("Event name must not be blank");
        }
        if (basePrice < 0.0) {
            throw new IllegalArgumentException("Base price must not be negative");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null");
        }
        this.ticketCode = ticketCode.trim();
        this.eventName = eventName.trim();
        this.basePrice = basePrice;
        this.category = category;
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

    TicketCategory getCategory() {
        return category;
    }

    abstract double finalPrice();

    abstract String getSummary();

    TicketSnapshot toSnapshot() {
        return new TicketSnapshot(ticketCode, eventName, category, finalPrice());
    }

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
                && Objects.equals(eventName, that.eventName)
                && category == that.category;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), ticketCode, eventName, basePrice, category);
    }
}

class StandardTicket extends EventTicket {
    private final String sector;
    private final double discountPercent;

    StandardTicket(String ticketCode, String eventName, double basePrice,
                   TicketCategory category, String sector, double discountPercent) {
        super(ticketCode, eventName, basePrice, category);
        if (category == TicketCategory.VIP) {
            throw new IllegalArgumentException("StandardTicket cannot use VIP category");
        }
        if (sector == null || sector.isBlank()) {
            throw new IllegalArgumentException("Sector must not be blank");
        }
        if (discountPercent < 0.0 || discountPercent > 100.0) {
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
        return String.format("Standard[%s] category=%s, event='%s', sector=%s, discount=%.1f%%, finalPrice=%.2f",
                getTicketCode(), getCategory(), getEventName(), sector, discountPercent, finalPrice());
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
        super(ticketCode, eventName, basePrice, TicketCategory.VIP);
        if (loungeAccess == null || loungeAccess.isBlank()) {
            throw new IllegalArgumentException("Lounge access must not be blank");
        }
        if (serviceSurcharge < 0.0) {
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
        return String.format("VIP[%s] category=%s, event='%s', lounge=%s, surcharge=%.2f, finalPrice=%.2f",
                getTicketCode(), getCategory(), getEventName(), loungeAccess, serviceSurcharge, finalPrice());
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

class TicketBookingService {
    EventTicket issueTicket(String code, String eventName, double basePrice,
                            TicketCategory category, String zoneOrLounge, double extraOrDiscount) {
        return switch (category) {
            case REGULAR -> new StandardTicket(code, eventName, basePrice, category, zoneOrLounge, extraOrDiscount);
            case STUDENT -> {
                double effectiveDiscount = extraOrDiscount > 0.0 ? extraOrDiscount : category.getDefaultDiscountPercent();
                yield new StandardTicket(code, eventName, basePrice, category, zoneOrLounge, effectiveDiscount);
            }
            case VIP -> new VipTicket(code, eventName, basePrice, zoneOrLounge, extraOrDiscount);
        };
    }

    String describeCheckoutRule(TicketCategory category) {
        return switch (category) {
            case REGULAR -> "Standard entry without lounge access";
            case STUDENT -> String.format("Student tariff (default discount %.1f%%)", category.getDefaultDiscountPercent());
            case VIP -> "Priority entry with lounge access and service surcharge";
        };
    }

    List<TicketSnapshot> buildSortedSnapshots(TicketOrder order) {
        List<TicketSnapshot> snapshots = new ArrayList<>();
        for (EventTicket ticket : order) {
            snapshots.add(ticket.toSnapshot());
        }
        Collections.sort(snapshots);
        return snapshots;
    }
}

public class TicketSystemPractice6 {
    public static void main(String[] args) {
        TicketBookingService service = new TicketBookingService();
        TicketOrder order = new TicketOrder();

        order.add(service.issueTicket("VIP-01", "Winter Symphony", 90.0, TicketCategory.VIP, "Gold Lounge", 30.0));
        order.add(service.issueTicket("REG-02", "Winter Symphony", 60.0, TicketCategory.REGULAR, "B", 0.0));
        order.add(service.issueTicket("STU-01", "Winter Symphony", 60.0, TicketCategory.STUDENT, "A", 0.0));
        order.add(service.issueTicket("VIP-02", "Winter Symphony", 110.0, TicketCategory.VIP, "Platinum Lounge", 40.0));

        System.out.println("Checkout rules by category:");
        for (TicketCategory category : TicketCategory.values()) {
            System.out.println(" - " + category + ": " + service.describeCheckoutRule(category));
        }

        System.out.println("\nOrder tickets:");
        for (EventTicket ticket : order) {
            System.out.println(" - " + ticket);
        }

        List<TicketSnapshot> sortedSnapshots = service.buildSortedSnapshots(order);
        System.out.println("\nSorted snapshots by final price:");
        for (TicketSnapshot snapshot : sortedSnapshots) {
            System.out.println(" - " + snapshot);
        }
    }
}