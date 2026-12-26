import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 出荷案内の作成。Java 8 の書き方で動いているプログラム */
public class Main {
    static final List<String> LINES = Arrays.asList(
            "S001,若松工業,tanaka@example.com,T,P01,3",
            "S002,青葉商事,,T,P02,1",
            "s001,若松工業,tanaka@example.com,T,P01,3",
            "S003,港運輸,ito@example.com,Y,P03,2",
            "S004,若松工業,tanaka@example.com,M,P02,5",
            "S005,青葉商事,,X,P01,4");

    public static void main(String[] args) {
        List<Shipment> shipments = load(LINES);
        System.out.println("出荷 " + shipments.size() + " 件");

        for (Map.Entry<String, Integer> e : quantityByCustomer(shipments).entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }

        List<String> targets = mailTargets(shipments);
        targets.add("shipping@example.com");
        System.out.println(targets);

        for (Shipment s : shipments) {
            System.out.println("----");
            System.out.println(notice(s));
        }
    }

    static List<Shipment> load(List<String> lines) {
        Set<Shipment> seen = new HashSet<Shipment>();
        List<Shipment> result = new ArrayList<Shipment>();
        for (String line : lines) {
            String[] c = line.split(",");
            Shipment s = new Shipment(c[0], c[1], c[2].isEmpty() ? null : c[2],
                    c[3], c[4], Integer.parseInt(c[5]));
            if (seen.add(s)) {
                result.add(s);
            }
        }
        return result;
    }

    static Map<String, Integer> quantityByCustomer(List<Shipment> shipments) {
        Map<String, Integer> totals = new LinkedHashMap<String, Integer>();
        for (Shipment s : shipments) {
            Integer current = totals.get(s.getCustomer());
            totals.put(s.getCustomer(), current == null ? s.getQuantity() : current + s.getQuantity());
        }
        return totals;
    }

    static List<String> mailTargets(List<Shipment> shipments) {
        List<String> mails = new ArrayList<String>();
        for (Shipment s : shipments) {
            if (s.getMail() != null && !mails.contains(s.getMail())) {
                mails.add(s.getMail());
            }
        }
        return mails;
    }

    static String carrierName(String code) {
        String name;
        switch (code) {
            case "T":
                name = "トラック便";
                break;
            case "Y":
            case "M":
                name = "宅配便";
                break;
            default:
                name = "未定";
        }
        return name;
    }

    static String notice(Shipment s) {
        String to = s.getMail();
        if (to == null) {
            to = "(電話で連絡)";
        }
        return "宛先: " + to + "\n"
                + s.getCustomer() + " 御中\n"
                + "\n"
                + "  出荷番号: " + s.getId() + "\n"
                + "  商品: " + s.getProduct() + " × " + s.getQuantity() + "\n"
                + "  配送: " + carrierName(s.getCarrier());
    }
}

class Shipment {
    private final String id;
    private final String customer;
    private final String mail;
    private final String carrier;
    private final String product;
    private final int quantity;

    Shipment(String id, String customer, String mail, String carrier, String product, int quantity) {
        this.id = id;
        this.customer = customer;
        this.mail = mail;
        this.carrier = carrier;
        this.product = product;
        this.quantity = quantity;
    }

    String getId() { return id; }
    String getCustomer() { return customer; }
    String getMail() { return mail; }
    String getCarrier() { return carrier; }
    String getProduct() { return product; }
    int getQuantity() { return quantity; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Shipment)) {
            return false;
        }
        return id.equalsIgnoreCase(((Shipment) o).id);
    }

    @Override
    public int hashCode() {
        return id.toUpperCase().hashCode();
    }
}
