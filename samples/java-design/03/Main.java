import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/** 変えられるオブジェクトの共有で起きることと、変えられない形 */
public class Main {
    // #region mutable
    static class Price {
        int amount;
        Price(int amount) { this.amount = amount; }
    }

    /** 値引きした値段を返す「つもり」。渡された値段まで変えてしまう */
    static Price discountBad(Price p) {
        p.amount = p.amount * 9 / 10;
        return p;
    }
    // #endregion mutable

    // #region money
    /** 変えられない。値引きは、新しいものを作って返す */
    record Money(int amount) {
        Money {
            if (amount < 0) throw new IllegalArgumentException("金額がマイナス: " + amount);
        }
        Money discount10() { return new Money(amount * 9 / 10); }
        Money plus(Money other) { return new Money(Math.addExact(amount, other.amount)); }
    }
    // #endregion money

    // #region leak
    /** record でも、中のリストは変えられる */
    record OrderLeaky(String no, List<String> items) {}

    /** 受け取るときに写しを取り、変えられないリストにする */
    record Order(String no, List<String> items) {
        Order {
            items = List.copyOf(items);
        }
        Order add(String item) {
            var next = new ArrayList<>(items);
            next.add(item);
            return new Order(no, next);
        }
    }
    // #endregion leak

    // #region key
    static class Key {
        String code;
        Key(String code) { this.code = code; }
        @Override public boolean equals(Object o) { return o instanceof Key k && k.code.equals(code); }
        @Override public int hashCode() { return Objects.hash(code); }
    }
    // #endregion key

    public static void main(String[] args) {
        System.out.println("# 1 同じ値段を、2 つの商品で使う");
        var shared = new Price(1_000);
        Price note = shared, pen = shared;
        discountBad(note);
        System.out.println("ノートだけ値引きした → ノート " + note.amount + " 円、ペン " + pen.amount + " 円");

        var base = new Money(1_000);
        Money noteMoney = base.discount10();
        System.out.println("変えられない形        → ノート " + noteMoney.amount() + " 円、ペン " + base.amount() + " 円");

        System.out.println("# 2 渡した後で、元のリストを変える");
        var items = new ArrayList<>(List.of("ノート"));
        var leaky = new OrderLeaky("A001", items);
        var safe = new Order("A001", items);
        items.clear();
        System.out.println("写しなし: " + leaky.items() + "  写しあり: " + safe.items());
        try {
            safe.items().add("ペン");
        } catch (UnsupportedOperationException e) {
            System.out.println("外から足そうとした: UnsupportedOperationException");
        }
        System.out.println("add で新しく作る: " + safe.add("ペン").items() + "  元: " + safe.items());

        System.out.println("# 3 入れた後で、キーの中身を変える");
        var set = new HashSet<Key>();
        var key = new Key("C01");
        set.add(key);
        key.code = "C02";
        System.out.println("件数 " + set.size() + "、C01 はあるか " + set.contains(new Key("C01"))
                + "、C02 はあるか " + set.contains(new Key("C02")));
    }
}
