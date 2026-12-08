public class LinkedUndoStack {

    private static final class Node {
        private final String value;
        private final Node next;

        private Node(String value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node head;
    private int count;

    public LinkedUndoStack() {
        this.head = null;
        this.count = 0;
    }

    public void push(String command) {
        if (command == null || command.isEmpty() || containsWhitespace(command)) {
            throw new IllegalArgumentException("Command must be a non-empty string without spaces");
        }
        head = new Node(command, head);
        count++;
    }

    public String pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot pop from an empty stack");
        }
        String value = head.value;
        head = head.next;
        count--;
        return value;
    }

    public String top() {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot read top from an empty stack");
        }
        return head.value;
    }

    public int size() {
        return count;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    private static boolean containsWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}