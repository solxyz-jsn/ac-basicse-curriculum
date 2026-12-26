package com.example.order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrderXmlTest {
    @Test
    @DisplayName("取引先名の & を XML 用に置き換える")
    void customer() {
        assertEquals("<customer>青葉&amp;桜商事</customer>", OrderXml.customer("青葉&桜商事 "));
    }
}
