package com.budget.service;

import com.budget.dto.LoginRequest;
import com.budget.dto.RegisterRequest;
import com.budget.entity.User;
import com.budget.repository.UserRepository;
import com.budget.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final AuthenticationManager authentication = mock(AuthenticationManager.class);
    private final JwtService jwt = mock(JwtService.class);
    private final AuthService service = new AuthService(users, encoder, authentication, jwt);

    @Test
    void registrationStoresOnlyTheEncodedPassword() {
        when(users.existsByEmailIgnoreCase("student@example.com")).thenReturn(false);
        when(encoder.encode("classroom-password-123")).thenReturn("$2a$12$encoded-value");
        when(users.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
        when(jwt.createToken(any(User.class))).thenReturn("signed-token");
        when(jwt.getTokenTtlSeconds()).thenReturn(3600L);

        var result = service.register(new RegisterRequest("Student@Example.com", "classroom-password-123", "Student"));

        assertEquals("student@example.com", result.email());
        assertEquals("signed-token", result.accessToken());
        verify(encoder).encode("classroom-password-123");
        verify(users).save(argThat(user -> user.getPassword().equals("$2a$12$encoded-value")));
    }

    @Test
    void loginAuthenticatesNormalizedEmailBeforeIssuingToken() {
        User user = new User("student@example.com", "hashed", "Student");
        when(users.findByEmailIgnoreCase("student@example.com")).thenReturn(Optional.of(user));
        when(jwt.createToken(user)).thenReturn("signed-token");
        when(jwt.getTokenTtlSeconds()).thenReturn(3600L);

        var result = service.login(new LoginRequest(" Student@Example.com ", "classroom-password-123"));

        verify(authentication).authenticate(argThat(auth -> auth instanceof UsernamePasswordAuthenticationToken
                && auth.getName().equals("student@example.com") && auth.getCredentials().equals("classroom-password-123")));
        assertEquals("signed-token", result.accessToken());
    }
}
