package com.livebar.reservation.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;

import com.livebar.reservation.dto.ReservationRequest;
import com.livebar.reservation.dto.ReservationResponse;
import com.livebar.reservation.service.ReservationService;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
	private final ReservationService reservationService;

    // コンストラクタ
    public ReservationController(
            ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    
    // 予約登録API
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
    		@Valid @RequestBody ReservationRequest request,
    		Authentication authentication
    		){
    	// ログインユーザーのメールアドレスを取得
        String email = authentication.getName();
        
        // 予約登録処理
        ReservationResponse response = reservationService.createReservation(request, email);
        
        // HTTP 201 Createdを返す
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    	
    }
    
    // 自分の予約一覧取得API
    @GetMapping("/my")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(
    		Authentication authentication
    		){
    	// ログインユーザーのメールアドレスを取得
    	String email = authentication.getName();
    	
    	// 自分の予約一覧を取得
    	List<ReservationResponse> reservations = reservationService.getMyReservations(email);
    	// HTTP 200 OKを返す
    	return ResponseEntity.ok(reservations);
    }
    
    // 自分の予約詳細取得API
    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> getMyReservationDetail(
    		@org.springframework.web.bind.annotation.PathVariable Long reservationId,
            Authentication authentication
    		){
    	// ログインユーザーのメールアドレスを取得
    	String email = authentication.getName();
    	
    	// 自分の予約詳細を取得
    	ReservationResponse response = reservationService.getMyReservationDetail(reservationId, email);
    	
    	// HTTP 200 OKを返す
        return ResponseEntity.ok(response);
    }
    
    // 自分の仮予約を更新するAPI
    @PutMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> updateMyReservation(
    		@PathVariable Long reservationId,
    		@Valid @RequestBody ReservationRequest request,
    		Authentication authentication
    		){
    	// ログインユーザーのメールアドレスを取得
    	String email = authentication.getName();
    	
    	// 予約更新処理
    	ReservationResponse response = reservationService.updateMyReservation(reservationId, request, email);
    	
    	// HTTP 200 OKを返す
    	return ResponseEntity.ok(response);
    }
    

    // 自分の仮予約をキャンセルするAPI
    @PatchMapping("/{reservationId}/cancel")
    public ResponseEntity<ReservationResponse> cancelMyReservation(
            @PathVariable Long reservationId,
            Authentication authentication
            ) {

        // ① ログインユーザーのメールアドレスを取得
        String email = authentication.getName();

        // ② 予約キャンセル処理
        ReservationResponse response =
                reservationService.cancelMyReservation(
                        reservationId,
                        email
                );

        // ③ HTTP 200 OKを返す
        return ResponseEntity.ok(response);
    }

    
}
