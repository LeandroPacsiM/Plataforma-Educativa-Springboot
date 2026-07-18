package com.edu.plataforma.service;

import com.edu.plataforma.dto.UserRequest;
import com.edu.plataforma.model.Certificate;
import com.edu.plataforma.model.Progress;
import com.edu.plataforma.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for user management operations.
 */
public interface UserService {

    List<User> findAll();

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    List<Certificate> getCertificatesByUser(Long id);

    List<Progress> getProgressByUser(Long id);

    User save(UserRequest request);

    User register(String name, String email, String password);

    User update(Long id, UserRequest request);

    boolean changePassword(Long id, String oldPassword, String newPassword);

    boolean delete(Long id);

    User setEnabled(Long id, boolean enabled);
}
