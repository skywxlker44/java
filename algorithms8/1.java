import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

class IntMinHeap {
    private static final int DEFAULT_CAPACITY = 16;

    private int[] data;
    private int size;

    IntMinHeap() {
        this(DEFAULT_CAPACITY);
    }

    IntMinHeap(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException();
        }
        this.data = new int[initialCapacity];
        this.size = 0;
    }

    int size() {
        return size;
    }

    boolean isEmpty() {
        return size == 0;
    }

    void add(int value) {
        ensureCapacity(size + 1);
        data[size] = value;
        siftUp(size);
        size++;
    }

    int peek() {
        if (isEmpty()) {
            throw new IllegalStateException();
        }
        return data[0];
    }

    int removeMin() {
        if (isEmpty()) {
            throw new IllegalStateException();
        }
        int min = data[0];
        size--;
        if (size > 0) {
            data[0] = data[size];
            siftDown(0);
        }
        return min;
    }

    private void ensureCapacity(int required) {
        if (required > data.length) {
            int nextCap = data.length * 2;
            if (nextCap < required) {
                nextCap = required;
            }
            data = Arrays.copyOf(data, nextCap);
        }
    }

    private void siftUp(int index) {
        int val = data[index];
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (data[parent] <= val) {
                break;
            }
            data[index] = data[parent];
            index = parent;
        }
        data[index] = val;
    }

    private void siftDown(int index) {
        int val = data[index];
        int half = size / 2;
        while (index < half) {
            int child = 2 * index + 1;
            int right = child + 1;
            if (right < size && data[right] < data[child]) {
                child = right;
            }
            if (val <= data[child]) {
                break;
            }
            data[index] = data[child];
            index = child;
        }
        data[index] = val;
    }
}

public class ConnectCablesTask {

    public static long minCost(int[] lengths) {
        if (lengths == null || lengths.length <= 1) {
            return 0L;
        }

        IntMinHeap heap = new IntMinHeap();
        for (int len : lengths) {
            heap.add(len);
        }

        long totalCost = 0L;
        while (heap.size() > 1) {
            int a = heap.removeMin();
            int b = heap.removeMin();
            long sum = (long) a + (long) b;
            totalCost += sum;
            heap.add((int) sum);
        }

        return totalCost;
    }

    private static void verifyEdgeCases() {
        IntMinHeap empty = new IntMinHeap(2);
        if (!empty.isEmpty() || empty.size() != 0) {
            throw new AssertionError();
        }
        try {
            empty.peek();
            throw new AssertionError();
        } catch (IllegalStateException ignored) {
        }
        try {
            empty.removeMin();
            throw new AssertionError();
        } catch (IllegalStateException ignored) {
        }

        IntMinHeap dupHeap = new IntMinHeap(2);
        int[] sample = {7, 3, 3, 10, 1, 1, 5};
        for (int v : sample) {
            dupHeap.add(v);
        }
        int prev = Integer.MIN_VALUE;
        while (!dupHeap.isEmpty()) {
            int cur = dupHeap.removeMin();
            if (cur < prev) {
                throw new AssertionError();
            }
            prev = cur;
        }

        if (minCost(new int[]{}) != 0L || minCost(new int[]{9}) != 0L || minCost(new int[]{2, 2, 2, 2}) != 16L) {
            throw new AssertionError();
        }
    }

    public static void main(String[] args) throws IOException {
        verifyEdgeCases();

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line).append(' ');
        }

        StringTokenizer st = new StringTokenizer(sb.toString());
        if (!st.hasMoreTokens()) {
            System.out.println(0);
            return;
        }

        int n = Integer.parseInt(st.nextToken());
        int[] lengths = new int[n];
        for (int i = 0; i < n && st.hasMoreTokens(); i++) {
            lengths[i] = Integer.parseInt(st.nextToken());
        }

        System.out.println(minCost(lengths));
    }
}

/*
 * Сложность:
 * IntMinHeap: add / peek / removeMin — O(log n) (амортизированно для add), size / isEmpty — O(1), память — O(n).
 * Объединение кабелей: время O(n log n), память — O(n).
 */