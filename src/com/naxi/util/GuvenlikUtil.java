package com.naxi.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class GuvenlikUtil {
    public static String sha256(String metin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(metin.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return metin;
        }
    }
}
