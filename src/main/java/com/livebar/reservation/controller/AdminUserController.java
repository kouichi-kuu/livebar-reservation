
package com.livebar.reservation.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.livebar.reservation.dto.UserListResponse;
import com.livebar.reservation.service.AdminUserService;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    // 全ユーザー一覧取得
    @GetMapping
    public List<UserListResponse> getAllUsers() {
        return adminUserService.getAllUsers();
    }
    

    // アカウント有効・無効の変更
    @PutMapping("/{id}/enabled")
    public void updateUserEnabled(
            @PathVariable Long id,
            @RequestParam boolean enabled) {

        adminUserService.updateUserEnabled(id, enabled);
    }

}
