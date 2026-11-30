package common.security;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    public static String hashPassword(String password)
            throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        KeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            salt,
            210000,
            256
        );

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return Base64.getEncoder().encodeToString(salt)
            + ":" +
            Base64.getEncoder().encodeToString(hash);
    }
    
public static boolean verifyPassword(String password, String storedValue)
        throws Exception {

    String[] parts = storedValue.split(":");

    byte[] salt = java.util.Base64.getDecoder()
            .decode(parts[0]);

    byte[] expectedHash = java.util.Base64.getDecoder()
            .decode(parts[1]);

    javax.crypto.spec.PBEKeySpec spec =
            new javax.crypto.spec.PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    210000,
                    256
            );

    javax.crypto.SecretKeyFactory factory =
            javax.crypto.SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
            );

    byte[] actualHash = factory.generateSecret(spec).getEncoded();

    return java.security.MessageDigest.isEqual(
            expectedHash, actualHash
    );
}
}

