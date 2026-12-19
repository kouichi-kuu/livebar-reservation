package com.livebar.reservation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {
	// ユーザーID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	// 氏名
	@Column(nullable = false, length = 100)
	private String name;
	
	// メールアドレス
	@Column(nullable = false, unique = true, length = 255)
	private String email;
	
	// ハッシュ化済みパスワード
	@Column(nullable = false)
	private String password;
	
	// ユーザー権限
	@Column(nullable = false, length = 20)
	private String role;
	
	// アカウント有効・無効
	@Column(nullable = false)
	private boolean enabled;
	
	// コンストラクタ
	public User() {
		
	}
	
	// Getter / Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
