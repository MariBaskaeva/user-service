package ru.baskaeva.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.baskaeva.dto.UserCreateDTO;
import ru.baskaeva.dto.UserDTO;
import ru.baskaeva.dto.UserUpdateDTO;
import ru.baskaeva.exceptions.UserNotFoundException;
import ru.baskaeva.mapper.UserMapper;
import ru.baskaeva.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;

    @Override
    public UserDTO save(UserCreateDTO userCreateDTO) {
        var entity = UserMapper.toEntity(userCreateDTO);
        var user = userRepository.save(entity);
        log.info("Пользователь создан {}", user);
        return UserMapper.toDTO(user);
    }

    @Override
    public UserDTO findById(Long id) {
        return userRepository.findById(id)
                .map(UserMapper::toDTO)
                .orElseThrow(UserNotFoundException::new);
    }

    @Override
    public UserDTO update(Long id, UserUpdateDTO userUpdateDTO) {
        var user = userRepository.findById(id)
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
        var updated = userRepository.save(user);
        log.info("Обновлены данные пользователя с id: {}", id);
        return UserMapper.toDTO(updated);
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
        log.info("Пользователь с id = {} удалён.", id);
    }
}

