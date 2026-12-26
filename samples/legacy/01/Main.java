import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

/** Struts 1 の処理の流れをまねる、小さなフロントコントローラー。設定の書き方だけは、本物と同じにしてある */
public class Main {
    // ---- 案件のコードにあたる部分 ----
    static class OrderForm {
        String customer = "";
        String quantity = "";

        /** 入力の検査。文が返れば、input の画面へ戻る */
        String validate() {
            if (customer.isEmpty()) return "顧客名を入れてください";
            return quantity.matches("[0-9]+") ? null : "数量は数字で入れてください";
        }
    }

    // #region action
    static class OrderSaveAction {
        /** 返すのは、画面のファイル名ではなく「結果の名前」。行き先は struts-config.xml にある */
        String execute(OrderForm form) {
            if (Integer.parseInt(form.quantity) > 100) return "stockShort";
            return "success";
        }
    }
    // #endregion action

    // ---- フレームワークにあたる部分 ----
    // #region process
    static void process(Element config, String url, Map<String, String> params) {
        System.out.println("● " + url + " " + params);
        String path = url.replace(".do", "");                         // *.do を、1 つの Servlet が全部受ける
        Element action = find(config, "action", "path", path);
        if (action == null) { step("設定にない", path + " → 404"); return; }
        if (action.hasAttribute("forward")) { step("画面を出すだけ", action.getAttribute("forward")); return; }

        var form = new OrderForm();                                   // 本物は、設定の名前からクラスを探す
        form.customer = params.getOrDefault("customer", "");
        form.quantity = params.getOrDefault("quantity", "");
        step("Form に値を入れる", action.getAttribute("name"));
        String error = form.validate();
        if (error != null) { step("検査で戻る", action.getAttribute("input") + "(" + error + ")"); return; }

        String result = new OrderSaveAction().execute(form);
        step("Action を動かす", action.getAttribute("type") + " → \"" + result + "\"");
        Element forward = find(action, "forward", "name", result);
        step(forward.getAttribute("redirect").equals("true") ? "別のアドレスへ移す" : "画面を出す", forward.getAttribute("path"));
    }
    // #endregion process

    static void step(String what, String detail) { System.out.println("    " + what + ": " + detail); }

    static Element find(Element in, String tag, String attr, String value) {
        var list = in.getElementsByTagName(tag);
        for (int i = 0; i < list.getLength(); i++) {
            var e = (Element) list.item(i);
            if (e.getAttribute(attr).equals(value)) return e;
        }
        return null;
    }

    static Map<String, String> params(String customer, String quantity) {
        var m = new LinkedHashMap<String, String>();
        m.put("customer", customer);
        m.put("quantity", quantity);
        return m;
    }

    // #region shared
    /** Action は 1 つだけ作られ、全員で使い回される。フィールドに持つと、混ざる */
    static class BadAction {
        private String customer;
        void begin(String c) { customer = c; }
        String end() { return customer + " の受注を保存した"; }
    }
    // #endregion shared

    public static void main(String[] args) throws Exception {
        Element config = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(Path.of("struts-config.xml").toFile()).getDocumentElement();
        process(config, "/orderInput.do", Map.of());
        process(config, "/orderSave.do", params("青葉商事", "10"));
        process(config, "/orderSave.do", params("青葉商事", "十"));
        process(config, "/orderSave.do", params("青葉商事", "500"));

        System.out.println("● 2 人が同時に使った(フィールドに持つ Action)");
        var action = new BadAction();
        action.begin("青葉商事");       // A さんの処理が始まり
        action.begin("若松工業");       // 途中で、B さんの処理が始まる
        System.out.println("    A さん: " + action.end());
        System.out.println("    B さん: " + action.end());
    }
}
