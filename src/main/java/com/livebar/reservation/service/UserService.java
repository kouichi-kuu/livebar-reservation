package com.livebar.reservation.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.livebar.reservation.dto.RegisterRequest;
import com.livebar.reservation.entity.User;
import com.livebar.reservation.exception.BusinessException;
import com.livebar.reservation.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // コンストラクタ
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ユーザー登録処理
    @Transactional
    public void register(RegisterRequest request) {

        // メールアドレスの正規化
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // メールアドレスの重複チェック
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(
                "このメールアドレスは既に登録されています"
            );
        }

        // パスワードと確認用パスワードの一致確認
        if (!request.getPassword()
                .equals(request.getConfirmPassword())) {

            throw new BusinessException(
                "パスワードと確認用パスワードが一致しません"
            );
        }

        // Userエンティティを生成
        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);

        // パスワードをBCryptでハッシュ化
        user.setPassword(
            passwordEncoder.encode(request.getPassword())
        );

        // ユーザー権限を設定
        user.setRole("USER");

        // アカウントを有効化
        user.setEnabled(true);

        // DBへの登録
        userRepository.saveAndFlush(user);
    }
}