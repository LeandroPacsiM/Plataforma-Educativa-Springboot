package com.edu.plataforma.controller;

import com.edu.plataforma.dto.*;
import com.edu.plataforma.filter.JwtAuthenticationFilter;
import com.edu.plataforma.model.Role;
import com.edu.plataforma.model.User;
import com.edu.plataforma.repository.UserRepository;
import com.edu.plataforma.util.JwtProperties;
import com.edu.plataforma.util.JwtUtil;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;
    private final String googleClientId;

    public AuthRestController(UserRepository userRepository,
                              PasswordEncoder passwordEncoder,
                              JwtUtil jwtUtil,
                              JwtProperties jwtProperties,
                              @Value("${spring.security.oauth2.client.registration.google.client-id}") String googleClientId) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.jwtProperties = jwtProperties;
        this.googleClientId = googleClientId;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return ResponseEntity.badRequest().body(new ErrorResponse(400, "Bad Request",
                    "Las contrase\u00f1as no coinciden", "/api/auth/register"));
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("El email ya est\u00e1 registrado");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user = userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        var userInfo = new AuthResponse.UserInfo(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.isEnabled());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token, jwtProperties.getExpiration(), userInfo));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(401, "Unauthorized",
                    "Credenciales inválidas", "/api/auth/login"));
        }

        User user = userOpt.get();
        if (!user.isEnabled()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(401, "Unauthorized",
                    "Cuenta deshabilitada. Contacta al administrador.", "/api/auth/login"));
        }
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        var userInfo = new AuthResponse.UserInfo(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.isEnabled());
        return ResponseEntity.ok(new AuthResponse(token, jwtProperties.getExpiration(), userInfo));
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody GoogleTokenRequest request) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(request.getIdToken());
            if (idToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(401, "Unauthorized",
                        "Token de Google inválido", "/api/auth/google"));
            }

            String email = idToken.getPayload().getEmail();
            String name = (String) idToken.getPayload().getOrDefault("name", email);

            User user;
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent()) {
                user = existingUser.get();
                if (!user.isEnabled()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(401, "Unauthorized",
                            "Cuenta deshabilitada. Contacta al administrador.", "/api/auth/google"));
                }
            } else {
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setName(name);
                newUser.setPassword(passwordEncoder.encode("oauth2-" + email));
                newUser.setRole(Role.USER);
                user = userRepository.save(newUser);
            }

            String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
            var userInfo = new AuthResponse.UserInfo(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.isEnabled());
            return ResponseEntity.ok(new AuthResponse(token, jwtProperties.getExpiration(), userInfo));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(401, "Unauthorized",
                    "Error validando token de Google: " + e.getMessage(), "/api/auth/google"));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof JwtAuthenticationFilter.JwtUserDetails details)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(401, "Unauthorized",
                    "No autenticado", "/api/auth/me"));
        }
        var userOpt = userRepository.findById(details.userId());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(404, "Not Found",
                    "Usuario no encontrado", "/api/auth/me"));
        }
        var user = userOpt.get();
        var userInfo = new AuthResponse.UserInfo(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.isEnabled());
        return ResponseEntity.ok(userInfo);
    }
}
