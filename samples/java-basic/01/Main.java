import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        new DunningService(new MailNotifier())
                .remind("taro@example.com", new CreditCard("1234"));
        // MAIL to=taro@example.com : 末尾 1234 のカードで再決済してください

        RecordingNotifier fake = new RecordingNotifier();
        new DunningService(fake).remind("hanako@example.com", new ConvenienceStore("9876-5432"));
        System.out.println(fake.sent);
        // [hanako@example.com : 払込番号 9876-5432 でお支払いください]
    }
}

/** 通知手段の約束。督促処理はこのインタフェースだけを知っている */
interface Notifier {
    void send(String to, String message);
}

/** 本番用:メールで送る(ここでは送信の代わりに出力する) */
class MailNotifier implements Notifier {
    @Override
    public void send(String to, String message) {
        System.out.println("MAIL to=" + to + " : " + message);
    }
}

/** テスト用:送ったつもりの内容を記録するだけ */
class RecordingNotifier implements Notifier {
    final List<String> sent = new ArrayList<>();

    @Override
    public void send(String to, String message) {
        sent.add(to + " : " + message);
    }
}

/** 支払方法。許可した 3 種類以外は作れない */
sealed interface PaymentMethod permits CreditCard, BankTransfer, ConvenienceStore {}
record CreditCard(String last4) implements PaymentMethod {}
record BankTransfer(String accountName) implements PaymentMethod {}
record ConvenienceStore(String paymentNumber) implements PaymentMethod {}

class DunningService {
    private final Notifier notifier;

    DunningService(Notifier notifier) {   // 実装はコンストラクタで受け取る
        this.notifier = notifier;
    }

    void remind(String customerMail, PaymentMethod method) {
        notifier.send(customerMail, guidance(method));
    }

    static String guidance(PaymentMethod method) {
        return switch (method) {          // 全種類を網羅していれば default は不要
            case CreditCard c       -> "末尾 " + c.last4() + " のカードで再決済してください";
            case BankTransfer b     -> "振込名義「" + b.accountName() + "」でお振り込みください";
            case ConvenienceStore s -> "払込番号 " + s.paymentNumber() + " でお支払いください";
        };
    }
}
