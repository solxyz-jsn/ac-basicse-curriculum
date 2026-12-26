import java.util.ArrayList;
import java.util.List;

/** Kubernetes の「望む数に近づけ続ける」動きと、2 つの確認の違いをまねる。Kubernetes は使わない */
public class Main {
    static class Pod {
        final String name;
        boolean ready = true, live = true;
        int restarts;
        Pod(String name) { this.name = name; }
    }

    static int seq;

    // #region loop
    /** 望む数と、今の数を比べて、足りなければ作り、多ければ減らす。これをずっと繰り返す */
    static void reconcile(List<Pod> pods, int want) {
        while (pods.size() < want) pods.add(new Pod("order-" + (++seq)));
        while (pods.size() > want) pods.removeLast();
        for (var p : pods) {
            if (!p.live) {                       // 固まっている → 作り直す
                p.restarts++;
                p.live = true;
                p.ready = true;
            }
        }
    }

    /** 送ってよいものだけに送る */
    static List<String> targets(List<Pod> pods) {
        return pods.stream().filter(p -> p.ready).map(p -> p.name).toList();
    }
    // #endregion loop

    static void show(String title, List<Pod> pods) {
        System.out.println(title);
        System.out.println("  送り先 " + targets(pods) + "  作り直した回数 " + pods.stream().mapToInt(p -> p.restarts).sum());
    }

    public static void main(String[] args) {
        var pods = new ArrayList<Pod>();
        reconcile(pods, 3);
        show("はじめ(3 つ)", pods);

        pods.remove(1);
        reconcile(pods, 3);
        show("1 つ消えた。次の見回りの後", pods);

        pods.getFirst().live = false;
        reconcile(pods, 3);
        show("1 つが固まった(live が失敗)。次の見回りの後", pods);

        pods.forEach(p -> p.ready = false);
        reconcile(pods, 3);
        show("DB が止まり、全部の ready が失敗", pods);
        pods.forEach(p -> p.ready = true);
        show("DB が戻った", pods);

        pods.forEach(p -> p.live = false);
        reconcile(pods, 3);
        show("DB が止まり、live で DB を見ていたので全部失敗", pods);
    }
}
