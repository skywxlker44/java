import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class IndexedDequeCli {

    public static void main(String[] args) throws IOException {
        IndexedCircularDeque deque = new IndexedCircularDeque(1000);
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder output = new StringBuilder();

        String line;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            // Разбиваем по пробелам, сохраняя проверку на ровно 1 аргумент (без пробелов внутри него)
            String[] parts = trimmed.split("\\s+");
            String cmd = parts[0].toUpperCase();

            if ("EXIT".equals(cmd)) {
                if (parts.length != 1) {
                    output.append("ERROR\n");
                    continue;
                }
                break;
            }

            switch (cmd) {
                case "ADD_FIRST": {
                    if (parts.length != 2 || !deque.addFirst(parts[1])) {
                        output.append("ERROR\n");
                    }
                    break;
                }
                case "ADD_LAST": {
                    if (parts.length != 2 || !deque.addLast(parts[1])) {
                        output.append("ERROR\n");
                    }
                    break;
                }
                case "REMOVE_FIRST": {
                    if (parts.length != 1 || deque.isEmpty()) {
                        output.append("ERROR\n");
                    } else {
                        output.append(deque.removeFirst()).append('\n');
                    }
                    break;
                }
                case "REMOVE_LAST": {
                    if (parts.length != 1 || deque.isEmpty()) {
                        output.append("ERROR\n");
                    } else {
                        output.append(deque.removeLast()).append('\n');
                    }
                    break;
                }
                case "FIRST": {
                    if (parts.length != 1 || deque.isEmpty()) {
                        output.append("ERROR\n");
                    } else {
                        output.append(deque.first()).append('\n');
                    }
                    break;
                }
                case "LAST": {
                    if (parts.length != 1 || deque.isEmpty()) {
                        output.append("ERROR\n");
                    } else {
                        output.append(deque.last()).append('\n');
                    }
                    break;
                }
                case "GET": {
                    if (parts.length != 2) {
                        output.append("ERROR\n");
                        break;
                    }
                    try {
                        int index = Integer.parseInt(parts[1]);
                        output.append(deque.get(index)).append('\n');
                    } catch (NumberFormatException | IndexOutOfBoundsException ex) {
                        output.append("ERROR\n");
                    }
                    break;
                }
                case "SIZE": {
                    if (parts.length != 1) {
                        output.append("ERROR\n");
                    } else {
                        output.append(deque.size()).append('\n');
                    }
                    break;
                }
                case "EMPTY": {
                    if (parts.length != 1) {
                        output.append("ERROR\n");
                    } else {
                        output.append(deque.isEmpty() ? "YES\n" : "NO\n");
                    }
                    break;
                }
                default: {
                    output.append("ERROR\n");
                    break;
                }
            }
        }

        System.out.print(output);
    }
}