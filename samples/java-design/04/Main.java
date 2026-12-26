import java.io.IOException;
import java.util.Map;

/** 例外を、どこで捕まえ、どこで捕まえないか */
public class Main {
    /** 在庫の数を持つファイル。P003 は壊れている(ゼロではなく、英字の O) */
    static final Map<String, String> FILE = Map.of("P001", "10", "P002", "0", "P003", "1O");

    static String readFile(String code) throws IOException {
        if (code.equals("P009")) throw new IOException("ディスクを読めません");
        return FILE.get(code);
    }

    // #region swallow
    /** 失敗を、0 個という答えに変えてしまう */
    static int stockBad(String code) {
        try {
            return Integer.parseInt(readFile(code));
        } catch (Exception e) {
            return 0;
        }
    }
    // #endregion swallow

    // #region wrap
    /** 呼んだ人の言葉に直して、元の例外を付けて投げる */
    static class StockException extends RuntimeException {
        StockException(String message, Throwable cause) { super(message, cause); }
    }

    static int stock(String code) {
        try {
            String text = readFile(code);
            if (text == null) throw new IllegalArgumentException("商品がない: " + code);
            return Integer.parseInt(text);
        } catch (IOException | NumberFormatException e) {
            throw new StockException("在庫を調べられない: 商品 " + code, e);
        }
    }
    // #endregion wrap

    // #region boundary
    /** 画面との境目。ここで 1 回だけ捕まえ、記録して、利用者の言葉に変える */
    static String screen(String code) {
        try {
            int n = stock(code);
            return n > 0 ? "在庫 " + n + " 個" : "在庫切れ";
        } catch (IllegalArgumentException e) {          // 利用者が直せる
            return "その商品はありません";
        } catch (RuntimeException e) {                  // 利用者には直せない
            log(e);
            return "今は調べられません。時間をおいてお試しください";
        }
    }
    // #endregion boundary

    static void log(Throwable e) {
        System.out.println("    [ログ] " + e);
        for (Throwable c = e.getCause(); c != null; c = c.getCause()) System.out.println("    [ログ] Caused by: " + c);
    }

    // #region finally
    @SuppressWarnings("finally")
    static int finallyBad() {
        try {
            throw new IllegalStateException("本当の原因");
        } finally {
            return -1;          // 例外が、跡形もなく消える
        }
    }

    static class Resource implements AutoCloseable {
        public void close() { throw new IllegalStateException("閉じるのに失敗"); }
    }

    static void closeGood() {
        try (var r = new Resource()) {
            throw new IllegalStateException("本当の原因");
        }
    }
    // #endregion finally

    public static void main(String[] args) {
        System.out.println("# 握りつぶす");
        for (String c : new String[] {"P001", "P002", "P003", "P009"}) {
            System.out.println(c + ": 在庫 " + stockBad(c) + " 個");
        }
        System.out.println("# 境目で捕まえる");
        for (String c : new String[] {"P001", "P002", "P003", "P009", "P999"}) {
            System.out.println(c + ": " + screen(c));
        }
        System.out.println("# finally で return する");
        System.out.println("返ってきた値: " + finallyBad());
        System.out.println("# try-with-resources");
        try {
            closeGood();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage() + " / おまけ: " + e.getSuppressed()[0].getMessage());
        }
    }
}
