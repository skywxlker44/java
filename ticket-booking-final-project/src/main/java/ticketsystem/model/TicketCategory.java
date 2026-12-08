package ticketsystem.model;

public enum TicketCategory {
    REGULAR("Обычный", 0.0),
    STUDENT("Студенческий", 20.0),
    VIP("VIP", 0.0),
    GROUP("Групповой", 15.0);

    private final String displayName;
    private final double defaultDiscountPercent;

    TicketCategory(String displayName, double defaultDiscountPercent) {
        this.displayName = displayName;
        this.defaultDiscountPercent = defaultDiscountPercent;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getDefaultDiscountPercent() {
        return defaultDiscountPercent;
    }
}
