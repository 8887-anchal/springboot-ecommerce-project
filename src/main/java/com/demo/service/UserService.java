package com.demo.service;

import com.demo.dto.*;
import com.demo.entity.*;
import com.demo.exception.ResourceNotFoundException;
import com.demo.repository.*;
import com.demo.security.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * FIX 1: Removed duplicate authManager.authenticate() call in login().
 * FIX 2: Added @Lazy on AuthenticationManager constructor parameter to break
 *         circular dependency: UserService → AuthManager → UserDetailsService → UserService.
 * FIX 3: Replaced @RequiredArgsConstructor with explicit constructor (required for @Lazy).
 */
@Service
@Slf4j
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository        userRepository;
    private final RoleRepository        roleRepository;
    private final PasswordEncoder       passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtils              jwtUtils;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtils jwtUtils,
                       @Lazy AuthenticationManager authManager) {
        this.userRepository  = userRepository;
        this.roleRepository  = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils        = jwtUtils;
        this.authManager     = authManager;
    }

    public JwtResponse login(LoginRequest req) {
        // FIX: only ONE authenticate() call
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

        String jwt = jwtUtils.generateToken(auth);

        var principal = (org.springframework.security.core.userdetails.User) auth.getPrincipal();
        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", req.getUsername()));

        log.info("User '{}' logged in", req.getUsername());
        return new JwtResponse(jwt, user.getId(), user.getUsername(), user.getEmail(), roles);
    }

    @Transactional
    public Map<String, String> register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername()))
            throw new IllegalStateException("Username already taken: " + req.getUsername());
        if (userRepository.existsByEmail(req.getEmail()))
            throw new IllegalStateException("Email already registered: " + req.getEmail());

        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .active(true)
                .build();

        Set<String> requestedRoles = req.getRoles();
        if (requestedRoles == null || requestedRoles.isEmpty()) {
            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));
            user.addRole(userRole);
        } else {
            for (String roleName : requestedRoles) {
                String fullName = roleName.toUpperCase().startsWith("ROLE_")
                        ? roleName.toUpperCase() : "ROLE_" + roleName.toUpperCase();
                Role role = roleRepository.findByName(fullName)
                        .orElseThrow(() -> new RuntimeException("Role not found: " + fullName));
                user.addRole(role);
            }
        }

        userRepository.save(user);
        log.info("Registered user: {}", req.getUsername());
        return Map.of("message", "User registered successfully");
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public void setActive(Long userId, boolean active) {
        int updated = userRepository.updateActiveStatus(userId, active);
        if (updated == 0) throw new ResourceNotFoundException("User", "id", userId);
    }
}