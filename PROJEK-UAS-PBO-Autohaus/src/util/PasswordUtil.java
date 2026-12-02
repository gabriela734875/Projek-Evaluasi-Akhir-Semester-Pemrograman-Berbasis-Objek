package util;

import org.mindrot.jbcrypt.BCrypt;

// jBCrypt agar hashing password terpusat di satu tempat
public class PasswordUtil {
    private static final int LOG_ROUNDS = 12; // work factor = 2^12 (default jBCrypt = 10)

    // Mengubah password teks asli menjadi hash BCrypt (60 karakter, sudah memuat salt)
    public static String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(LOG_ROUNDS));
    }

    // Mencocokkan password yang diketik dengan hash di database
    public static boolean verify(String plain, String hashed) {
        if (plain == null || hashed == null) return false;
        try {
            return BCrypt.checkpw(plain, hashed);
        } catch (IllegalArgumentException e) {
            return false; // isi kolom password bukan hash BCrypt yang valid
        }
    }
}
