import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class Main {
    private final AuthenticationService service = new AuthenticationService();
    private final BufferedReader input = new BufferedReader(
            new InputStreamReader(System.in, StandardCharsets.UTF_8));

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        while (true) {
            try {
                showMenu();
                String choice = read("Ваш вибір: ");
                switch (choice) {
                    case "1": register(); break;
                    case "2": delete(); break;
                    case "3": authenticate(); break;
                    case "4": addBannedPassword(); break;
                    case "0": System.out.println("Роботу завершено."); return;
                    default: throw new AuthException.InvalidInput("Невідомий пункт меню: " + choice);
                }
            } catch (AuthException error) {
                System.out.println("Помилка: " + error.getMessage());
            } catch (IOException error) {
                System.out.println("Помилка вводу: " + error.getMessage());
                return;
            }
        }
    }

    private void showMenu() {
        System.out.println("\n=== Автентифікація користувачів ===");
        System.out.println("1 — Зареєструвати користувача");
        System.out.println("2 — Видалити користувача");
        System.out.println("3 — Виконати дію (увійти)");
        System.out.println("4 — Додати заборонений пароль");
        System.out.println("0 — Вийти");
    }

    private String read(String prompt) throws IOException {
        System.out.print(prompt);
        String value = input.readLine();
        if (value == null) {
            throw new IOException("кінець вхідних даних");
        }
        return value;
    }

    private void register() throws IOException, AuthException {
        String name = read("Ім’я користувача: ");
        String password = read("Пароль: ");
        service.register(name, password);
        System.out.println("Користувача зареєстровано.");
    }

    private void delete() throws IOException, AuthException {
        String name = read("Ім’я користувача для видалення: ");
        service.delete(name);
        System.out.println("Користувача видалено.");
    }

    private void authenticate() throws IOException, AuthException {
        String name = read("Ім’я користувача: ");
        String password = read("Пароль: ");
        service.authenticate(name, password);
        System.out.println("Користувача автентифіковано. Дію виконано.");
    }

    private void addBannedPassword() throws IOException, AuthException {
        String password = read("Новий заборонений пароль: ");
        service.addBannedPassword(password);
        System.out.println("Пароль додано до списку заборонених.");
    }
}
