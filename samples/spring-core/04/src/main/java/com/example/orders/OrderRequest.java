package com.example.orders;

/** 登録と変更で、利用者から受け取る項目。番号(id)は含めない */
public record OrderRequest(String customer, int quantity) {
}
