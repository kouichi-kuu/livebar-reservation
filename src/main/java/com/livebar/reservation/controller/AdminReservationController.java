package com.livebar.reservation.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.livebar.reservation.dto.ReservationRequest;
import com.livebar.reservation.dto.ReservationResponse;
import com.livebar.reservation.service.ReservationService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
@RequestMapping("/api/admin/reservations")
public class AdminReservationController {
	private final ReservationService reservationService;
	//コンストラクタ
	public AdminReservationController(ReservationService reservationService) {
		this.reservationService = reservationService;
	}
	
	// 管理者用：全ユーザーの予約一覧取得API
	@GetMapping
	public ResponseEntity<List<ReservationResponse>> getAllReservations(){
		// ① 全ユーザーの予約一覧を取得
		List<ReservationResponse> reservations =
                reservationService.getAllReservations();
		
		// ② HTTP 200 OKを返す
        return ResponseEntity.ok(reservations);
	}
	

    // 管理者用：予約詳細取得API
    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> getAdminReservationDetail(
            @PathVariable Long reservationId) {

        ReservationResponse response =
                reservationService.getAdminReservationDetail(reservationId);

        return ResponseEntity.ok(response);
    }

    // 管理者用：予約承認API
    @PatchMapping("/{reservationId}/approve")
    public ResponseEntity<ReservationResponse> approveReservation(
            @PathVariable Long reservationId) {

        ReservationResponse response =
                reservationService.approveReservation(reservationId);

        return ResponseEntity.ok(response);
    }

    // 管理者用：予約却下API
    @PatchMapping("/{reservationId}/reject")
    public ResponseEntity<ReservationResponse> rejectReservation(
            @PathVariable Long reservationId) {

        ReservationResponse response =
                reservationService.rejectReservation(reservationId);

        return ResponseEntity.ok(response);
    }
    
    // 管理者用：予約情報を更新
    @PutMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> updateAdminReservation(
            @PathVariable Long reservationId,
            @Valid @RequestBody ReservationRequest request) {

        ReservationResponse response =
                reservationService.updateAdminReservation(
                        reservationId,
                        request
                );

        return ResponseEntity.ok(response);
    }

}
