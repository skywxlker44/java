package ticketsystem.cli;

import java.util.Scanner;

public class InputReader {
    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readNonBlankString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Ошибка: значение не должно быть пустым. Попробуйте снова.");
        }
    }

    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("Ошибка: введите целое число от %d до %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: требуется ввести целое число.");
            }
        }
    }

    public double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim().replace(',', '.');
            try {
                double value = Double.parseDouble(raw);
                if (value > 0) {
                    return value;
                }
                System.out.println("Ошибка: число должно быть больше 0.");
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: требуется ввести корректное число.");
            }
        }
    }

    public double readDoubleInRange(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim().replace(',', '.');
            try {
                double value = Double.parseDouble(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("Ошибка: введите число от %.1f до %.1f.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: требуется ввести корректное число.");
            }
        }
    }
}
