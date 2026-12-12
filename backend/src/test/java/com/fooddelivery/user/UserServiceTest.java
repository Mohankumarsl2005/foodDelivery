package com.fooddelivery.user;

import com.fooddelivery.user.dto.UserRegistrationRequest;
import com.fooddelivery.user.dto.UserResponse;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;
import com.fooddelivery.user.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserRegistrationRequest request() {
        return new UserRegistrationRequest(
                "Asha Rao", "asha@example.com", "password123", "+91 98765 43210");
    }

    @Test
    void registerUser_shouldCreateCustomerWithEncodedPassword() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserResponse response = userService.registerUser(request());

        assertEquals("asha@example.com", response.email());
        assertEquals(User.Role.CUSTOMER, response.role());
        assertTrue(response.enabled());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("$2a$encoded", captor.getValue().getPassword());
    }

    @Test
    void registerUser_shouldRejectDuplicateEmail() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.registerUser(request()));

        assertEquals(409, ex.getStatusCode().value());
        verify(userRepository, never()).save(any());
    }

    @Test
    void createRestaurantOwner_shouldAssignOwnerRole() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(2L);
            return u;
        });

        UserResponse response = userService.createRestaurantOwner(request());

        assertEquals(User.Role.RESTAURANT_OWNER, response.role());
    }

    @Test
    void getCurrentUser_shouldReturnProfile() {
        User user = new User();
        user.setId(9L);
        user.setName("Asha");
        user.setEmail("asha@example.com");
        user.setPassword("x");
        user.setRole(User.Role.CUSTOMER);
        user.setEnabled(true);

        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));

        assertEquals("asha@example.com", userService.getCurrentUser("asha@example.com").email());
    }
}
