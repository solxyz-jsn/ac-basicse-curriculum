package jp.example.order;

public class UrgentMailLogic extends BaseLogic {
    protected void doMain() {
        setList("to", select("SELUSR01"));
        String id = "INS" + "LOG01";
        update(id, param("customer"));
    }
}
