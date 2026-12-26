package jp.example.order;

public class OrderEntryLogic extends BaseLogic {
    protected void doMain() {
        update("INSORD01", param("customer"), param("amount"));
        update("UPDSTK01", param("item"), param("quantity"));
        if ("1".equals(param("urgent"))) {
            callLogic("jp.example.order.UrgentMailLogic");
        }
    }
}
