import java.util.Map;
import java.util.Optional;

public class Main {
    static final Map<String, Customer> CUSTOMERS = Map.of(
            "C01", new Customer("青葉商事", new Contact("佐藤", "sato@example.com")),
            "C02", new Customer("若松工業", new Contact("田中", null)),  // メール未登録
            "C03", new Customer("港運輸", null));                        // 担当者未登録

    public static void main(String[] args) {
        for (String id : new String[] {"C01", "C02", "C03", "C99"}) {
            System.out.println(id + " null で判定: " + mailWithNull(id)
                    + " / Optional: " + mailWithOptional(id));
        }

        System.out.println("-- orElse は、値があっても引数を先に計算する");
        System.out.println(findMail("C01").orElse(defaultMail()));
        System.out.println("-- orElseGet は、値がないときだけ計算する");
        System.out.println(findMail("C01").orElseGet(Main::defaultMail));

        System.out.println("-- 必ずあるはずの値がないときは、理由を付けて例外にする");
        try {
            find("C99").orElseThrow(() -> new IllegalArgumentException("得意先がありません: C99"));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    /** Java 7 以前の書き方。1 段ごとに null を確かめる */
    static String mailWithNull(String id) {
        Customer customer = CUSTOMERS.get(id);
        if (customer != null) {
            Contact contact = customer.contact();
            if (contact != null) {
                String mail = contact.mail();
                if (mail != null) {
                    return mail;
                }
            }
        }
        return "(宛先なし)";
    }

    static String mailWithOptional(String id) {
        return findMail(id).orElse("(宛先なし)");
    }

    /** map は、途中で値がなくなると、以降を飛ばして空のまま進む */
    static Optional<String> findMail(String id) {
        return find(id)
                .map(Customer::contact)
                .map(Contact::mail);
    }

    /** 見つからないことがある検索は、戻り値を Optional にして呼び出し側に知らせる */
    static Optional<Customer> find(String id) {
        return Optional.ofNullable(CUSTOMERS.get(id));
    }

    static String defaultMail() {
        System.out.println("(代表アドレスを DB から取得)");
        return "info@example.com";
    }
}

record Customer(String name, Contact contact) {}

record Contact(String name, String mail) {}
