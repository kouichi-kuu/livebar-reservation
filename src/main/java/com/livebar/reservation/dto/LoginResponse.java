package com.livebar.reservation.dto;

public class LoginResponse {
	private String message;
	private String name;
	private String email;
	private String role;
	
	public LoginResponse(
			String message,
			String name,
			String email,
			String role
			) {
		this.message = message;
		this.name = name;
		this.email = email;
		this.role = role;
	}
	
	public String getMessage() {
        return message;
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
}
