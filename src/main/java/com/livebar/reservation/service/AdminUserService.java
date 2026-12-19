
package com.livebar.reservation.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.livebar.reservation.dto.UserListResponse;
import com.livebar.reservation.entity.User;
import com.livebar.reservation.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 全ユーザー一覧取得
    @Transactional(readOnly = true)
    public List<UserListResponse> getAllUsers() {

        List<User> users = userRepository.findAll();

        return users.stream()
                .map(user -> new UserListResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole(),
                        user.isEnabled()
                ))
                .toList();
    }
    

 // アカウント有効・無効の変更
    @Transactional
    public void updateUserEnabled(Long id, boolean enabled) {

        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "ユーザーが見つかりません。"
            ));

        user.setEnabled(enabled);
        userRepository.save(user);
    }

}
