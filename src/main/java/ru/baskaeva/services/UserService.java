package ru.baskaeva.services;

import ru.baskaeva.dto.UserCreateDTO;
import ru.baskaeva.dto.UserDTO;
import ru.baskaeva.dto.UserUpdateDTO;

public interface UserService {
    UserDTO save(UserCreateDTO userCreateDTO);

    UserDTO findById(Long id);

    UserDTO update(Long id, UserUpdateDTO userUpdateDTO);

    void delete(Long id);
}