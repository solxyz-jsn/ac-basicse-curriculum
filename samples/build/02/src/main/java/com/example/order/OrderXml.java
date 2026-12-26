package com.example.order;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;

/** 取引先へ送る受注データ(XML)を組み立てる */
public class OrderXml {
    public static String customer(String name) {
        // 前後の空白を除き、& や < を &amp; や &lt; に置き換える
        return "<customer>" + StringEscapeUtils.escapeXml10(StringUtils.strip(name)) + "</customer>";
    }
}
