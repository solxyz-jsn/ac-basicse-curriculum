package com.example.orders;

import java.util.ArrayList;
import java.util.List;

/** 一覧に出す 1 件。受注番号と、商品の名前 */
public class OrderView {
    private String orderNo;
    private List<String> products = new ArrayList<>();

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public void setProducts(List<String> products) {
        this.products = products;
    }

    @Override
    public String toString() {
        return orderNo + " " + products;
    }
}
