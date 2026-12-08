import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class WarehousePathsDp {

    public static long countPaths(String[] grid) {
        if (grid == null || grid.length == 0 || grid[0].isEmpty()) {
            return 0L;
        }

        int rows = grid.length;
        int cols = grid[0].length();

        if (grid[0].charAt(0) == '#' || grid[rows - 1].charAt(cols - 1) == '#') {
            return 0L;
        }

        long[][] dp = new long[rows][cols];
        dp[0][0] = 1L;

        for (int c = 1; c < cols; c++) {
            if (grid[0].charAt(c) == '.') {
                dp[0][c] = dp[0][c - 1];
            }
        }

        for (int r = 1; r < rows; r++) {
            if (grid[r].charAt(0) == '.') {
                dp[r][0] = dp[r - 1][0];
            }
        }

        for (int r = 1; r < rows; r++) {
            String rowStr = grid[r];
            for (int c = 1; c < cols; c++) {
                if (rowStr.charAt(c) == '.') {
                    dp[r][c] = dp[r - 1][c] + dp[r][c - 1];
                }
            }
        }

        return dp[rows - 1][cols - 1];
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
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

        StringTokenizer st = new StringTokenizer(first);
        int rows = Integer.parseInt(st.nextToken());
        int cols = Integer.parseInt(st.nextToken());

        List<String> map = new ArrayList<>(rows);
        while (map.size() < rows && (line = br.readLine()) != null) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                map.add(trimmed.substring(0, Math.min(cols, trimmed.length())));
            }
        }

        System.out.println(countPaths(map.toArray(new String[0])));
    }
}

// Сложность: время O(rows * cols), память O(rows * cols).