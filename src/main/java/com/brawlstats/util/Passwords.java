package com.brawlstats.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class Passwords {
    private Passwords() {}

    public static String hash(String password) {
        BCryptPasswordEncoder bCrypt = new BCryptPasswordEncoder();
        return bCrypt.encode(password);
    }

    public static boolean verify(String password, String hash) {
        try {
            BCryptPasswordEncoder bCrypt = new BCryptPasswordEncoder();
            return bCrypt.matches(password, hash);
        } catch (RuntimeException e) {
            return false;
        }
    }

}
