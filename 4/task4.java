import java.time.LocalDate;

public class PaymentBatchProcessor {
    public static void main(String[] args) {
        Payment[] batch = {
                new CashPayment(120.0, LocalDate.of(2026, 12, 1), "Hall rental", "CASH-1"),
                new CashPayment(75.0, LocalDate.of(2026, 12, 2), "Snacks", "CASH-2"),
                new CardPayment(300.0, LocalDate.of(2026, 12, 3), "Sound system", "**** 1111", 2.5),
                new CardPayment(150.0, LocalDate.of(2026, 12, 4), "Lighting", "**** 2222", 1.5),
                new BankTransferPayment(2000.0, LocalDate.of(2026, 12, 5), "Stage build", "AZ77IBA600000000930123456789", 5.0),
                new BankTransferPayment(500.0, LocalDate.of(2026, 12, 6), "Security", "AZ55KAPITA00000000112233445566", 4.0)
        };

        double totalCommission = 0.0;
        double totalWithCommission = 0.0;

        for (Payment payment : batch) {
            double commission = payment.calculateCommission();
            totalCommission += commission;
            totalWithCommission += payment.getAmount() + commission;
            System.out.println(payment.toString());
        }

        System.out.println("Total commission: " + String.format("%.2f", totalCommission));
        System.out.println("Total amount with commission: " + String.format("%.2f", totalWithCommission));
    }
}