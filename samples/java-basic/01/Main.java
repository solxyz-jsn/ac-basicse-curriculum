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

/** 支払方法ごとの案内文を返す約束 */
interface PaymentMethod {
    String guidance();
}

class CreditCard implements PaymentMethod {
    private final String last4;

    CreditCard(String last4) { this.last4 = last4; }

    @Override
    public String guidance() {
        return "末尾 " + last4 + " のカードで再決済してください";
    }
}

class ConvenienceStore implements PaymentMethod {
    private final String paymentNumber;

    ConvenienceStore(String paymentNumber) { this.paymentNumber = paymentNumber; }

    @Override
    public String guidance() {
        return "払込番号 " + paymentNumber + " でお支払いください";
    }
}

class DunningService {
    private final Notifier notifier;

    DunningService(Notifier notifier) {   // 実装はコンストラクタで受け取る
        this.notifier = notifier;
    }

    void remind(String customerMail, PaymentMethod method) {
        notifier.send(customerMail, method.guidance());
    }
}
