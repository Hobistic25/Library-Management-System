package tests;

import common.security.PasswordUtil;
public class TestPassword {
    public static void main(String[] args) throws Exception {

        String password = "Library@123";

        String hashedPassword =
            PasswordUtil.hashPassword(password);

        System.out.println("Password hash:");
        System.out.println(hashedPassword);
        boolean result = PasswordUtil.verifyPassword(
    password, hashedPassword
);

System.out.println("Password verified: " + result);
    }
}

