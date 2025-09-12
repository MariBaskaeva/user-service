package ru.baskaeva.dao;

import ru.baskaeva.entity.User;

import java.util.Optional;

public interface UserDao {
    Optional<User> findById(Long id);
    User save(User user);
    User update(User user);
    void delete(Long id);
    void deleteAll();
}
