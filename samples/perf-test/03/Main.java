import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/** 要求が AP のスレッド → DB の接続 → DB の CPU を順に使う様子をまねて、人数を増やしたときの変化を調べる */
public class Main {
    record Setting(String name, int threads, int connections, int dbCpus, int sqlMillis) {}

    public static void main(String[] args) {
        Setting base = new Setting("今の設定", 200, 10, 8, 40);
        System.out.println("== 人数を増やす(" + base.name() + ")");
        for (int users : new int[]{10, 20, 40, 80, 160, 320}) System.out.println(new Main(base, users).run());

        System.out.println("== 160 人で、1 か所ずつ変える");
        for (Setting s : List.of(base,
                new Setting("AP のスレッドを 400 に", 400, 10, 8, 40),
                new Setting("DB の接続を 20 に", 200, 20, 8, 40),
                new Setting("SQL を 40 → 20 ミリ秒に", 200, 10, 8, 20))) {
            System.out.println(s.name() + "\n  " + new Main(s, 160).run());
        }
    }

    // --- 計算の中の時計。出来事を、時刻の早い順に 1 つずつ起こす ---
    record Event(double at, long order, Runnable action) implements Comparable<Event> {
        @Override
        public int compareTo(Event o) { return at != o.at ? Double.compare(at, o.at) : Long.compare(order, o.order); }
    }

    final PriorityQueue<Event> events = new PriorityQueue<>();
    double now;
    long order;

    void after(double millis, Runnable action) { events.add(new Event(now + millis, order++, action)); }

    /** 数に限りのある資源。空いていなければ、来た順に並んで待つ */
    class Resource {
        int free;
        double waited;
        final ArrayDeque<Runnable> queue = new ArrayDeque<>();

        Resource(int count) { free = count; }

        void take(Runnable next) {
            double came = now;
            Runnable start = () -> { waited += now - came; next.run(); };
            if (free > 0) { free--; start.run(); } else queue.add(start);
        }

        void release() { if (queue.isEmpty()) free++; else queue.poll().run(); }
    }

    final Setting setting;
    final int users;
    final Resource threads, connections, cpus;
    final List<Double> times = new ArrayList<>();

    Main(Setting s, int users) {
        this.setting = s;
        this.users = users;
        threads = new Resource(s.threads());
        connections = new Resource(s.connections());
        cpus = new Resource(s.dbCpus());
    }

    // #region request
    /** 1 回の要求: スレッドを借りて計算 20 ミリ秒 → 接続を借りて SQL を 2 回。利用者は、返事の 1 秒後に次を送る */
    void request() {
        double sent = now;
        threads.take(() -> after(20, () ->
                connections.take(() -> sql(() -> sql(() -> {
                    connections.release();
                    threads.release();
                    times.add(now - sent);
                    after(1000, this::request);
                })))));
    }

    void sql(Runnable next) {
        cpus.take(() -> after(setting.sqlMillis(), () -> {
            cpus.release();
            next.run();
        }));
    }
    // #endregion request

    String run() {
        for (int i = 0; i < users; i++) after(i * 1000.0 / users, this::request);
        while (events.peek().at() < 60_000) {
            Event event = events.poll();
            now = event.at();
            event.action().run();
        }
        Collections.sort(times);
        int n = times.size();
        return "%3d 人: %3.0f 回 / 秒、95%% は %4.0f ミリ秒。1 回あたりの待ち: スレッド %.0f、DB の接続 %.0f、DB の CPU %.0f ミリ秒".formatted(
                users, n / 60.0, times.get((int) Math.ceil(n * 0.95) - 1), threads.waited / n, connections.waited / n, cpus.waited / n);
    }
}
