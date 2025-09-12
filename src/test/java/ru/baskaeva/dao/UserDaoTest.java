package ru.baskaeva.dao;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.baskaeva.entity.User;

import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
public class UserDaoTest {
    private static UserDao userDao;
    @Container
    private static final PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("users")
            .withUsername("user")
            .withPassword("pass");

    @Test
    void test() {
        assertTrue(postgreSQLContainer.isRunning());
    }

    @BeforeAll
    static void setUp() {
        var properties = new Properties();
        properties.setProperty("jakarta.persistence.jdbc.url", postgreSQLContainer.getJdbcUrl());
        properties.setProperty("jakarta.persistence.jdbc.user", postgreSQLContainer.getUsername());
        properties.setProperty("jakarta.persistence.jdbc.password", postgreSQLContainer.getPassword());
        final StandardServiceRegistry registry =
                new StandardServiceRegistryBuilder()
                        .applySettings(properties)
                        .build();

        SessionFactory sessionFactory;
        try {
            sessionFactory = new MetadataSources(registry)
                    .addAnnotatedClass(User.class)
                    .buildMetadata()
                    .buildSessionFactory();
        }
        catch (Exception e) {
            StandardServiceRegistryBuilder.destroy(registry);
            throw new RuntimeException(e.getMessage());
        }
        userDao = new UserDaoImpl(sessionFactory);
    }

    @AfterEach
    void tearDown() {
        userDao.deleteAll();
    }

    @Test
    void saveUserTest() {
        var testUser = User.builder()
                .name("Mari")
                .email("mari@mail.ru")
                .age(24)
                .createdAt(LocalDateTime.now())
                .build();
        var user = userDao.save(testUser);

        assertNotNull(user.getId());
        assertNotNull(user.getCreatedAt());
        assertEquals(testUser.getId(), user.getId());
        assertEquals(testUser.getName(), user.getName());
        assertEquals(testUser.getEmail(), user.getEmail());
        assertEquals(testUser.getAge(), user.getAge());
    }

    @Test
    void findWhenUserExistsTest() {
        var testUser = User.builder()
                .name("Mari")
                .email("mari@mail.ru")
                .age(24)
                .createdAt(LocalDateTime.now())
                .build();
        var user = userDao.save(testUser);

        var actual = userDao.findById(user.getId());

        assertTrue(actual.isPresent());
        assertEquals(testUser.getId(), actual.get().getId());
        assertEquals(testUser.getName(), actual.get().getName());
        assertEquals(testUser.getEmail(), actual.get().getEmail());
        assertEquals(testUser.getAge(), actual.get().getAge());
    }

    @Test
    void findWhenUserNotExistsTest() {
        assertFalse(userDao.findById(1L).isPresent());
    }

    @Test
    void updateUserTest() {
        var testUser = User.builder()
                .name("Mari")
                .email("mari@mail.ru")
                .age(24)
                .createdAt(LocalDateTime.now())
                .build();
        var user = userDao.save(testUser);

        user.setName("Mari Updated");
        user.setEmail("baskaeva@mail.ru");
        var updatedUser = userDao.update(user);

        assertEquals("Mari Updated", updatedUser.getName());
        assertEquals("baskaeva@mail.ru", updatedUser.getEmail());
    }

    @Test
    void deleteUserTest() {
        var testUser = User.builder()
                .name("Mari")
                .email("mari@mail.ru")
                .age(24)
                .createdAt(LocalDateTime.now())
                .build();
        var user = userDao.save(testUser);

        var userBeforeDelete = userDao.findById(user.getId());
        assertTrue(userBeforeDelete.isPresent());

        userDao.delete(user.getId());

        var userAfterDelete = userDao.findById(user.getId());
        assertFalse(userAfterDelete.isPresent());
    }
}
