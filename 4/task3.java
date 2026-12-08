import java.util.Objects;

class EventTicket {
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

    double finalPrice() {
        return basePrice;
    }

    String getSummary() {
        return String.format("Ticket[%s] event='%s', finalPrice=%.2f", ticketCode, eventName, finalPrice());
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
    public String toString() {
        return getSummary();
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
    public String toString() {
        return getSummary();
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

public class TicketSystemApp {
    public static void main(String[] args) {
        EventTicket singleRef = new VipTicket("VIP-100", "Autumn Concert", 80.0, "Gold Lounge", 25.0);
        System.out.println("Single parent ref: " + singleRef.getSummary());

        EventTicket[] tickets = {
                new StandardTicket("STD-1", "Autumn Concert", 50.0, "A", 10.0),
                new StandardTicket("STD-2", "Autumn Concert", 50.0, "B", 0.0),
                new VipTicket("VIP-1", "Autumn Concert", 80.0, "Gold Lounge", 25.0),
                new VipTicket("VIP-2", "Autumn Concert", 100.0, "Platinum Lounge", 40.0)
        };

        double totalRevenue = 0.0;
        for (EventTicket ticket : tickets) {
            System.out.println(ticket.toString());
            totalRevenue += ticket.finalPrice();
        }

        System.out.println("Total revenue: " + String.format("%.2f", totalRevenue));

        StandardTicket stdClone = new StandardTicket("STD-1", "Autumn Concert", 50.0, "A", 10.0);
        System.out.println("STD-1 equals clone: " + tickets[0].equals(stdClone));
        System.out.println("STD-1 hashCode match: " + (tickets[0].hashCode() == stdClone.hashCode()));
    }
}