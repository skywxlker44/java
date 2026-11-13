import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Random;

public class Main {

    private static final int[] SIZES = {
            10, 100, 1_000, 2_000, 4_000, 8_000, 16_000, 32_000, 64_000, 128_000
    };
    private static final int WARMUP_ITERATIONS = 10_000;
    private static final int MEASURE_RUNS = 5;
    private static final int BATCH_REPEATS = 1_000; // Для устойчивого замера сверхбыстрых операций (O(1), O(log N))
    private static volatile long blackhole = 0;

    public static void main(String[] args) {
        System.out.println("Запуск экспериментов по оценке сложности алгоритмов (Практическая работа №3)...");
        try (PrintWriter writer = new PrintWriter(new FileWriter("results.csv"))) {
            writer.println("Task;Case;N;Run1_ns;Run2_ns;Run3_ns;Run4_ns;Run5_ns;Average_ns");

            runTask1ConstantAccess(writer);
            runTask2BinarySearch(writer);
            runTask3LinearSearch(writer);
            runTask4CountGreaterThan(writer);
            runTask5CheckSorted(writer);

            System.out.println("Эксперименты завершены. Результаты сохранены в results.csv (blackhole=" + blackhole + ")");
        } catch (IOException e) {
            System.err.println("Ошибка записи файла: " + e.getMessage());
        }
    }

    // =========================================================================
    // Задание 1. Константная сложность - O(1): доступ по индексу array[index]
    // =========================================================================
    private static void runTask1ConstantAccess(PrintWriter writer) {
        Random rnd = new Random(42);
        for (int n : SIZES) {
            int[] array = new int[n];
            for (int i = 0; i < n; i++) array[i] = i * 3 + 1;

            int[] indices = new int[BATCH_REPEATS];
            for (int i = 0; i < BATCH_REPEATS; i++) indices[i] = rnd.nextInt(n);

            // Прогрев JVM
            for (int w = 0; w < WARMUP_ITERATIONS; w++) {
                blackhole += accessByIndex(array, indices[w % BATCH_REPEATS]);
            }

            double[] runs = new double[MEASURE_RUNS];
            for (int r = 0; r < MEASURE_RUNS; r++) {
                long sum = 0;
                long start = System.nanoTime();
                for (int i = 0; i < BATCH_REPEATS; i++) {
                    sum += accessByIndex(array, indices[i]);
                }
                long elapsed = System.nanoTime() - start;
                blackhole += sum;
                runs[r] = (double) elapsed / BATCH_REPEATS;
            }
            writeRow(writer, "Задание 1: Доступ по индексу O(1)", "Случайный индекс", n, runs);
        }
    }

    public static int accessByIndex(int[] array, int index) {
        return array[index];
    }

    // =========================================================================
    // Задание 2. Логарифмическая сложность - O(log N): бинарный поиск
    // =========================================================================
    private static void runTask2BinarySearch(PrintWriter writer) {
        String[] cases = {"Первый элемент", "Случайный элемент", "Отсутствующий элемент"};
        Random rnd = new Random(42);

        for (String caseName : cases) {
            for (int n : SIZES) {
                int[] array = new int[n];
                for (int i = 0; i < n; i++) array[i] = i * 2; // отсортированный массив четных чисел

                int[] targets = new int[BATCH_REPEATS];
                for (int i = 0; i < BATCH_REPEATS; i++) {
                    if (caseName.equals("Первый элемент")) {
                        targets[i] = array[0];
                    } else if (caseName.equals("Случайный элемент")) {
                        targets[i] = array[rnd.nextInt(n)];
                    } else {
                        targets[i] = -1; // гарантированно отсутствует
                    }
                }

                // Прогрев JVM
                for (int w = 0; w < WARMUP_ITERATIONS; w++) {
                    blackhole += binarySearch(array, targets[w % BATCH_REPEATS]);
                }

                double[] runs = new double[MEASURE_RUNS];
                for (int r = 0; r < MEASURE_RUNS; r++) {
                    long sum = 0;
                    long start = System.nanoTime();
                    for (int i = 0; i < BATCH_REPEATS; i++) {
                        sum += binarySearch(array, targets[i]);
                    }
                    long elapsed = System.nanoTime() - start;
                    blackhole += sum;
                    runs[r] = (double) elapsed / BATCH_REPEATS;
                }
                writeRow(writer, "Задание 2: Бинарный поиск O(log N)", caseName, n, runs);
            }
        }
    }

