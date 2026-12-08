package ticketsystem.model;

import ticketsystem.util.ValidationUtils;

public class GroupTicket extends EventTicket {
    private static final int MIN_GROUP_SIZE = 2;
    private static final int MAX_GROUP_SIZE = 50;

    private final int groupSize;

    public GroupTicket(String ticketCode, String eventName, double basePricePerPerson, int groupSize) {
        super(ticketCode, eventName, basePricePerPerson, TicketCategory.GROUP);
        this.groupSize = ValidationUtils.requireInRange(groupSize, MIN_GROUP_SIZE, MAX_GROUP_SIZE, "groupSize");
    }

    public int getGroupSize() {
        return groupSize;
    }

    @Override
    public double calculateFinalPrice() {
        double discountMultiplier = 1.0 - getCategory().getDefaultDiscountPercent() / 100.0;
        return getBasePrice() * groupSize * discountMultiplier;
    }

    @Override
    public String describeDetails() {
        return "Группа: " + groupSize + " чел.";
    }
}
