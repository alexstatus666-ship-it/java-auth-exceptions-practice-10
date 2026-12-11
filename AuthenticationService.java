import java.util.Locale;

/** Stores credentials only in fixed-size arrays. */
public final class AuthenticationService {
    private static final int MAX_USERS = 15;
    private final String[] names = new String[MAX_USERS];
    private final String[] passwords = new String[MAX_USERS];
    private String[] bannedPasswords = new String[4];
    private int bannedCount;
    private final String[] forbiddenFragments = {"admin", "pass", "password", "qwerty", "ytrewq"};

    public void register(String name, String password) throws AuthException {
        validateName(name);
        validatePassword(password);
        if (findUser(name) >= 0) {
            throw new AuthException.DuplicateUser("Користувач із таким іменем уже існує.");
        }
        for (int i = 0; i < MAX_USERS; i++) {
            if (names[i] == null) {
                names[i] = name;
                passwords[i] = password;
                return;
            }
        }
        throw new AuthException.UserLimit("Досягнуто межі у 15 користувачів.");
    }

    public void delete(String name) throws AuthException {
        validateName(name);
        int index = findUser(name);
        if (index < 0) {
            throw new AuthException.UserNotFound("Користувача з таким іменем не знайдено.");
        }
        names[index] = null;
        passwords[index] = null;
    }

    public void authenticate(String name, String password) throws AuthException {
        if (name == null || name.isEmpty() || password == null || password.isEmpty()) {
            throw new AuthException.InvalidInput("Ім’я та пароль не можуть бути порожніми.");
        }
        int index = findUser(name);
        if (index < 0 || !passwords[index].equals(password)) {
            throw new AuthException.AuthenticationFailed("Неправильне ім’я користувача або пароль.");
        }
    }

    public void addBannedPassword(String password) throws AuthException {
        if (password == null || password.isEmpty()) {
            throw new AuthException.InvalidInput("Заборонений пароль не може бути порожнім.");
        }
        for (int i = 0; i < bannedCount; i++) {
            if (bannedPasswords[i].equals(password)) {
                throw new AuthException.DuplicateBannedPassword("Цей пароль уже в списку заборонених.");
            }
        }
        for (int i = 0; i < MAX_USERS; i++) {
            if (password.equals(passwords[i])) {
                throw new AuthException.PasswordInUse("Цей пароль уже використовує зареєстрований користувач.");
            }
        }
        if (bannedCount == bannedPasswords.length) {
            String[] expanded = new String[bannedPasswords.length * 2];
            System.arraycopy(bannedPasswords, 0, expanded, 0, bannedCount);
            bannedPasswords = expanded;
        }
        bannedPasswords[bannedCount++] = password;
    }

    private void validateName(String name) throws AuthException.InvalidInput {
        if (name == null || name.length() < 5) {
            throw new AuthException.InvalidInput("Ім’я має містити щонайменше 5 символів.");
        }
        for (int i = 0; i < name.length(); i++) {
            if (Character.isWhitespace(name.charAt(i)) || Character.isSpaceChar(name.charAt(i))) {
                throw new AuthException.InvalidInput("Ім’я не може містити пробільних символів.");
            }
        }
    }

    private void validatePassword(String password) throws AuthException.InvalidInput {
        if (password == null || password.length() < 10) {
            throw new AuthException.InvalidInput("Пароль має містити щонайменше 10 символів.");
        }
        int digits = 0;
        int special = 0;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (c >= '0' && c <= '9') {
                digits++;
            } else if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z') {
                continue;
            } else if (c >= '!' && c <= '~') {
                special++;
            } else {
                throw new AuthException.InvalidInput("Пароль може містити лише латинські літери, цифри та спеціальні ASCII-символи без пробілів.");
            }
        }
        if (special == 0) {
            throw new AuthException.InvalidInput("Пароль має містити хоча б один спеціальний символ.");
        }
        if (digits < 3) {
            throw new AuthException.InvalidInput("Пароль має містити щонайменше 3 цифри.");
        }
        String lower = password.toLowerCase(Locale.ROOT);
        for (String fragment : forbiddenFragments) {
            if (lower.contains(fragment)) {
                throw new AuthException.InvalidInput("Пароль містить заборонене слово: " + fragment + ".");
            }
        }
        for (int i = 0; i < bannedCount; i++) {
            if (password.equals(bannedPasswords[i])) {
                throw new AuthException.InvalidInput("Цей пароль додано до списку заборонених.");
            }
        }
    }

    private int findUser(String name) {
        if (name == null) {
            return -1;
        }
        for (int i = 0; i < MAX_USERS; i++) {
            if (name.equals(names[i])) {
                return i;
            }
        }
        return -1;
    }
}
