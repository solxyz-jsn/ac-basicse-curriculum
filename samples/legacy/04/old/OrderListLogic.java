package jp.example.order;

public class OrderListLogic extends BaseLogic {
    protected void doMain() {
        setList("orders", select("SELORD01", param("customer")));
        setList("sections", select("SELSEC01"));
    }
}
