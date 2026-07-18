package com.edu.plataforma.dto;

import com.edu.plataforma.model.Role;

public class AuthResponse {
    private String token;
    private String type = "Bearer";
    private long expiresIn;
    private UserInfo user;

    public AuthResponse(String token, long expiresIn, UserInfo user) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() { return token; }
    public String getType() { return type; }
    public long getExpiresIn() { return expiresIn; }
    public UserInfo getUser() { return user; }

    public static class UserInfo {
        private Long id;
        private String name;
        private String email;
        private Role role;
        private boolean enabled;

        public UserInfo(Long id, String name, String email, Role role, boolean enabled) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.enabled = enabled;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public Role getRole() { return role; }
        public boolean isEnabled() { return enabled; }
    }
}
