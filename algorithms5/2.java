import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class InversionsCount {

    private static long mergeSortAndCount(int[] arr, int[] temp, int left, int right) {
        if (left >= right) {
            return 0L;
        }

        int mid = left + (right - left) / 2;
        long inversions = 0L;
        inversions += mergeSortAndCount(arr, temp, left, mid);
        inversions += mergeSortAndCount(arr, temp, mid + 1, right);
        inversions += mergeAndCount(arr, temp, left, mid, right);

        return inversions;
    }

    private static long mergeAndCount(int[] arr, int[] temp, int left, int mid, int right) {
        int i = left;
        int j = mid + 1;
        int k = left;
        long inversions = 0L;

        while (i <= mid && j <= right) {
            if (arr[i] <= arr[j]) {
                temp[k++] = arr[i++];
            } else {
                temp[k++] = arr[j++];
                inversions += (mid - i + 1L);
            }
        }

        while (i <= mid) {
            temp[k++] = arr[i++];
        }
        while (j <= right) {
            temp[k++] = arr[j++];
        }

        System.arraycopy(temp, left, arr, left, right - left + 1);
        return inversions;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st;

        String firstToken = null;
        String line;
        while ((line = br.readLine()) != null) {
            st = new StringTokenizer(line);
            if (st.hasMoreTokens()) {
                firstToken = st.nextToken();
                break;
            }
        }

        if (firstToken == null) {
            System.out.println(0);
            return;
        }

        int n = Integer.parseInt(firstToken);
        int[] arr = new int[n];
        int idx = 0;

        if (line != null) {
            st = new StringTokenizer(line);
            // Пропускаем первый токен n, если он был в этой же строке
            boolean skippedN = false;
            while (st.hasMoreTokens()) {
                String tok = st.nextToken();
                if (!skippedN && tok.equals(firstToken)) {
                    skippedN = true;
                    continue;
                }
                if (idx < n) {
                    arr[idx++] = Integer.parseInt(tok);
                }
            }
        }

        while (idx < n && (line = br.readLine()) != null) {
            st = new StringTokenizer(line);
            while (st.hasMoreTokens() && idx < n) {
                arr[idx++] = Integer.parseInt(st.nextToken());
            }
        }

        int[] temp = new int[n];
        long result = mergeSortAndCount(arr, temp, 0, idx - 1);
        System.out.println(result);
    }
}