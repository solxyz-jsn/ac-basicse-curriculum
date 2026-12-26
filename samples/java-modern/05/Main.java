public class Main {
    public static void main(String[] args) {
        // Java 8 の書き方。行の終わりの空白を 1 つ忘れると、SQL がつながってしまう
        String broken = "SELECT id, amount\n"
                + "FROM orders"
                + "WHERE customer_id = ?\n";
        System.out.println(broken);

        String sql = """
                SELECT id, amount
                FROM orders
                WHERE customer_id = ?
                """;
        System.out.println(sql);

        // 文字列としての中身を、記号が見える形で比べる
        show("閉じる \"\"\" を、別の行で文字とそろえる", """
                FROM orders
                  WHERE id = ?
                """);
        show("閉じる \"\"\" を、文字より 4 つ左に置く", """
                FROM orders
                  WHERE id = ?
            """);
        show("閉じる \"\"\" を、最後の行に続ける", """
                FROM orders
                  WHERE id = ?""");

        // 引用符はそのまま書ける。値は formatted で埋める
        String json = """
                {
                  "orderId": "%s",
                  "amount": %d
                }""".formatted("A001", 12000);
        System.out.println(json);

        // 行末の \ は改行しない。行末の空白は消えるので、残すときは \s と書く
        show("行末の記号", """
                受注を登録できませんでした。\
                時間をおいて、もう一度お試しください。
                項目A  \s
                項目B
                """);
    }

    static void show(String title, String s) {
        System.out.println("[" + title + "]");
        System.out.println(s.replace(" ", "·").replace("\n", "⏎\n"));
    }
}
