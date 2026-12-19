package com.livebar.reservation.service;

import java.util.Locale;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.livebar.reservation.entity.User;
import com.livebar.reservation.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // コンストラクタインジェクション
    public CustomUserDetailsService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    // メールアドレスからユーザー情報を取得
    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // メールアドレスの正規化
        String normalizedEmail = email
                .trim()
                .toLowerCase(Locale.ROOT);

        // MySQLからユーザーを検索
        User user = userRepository
                .findByEmail(normalizedEmail)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "ユーザーが見つかりません"
                    )
                );

        // Spring Securityが扱える形式に変換
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole())
                .disabled(!user.isEnabled())
                .build();
    }
}