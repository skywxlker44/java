package model;

public class StandardTicket extends EventTicket {
    private final String section;
    private final double discountPercent;

    public StandardTicket(
            String ticketCode,
            String eventName,
            double basePrice,
            TicketCategory category,
            String section,
            double discountPercent
    ) {
        super(ticketCode, eventName, basePrice, category);
        if (section == null || section.isBlank()) {
            throw new IllegalArgumentException("Section must not be blank");
        }
        if (discountPercent < 0 || discountPercent >= 100) {
            throw new IllegalArgumentException("Discount percent must be in [0, 100)");
        }
        this.section = section.trim();
        this.discountPercent = discountPercent;
    }

    public String getSection() {
        return section;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    @Override
    public double calculateFinalPrice() {
        double effectiveDiscount = Math.max(discountPercent, getCategory().getDefaultDiscountPercent());
        return getBasePrice() * (1.0 - effectiveDiscount / 100.0);
    }
}
