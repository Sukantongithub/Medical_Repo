package com.hospital.hrms.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String hashPassword(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    public static boolean matches(String rawPassword, String hashedPassword) {
        return rawPassword != null && hashedPassword != null && BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
