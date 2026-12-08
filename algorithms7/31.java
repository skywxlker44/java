public class IndexedCircularDeque {

    public static final int DEFAULT_CAPACITY = 1000;

    private final String[] elements;
    private final int capacity;
    private int head; // индекс текущего первого элемента
    private int size;

    public IndexedCircularDeque() {
        this(DEFAULT_CAPACITY);
    }

    public IndexedCircularDeque(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
        this.elements = new String[capacity];
        this.head = 0;
        this.size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == capacity;
    }

    public int size() {
        return size;
    }

    public boolean addFirst(String value) {
        if (!isValidWord(value) || isFull()) {
            return false;
        }
        head = (head - 1 + capacity) % capacity;
        elements[head] = value;
        size++;
        return true;
    }

    public boolean addLast(String value) {
        if (!isValidWord(value) || isFull()) {
            return false;
        }
        int tail = (head + size) % capacity;
        elements[tail] = value;
        size++;
        return true;
    }

    public String removeFirst() {
        if (isEmpty()) {
            throw new IllegalStateException("Deque is empty");
        }
        String value = elements[head];
        elements[head] = null;
        head = (head + 1) % capacity;
        size--;
        return value;
    }

    public String removeLast() {
        if (isEmpty()) {
            throw new IllegalStateException("Deque is empty");
        }
        int tail = (head + size - 1) % capacity;
        String value = elements[tail];
        elements[tail] = null;
        size--;
        return value;
    }

    public String first() {
        if (isEmpty()) {
            throw new IllegalStateException("Deque is empty");
        }
        return elements[head];
    }

    public String last() {
        if (isEmpty()) {
            throw new IllegalStateException("Deque is empty");
        }
        int tail = (head + size - 1) % capacity;
        return elements[tail];
    }

    public String get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index out of range: " + index);
        }
        int pos = (head + index) % capacity;
        return elements[pos];
    }

    private static boolean isValidWord(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}