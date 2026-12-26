package com.example.orders;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 画面の入力欄と 1 対 1。画面に戻すとき、入れた値をそのまま出すために使う */
public class OrderForm {
    @NotBlank(message = "得意先を入力してください")
    @Size(max = 20, message = "得意先は 20 文字以内で入力してください")
    private String customer;

    @NotNull(message = "数量を入力してください")
    @Min(value = 1, message = "数量は 1〜999 で入力してください")
    @Max(value = 999, message = "数量は 1〜999 で入力してください")
    private Integer quantity;

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
