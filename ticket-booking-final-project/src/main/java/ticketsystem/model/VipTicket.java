package ticketsystem.model;

import ticketsystem.util.ValidationUtils;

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
        this.loungeName = ValidationUtils.requireNonBlank(loungeName, "loungeName");
        this.loungeSurcharge = ValidationUtils.requireNonNegative(loungeSurcharge, "loungeSurcharge");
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

    @Override
    public String describeDetails() {
        return "Ложа: " + loungeName + " (+" + String.format("%.2f", loungeSurcharge) + " руб.)";
    }
}