    public static int binarySearch(int[] array, int target) {
        int left = 0;
        int right = array.length - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (array[mid] == target) {
                return mid;
            } else if (array[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return -1;
    }

    // =========================================================================
    // Задание 3. Линейная сложность - O(N): линейный поиск
    // =========================================================================
    private static void runTask3LinearSearch(PrintWriter writer) {
        String[] cases = {"Первый элемент", "Случайный элемент", "Отсутствующий элемент"};
        Random rnd = new Random(42);

        for (String caseName : cases) {
            for (int n : SIZES) {
                int[] array = new int[n];
                for (int i = 0; i < n; i++) array[i] = i + 1;

                int target;
                if (caseName.equals("Первый элемент")) {
                    target = array[0];
                } else if (caseName.equals("Случайный элемент")) {
                    target = array[rnd.nextInt(n)];
                } else {
                    target = -1;
                }

                // Прогрев JVM
                for (int w = 0; w < 2_000; w++) {
                    blackhole += linearSearch(array, target);
                }

                double[] runs = new double[MEASURE_RUNS];
                for (int r = 0; r < MEASURE_RUNS; r++) {
                    int currentTarget = caseName.equals("Случайный элемент") ? array[rnd.nextInt(n)] : target;
                    long start = System.nanoTime();
                    int res = linearSearch(array, currentTarget);
                    long elapsed = System.nanoTime() - start;
                    blackhole += res;
                    runs[r] = elapsed;
                }
                writeRow(writer, "Задание 3: Линейный поиск O(N)", caseName, n, runs);
            }
        }
    }

    public static int linearSearch(int[] array, int target) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == target) {
                return i;
            }
        }
        return -1;
    }

    // =========================================================================
    // Задание 4. Линейная сложность - O(N): подсчет элементов > target
    // =========================================================================
    private static void runTask4CountGreaterThan(PrintWriter writer) {
        String[] cases = {"Все элементы подходят", "Случайное количество", "Ни один элемент не подходит"};
        Random rnd = new Random(42);

        for (String caseName : cases) {
            for (int n : SIZES) {
                int[] array = new int[n];
                for (int i = 0; i < n; i++) array[i] = rnd.nextInt(1_000);

                int target;
                if (caseName.equals("Все элементы подходят")) {
                    target = -1;
                } else if (caseName.equals("Случайное количество")) {
                    target = 500;
                } else {
                    target = 1_000_000;
                }

                // Прогрев JVM
                for (int w = 0; w < 2_000; w++) {
                    blackhole += countGreaterThan(array, target);
                }

                double[] runs = new double[MEASURE_RUNS];
                for (int r = 0; r < MEASURE_RUNS; r++) {
                    long start = System.nanoTime();
                    int cnt = countGreaterThan(array, target);
                    long elapsed = System.nanoTime() - start;
                    blackhole += cnt;
                    runs[r] = elapsed;
                }
                writeRow(writer, "Задание 4: Подсчет по условию O(N)", caseName, n, runs);
            }
        }
    }

    public static int countGreaterThan(int[] array, int target) {
        int count = 0;
        for (int value : array) {
            if (value > target) {
                count++;
            }
        }
        return count;
    }

    // =========================================================================
    // Задание 5. Самостоятельный алгоритм O(N): проверка упорядоченности массива
    // =========================================================================
    private static void runTask5CheckSorted(PrintWriter writer) {
        String[] cases = {"Лучший случай (нарушение в начале)", "Средний случай (нарушение в середине)", "Худший случай (массив отсортирован)"};

        for (String caseName : cases) {
            for (int n : SIZES) {
                int[] array = new int[n];
                for (int i = 0; i < n; i++) array[i] = i;

                if (caseName.startsWith("Лучший") && n >= 2) {
                    array[0] = 100; // нарушение на первой паре
                } else if (caseName.startsWith("Средний") && n >= 2) {
                    array[n / 2] = -1; // нарушение в середине
                }

                // Прогрев JVM
                for (int w = 0; w < 2_000; w++) {
                    blackhole += isSorted(array) ? 1 : 0;
                }

                double[] runs = new double[MEASURE_RUNS];
                for (int r = 0; r < MEASURE_RUNS; r++) {
                    long start = System.nanoTime();
                    boolean sorted = isSorted(array);
                    long elapsed = System.nanoTime() - start;
                    blackhole += sorted ? 1 : 0;
                    runs[r] = elapsed;
                }
                writeRow(writer, "Задание 5: Проверка сортировки O(N)", caseName, n, runs);
            }
        }
    }

    public static boolean isSorted(int[] array) {
        for (int i = 0; i < array.length - 1; i++) {
            if (array[i] > array[i + 1]) {
                return false;
            }
        }
        return true;
    }

    private static void writeRow(PrintWriter writer, String task, String caseName, int n, double[] runs) {
        double avg = Arrays.stream(runs).average().orElse(0.0);
        writer.printf("%s;%s;%d;%.2f;%.2f;%.2f;%.2f;%.2f;%.2f%n",
                task, caseName, n, runs[0], runs[1], runs[2], runs[3], runs[4], avg);
    }
}
