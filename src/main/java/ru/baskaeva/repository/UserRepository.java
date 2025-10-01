package ru.baskaeva.repository;

import org.springframework.data.repository.CrudRepository;
import ru.baskaeva.entity.User;

public interface UserRepository extends CrudRepository<User, Long> {
}
