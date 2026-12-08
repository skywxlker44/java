import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringTokenizer;

public class AttractionsGreedyVsDp {

    private static final class Item {
        final int index;
        final int cost;
        final int benefit;

        Item(int index, int cost, int benefit) {
            this.index = index;
            this.cost = cost;
            this.benefit = benefit;
        }
    }

    private static void printGreedy(List<Item> items, int maxCost) {
        List<Item> sorted = new ArrayList<>(items);
        sorted.sort((a, b) -> {
            if (a.cost > 0 && b.cost > 0) {
                long left = (long) a.benefit * b.cost;
                long right = (long) b.benefit * a.cost;
                if (left != right) {
                    return Long.compare(right, left);
                }
            } else if (a.cost == 0 && b.cost > 0) {
                return -1;
            } else if (b.cost == 0 && a.cost > 0) {
                return 1;
            }
            if (a.cost != b.cost) {
                return Integer.compare(a.cost, b.cost);
            }
            return Integer.compare(a.index, b.index);
        });

        long totalCost = 0L;
        long totalBenefit = 0L;
        List<Integer> chosen = new ArrayList<>();

        for (Item item : sorted) {
            if (item.cost >= 0 && totalCost + item.cost <= maxCost) {
                totalCost += item.cost;
                totalBenefit += item.benefit;
                chosen.add(item.index);
            }
        }

        Collections.sort(chosen);
        StringBuilder sb = new StringBuilder();
        sb.append(totalCost).append(' ').append(totalBenefit);
        for (int idx : chosen) {
            sb.append(' ').append(idx);
        }
        System.out.println(sb);
    }

    private static void printDpKnapsack(List<Item> items, int maxCost) {
        int n = items.size();
        long[][] dp = new long[n + 1][maxCost + 1];

        for (int i = 1; i <= n; i++) {
            Item curr = items.get(i - 1);
            for (int w = 0; w <= maxCost; w++) {
                long best = dp[i - 1][w];
                if (curr.cost >= 0 && curr.cost <= w) {
                    long candidate = dp[i - 1][w - curr.cost] + curr.benefit;
                    if (candidate > best) {
                        best = candidate;
                    }
                }
                dp[i][w] = best;
            }
        }

        List<Integer> chosen = new ArrayList<>();
        long totalCost = 0L;
        int remW = maxCost;

        for (int i = n; i >= 1; i--) {
            Item curr = items.get(i - 1);
            if (curr.cost >= 0 && remW >= curr.cost
                    && dp[i][remW] == dp[i - 1][remW - curr.cost] + curr.benefit) {
                chosen.add(curr.index);
                remW -= curr.cost;
                totalCost += curr.cost;
            }
        }

        Collections.reverse(chosen);
        long totalBenefit = dp[n][maxCost];

        StringBuilder sb = new StringBuilder();
        sb.append(totalCost).append(' ').append(totalBenefit);
        for (int idx : chosen) {
            sb.append(' ').append(idx);
        }
        System.out.println(sb);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line).append(' ');
        }

        StringTokenizer st = new StringTokenizer(sb.toString());
        if (!st.hasMoreTokens()) {
            return;
        }

        int n = Integer.parseInt(st.nextToken());
        int w = Integer.parseInt(st.nextToken());

        List<Item> items = new ArrayList<>(n);
        for (int i = 0; i < n && st.hasMoreTokens(); i++) {
            int cost = Integer.parseInt(st.nextToken());
            int benefit = Integer.parseInt(st.nextToken());
            items.add(new Item(i, cost, benefit));
        }

        printGreedy(items, w);
        printDpKnapsack(items, w);
    }
}

// Сложность:
// Жадный алгоритм: время O(n log n), память O(n).
// DP 0/1-рюкзака: время O(n * W), память O(n * W).