package com.bbsrexplore.service;

import com.bbsrexplore.dto.AuthResponse;
import com.bbsrexplore.dto.LoginRequest;
import com.bbsrexplore.dto.RegisterRequest;
import com.bbsrexplore.dto.UserResponse;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.exception.DuplicateResourceException;
import com.bbsrexplore.exception.UnauthorizedException;
import com.bbsrexplore.repository.RoleRepository;
import com.bbsrexplore.repository.UserRepository;
import com.bbsrexplore.security.CustomUserDetails;
import com.bbsrexplore.security.JwtService;
import com.bbsrexplore.security.TokenBlacklistService;
import io.jsonwebtoken.JwtException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String DEFAULT_ROLE_NAME = "USER";
    private static final String BEARER_PREFIX = "Bearer ";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            TokenBlacklistService tokenBlacklistService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedUsername = request.getUsername().trim();
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String normalizedFullName = request.getFullName() != null && !request.getFullName().isBlank()
                ? request.getFullName().trim()
                : null;

        Map<String, String> conflicts = new LinkedHashMap<>();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            conflicts.put("email", "Email is already registered");
        }
        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            conflicts.put("username", "Username is already taken");
        }
        if (!conflicts.isEmpty()) {
            throw new DuplicateResourceException("User already exists", conflicts);
        }

        Role defaultRole = roleRepository.findByRoleName(DEFAULT_ROLE_NAME)
                .orElseGet(() -> roleRepository.save(
                        new Role(DEFAULT_ROLE_NAME, "Standard application user")));

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(normalizedFullName);
        user.setRole(defaultRole);

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                toUserResponse(savedUser));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identifier = request.getIdentifier().trim();

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, request.getPassword()));
        } catch (AuthenticationException ex) {
            throw new UnauthorizedException("Invalid email/username or password");
        }

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmailIgnoreCase(principal.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email/username or password"));

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                toUserResponse(user));
    }

    public void logout(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }

        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }

        try {
            Instant expiresAt = jwtService.extractExpiration(token);
            tokenBlacklistService.blacklist(token, expiresAt);
            SecurityContextHolder.clearContext();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("Invalid or expired token");
        }
    }

    public UserResponse getCurrentUser(CustomUserDetails userDetails) {
        if (userDetails == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return new UserResponse(
                userDetails.getUserId(),
                userDetails.getAccountUsername(),
                userDetails.getEmail(),
                userDetails.getFullName(),
                userDetails.getRoleName());
    }

    private UserResponse toUserResponse(User user) {
        String roleName = (user.getRole() != null && user.getRole().getRoleName() != null)
                ? user.getRole().getRoleName()
                : DEFAULT_ROLE_NAME;
        return new UserResponse(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                roleName);
    }
}
