/** Checked exceptions for expected authentication errors. */
public abstract class AuthException extends Exception {
    protected AuthException(String message) {
        super(message);
    }

    public static final class InvalidInput extends AuthException {
        public InvalidInput(String message) { super(message); }
    }
    public static final class DuplicateUser extends AuthException {
        public DuplicateUser(String message) { super(message); }
    }
    public static final class UserLimit extends AuthException {
        public UserLimit(String message) { super(message); }
    }
    public static final class UserNotFound extends AuthException {
        public UserNotFound(String message) { super(message); }
    }
    public static final class AuthenticationFailed extends AuthException {
        public AuthenticationFailed(String message) { super(message); }
    }
    public static final class DuplicateBannedPassword extends AuthException {
        public DuplicateBannedPassword(String message) { super(message); }
    }
    public static final class PasswordInUse extends AuthException {
        public PasswordInUse(String message) { super(message); }
    }
}
