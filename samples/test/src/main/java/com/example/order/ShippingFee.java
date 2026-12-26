package com.example.order;

public final class ShippingFee {
    private ShippingFee() {}

    /** 送料(円)。5,000 円以上は無料、離島は 1,000 円加算 */
    public static int calculate(int subtotal, boolean remoteIsland) {
        int fee = 500;
        if (subtotal >= 5000) {
            fee = 0;
        }
        if (remoteIsland) {
            fee += 1000;
        }
        return fee;
    }
}
