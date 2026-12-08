package model;

public enum TicketCategory {
    REGULAR(0.0),
    STUDENT(20.0),
    VIP(0.0);

    private final double defaultDiscountPercent;

    TicketCategory(double defaultDiscountPercent) {
        this.defaultDiscountPercent = defaultDiscountPercent;
    }

    public double getDefaultDiscountPercent() {
        return defaultDiscountPercent;
    }
}
