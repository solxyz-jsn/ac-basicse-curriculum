package com.example.customers;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerForm {
    private static final String CODE = "コードは C と数字 3 桁で入力してください";
    private static final String NAME = "名前は 1〜20 文字で入力してください";

    @NotNull(message = CODE)
    @Pattern(regexp = "C[0-9]{3}", message = CODE)
    private String code;

    @NotBlank(message = NAME)
    @Size(max = 20, message = NAME)
    private String name;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
