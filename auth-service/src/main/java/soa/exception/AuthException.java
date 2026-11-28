package soa.exception;

/** Thrown for business-rule violations in authentication flows (not security denials). */
public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
