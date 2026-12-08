import java.time.LocalDate;
import java.util.Objects;

class Payment {
    private final double amount;
    private final LocalDate date;
    private final String purpose;

    Payment(double amount, LocalDate date, String purpose) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date must not be null");
        }
        if (purpose == null || purpose.isBlank()) {
            throw new IllegalArgumentException("Purpose must not be blank");
        }
        this.amount = amount;
        this.date = date;
        this.purpose = purpose.trim();
    }

    double getAmount() {
        return amount;
    }

    LocalDate getDate() {
        return date;
    }

    String getPurpose() {
        return purpose;
    }

    double calculateCommission() {
        return 0.0;
    }

    String getDescription() {
        return String.format("Payment [%s]: %.2f, date=%s", purpose, amount, date);
    }

    @Override
    public String toString() {
        return getDescription() + String.format(", commission=%.2f", calculateCommission());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Payment payment = (Payment) o;
        return Double.compare(payment.amount, amount) == 0
                && Objects.equals(date, payment.date)
                && Objects.equals(purpose, payment.purpose);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), amount, date, purpose);
    }
}

class CashPayment extends Payment {
    private final String cashierId;

    CashPayment(double amount, LocalDate date, String purpose, String cashierId) {
        super(amount, date, purpose);
        if (cashierId == null || cashierId.isBlank()) {
            throw new IllegalArgumentException("Cashier ID must not be blank");
        }
        this.cashierId = cashierId.trim();
    }

    @Override
    String getDescription() {
        return super.getDescription() + ", method=CASH, cashier=" + cashierId;
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        CashPayment that = (CashPayment) o;
        return Objects.equals(cashierId, that.cashierId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), cashierId);
    }
}

class CardPayment extends Payment {
    private static final double RATE = 0.015;
    private final String maskedCard;
    private final double fixedFee;

    CardPayment(double amount, LocalDate date, String purpose, String maskedCard, double fixedFee) {
        super(amount, date, purpose);
        if (maskedCard == null || maskedCard.isBlank()) {
            throw new IllegalArgumentException("Masked card must not be blank");
        }
        if (fixedFee < 0) {
            throw new IllegalArgumentException("Fixed fee must not be negative");
        }
        this.maskedCard = maskedCard.trim();
        this.fixedFee = fixedFee;
    }

    @Override
    double calculateCommission() {
        return getAmount() * RATE + fixedFee;
    }

    @Override
    String getDescription() {
        return super.getDescription() + String.format(", method=CARD (%s), fee=%.2f", maskedCard, fixedFee);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        CardPayment that = (CardPayment) o;
        return Double.compare(that.fixedFee, fixedFee) == 0
                && Objects.equals(maskedCard, that.maskedCard);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), maskedCard, fixedFee);
    }
}

class BankTransferPayment extends Payment {
    private static final double RATE = 0.005;
    private final String iban;
    private final double minFee;

    BankTransferPayment(double amount, LocalDate date, String purpose, String iban, double minFee) {
        super(amount, date, purpose);
        if (iban == null || iban.isBlank()) {
            throw new IllegalArgumentException("IBAN must not be blank");
        }
        if (minFee < 0) {
            throw new IllegalArgumentException("Min fee must not be negative");
        }
        this.iban = iban.trim();
        this.minFee = minFee;
    }

    @Override
    double calculateCommission() {
        return Math.max(minFee, getAmount() * RATE);
    }

    @Override
    String getDescription() {
        return super.getDescription() + String.format(", method=BANK_TRANSFER (%s), minFee=%.2f", iban, minFee);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        BankTransferPayment that = (BankTransferPayment) o;
        return Double.compare(that.minFee, minFee) == 0
                && Objects.equals(iban, that.iban);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), iban, minFee);
    }
}

public class PaymentHierarchyApp {
    public static void main(String[] args) {
        Payment cash = new CashPayment(100.0, LocalDate.of(2026, 12, 1), "Ticket", "C-01");
        Payment card = new CardPayment(250.0, LocalDate.of(2026, 12, 2), "Merch", "**** 4242", 1.0);
        Payment transfer = new BankTransferPayment(1000.0, LocalDate.of(2026, 12, 3), "Venue", "AZ21NABZ00000000137010001944", 3.0);

        Payment[] payments = {cash, card, transfer};
        for (Payment p : payments) {
            System.out.println(p.getDescription() + " -> commission=" + String.format("%.2f", p.calculateCommission()));
        }

        CardPayment sameCard = new CardPayment(250.0, LocalDate.of(2026, 12, 2), "Merch", "**** 4242", 1.0);
        System.out.println("equals check: " + card.equals(sameCard));
        System.out.println("hashCode equal: " + (card.hashCode() == sameCard.hashCode()));
    }
}