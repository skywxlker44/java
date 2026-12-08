import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class GraphBfs {

    private static final class IntQueue {
        private final int[] data;
        private int head;
        private int tail;

        private IntQueue(int capacity) {
            this.data = new int[Math.max(1, capacity)];
            this.head = 0;
            this.tail = 0;
        }

        private boolean isEmpty() {
            return head == tail;
        }

        private void enqueue(int value) {
            data[tail++] = value;
        }

        private int dequeue() {
            return data[head++];
        }
    }

    // Сортировка вставками для небольших списков смежности (без встроенных коллекций/сортировок)
    private static void sortAsc(int[] arr, int len) {
        for (int i = 1; i < len; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sbAll = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sbAll.append(line).append(' ');
        }

        StringTokenizer st = new StringTokenizer(sbAll.toString());
        if (!st.hasMoreTokens()) {
            return;
        }

        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        int s = Integer.parseInt(st.nextToken());

        int[] uEdges = new int[m];
        int[] vEdges = new int[m];
        int[] deg = new int[n];

        for (int i = 0; i < m; i++) {
            int u = Integer.parseInt(st.nextToken());
            int v = Integer.parseInt(st.nextToken());
            uEdges[i] = u;
            vEdges[i] = v;
            if (u >= 0 && u < n) {
                deg[u]++;
            }
            if (v >= 0 && v < n && u != v) {
                deg[v]++;
            }
        }

        int[][] adj = new int[n][];
        int[] sizes = new int[n];
        for (int i = 0; i < n; i++) {
            adj[i] = new int[deg[i]];
        }

        for (int i = 0; i < m; i++) {
            int u = uEdges[i];
            int v = vEdges[i];
            if (u >= 0 && u < n && v >= 0 && v < n) {
                adj[u][sizes[u]++] = v;
                if (u != v) {
                    adj[v][sizes[v]++] = u;
                }
            }
        }

        for (int i = 0; i < n; i++) {
            sortAsc(adj[i], sizes[i]);
        }

        boolean[] visited = new boolean[n];
        IntQueue queue = new IntQueue(n + 1);
        StringBuilder out = new StringBuilder();

        if (s >= 0 && s < n) {
            visited[s] = true;
            queue.enqueue(s);
            boolean first = true;

            while (!queue.isEmpty()) {
                int curr = queue.dequeue();
                if (!first) {
                    out.append(' ');
                }
                first = false;
                out.append(curr);

                int[] neighbors = adj[curr];
                int cnt = sizes[curr];
                for (int i = 0; i < cnt; i++) {
                    int nxt = neighbors[i];
                    if (!visited[nxt]) {
                        visited[nxt] = true;
                        queue.enqueue(nxt);
                    }
                }
            }
        }

        System.out.println(out);
    }
}