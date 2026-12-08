package model;

public class VipTicket extends EventTicket {
    private final String loungeName;
    private final double loungeSurcharge;

    public VipTicket(
            String ticketCode,
            String eventName,
            double basePrice,
            String loungeName,
            double loungeSurcharge
    ) {
        super(ticketCode, eventName, basePrice, TicketCategory.VIP);
        if (loungeName == null || loungeName.isBlank()) {
            throw new IllegalArgumentException("Lounge name must not be blank");
        }
        if (loungeSurcharge < 0) {
            throw new IllegalArgumentException("Lounge surcharge must not be negative");
        }
        this.loungeName = loungeName.trim();
        this.loungeSurcharge = loungeSurcharge;
    }

    public String getLoungeName() {
        return loungeName;
    }

    public double getLoungeSurcharge() {
        return loungeSurcharge;
    }

    @Override
    public double calculateFinalPrice() {
        return getBasePrice() + loungeSurcharge;
    }
}
