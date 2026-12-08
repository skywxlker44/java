package model;

public record TicketSnapshot(
        String ticketCode,
        String eventName,
        TicketCategory category,
        double finalPrice
) {
    public TicketSnapshot {
        if (ticketCode == null || ticketCode.isBlank()) {
            throw new IllegalArgumentException("Ticket code must not be blank");
        }
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException("Event name must not be blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null");
        }
        if (finalPrice < 0) {
            throw new IllegalArgumentException("Final price must not be negative");
        }
    }
}
