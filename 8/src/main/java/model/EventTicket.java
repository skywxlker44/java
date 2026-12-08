package model;

public abstract class EventTicket implements Comparable<EventTicket> {
    private final String ticketCode;
    private final String eventName;
    private final double basePrice;
    private final TicketCategory category;

    protected EventTicket(String ticketCode, String eventName, double basePrice, TicketCategory category) {
        if (ticketCode == null || ticketCode.isBlank()) {
            throw new IllegalArgumentException("Ticket code must not be blank");
        }
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException("Event name must not be blank");
        }
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Base price must be positive");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null");
        }
        this.ticketCode = ticketCode.trim();
        this.eventName = eventName.trim();
        this.basePrice = basePrice;
        this.category = category;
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

    public TicketSnapshot toSnapshot() {
        return new TicketSnapshot(ticketCode, eventName, category, calculateFinalPrice());
    }

    @Override
    public int compareTo(EventTicket other) {
        int priceCmp = Double.compare(this.calculateFinalPrice(), other.calculateFinalPrice());
        if (priceCmp != 0) {
            return priceCmp;
        }
        return this.ticketCode.compareTo(other.ticketCode);
    }

    @Override
    public String toString() {
        return "%s [%s, %s] - %.2f".formatted(ticketCode, eventName, category, calculateFinalPrice());
    }
}
