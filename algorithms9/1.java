import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.StringTokenizer;

public class GreedyAttractionsComparison {

    private static final class Attraction {
        final int index;
        final int cost;
        final int benefit;

        Attraction(int index, int cost, int benefit) {
            this.index = index;
            this.cost = cost;
            this.benefit = benefit;
        }
    }

    private static void runStrategy(String label, List<Attraction> items, int maxCost, Comparator<Attraction> comparator) {
        List<Attraction> sorted = new ArrayList<>(items);
        sorted.sort(comparator);

        long totalCost = 0L;
        long totalBenefit = 0L;
        List<Integer> chosen = new ArrayList<>();

        for (Attraction item : sorted) {
            if (item.cost >= 0 && totalCost + item.cost <= maxCost) {
                totalCost += item.cost;
                totalBenefit += item.benefit;
                chosen.add(item.index);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(label).append(": ").append(totalCost).append(' ').append(totalBenefit);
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

        List<Attraction> items = new ArrayList<>(n);
        for (int i = 0; i < n && st.hasMoreTokens(); i++) {
            int cost = Integer.parseInt(st.nextToken());
            int benefit = Integer.parseInt(st.nextToken());
            items.add(new Attraction(i, cost, benefit));
        }

        Comparator<Attraction> byCost = Comparator
                .comparingInt((Attraction a) -> a.cost)
                .thenComparingInt(a -> a.index);

        Comparator<Attraction> byBenefit = Comparator
                .comparingInt((Attraction a) -> a.benefit).reversed()
                .thenComparingInt(a -> a.cost)
                .thenComparingInt(a -> a.index);

        Comparator<Attraction> byRatio = (a, b) -> {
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
        };

        runStrategy("Min cost", items, w, byCost);
        runStrategy("Max benefit", items, w, byBenefit);
        runStrategy("Max ratio", items, w, byRatio);
    }
}