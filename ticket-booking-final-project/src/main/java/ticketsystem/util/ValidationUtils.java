package ticketsystem.util;

import java.util.Collection;
import java.util.Objects;

public final class ValidationUtils {
    private ValidationUtils() {
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле '" + fieldName + "' не должно быть пустым.");
        }
        return value.trim();
    }

    public static <T> T requireNonNull(T value, String fieldName) {
        return Objects.requireNonNull(value, "Поле '" + fieldName + "' не должно быть null.");
    }

    public static double requirePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException("Поле '" + fieldName + "' должно быть больше 0.");
        }
        return value;
    }

    public static double requireNonNegative(double value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException("Поле '" + fieldName + "' не может быть отрицательным.");
        }
        return value;
    }

    public static int requireInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    "Поле '" + fieldName + "' должно быть в диапазоне [" + min + ", " + max + "]."
            );
        }
        return value;
    }

    public static <T> boolean isNullOrEmpty(Collection<T> items) {
        return items == null || items.isEmpty();
    }
}
