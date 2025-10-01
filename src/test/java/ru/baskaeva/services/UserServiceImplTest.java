package ru.baskaeva.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.baskaeva.dto.UserCreateDTO;
import ru.baskaeva.dto.UserDTO;
import ru.baskaeva.dto.UserUpdateDTO;
import ru.baskaeva.entity.User;
import ru.baskaeva.exceptions.UserNotFoundException;
import ru.baskaeva.mapper.UserMapper;
import ru.baskaeva.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @InjectMocks
    private UserServiceImpl userService;
    @Mock
    UserRepository repository;
    private User testUser;
    private UserCreateDTO testUserCreateDTO;
    private UserUpdateDTO testUserUpdateDTO;
    private UserDTO testUserDTO;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .name("Mari")
                .email("mari@mail.ru")
                .age(24)
                .createdAt(LocalDateTime.now())
                .build();
        testUserCreateDTO = UserCreateDTO.builder()
                .name("Mari")
                .email("mari@mail.ru")
                .age(24)
                .build();

        testUserUpdateDTO = UserUpdateDTO.builder()
                .name("Mari Updated")
                .email("mari@gmail.com")
                .age(30)
                .build();

        testUserDTO = UserMapper.toDTO(testUser);
    }

    @Test
    public void createUserSuccessTest() {
        when(repository.save(any())).thenReturn(testUser);

        var result = userService.save(testUserCreateDTO);

        assertNotNull(result.getId());
        assertNotNull(result.getCreatedAt());
        assertEquals(testUserCreateDTO.getName(), result.getName());
        assertEquals(testUserCreateDTO.getEmail(), result.getEmail());
        assertEquals(testUserCreateDTO.getAge(), result.getAge());
    }

    @Test
    public void getUserSuccessTest() {
        when(repository.findById(any())).thenReturn(Optional.of(testUser));

        var actual = userService.findById(testUserDTO.getId());

        assertEquals(testUserDTO, actual);
    }

    @Test
    public void getNonexistentUserNotFoundTest() {
        assertThrows(UserNotFoundException.class, () -> userService.findById(1L));
    }

    @Test
    public void updateUserSuccessTest() {
        when(repository.findById(any())).thenReturn(Optional.of(testUser));
        when(repository.save(any())).thenReturn(testUser);

        var actual = userService.update(testUser.getId(), testUserUpdateDTO);

        assertEquals(testUserUpdateDTO.getName(), actual.getName());
        assertEquals(testUserUpdateDTO.getEmail(), actual.getEmail());
        assertEquals(testUserUpdateDTO.getAge(), actual.getAge());
    }

    @Test
    public void updateNonExistentUserNotFoundTest() {
        assertThrows(UserNotFoundException.class, () -> userService.update(1L, UserUpdateDTO.builder().build()));
    }

    @Test
    public void deleteUserSuccessTest() {
        userService.delete(testUser.getId());
        verify(repository, times(1)).deleteById(any());
    }
}
