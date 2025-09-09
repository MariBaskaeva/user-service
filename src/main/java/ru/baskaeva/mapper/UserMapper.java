package ru.baskaeva.mapper;

import ru.baskaeva.dto.UserCreateDTO;
import ru.baskaeva.dto.UserDTO;
import ru.baskaeva.dto.UserUpdateDTO;
import ru.baskaeva.entity.User;

public class UserMapper {

    public static UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }

        return new UserDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getCreatedAt()
        );
    }

    public static User toEntity(UserCreateDTO userCreateDTO) {
        if (userCreateDTO == null) {
            return null;
        }

        return User.builder()
                .name(userCreateDTO.getName())
                .email(userCreateDTO.getEmail())
                .age(userCreateDTO.getAge())
                .build();
    }

    public static User toEntity(UserUpdateDTO userUpdateDTO) {
        if (userUpdateDTO == null) {
            return null;
        }

        return User.builder()
                .name(userUpdateDTO.getName())
                .email(userUpdateDTO.getEmail())
                .age(userUpdateDTO.getAge())
                .build();
    }

    public static User toEntity(UserDTO userDTO) {
        if (userDTO == null) {
            return null;
        }

        return User.builder()
                .id(userDTO.getId())
                .name(userDTO.getName())
                .email(userDTO.getEmail())
                .age(userDTO.getAge())
                .createdAt(userDTO.getCreatedAt())
                .build();
    }

    public static void updateEntityFromDTO(UserDTO userDTO, User user) {
        if (userDTO == null || user == null) {
            return;
        }

        if(userDTO.getName() != null)
            user.setName(userDTO.getName());
        if(userDTO.getEmail() != null)
            user.setEmail(userDTO.getEmail());
        if(userDTO.getAge() != null)
            user.setAge(userDTO.getAge());
    }
}