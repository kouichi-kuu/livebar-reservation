package com.livebar.reservation.controller;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.livebar.reservation.dto.LoginRequest;
import com.livebar.reservation.dto.LoginResponse;
import com.livebar.reservation.dto.RegisterRequest;
import com.livebar.reservation.service.AuthService;
import com.livebar.reservation.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(
            AuthService authService,
            UserService userService
    ) {
        this.authService = authService;
        this.userService = userService;
    }

    // ========================================
    // ログインAPI
    // ========================================
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {

        try {

            LoginResponse response = authService.login(
                request,
                httpRequest,
                httpResponse
            );

            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {

            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                    "message",
                    "メールアドレスまたはパスワードが正しくありません"
                ));
        }
    }

    // ========================================
    // ユーザー登録API
    // ========================================
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        userService.register(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(Map.of(
                "message",
                "ユーザー登録が完了しました"
            ));
    }

    // ========================================
    // ログインユーザー情報取得API
    // ========================================
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                    .getAuthentication();

        // ログインユーザーのメールアドレス
        String email = authentication.getName();

        // ユーザー権限を取得
        String role = authentication.getAuthorities()
                .stream()
                .findFirst()
                .map(authority -> authority.getAuthority())
                .orElse("");

        return ResponseEntity.ok(
            Map.of(
                "email", email,
                "role", role
            )
        );
    }

    // ========================================
    // CSRFトークン取得API
    // ========================================
    @GetMapping("/csrf")
    public ResponseEntity<Void> getCsrfToken(
            CsrfToken csrfToken
    ) {

        // CSRFトークンをCookieに保存させる
        csrfToken.getToken();

        return ResponseEntity.noContent().build();
    }
}