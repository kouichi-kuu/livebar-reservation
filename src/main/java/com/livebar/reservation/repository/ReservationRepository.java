package com.livebar.reservation.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.livebar.reservation.entity.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long>{
	// 指定日に有効な予約が存在するか確認
	boolean existsByReservationDateAndStatusIn(
			LocalDate reservationDate,
			List<String> statuses
			);
	
	// ログインユーザーの予約一覧を取得（予約日の新しい順）
	List<Reservation> findByUser_IdOrderByReservationDateDesc(Long userId);
	
	// 予約IDとユーザーIDが一致する予約を取得
	Optional<Reservation> findByIdAndUser_id(
			Long reservationId,
			Long userId
			);
	
	// 指定日・指定ステータスの予約が存在するか確認
	// ただし、指定した予約IDは除外する
	boolean existsByReservationDateAndStatusInAndIdNot(
	        LocalDate reservationDate,
	        List<String> statuses,
	        Long reservationId
	);
	
	// 管理者用：全ユーザーの予約一覧を取得（予約日の昇順）
    List<Reservation> findAllByOrderByReservationDateAscStartTimeAsc();
    
 // 指定期間の本予約を取得
    List<Reservation> findByReservationDateBetweenAndStatusOrderByReservationDateAscStartTimeAsc(
            LocalDate startDate,
            LocalDate endDate,
            String status
    );
    

    // 指定日の承認済み予約と時間帯が重複するか確認
    boolean existsByReservationDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            LocalDate reservationDate,
            String status,
            java.time.LocalTime endTime,
            java.time.LocalTime startTime
    );

    // 指定日の承認済み予約と時間帯が重複するか確認（指定予約IDを除外）
    boolean existsByReservationDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
            LocalDate reservationDate,
            String status,
            java.time.LocalTime endTime,
            java.time.LocalTime startTime,
            Long id
    );

}
