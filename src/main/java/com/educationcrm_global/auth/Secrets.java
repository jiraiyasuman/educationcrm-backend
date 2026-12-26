package com.educationcrm_global.auth;

import java.nio.charset.StandardCharsets;

import java.security.*;
import java.util.*;

import com.educationcrm_global.util.CustomFormValidator;

public final class Secrets {
    private static final SecureRandom RNG = new SecureRandom();
    private Secrets() {}
    public static String resetToken() {
        byte[] random = new byte[32]; RNG.nextBytes(random);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(random);
    }
    public static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
    }
    public static boolean validPassword(String value) {
        return CustomFormValidator.isValidNewPassword(value);
    }
}
