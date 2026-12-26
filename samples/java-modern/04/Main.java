public class Main {
    public static void main(String[] args) {
        for (String code : new String[] {"10", "20", "30", "90"}) {
            System.out.println(code + " 古い switch: " + labelWithBug(code)
                    + " / switch 式: " + label(code));
        }

        Payment[] payments = {
                new BankTransfer("みどり銀行", 300_000),
                new BankTransfer("みどり銀行", 1_500_000),
                new CreditCard("1234", 1_500_000),
                new Cash(8_000),
                null};
        for (Payment p : payments) {
            String before = p == null ? "(null は扱えない)" : checkWithInstanceof(p);
            System.out.println(before + " / " + check(p));
        }
    }

    /** Java 8 の switch 文。"20" の break を書き忘れている */
    static String labelWithBug(String code) {
        String label;
        switch (code) {
            case "10":
                label = "受付";
                break;
            case "20":
                label = "出荷準備";
            case "30":
                label = "出荷済";
                break;
            default:
                label = "不明";
        }
        return label;
    }

    /** switch 式。矢印の右だけが動き、値がそのまま返る */
    static String label(String code) {
        return switch (code) {
            case "10" -> "受付";
            case "20" -> "出荷準備";
            case "30" -> "出荷済";
            default -> "不明";
        };
    }

    /** Java 8 の書き方。型を調べ、キャストし、取り出す */
    static String checkWithInstanceof(Payment payment) {
        if (payment instanceof BankTransfer) {
            BankTransfer b = (BankTransfer) payment;
            if (b.amount() >= 1_000_000) {
                return "上長の承認が必要: " + b.bank();
            }
            return "振込: " + b.bank();
        } else if (payment instanceof CreditCard) {
            CreditCard c = (CreditCard) payment;
            return "カード: 末尾 " + c.last4();
        } else if (payment instanceof Cash) {
            return "現金";
        }
        throw new IllegalArgumentException("未対応の支払方法: " + payment);
    }

    /** 型で分け、中身を取り出し、条件も付ける。上から順に調べる */
    static String check(Payment payment) {
        return switch (payment) {
            case null -> "支払方法が未設定";
            case BankTransfer(String bank, int amount) when amount >= 1_000_000 -> "上長の承認が必要: " + bank;
            case BankTransfer(String bank, int amount) -> "振込: " + bank;
            case CreditCard c -> "カード: 末尾 " + c.last4();
            case Cash c -> "現金";
        };
    }
}

sealed interface Payment permits BankTransfer, CreditCard, Cash {}

record BankTransfer(String bank, int amount) implements Payment {}

record CreditCard(String last4, int amount) implements Payment {}

record Cash(int amount) implements Payment {}
