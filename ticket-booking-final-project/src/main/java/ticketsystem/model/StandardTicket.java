package ticketsystem.model;

import ticketsystem.util.ValidationUtils;

public class StandardTicket extends EventTicket {
    private static final double MAX_DISCOUNT_PERCENT = 90.0;

    private final String section;
    private final double customDiscountPercent;

    public StandardTicket(
            String ticketCode,
            String eventName,
            double basePrice,
            TicketCategory category,
            String section,
            double customDiscountPercent
    ) {
        super(ticketCode, eventName, basePrice, category);
        if (category == TicketCategory.VIP || category == TicketCategory.GROUP) {
            throw new IllegalArgumentException("Для StandardTicket допустимы только REGULAR или STUDENT.");
        }
        this.section = ValidationUtils.requireNonBlank(section, "section");
        ValidationUtils.requireNonNegative(customDiscountPercent, "customDiscountPercent");
        if (customDiscountPercent > MAX_DISCOUNT_PERCENT) {
            throw new IllegalArgumentException("Скидка не может превышать " + MAX_DISCOUNT_PERCENT + "%.");
        }
        this.customDiscountPercent = customDiscountPercent;
    }

    public String getSection() {
        return section;
    }

    public double getCustomDiscountPercent() {
        return customDiscountPercent;
    }

    @Override
    public double calculateFinalPrice() {
        double effectiveDiscount = Math.max(customDiscountPercent, getCategory().getDefaultDiscountPercent());
        return getBasePrice() * (1.0 - effectiveDiscount / 100.0);
    }

    @Override
    public String describeDetails() {
        return "Сектор: " + section;
    }
}
