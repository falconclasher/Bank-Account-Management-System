package service;

import exception.AuthenticationException;
import util.SecurityUtil;

/** Admin login with hashed password and a limit of failed attempts. */
public class AuthService {
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASSWORD_HASH = SecurityUtil.hash("admin123");
    public static final int MAX_ATTEMPTS = 3;

    private int failedAttempts = 0;

    public void login(String username, String password) throws AuthenticationException {
        if (failedAttempts >= MAX_ATTEMPTS) {
            throw new AuthenticationException("Too many failed attempts. Please restart the application.");
        }
        boolean ok = ADMIN_USER.equals(username.trim())
                && ADMIN_PASSWORD_HASH.equals(SecurityUtil.hash(password));
        if (!ok) {
            failedAttempts++;
            int left = MAX_ATTEMPTS - failedAttempts;
            throw new AuthenticationException(left > 0
                    ? "Wrong username or password. Attempts left: " + left
                    : "Too many failed attempts. Please restart the application.");
        }
        failedAttempts = 0;
    }

    public boolean isLocked() {
        return failedAttempts >= MAX_ATTEMPTS;
    }
}
