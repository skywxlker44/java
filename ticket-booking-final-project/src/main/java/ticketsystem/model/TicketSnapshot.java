package ticketsystem.model;

import ticketsystem.util.ValidationUtils;

public record TicketSnapshot(
        String ticketCode,
        String eventName,
        TicketCategory category,
        String details,
        double finalPrice
) {
    public TicketSnapshot {
        ticketCode = ValidationUtils.requireNonBlank(ticketCode, "ticketCode");
        eventName = ValidationUtils.requireNonBlank(eventName, "eventName");
        category = ValidationUtils.requireNonNull(category, "category");
        details = ValidationUtils.requireNonBlank(details, "details");
        finalPrice = ValidationUtils.requireNonNegative(finalPrice, "finalPrice");
    }
}
