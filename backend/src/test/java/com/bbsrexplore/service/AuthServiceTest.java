package com.bbsrexplore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bbsrexplore.dto.AuthResponse;
import com.bbsrexplore.dto.LoginRequest;
import com.bbsrexplore.dto.RegisterRequest;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.exception.DuplicateResourceException;
import com.bbsrexplore.exception.UnauthorizedException;
import com.bbsrexplore.repository.RoleRepository;
import com.bbsrexplore.repository.UserRepository;
import com.bbsrexplore.security.CustomUserDetails;
import com.bbsrexplore.security.JwtService;
import com.bbsrexplore.security.TokenBlacklistService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_validRequest_hashesPasswordAndReturnsAuthResponse() {
        RegisterRequest request =
                new RegisterRequest("satyamcodes7", "Satyam@Example.com", "StrongPass123", "Satyam Kumar");
        Role userRole = new Role("USER", "Standard application user");

        when(userRepository.existsByEmailIgnoreCase("satyam@example.com")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("satyamcodes7")).thenReturn(false);
        when(roleRepository.findByRoleName("USER")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setUserId(10L);
            return saved;
        });
        when(jwtService.generateToken(any(User.class))).thenReturn("signed-jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User persistedUser = userCaptor.getValue();

        assertNotEquals("StrongPass123", persistedUser.getPasswordHash());
        assertEquals("$2a$10$encodedHash", persistedUser.getPasswordHash());
        assertEquals("satyam@example.com", persistedUser.getEmail());
        assertEquals("signed-jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(10L, response.user().userId());
        assertEquals("USER", response.user().role());
    }

    @Test
    void register_duplicateEmail_throwsDuplicateResourceException() {
        RegisterRequest request =
                new RegisterRequest("newuser", "dup@example.com", "StrongPass123", "Dup User");

        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);
        when(userRepository.existsByUsernameIgnoreCase("newuser")).thenReturn(false);

        DuplicateResourceException ex =
                assertThrows(DuplicateResourceException.class, () -> authService.register(request));

        assertTrue(ex.getFieldErrors().containsKey("email"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_duplicateUsername_throwsDuplicateResourceException() {
        RegisterRequest request =
                new RegisterRequest("takenuser", "fresh@example.com", "StrongPass123", "Fresh User");

        when(userRepository.existsByEmailIgnoreCase("fresh@example.com")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("takenuser")).thenReturn(true);

        DuplicateResourceException ex =
                assertThrows(DuplicateResourceException.class, () -> authService.register(request));

        assertTrue(ex.getFieldErrors().containsKey("username"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_validCredentials_returnsTokenAndUser() {
        User user = new User();
        user.setUserId(5L);
        user.setUsername("satyamcodes7");
        user.setEmail("satyam@example.com");
        user.setPasswordHash("$2a$10$encodedHash");
        user.setFullName("Satyam Kumar");
        user.setRole(new Role("USER", "Standard application user"));

        CustomUserDetails principal = new CustomUserDetails(user);
        Authentication auth =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(userRepository.findByEmailIgnoreCase("satyam@example.com"))
                .thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("login-jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response =
                authService.login(new LoginRequest("satyam@example.com", "StrongPass123"));

        assertEquals("login-jwt-token", response.accessToken());
        assertEquals("satyamcodes7", response.user().username());
    }

    @Test
    void login_invalidCredentials_throwsUnauthorizedException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(
                UnauthorizedException.class,
                () -> authService.login(new LoginRequest("satyam@example.com", "WrongPass")));
    }

    @Test
    void logout_validBearerToken_blacklistsToken() {
        Instant expiry = Instant.now().plusSeconds(1800);
        when(jwtService.extractExpiration("valid-jwt-token")).thenReturn(expiry);

        authService.logout("Bearer valid-jwt-token");

        verify(tokenBlacklistService).blacklist("valid-jwt-token", expiry);
    }

    @Test
    void logout_missingAuthorizationHeader_throwsUnauthorizedException() {
        assertThrows(UnauthorizedException.class, () -> authService.logout(null));
        assertThrows(UnauthorizedException.class, () -> authService.logout("InvalidHeader"));
    }
}
