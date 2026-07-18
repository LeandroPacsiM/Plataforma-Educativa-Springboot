package com.edu.plataforma.controller;

import com.edu.plataforma.dto.ChangePasswordRequest;
import com.edu.plataforma.dto.UserRequest;
import com.edu.plataforma.model.Certificate;
import com.edu.plataforma.model.Progress;
import com.edu.plataforma.model.User;
import com.edu.plataforma.service.UserService;
import com.edu.plataforma.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final SecurityUtils securityUtils;

    public UserController(UserService userService, SecurityUtils securityUtils) {
        this.userService = userService;
        this.securityUtils = securityUtils;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<User> getAllUsers() {
        return userService.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/certificates")
    public ResponseEntity<List<Certificate>> getCertificatesByUser(@PathVariable Long id) {
        List<Certificate> certificates = userService.getCertificatesByUser(id);
        return certificates != null ? ResponseEntity.ok(certificates) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/progress")
    public ResponseEntity<List<Progress>> getProgressByUser(@PathVariable Long id) {
        List<Progress> progresses = userService.getProgressByUser(id);
        return progresses != null ? ResponseEntity.ok(progresses) : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public User createUser(@Valid @RequestBody UserRequest request) {
        return userService.save(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        User updatedUser = userService.update(id, request);
        return updatedUser != null ? ResponseEntity.ok(updatedUser) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<?> changePassword(@PathVariable Long id, @Valid @RequestBody ChangePasswordRequest request,
                                            Authentication auth) {
        // Verify the authenticated user matches the requested userId
        com.edu.plataforma.model.User authenticatedUser = securityUtils.getAuthenticatedUser(auth);
        if (!authenticatedUser.getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("{\"message\": \"No puedes cambiar la contraseña de otro usuario\"}");
        }
        boolean success = userService.changePassword(id, request.getOldPassword(), request.getNewPassword());
        if (success) {
            return ResponseEntity.ok().body("{\"message\": \"Contraseña actualizada exitosamente\"}");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("{\"message\": \"La contraseña actual es incorrecta o el usuario no existe\"}");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        return userService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/enabled")
    public ResponseEntity<User> toggleEnabled(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        User user = userService.setEnabled(id, body.getOrDefault("enabled", true));
        return ResponseEntity.ok(user);
    }
}