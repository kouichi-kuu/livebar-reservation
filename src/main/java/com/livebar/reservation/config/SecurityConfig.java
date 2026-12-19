package com.livebar.reservation.config;

import java.util.List;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class SecurityConfig {

    // ========================================
    // 環境別セキュリティ設定
    // ========================================

    @Value("${app.security.cors.allowed-origin:}")
    private String allowedOrigin;

    @Value("${app.security.csrf.cookie-secure:true}")
    private boolean csrfCookieSecure;

    // ========================================
    // React Routerの画面URL
    // ========================================

    private static final String[] SPA_PATHS = {
        "/",
        "/index.html",
        "/assets/**",
        "/favicon.ico",

        // 認証関連画面
        "/login",
        "/register",

        // 一般ユーザー向け予約画面
        "/reservations/new",
        "/reservations/confirm",
        "/reservations/complete",
        "/my-reservations",
        "/reservations/{id}",
        "/reservations/{id}/edit",

        // 管理者向け画面
        "/admin",
        "/admin/users",
        "/admin/reservations",
        "/admin/reservations/{reservationId}",
        "/admin/reservations/{reservationId}/edit",

        // レギュラーバンド管理画面
        "/admin/regular-band-schedules",
        "/admin/regular-band-schedules/new",
        "/admin/regular-band-schedules/{id}/edit",

        // React共通エラー画面
        "/error"
    };
    
 // SPAの画面アクセスかどうかを判定する
    private boolean isSpaPageRequest(HttpServletRequest request) {

        // GETリクエストのみ対象
        if (!"GET".equals(request.getMethod())) {
            return false;
        }

        // リクエストパスを取得
        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        // API・管理用エンドポイントは対象外
        if (path.equals("/api")
                || path.startsWith("/api/")
                || path.equals("/actuator")
                || path.startsWith("/actuator/")) {
            return false;
        }

        // 静的ファイルは対象外
        if (path.equals("/assets")
                || path.startsWith("/assets/")
                || path.contains(".")) {
            return false;
        }

        // Spring Boot標準エラー処理は対象外
        if (path.equals("/server-error")) {
            return false;
        }

        // HTMLを要求するリクエストか確認
        String accept = request.getHeader("Accept");

        return accept != null
                && accept.contains("text/html");
    }

    // ========================================
    // CORS設定
    // ========================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        // 開発環境のみ指定されたオリジンを許可
        if (allowedOrigin != null && !allowedOrigin.isBlank()) {
            configuration.setAllowedOrigins(
                List.of(allowedOrigin)
            );
        } else {
            // 本番環境では外部オリジンを許可しない
            configuration.setAllowedOrigins(List.of());
        }

        // 許可するHTTPメソッド
        configuration.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
            )
        );

        // 許可するHTTPヘッダー
        configuration.setAllowedHeaders(List.of("*"));

        // Cookieの送受信を許可
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
            "/**", configuration
        );

        return source;
    }

    // ========================================
    // CSRFトークンCookie設定
    // ========================================

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {

        CookieCsrfTokenRepository repository =
                CookieCsrfTokenRepository.withHttpOnlyFalse();

        repository.setCookieCustomizer(cookie -> cookie
            .secure(csrfCookieSecure)
            .sameSite("Lax")
            .path("/")
        );

        return repository;
    }

    // ========================================
    // パスワードのハッシュ化
    // ========================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ========================================
    // アクセス制御
    // ========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository,
            AccountStatusFilter accountStatusFilter,
            CookieCsrfTokenRepository csrfTokenRepository
    ) throws Exception {

        http

            // SPA向けCSRF対策
            .csrf(csrf -> {
                csrf.spa();
                csrf.csrfTokenRepository(csrfTokenRepository);
            })

            // CORS設定
            .cors(cors -> cors
                .configurationSource(corsConfigurationSource())
            )

            // アカウント有効・無効の確認
            .addFilterBefore(
                accountStatusFilter,
                AuthorizationFilter.class
            )

            // 認証・認可設定
            .authorizeHttpRequests(auth -> auth

                // サーバー内部のエラー処理を許可
                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                // Reactの画面・静的ファイル
                .requestMatchers(
                    HttpMethod.GET,
                    SPA_PATHS
                ).permitAll()

                .requestMatchers(
                    HttpMethod.HEAD,
                    SPA_PATHS
                ).permitAll()

                // 認証不要でアクセスできるAPI
                .requestMatchers(
                    "/api/calendar/**",
                    "/api/auth/login",
                    "/api/auth/register",
                    "/api/auth/csrf"
                ).permitAll()

                // 管理者専用API
                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                // その他のURLは認証必須
                .anyRequest().authenticated()
            )

            // セッション認証
            .securityContext(context -> context
                .securityContextRepository(
                    securityContextRepository
                )
            )

            // 未認証時はHTTP 401を返す
            .exceptionHandling(exception -> exception
            	    .authenticationEntryPoint(
            	        (request, response, authException) -> {

            	            // 未認証の画面アクセス
            	            if (isSpaPageRequest(request)) {

            	                response.sendRedirect(
            	                    request.getContextPath()
            	                        + "/error?status=404"
            	                );

            	                return;
            	            }

            	            // APIなどは従来どおり401を返す
            	            response.setStatus(
            	                HttpStatus.UNAUTHORIZED.value()
            	            );
            	        }
            	    )
            	)

            // 必要な場合のみセッションを作成
            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )
            )

            // ログアウト設定
            .logout(logout -> logout

                // ログアウトAPIのURL
                .logoutUrl("/api/auth/logout")

                // HTTPセッションを破棄
                .invalidateHttpSession(true)

                // 認証情報をクリア
                .clearAuthentication(true)

                // セッションCookieを削除
                .deleteCookies("JSESSIONID")

                // ログアウト成功時はHTTP 200
                .logoutSuccessHandler(
                    (request, response, authentication) -> {
                        response.setStatus(
                            HttpStatus.OK.value()
                        );
                    }
                )
            );

        return http.build();
    }

    // ========================================
    // 認証管理
    // ========================================

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {

        return configuration.getAuthenticationManager();
    }

    // ========================================
    // セッション認証用設定
    // ========================================

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // ========================================
    // フィルターの自動登録を無効化
    // ========================================

    @Bean
    public FilterRegistrationBean<AccountStatusFilter>
            accountStatusFilterRegistration(
                AccountStatusFilter filter
            ) {

        FilterRegistrationBean<AccountStatusFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}