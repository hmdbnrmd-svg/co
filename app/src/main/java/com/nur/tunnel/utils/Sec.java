package com.nur.tunnel.utils;

public class Sec {
    public static String decrypt(String str) {
        return Utils.Parser.parseToString(str.replace(" ", "").replace("\n", ""));
    }
}
