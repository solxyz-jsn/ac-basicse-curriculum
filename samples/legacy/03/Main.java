import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/** EJB のコンテナーが、メソッドの外側で行う仕事(トランザクション)をまねる */
public class Main {
    @Retention(RetentionPolicy.RUNTIME) @interface RequiresNew {}

    /** 業務の失敗。throws に書く例外 */
    static class StockShortException extends Exception {
        StockShortException(String m) { super(m); }
    }

    interface OrderService {
        void save(String no) throws StockShortException;
        void saveShort(String no) throws StockShortException;
        void saveBug(String no) throws StockShortException;
        void saveWithLog(String no) throws StockShortException;
    }
    interface LogService { @RequiresNew void write(String text); }

    // ---- DB のまね。まだ確定していないものは、トランザクションごとに持つ ----
    static final List<String> table = new ArrayList<>();
    static final List<List<String>> tx = new ArrayList<>();
    static void insert(String row) { tx.getLast().add(row); }

    // #region container
    /** 呼ばれるたびに間に入り、始める、確定する、取り消す、を行う */
    @SuppressWarnings("unchecked")
    static <T> T container(Class<T> type, T bean) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (p, method, args) -> {
            boolean begin = tx.isEmpty() || method.isAnnotationPresent(RequiresNew.class);
            if (begin) tx.add(new ArrayList<>());
            try {
                Object result = method.invoke(bean, args);
                if (begin) commit();
                return result;
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (begin) {
                    if (cause instanceof RuntimeException) rollback();   // 想定外の失敗 → 取り消す
                    else commit();                                       // throws に書いた例外 → 確定してしまう
                }
                throw cause;
            }
        });
    }
    // #endregion container
    static void commit() { table.addAll(tx.removeLast()); }
    static void rollback() { tx.removeLast(); }

    public static void main(String[] args) {
        LogService log = container(LogService.class, text -> insert("記録:" + text));
        OrderService order = container(OrderService.class, new OrderService() {
            // #region bean
            public void save(String no) { insert("受注" + no); insert("明細" + no); }

            public void saveShort(String no) throws StockShortException {
                insert("受注" + no);
                throw new StockShortException("在庫が足りない");       // 明細を入れる前に、業務の失敗
            }

            public void saveBug(String no) {
                insert("受注" + no);
                throw new IllegalStateException("想定外");
            }

            public void saveWithLog(String no) {
                insert("受注" + no);
                log.write(no + " を保存しようとした");                  // 別のトランザクション
                throw new IllegalStateException("想定外");
            }
            // #endregion bean
        });

        call("正常", () -> order.save("A1"));
        call("業務の例外(throws に書いたもの)", () -> order.saveShort("A2"));
        call("想定外の例外(RuntimeException)", () -> order.saveBug("A3"));
        call("記録だけ、別のトランザクション", () -> order.saveWithLog("A4"));
    }

    interface Job { void run() throws Exception; }
    static void call(String title, Job job) {
        table.clear();
        String end = "終わった";
        try { job.run(); } catch (Exception e) { end = "例外: " + e.getMessage(); }
        System.out.println(title);
        System.out.println("    " + end + " / DB に残ったもの " + table);
    }
}
