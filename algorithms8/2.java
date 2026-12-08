import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class RabinKarpEvenOccurrences {

    private static final long BASE = 31L;
    private static final long MOD = 1_000_000_007L;

    public static int countEvenMatches(String text, String pattern) {
        if (text == null || pattern == null) {
            return 0;
        }
        int n = text.length();
        int m = pattern.length();
        if (m == 0 || m > n) {
            return 0;
        }

        long patternHash = 0L;
        long windowHash = 0L;
        long powBase = 1L;

        for (int i = 0; i < m; i++) {
            patternHash = (patternHash * BASE + charCode(pattern.charAt(i))) % MOD;
            windowHash = (windowHash * BASE + charCode(text.charAt(i))) % MOD;
            if (i > 0) {
                powBase = (powBase * BASE) % MOD;
            }
        }

        int evenCount = 0;
        if (windowHash == patternHash && equalsAt(text, 0, pattern)) {
            evenCount++;
        }

        for (int i = 1; i <= n - m; i++) {
            long outVal = charCode(text.charAt(i - 1));
            long inVal = charCode(text.charAt(i + m - 1));
            long shifted = (windowHash - (outVal * powBase) % MOD + MOD) % MOD;
            windowHash = (shifted * BASE + inVal) % MOD;

            if (windowHash == patternHash && equalsAt(text, i, pattern)) {
                if (i % 2 == 0) {
                    evenCount++;
                }
            }
        }

        return evenCount;
    }

    private static boolean equalsAt(String text, int pos, String pattern) {
        int m = pattern.length();
        for (int j = 0; j < m; j++) {
            if (text.charAt(pos + j) != pattern.charAt(j)) {
                return false;
            }
        }
        return true;
    }

    private static int charCode(char ch) {
        return ch - 'a' + 1;
    }

    private static void verifyEdgeCases() {
        if (countEvenMatches("ababa", "aba") != 2) {
            throw new AssertionError();
        }
        if (countEvenMatches("abc", "abcd") != 0) {
            throw new AssertionError();
        }
        if (countEvenMatches("aaaa", "aa") != 2) {
            throw new AssertionError();
        }
    }

    public static void main(String[] args) throws IOException {
        verifyEdgeCases();

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String text = nextTokenLine(br);
        String pattern = nextTokenLine(br);

        if (text == null || pattern == null) {
            System.out.println(0);
            return;
        }

        System.out.println(countEvenMatches(text, pattern));
    }

    private static String nextTokenLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                return trimmed;
            }
        }
        return null;
    }
}

/*
 * Сложность: время в среднем O(n + m), в худшем случае O(n * m); память — O(1).
 */