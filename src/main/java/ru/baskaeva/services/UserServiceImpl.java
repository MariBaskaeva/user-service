package ru.baskaeva.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.baskaeva.dao.UserDao;
import ru.baskaeva.dto.UserCreateDTO;
import ru.baskaeva.dto.UserDTO;
import ru.baskaeva.dto.UserUpdateDTO;
import ru.baskaeva.exceptions.UserNotFoundException;
import ru.baskaeva.mapper.UserMapper;

import java.time.LocalDateTime;

public class UserServiceImpl implements UserService{
    private static final Logger LOGGER = LogManager.getLogger(UserServiceImpl.class);
    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDTO save(UserCreateDTO userCreateDTO) {
        var entity = UserMapper.toEntity(userCreateDTO);
        entity.setCreatedAt(LocalDateTime.now());
        var user = userDao.save(entity);
        LOGGER.info("Пользователь создан {}", user);
        return UserMapper.toDTO(user);
    }

    @Override
    public UserDTO findById(Long id) {
        return userDao.findById(id)
                .map(UserMapper::toDTO)
                .orElseThrow(UserNotFoundException::new);
    }

    @Override
    public UserDTO update(Long id, UserUpdateDTO userUpdateDTO) {
        var user = userDao.findById(id)
                .orElseThrow(UserNotFoundException::new);

        if(userUpdateDTO.getName() != null) {
            user.setName(userUpdateDTO.getName());
        }
        if(userUpdateDTO.getEmail() != null) {
            user.setEmail(userUpdateDTO.getEmail());
        }
        if(userUpdateDTO.getAge() != null) {
            user.setAge(userUpdateDTO.getAge());
        }
        var updated = userDao.update(user);
        LOGGER.info("Обновлены данные пользователя с id: {}", id);
        return UserMapper.toDTO(updated);
    }

    @Override
    public void delete(Long id) {
        userDao.delete(id);
        LOGGER.info("Пользователь с id = {} удалён.", id);
    }
}

