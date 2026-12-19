package com.livebar.reservation.config;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.livebar.reservation.entity.User;
import com.livebar.reservation.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class AccountStatusFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public AccountStatusFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext()
                    .getAuthentication();

        // ログイン済みユーザーの場合
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof
                        AnonymousAuthenticationToken)) {

            String email = authentication.getName();

            User user = userRepository
                    .findByEmail(email)
                    .orElse(null);

            // ユーザーが存在しない、または無効の場合
            if (user == null || !user.isEnabled()) {

                // HTTPセッションを取得
                HttpSession session =
                        request.getSession(false);

                // セッションを破棄
                if (session != null) {
                    session.invalidate();
                }

                // 認証情報をクリア
                SecurityContextHolder.clearContext();

                // 認証エラーを返す
                response.setStatus(
                    HttpStatus.FORBIDDEN.value()
                );

                response.setContentType(
                    "application/json;charset=UTF-8"
                );

                response.getWriter().write(
                    "{\"message\":\"アカウントが無効になっています。\"}"
                );

                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}