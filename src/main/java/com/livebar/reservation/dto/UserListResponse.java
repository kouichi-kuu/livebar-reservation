
package com.livebar.reservation.dto;

public class UserListResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
    private boolean enabled;

    public UserListResponse() {
    }

    public UserListResponse(
            Long id,
            String name,
            String email,
            String role,
            boolean enabled) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
