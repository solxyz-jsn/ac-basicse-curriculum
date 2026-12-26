import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Main {
    static long steps;

    /** 1 件ずつ、ほかの全部と比べる */
    static boolean hasDuplicateByPairs(List<String> codes) {
        for (int i = 0; i < codes.size(); i++) {
            for (int j = i + 1; j < codes.size(); j++) {
                steps++;
                if (codes.get(i).equals(codes.get(j))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 見たものを HashSet に覚えておく */
    static boolean hasDuplicateBySet(List<String> codes) {
        Set<String> seen = new HashSet<>();
        for (String code : codes) {
            steps++;
            if (!seen.add(code)) {
                return true;
            }
        }
        return false;
    }

    /** 並べ替え済みの一覧を、半分に絞りながら探す */
    static int binarySearch(List<String> sorted, String target) {
        int low = 0;
        int high = sorted.size() - 1;
        while (low <= high) {
            steps++;
            int mid = (low + high) >>> 1;
            int order = sorted.get(mid).compareTo(target);
            if (order == 0) {
                return mid;
            }
            if (order < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    static List<String> codes(int size) {
        List<String> codes = new ArrayList<>();
        for (int i = 1; i <= size; i++) {
            codes.add("P%07d".formatted(i));
        }
        return codes;
    }

    public static void main(String[] args) {
        System.out.println("== 同じ数の、3 つの書き方");
        for (int n : new int[] {10, 65, 255, 256}) {
            System.out.printf("%d = 2進 %s = 16進 %s%n", n, Integer.toBinaryString(n), Integer.toHexString(n));
        }
        System.out.println("16進の 41 を 10進に: " + Integer.parseInt("41", 16));

        System.out.println("== 入る範囲を超えると");
        int max = Integer.MAX_VALUE;
        System.out.println("int の最大: " + max);
        System.out.println("1 を足す: " + (max + 1));
        System.out.println("3,000,000 円 × 1,000 個(int): " + 3_000_000 * 1_000);
        System.out.println("3,000,000 円 × 1,000 個(long): " + 3_000_000L * 1_000);
        try {
            Math.multiplyExact(3_000_000, 1_000);
        } catch (ArithmeticException e) {
            System.out.println("Math.multiplyExact: " + e.getMessage());
        }

        System.out.println("== 0.1 は、2進では割り切れない");
        System.out.println("0.1 + 0.2 = " + (0.1 + 0.2));
        System.out.println("0.1 の中身 = " + new BigDecimal(0.1));
        System.out.println("0.5 の中身 = " + new BigDecimal(0.5));

        System.out.println("== 重複を調べるときに比べた回数(重複なし)");
        for (int size : new int[] {10, 1_000, 10_000}) {
            List<String> codes = codes(size);
            steps = 0;
            hasDuplicateByPairs(codes);
            long pairs = steps;
            steps = 0;
            hasDuplicateBySet(codes);
            System.out.printf("%,d 件: 総当たり %,d 回 / HashSet %,d 回%n", size, pairs, steps);
        }

        System.out.println("== 最後の 1 件を探すときに比べた回数");
        for (int size : new int[] {10, 1_000, 1_000_000}) {
            List<String> codes = codes(size);
            Collections.sort(codes);
            steps = 0;
            binarySearch(codes, codes.getLast());
            System.out.printf("%,d 件: 先頭から順に %,d 回 / 半分ずつ絞る %,d 回%n", size, size, steps);
        }
    }
}
