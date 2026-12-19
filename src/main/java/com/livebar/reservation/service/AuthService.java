package com.livebar.reservation.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.stereotype.Service;

import com.livebar.reservation.dto.LoginRequest;
import com.livebar.reservation.dto.LoginResponse;
import com.livebar.reservation.entity.User;
import com.livebar.reservation.repository.UserRepository;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UserRepository userRepository;
    private final CookieCsrfTokenRepository csrfTokenRepository;

    public AuthService(
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            UserRepository userRepository,
            CookieCsrfTokenRepository csrfTokenRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.userRepository = userRepository;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    public LoginResponse login(
            LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {

        // ① 認証処理
        Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                    )
                );

        // ② DBからユーザー情報を取得
        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new IllegalStateException(
                        "認証済みユーザーが見つかりません"
                    )
                );

        // ③ セッション固定攻撃対策
        // 既存セッションがある場合はIDを変更する
        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }

        // ④ 認証前のCSRFトークンを破棄
        csrfTokenRepository.saveToken(
            null,
            httpRequest,
            httpResponse
        );

        // ⑤ 認証情報をSecurityContextに設定
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // ⑥ 認証情報をセッションに保存
        securityContextRepository.saveContext(
            context,
            httpRequest,
            httpResponse
        );

        // ⑦ レスポンスを返す
        return new LoginResponse(
            "ログインに成功しました",
            user.getName(),
            user.getEmail(),
            user.getRole()
        );
    }
}