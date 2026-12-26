import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Callable;

/** 起動しているアプリに HTTP で問い合わせて採点する。使い方: 別のターミナルで java Check.java */
public class Check {
    static final String BASE = "http://localhost:" + System.getenv().getOrDefault("PORT", "8080");
    static int ng;

    /** 1 人分のブラウザーの代わり。Cookie を覚え、移動先へは自動で進まない */
    static class Browser {
        final CookieManager cookies = new CookieManager();
        final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();

        HttpResponse<String> get(String path) throws Exception {
            return client.send(HttpRequest.newBuilder(URI.create(BASE + path)).build(), HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> post(String path, String... pairs) throws Exception {
            StringBuilder form = new StringBuilder();
            for (int i = 0; i < pairs.length; i += 2) {
                form.append(i == 0 ? "" : "&").append(pairs[i]).append("=").append(URLEncoder.encode(pairs[i + 1], StandardCharsets.UTF_8));
            }
            return client.send(HttpRequest.newBuilder(URI.create(BASE + path))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form.toString())).build(), HttpResponse.BodyHandlers.ofString());
        }

        String sessionId() {
            return cookies.getCookieStore().getCookies().stream()
                    .filter(c -> c.getName().equals("JSESSIONID")).map(c -> c.getValue()).findFirst().orElse("");
        }

        Browser login(String user, String password) throws Exception {
            post("/login", "user", user, "password", password);
            return this;
        }
    }

    static boolean movesTo(HttpResponse<String> response, String path) {
        String location = response.headers().firstValue("Location").orElse("");
        return response.statusCode() / 100 == 3 && (location.equals(path) || location.equals(BASE + path));
    }

    static void check(String name, Callable<Boolean> test) {
        boolean ok;
        try {
            ok = test.call();
        } catch (Exception e) {
            ok = false;
        }
        if (!ok) {
            ng++;
        }
        System.out.println((ok ? "OK  " : "NG  ") + name);
    }

    public static void main(String[] args) throws Exception {
        try {
            new Browser().get("/login");
        } catch (java.net.ConnectException e) {
            System.out.println(BASE + " につながりません。先に App.java を起動してください");
            System.exit(1);
        }
        Browser aoba = new Browser();
        Browser wakamatsu = new Browser();

        check("ログインせずに /orders を開くと、/login へ移る", () -> movesTo(new Browser().get("/orders"), "/login"));
        check("ログインせずに登録しても、受け付けない", () -> {
            boolean refused = movesTo(new Browser().post("/orders", "customer", "侵入商事", "amount", "1"), "/login");
            String list = new Browser().login("aoba", "pass-a").get("/orders").body();
            return refused && list.contains("青葉商事") && !list.contains("侵入商事");
        });
        check("パスワードが違うと 401 になり、/orders は開けない", () -> {
            Browser b = new Browser();
            return b.post("/login", "user", "aoba", "password", "x").statusCode() == 401 && movesTo(b.get("/orders"), "/login");
        });
        check("ログインすると /orders へ移り、自分の名前と一覧が出る", () -> {
            boolean moved = movesTo(aoba.post("/login", "user", "aoba", "password", "pass-a"), "/orders");
            String body = aoba.get("/orders").body();
            return moved && body.contains("aoba") && body.contains("青葉商事") && body.contains("12,000");
        });
        check("もう一度ログインすると、セッション ID が変わる", () -> {
            String before = aoba.sessionId();
            aoba.login("aoba", "pass-a");
            return !before.isEmpty() && !before.equals(aoba.sessionId());
        });
        check("得意先の名前の < が、タグとして扱われない", () -> {
            String body = aoba.get("/orders").body();
            return body.contains("港運輸&lt;b&gt;東") && !body.contains("港運輸<b>");
        });
        check("金額が正しくないと 400 になり、入力した得意先が残る", () -> {
            HttpResponse<String> r = aoba.post("/orders", "customer", "潮見物産", "amount", "-1");
            return r.statusCode() == 400 && r.body().contains("value=\"潮見物産\"") && !aoba.get("/orders").body().contains("潮見物産");
        });
        check("正しく登録すると /orders へ移り、一覧に増える", () ->
                movesTo(aoba.post("/orders", "customer", "潮見物産", "amount", "45000"), "/orders")
                        && aoba.get("/orders").body().contains("潮見物産 45,000"));
        check("2 人が同時に使っても、それぞれの名前が出る", () -> {
            wakamatsu.login("wakamatsu", "pass-w");
            return aoba.get("/orders").body().contains("aoba") && wakamatsu.get("/orders").body().contains("wakamatsu");
        });
        check("ログアウトすると、その人だけが /orders を開けなくなる", () -> {
            aoba.post("/logout");
            return movesTo(aoba.get("/orders"), "/login") && wakamatsu.get("/orders").statusCode() == 200;
        });
        System.out.println(ng == 0 ? "すべて OK" : ng + " 件が NG");
        System.exit(ng == 0 ? 0 : 1);
    }
}
