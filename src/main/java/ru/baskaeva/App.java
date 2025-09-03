package ru.baskaeva;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import ru.baskaeva.dao.UserDaoImpl;
import ru.baskaeva.dto.UserCreateDTO;
import ru.baskaeva.dto.UserDTO;
import ru.baskaeva.dto.UserUpdateDTO;
import ru.baskaeva.services.UserService;
import ru.baskaeva.services.UserServiceImpl;

import java.util.Scanner;

public class App {
    private static final Logger LOGGER = LogManager.getLogger(App.class);
    private static final UserService userService;
    private static final Scanner scanner = new Scanner(System.in);

    static {
        final StandardServiceRegistry registry =
                new StandardServiceRegistryBuilder()
                        .build();
        SessionFactory sessionFactory;
        try {
            sessionFactory = new MetadataSources(registry)
                    .addAnnotatedClass(ru.baskaeva.entity.User.class)
                    .buildMetadata()
                    .buildSessionFactory();
        }
        catch (Exception e) {
            StandardServiceRegistryBuilder.destroy(registry);
            throw new RuntimeException(e.getMessage());
        }
        var userDao = new UserDaoImpl(sessionFactory);
        userService = new UserServiceImpl(userDao);
    }

    public static void main(String[] args) {
        LOGGER.info("Starting User Service Application");
        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = getIntInput("Выберите операцию: ");
                switch (choice) {
                    case 1 -> createUser();
                    case 2 -> getUserById();
                    case 3 -> updateUser();
                    case 4 -> deleteUser();
                    case 0 -> running = false;
                    default -> System.out.println("Неверный выбор. Попробуйте снова.");
                }
                if (running) {
                    System.out.println("\nНажмите Enter для продолжения...");
                    scanner.nextLine();
                    clearConsole();
                }
            }
        } catch (Exception e) {
            LOGGER.error("Application error: {}", e.getMessage());
            System.out.println("Произошла ошибка: " + e.getMessage());
        } finally {
            scanner.close();
            LOGGER.info("Application stopped");
        }
    }

    private static void printMenu() {
        System.out.println("\n=== User Service Menu ===");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Найти пользователя по ID");
        System.out.println("3. Обновить пользователя");
        System.out.println("4. Удалить пользователя");
        System.out.println("0. Выход");
    }

    private static void createUser() {
        System.out.println("\n--- Создание пользователя ---");
        String name = getStringInput("Имя: ");
        String email = getStringInput("Email: ");
        int age = getIntInput("Возраст: ");
        try {
            UserCreateDTO userCreateDTO = new UserCreateDTO(name, email, age);
            var user = userService.save(userCreateDTO);
            System.out.println("Пользователь создан: " + user);
        } catch (Exception e) {
            System.out.println("Ошибка при создании пользователя: " + e.getMessage());
            LOGGER.error("Error creating user: {}", e.getMessage());
        }
    }

    private static void getUserById() {
        System.out.println("\n--- Поиск пользователя по ID ---");
        Long id = getLongInput("Введите ID пользователя: ");
        try {
            UserDTO user = userService.findById(id);
            System.out.println("Найден пользователь: " + user);
        } catch (Exception e) {
            System.out.println("Ошибка при поиске пользователя: " + e.getMessage());
            LOGGER.error("Error finding user by ID {}: {}", id, e.getMessage());
        }
    }

    private static void updateUser() {
        System.out.println("\n--- Обновление пользователя ---");
        Long id = getLongInput("Введите ID пользователя для обновления: ");
        try {
            UserDTO userDTO = userService.findById(id);
            UserUpdateDTO updateDTO = new UserUpdateDTO();
            System.out.println("Текущие данные пользователя:");
            System.out.println(userDTO);
            System.out.println();
            String name = getStringInput("Новое имя (оставьте пустым чтобы не менять): ");
            if (!name.isEmpty()) {
                updateDTO.setName(name);
            }
            String email = getStringInput("Новый email (оставьте пустым чтобы не менять): ");
            if (!email.isEmpty()) {
                updateDTO.setEmail(email);
            }
            String ageInput = getStringInput("Новый возраст (оставьте пустым чтобы не менять): ");
            if (!ageInput.isEmpty()) {
                try {
                    updateDTO.setAge(Integer.parseInt(ageInput));
                } catch (NumberFormatException e) {
                    System.out.println("Неверный формат возраста, поле не будет обновлено");
                }
            }
            if (updateDTO.getName() != null || updateDTO.getEmail() != null || updateDTO.getAge() != null) {
                userService.update(id, updateDTO);
                System.out.println("Пользователь обновлен");
                UserDTO updatedUser = userService.findById(id);
                System.out.println("Обновленные данные: " + updatedUser);
            } else {
                System.out.println("Не указано ни одного поля для обновления");
            }
        } catch (Exception e) {
            System.out.println("Ошибка при обновлении пользователя: " + e.getMessage());
            LOGGER.error("Error updating user with ID {}: {}", id, e.getMessage());
        }
    }

    private static void deleteUser() {
        System.out.println("\n--- Удаление пользователя ---");
        Long id = getLongInput("Введите ID пользователя для удаления: ");

        try {
            UserDTO user = userService.findById(id);
            System.out.println("Вы действительно хотите удалить пользователя: " + user);
            String confirmation = getStringInput("Введите 'yes' для подтверждения: ");

            if ("yes".equalsIgnoreCase(confirmation)) {
                userService.delete(id);
                System.out.println("Пользователь с ID " + id + " удален");
            } else {
                System.out.println("Удаление отменено");
            }
        } catch (Exception e) {
            System.out.println("Ошибка при удалении пользователя: " + e.getMessage());
            LOGGER.error("Error deleting user with ID {}: {}", id, e.getMessage());
        }
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Неверный формат числа. Попробуйте снова.");
            }
        }
    }

    private static Long getLongInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Неверный формат числа. Попробуйте снова.");
            }
        }
    }

    private static void clearConsole() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                new ProcessBuilder("clear").inheritIO().start().waitFor();
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
}