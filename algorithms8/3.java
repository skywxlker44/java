import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

class StringHashTable {
    private static final class Node {
        private final String key;
        private String value;
        private Node next;

        private Node(String key, String value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private static final int MIN_CAPACITY = 8;

    private Node[] buckets;
    private int size;

    StringHashTable() {
        this(MIN_CAPACITY);
    }

    StringHashTable(int initialCapacity) {
        int cap = Math.max(MIN_CAPACITY, initialCapacity);
        this.buckets = new Node[cap];
        this.size = 0;
    }

    int size() {
        return size;
    }

    int capacity() {
        return buckets.length;
    }

    private static int hash(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = 31 * h + key.charAt(i);
        }
        return h;
    }

    private int bucketIndex(String key, int cap) {
        return Math.floorMod(hash(key), cap);
    }

    private void rehashIfNeeded() {
        if ((long) (size + 1) * 4L > (long) buckets.length * 3L) {
            resize(buckets.length * 2);
        }
    }

    private void resize(int newCap) {
        Node[] nextBuckets = new Node[newCap];
        for (Node head : buckets) {
            Node cur = head;
            while (cur != null) {
                Node next = cur.next;
                int idx = bucketIndex(cur.key, newCap);
                cur.next = nextBuckets[idx];
                nextBuckets[idx] = cur;
                cur = next;
            }
        }
        buckets = nextBuckets;
    }

    void put(String key, String value) {
        requireValidToken(key);
        requireValidToken(value);

        int idx = bucketIndex(key, buckets.length);
        Node cur = buckets[idx];
        while (cur != null) {
            if (cur.key.equals(key)) {
                cur.value = value;
                return;
            }
            cur = cur.next;
        }

        rehashIfNeeded();
        idx = bucketIndex(key, buckets.length);
        buckets[idx] = new Node(key, value, buckets[idx]);
        size++;
    }

    String get(String key) {
        requireValidToken(key);
        int idx = bucketIndex(key, buckets.length);
        Node cur = buckets[idx];
        while (cur != null) {
            if (cur.key.equals(key)) {
                return cur.value;
            }
            cur = cur.next;
        }
        return null;
    }

    boolean containsKey(String key) {
        return get(key) != null;
    }

    boolean remove(String key) {
        requireValidToken(key);
        int idx = bucketIndex(key, buckets.length);
        Node cur = buckets[idx];
        Node prev = null;

        while (cur != null) {
            if (cur.key.equals(key)) {
                if (prev == null) {
                    buckets[idx] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    private static void requireValidToken(String s) {
        if (s == null || s.isEmpty()) {
            throw new IllegalArgumentException();
        }
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i))) {
                throw new IllegalArgumentException();
            }
        }
    }
}

class StringHashTableCli {
    void run(BufferedReader br) throws IOException {
        String first = null;
        String line;
        while ((line = br.readLine()) != null) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                first = trimmed;
                break;
            }
        }
        if (first == null) {
            return;
        }

        int q;
        try {
            q = Integer.parseInt(first);
        } catch (NumberFormatException ex) {
            System.out.println("ERROR");
            return;
        }

        StringHashTable table = new StringHashTable(8);
        StringBuilder out = new StringBuilder();
        int readCommands = 0;

        while (readCommands < q && (line = br.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            readCommands++;

            String[] parts = trimmed.split("\\s+");
            String cmd = parts[0].toUpperCase();

            switch (cmd) {
                case "PUT":
                    if (parts.length != 3) {
                        out.append("ERROR\n");
                    } else {
                        table.put(parts[1], parts[2]);
                        out.append("OK\n");
                    }
                    break;
                case "GET":
                    if (parts.length != 2) {
                        out.append("ERROR\n");
                    } else {
                        String val = table.get(parts[1]);
                        out.append(val != null ? val : "NOT FOUND").append('\n');
                    }
                    break;
                case "REMOVE":
                    if (parts.length != 2) {
                        out.append("ERROR\n");
                    } else {
                        out.append(table.remove(parts[1]) ? "OK\n" : "NOT FOUND\n");
                    }
                    break;
                case "HAS":
                    if (parts.length != 2) {
                        out.append("ERROR\n");
                    } else {
                        out.append(table.containsKey(parts[1]) ? "YES\n" : "NO\n");
                    }
                    break;
                case "SIZE":
                    if (parts.length != 1) {
                        out.append("ERROR\n");
                    } else {
                        out.append(table.size()).append('\n');
                    }
                    break;
                default:
                    out.append("ERROR\n");
                    break;
            }
        }

        System.out.print(out);
    }
}

public class StringHashTableApp {

    private static int hashForTest(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = 31 * h + key.charAt(i);
        }
        return h;
    }

    private static void runTests() {
        StringHashTable table = new StringHashTable(8);
        table.put("apple", "red");
        if (!"red".equals(table.get("apple")) || !table.containsKey("apple") || table.size() != 1) {
            throw new AssertionError();
        }

        table.put("apple", "green");
        if (!"green".equals(table.get("apple")) || table.size() != 1) {
            throw new AssertionError();
        }

        if (table.containsKey("pear") || table.get("pear") != null || table.remove("pear")) {
            throw new AssertionError();
        }

        StringHashTable chainTable = new StringHashTable(8);
        int targetBucket = Math.floorMod(hashForTest("k0"), 8);
        String[] keys = new String[3];
        int found = 0;
        for (int i = 0; i < 2000 && found < 3; i++) {
            String candidate = "cand_" + i;
            if (Math.floorMod(hashForTest(candidate), 8) == targetBucket) {
                keys[found++] = candidate;
            }
        }
        if (found != 3) {
            throw new AssertionError();
        }

        chainTable.put(keys[0], "first");
        chainTable.put(keys[1], "middle");
        chainTable.put(keys[2], "last");
        if (!chainTable.remove(keys[1]) || !chainTable.remove(keys[0]) || !chainTable.remove(keys[2]) || chainTable.size() != 0) {
            throw new AssertionError();
        }

        int oldCap = table.capacity();
        for (int i = 0; i < 12; i++) {
            table.put("k" + i, "v" + i);
        }
        if (table.capacity() <= oldCap || table.size() != 13) {
            throw new AssertionError();
        }
    }

    public static void main(String[] args) throws IOException {
        runTests();
        new StringHashTableCli().run(new BufferedReader(new InputStreamReader(System.in)));
    }
}

/*
 * Сложность:
 * put, get, remove, containsKey: в среднем O(1) (амортизированно при ресайзе), в худшем случае O(k), где k — длина цепочки; size() — O(1).
 * Память: O(n + capacity).
 */