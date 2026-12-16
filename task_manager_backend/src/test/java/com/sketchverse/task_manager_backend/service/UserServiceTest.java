package com.sketchverse.task_manager_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sketchverse.task_manager_backend.dto.UserRequestDTO;
import com.sketchverse.task_manager_backend.dto.UserResponseDTO;
import com.sketchverse.task_manager_backend.exception.UserAlreadyExistsException;
import com.sketchverse.task_manager_backend.mapper.UserMapper;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.repository.UserRepo;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTService jwtService;

    @InjectMocks
    private UserService userService;

    @Test
    void createUserMapsAndSavesNewUserAndReturnsResponseWithGeneratedId() {
        UserRequestDTO request = new UserRequestDTO("Ada", "ada@gmail.com", "test-password");
        User mappedUser = user("Ada", "ada@gmail.com", null);
        User savedUser = user("Ada", "ada@gmail.com", 42L);
        UserResponseDTO expectedResponse = new UserResponseDTO(42L, "Ada", "ada@gmail.com");

        when(userRepo.findByEmail("ada@gmail.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("test-password")).thenReturn("hashed-password");
        when(userMapper.mapUserRequestToUser(request)).thenReturn(mappedUser);
        when(userRepo.save(mappedUser)).thenReturn(savedUser);
        when(userMapper.mapUserToUserResponseDTO(savedUser)).thenReturn(expectedResponse);

        UserResponseDTO actualResponse = userService.createUser(request);

        assertEquals(42L, actualResponse.getUserId());
        assertEquals("Ada", actualResponse.getUsername());
        // the password must be hashed before the request is mapped and saved
        assertEquals("hashed-password", request.getPassword());

        ArgumentCaptor<User> savedUserCaptor = ArgumentCaptor.forClass(User.class);
        InOrder inOrder = inOrder(userRepo, userMapper);
        inOrder.verify(userRepo).findByEmail("ada@gmail.com");
        inOrder.verify(userMapper).mapUserRequestToUser(request);
        inOrder.verify(userRepo).save(savedUserCaptor.capture());
        inOrder.verify(userMapper).mapUserToUserResponseDTO(savedUser);

        assertEquals("Ada", savedUserCaptor.getValue().getUsername());
        assertEquals("ada@gmail.com", savedUserCaptor.getValue().getEmail());
        assertEquals(42L, savedUser.getUserId());
    }

    @Test
    void createUserThrowsWhenEmailAlreadyExists() {
        UserRequestDTO request = new UserRequestDTO("Ada", "ada@gmail.com", "test-password");
        when(userRepo.findByEmail("ada@gmail.com")).thenReturn(Optional.of(user("Ada", "ada@gmail.com", 42L)));

        UserAlreadyExistsException exception = assertThrows(
                UserAlreadyExistsException.class,
                () -> userService.createUser(request));

        assertEquals("User already exists!", exception.getMessage());
        verify(userRepo).findByEmail("ada@gmail.com");
        verifyNoInteractions(userMapper, passwordEncoder);
    }

    @Test
    void createUserWithNullRequestCurrentlyThrowsNullPointerExceptionBeforeInteractions() {
        assertThrows(NullPointerException.class, () -> userService.createUser(null));

        verifyNoInteractions(userRepo, userMapper, passwordEncoder);
    }

    private static User user(String username, String email, Long userId) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setUserId(userId);
        return user;
    }
}
