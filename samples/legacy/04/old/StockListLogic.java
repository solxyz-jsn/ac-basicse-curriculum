package jp.example.stock;

public class StockListLogic extends BaseLogic {
    protected void doMain() {
        setList("stocks", select("SELSTK01"));
    }
}
