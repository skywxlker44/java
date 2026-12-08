import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LinkedUndoStackTest {

    private LinkedUndoStack stack;

    @BeforeEach
    void setUp() {
        stack = new LinkedUndoStack();
    }

    @Test
    void initiallyEmpty() {
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertThrows(IllegalStateException.class, stack::top);
        assertThrows(IllegalStateException.class, stack::pop);
    }

    @Test
    void lifoOrderAndSizeUpdates() {
        stack.push("TYPE_A");
        stack.push("BOLD_ON");
        stack.push("MOVE_5");

        assertFalse(stack.isEmpty());
        assertEquals(3, stack.size());
        assertEquals("MOVE_5", stack.top());
        assertEquals(3, stack.size()); // top не удаляет элемент

        assertEquals("MOVE_5", stack.pop());
        assertEquals(2, stack.size());
        assertEquals("BOLD_ON", stack.top());

        assertEquals("BOLD_ON", stack.pop());
        assertEquals("TYPE_A", stack.pop());
        assertEquals(0, stack.size());
        assertTrue(stack.isEmpty());
        assertThrows(IllegalStateException.class, stack::pop);
    }

    @Test
    void invalidCommandsThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        assertThrows(IllegalArgumentException.class, () -> stack.push(""));
        assertThrows(IllegalArgumentException.class, () -> stack.push("INSERT TEXT"));
        assertThrows(IllegalArgumentException.class, () -> stack.push(" CMD"));
        assertThrows(IllegalArgumentException.class, () -> stack.push("CMD\t2"));
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void singleElementBoundary() {
        stack.push("ONLY_ONE");
        assertEquals("ONLY_ONE", stack.pop());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }
}