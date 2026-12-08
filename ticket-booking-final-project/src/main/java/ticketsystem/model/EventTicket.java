package ticketsystem.model;

import ticketsystem.util.ValidationUtils;

public abstract class EventTicket implements Comparable<EventTicket> {
    private final String ticketCode;
    private final String eventName;
    private final double basePrice;
    private final TicketCategory category;

    protected EventTicket(String ticketCode, String eventName, double basePrice, TicketCategory category) {
        this.ticketCode = ValidationUtils.requireNonBlank(ticketCode, "ticketCode");
        this.eventName = ValidationUtils.requireNonBlank(eventName, "eventName");
        this.basePrice = ValidationUtils.requirePositive(basePrice, "basePrice");
        this.category = ValidationUtils.requireNonNull(category, "category");
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public String getEventName() {
        return eventName;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public abstract double calculateFinalPrice();

    public abstract String describeDetails();

    public TicketSnapshot toSnapshot() {
        return new TicketSnapshot(
                ticketCode,
                eventName,
                category,
                describeDetails(),
                calculateFinalPrice()
        );
    }

    @Override
    public int compareTo(EventTicket other) {
        int priceComparison = Double.compare(this.calculateFinalPrice(), other.calculateFinalPrice());
        if (priceComparison != 0) {
            return priceComparison;
        }
        return this.ticketCode.compareToIgnoreCase(other.ticketCode);
    }

    @Override
    public String toString() {
        return "%s | %s | %s (%s) | %.2f руб.".formatted(
                ticketCode,
                eventName,
                category.getDisplayName(),
                describeDetails(),
                calculateFinalPrice()
        );
    }
}
