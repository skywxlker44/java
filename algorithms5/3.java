import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class PointsAndSegments {

    // Первый индекс, где arr[idx] >= target
    private static int lowerBound(int[] arr, int target) {
        int lo = 0;
        int hi = arr.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] < target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    // Первый индекс, где arr[idx] > target
    private static int upperBound(int[] arr, int target) {
        int lo = 0;
        int hi = arr.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] <= target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder allTokens = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            allTokens.append(line).append(' ');
        }

        StringTokenizer st = new StringTokenizer(allTokens.toString());
        if (!st.hasMoreTokens()) {
            return;
        }

        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());

        int[] starts = new int[n];
        int[] ends = new int[n];

        for (int i = 0; i < n; i++) {
            int l = Integer.parseInt(st.nextToken());
            int r = Integer.parseInt(st.nextToken());
            if (l > r) {
                int tmp = l;
                l = r;
                r = tmp;
            }
            starts[i] = l;
            ends[i] = r;
        }

        int[] points = new int[m];
        for (int i = 0; i < m; i++) {
            points[i] = Integer.parseInt(st.nextToken());
        }

        Arrays.sort(starts);
        Arrays.sort(ends);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < m; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            int x = points[i];
            int count = upperBound(starts, x) - lowerBound(ends, x);
            sb.append(count);
        }

        System.out.println(sb);
    }
}