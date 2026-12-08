import java.util.Arrays;
import java.util.Scanner;

public class Main {

    static class SortedArray {
        private int[] data;
        private int size;

        public SortedArray(int[] initial) {
            this.data = new int[Math.max(10, initial.length * 2)];
            this.size = 0;
            for (int val : initial) {
                add(val);
            }
        }

        private int lowerBound(int x) {
            int left = 0;
            int right = size;
            while (left < right) {
                int mid = left + (right - left) / 2;
                if (data[mid] < x) {
                    left = mid + 1;
                } else {
                    right = mid;
                }
            }
            return left;
        }

        private int upperBound(int x) {
            int left = 0;
            int right = size;
            while (left < right) {
                int mid = left + (right - left) / 2;
                if (data[mid] <= x) {
                    left = mid + 1;
                } else {
                    right = mid;
                }
            }
            return left;
        }

        private void ensureCapacity() {
            if (size == data.length) {
                data = Arrays.copyOf(data, data.length * 2);
            }
        }

        public void add(int x) {
            ensureCapacity();
            int pos = lowerBound(x);
            for (int i = size; i > pos; i--) {
                data[i] = data[i - 1];
            }
            data[pos] = x;
            size++;
        }

        public boolean contains(int x) {
            int pos = lowerBound(x);
            return pos < size && data[pos] == x;
        }

        public void remove(int x) {
            int pos = lowerBound(x);
            if (pos < size && data[pos] == x) {
                for (int i = pos; i < size - 1; i++) {
                    data[i] = data[i + 1];
                }
                size--;
            }
        }

        public int countRange(int l, int r) {
            if (l > r) {
                return 0;
            }
            return upperBound(r) - lowerBound(l);
        }

        public String getFormatted() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < size; i++) {
                if (i > 0) {
                    sb.append(" ");
                }
                sb.append(data[i]);
            }
            return sb.toString();
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        int q = scanner.nextInt();

        int[] initial = new int[n];
        for (int i = 0; i < n; i++) {
            initial[i] = scanner.nextInt();
        }

        SortedArray sortedArray = new SortedArray(initial);

        for (int i = 0; i < q; i++) {
            String cmd = scanner.next();
            switch (cmd) {
                case "ADD":
                    sortedArray.add(scanner.nextInt());
                    break;
                case "CONTAINS":
                    System.out.println(sortedArray.contains(scanner.nextInt()) ? "YES" : "NO");
                    break;
                case "REMOVE":
                    sortedArray.remove(scanner.nextInt());
                    break;
                case "COUNT_RANGE":
                    int l = scanner.nextInt();
                    int r = scanner.nextInt();
                    System.out.println(sortedArray.countRange(l, r));
                    break;
                case "PRINT":
                    System.out.println(sortedArray.getFormatted());
                    break;
            }
        }
    }
}