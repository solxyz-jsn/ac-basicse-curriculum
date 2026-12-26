import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** VPC の中で、通信が届くかを判定する。AWS の決まりをまねたもので、AWS にはつながない */
public class Main {
    // #region cidr
    /** 10.0.1.0/24 のような、住所の範囲 */
    record Cidr(long base, int bits) {
        static Cidr of(String s) {
            String[] p = s.split("/");
            return new Cidr(toLong(p[0]), Integer.parseInt(p[1]));
        }
        long size() { return 1L << (32 - bits); }
        boolean has(String ip) { return toLong(ip) / size() == base / size(); }
    }
    static long toLong(String ip) {
        long n = 0;
        for (String s : ip.split("\\.")) n = n * 256 + Integer.parseInt(s);
        return n;
    }
    // #endregion cidr

    record Route(String to, String via) {}
    record Rule(String from, int port) {}                    // 相手の範囲とポート
    record Subnet(String cidr, List<Route> routes) {}

    // #region route
    /** 行き先に合う道のうち、いちばん細かく書いてあるものを選ぶ */
    static String route(Subnet s, String ip) {
        return s.routes().stream().filter(r -> Cidr.of(r.to()).has(ip))
                .max(Comparator.comparingInt(r -> Cidr.of(r.to()).bits())).map(Route::via).orElse("道がない");
    }
    // #endregion route

    static final Subnet PUBLIC = new Subnet("10.0.1.0/24",
            List.of(new Route("10.0.0.0/16", "VPC の中"), new Route("0.0.0.0/0", "インターネットゲートウェイ")));
    static final Subnet PRIVATE = new Subnet("10.0.11.0/24",
            List.of(new Route("10.0.0.0/16", "VPC の中"), new Route("0.0.0.0/0", "NAT ゲートウェイ")));
    static final String USER = "203.0.113.9", ALB = "10.0.1.10", APP = "10.0.11.20", DB = "10.0.11.30";

    // #region reach
    /** from から to:port へ、始められるか */
    static String reach(String from, String to, Subnet subnet, List<Rule> securityGroup, int port) {
        boolean outside = !Cidr.of("10.0.0.0/16").has(from);
        if (outside && !route(subnet, from).equals("インターネットゲートウェイ")) return "× 外からの道がない";
        boolean open = securityGroup.stream().anyMatch(r -> r.port() == port && Cidr.of(r.from()).has(from));
        return open ? "○ 届く" : "× セキュリティグループで止まる(返事がなく、時間切れになる)";
    }
    // #endregion reach

    /** ネットワーク ACL は、行きと帰りを別々に見る。帰りは、利用者の側の番号(1024 から 65535)に出ていく */
    static String acl(boolean inbound443, boolean outboundHigh) {
        if (!inbound443) return "× 行きで止まる";
        return outboundHigh ? "○ 返事も届く" : "× 帰りで止まる";
    }

    public static void main(String[] args) {
        System.out.println("# 1 サブネットの大きさ");
        for (String c : List.of("10.0.1.0/24", "10.0.1.0/26", "10.0.1.0/28")) {
            long n = Cidr.of(c).size();
            System.out.println("  " + c + ": " + n + " 個のうち、使えるのは " + (n - 5) + " 個");
        }
        System.out.println("# 2 どこへ出ていくか");
        for (String ip : new ArrayList<>(List.of(DB, "198.51.100.7"))) {
            System.out.println("  公開 → " + ip + ": " + route(PUBLIC, ip));
            System.out.println("  非公開 → " + ip + ": " + route(PRIVATE, ip));
        }
        var albSg = List.of(new Rule("0.0.0.0/0", 443));
        var appSg = List.of(new Rule(ALB + "/32", 8080));
        var dbSg = List.of(new Rule(APP + "/32", 5432));
        System.out.println("# 3 届くか");
        System.out.println("  利用者 → ALB 443: " + reach(USER, ALB, PUBLIC, albSg, 443));
        System.out.println("  利用者 → ALB 22: " + reach(USER, ALB, PUBLIC, albSg, 22));
        System.out.println("  ALB → アプリ 8080: " + reach(ALB, APP, PRIVATE, appSg, 8080));
        System.out.println("  アプリ → DB 5432: " + reach(APP, DB, PRIVATE, dbSg, 5432));
        System.out.println("  ALB → DB 5432: " + reach(ALB, DB, PRIVATE, dbSg, 5432));
        var mistake = List.of(new Rule("0.0.0.0/0", 5432));
        System.out.println("  利用者 → DB 5432(まちがえて全部に開けた): " + reach(USER, DB, PRIVATE, mistake, 5432));
        System.out.println("  利用者 → DB 5432(さらに、公開サブネットに置いた): " + reach(USER, "10.0.1.30", PUBLIC, mistake, 5432));
        System.out.println("# 4 ネットワーク ACL で、443 だけを開けた");
        System.out.println("  行き 443 だけ: " + acl(true, false));
        System.out.println("  帰りの 1024-65535 も: " + acl(true, true));
    }
}
