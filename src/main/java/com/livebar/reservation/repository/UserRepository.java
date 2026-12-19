package com.livebar.reservation.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.livebar.reservation.entity.User;

public interface UserRepository extends JpaRepository<User, Long>{
	// メールアドレスからユーザーを検索
	Optional<User> findByEmail(String email);
	// メールアドレスの重複チェック
	boolean existsByEmail(String email);
}
