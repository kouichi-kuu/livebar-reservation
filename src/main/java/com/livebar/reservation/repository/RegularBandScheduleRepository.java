
package com.livebar.reservation.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.livebar.reservation.entity.RegularBandSchedule;

@Repository
public interface RegularBandScheduleRepository
        extends JpaRepository<RegularBandSchedule, Long> {

    // 指定日のレギュラーバンド予定を取得
    List<RegularBandSchedule> findByScheduleDate(LocalDate scheduleDate);

    // 指定期間のレギュラーバンド予定を取得
    List<RegularBandSchedule> findByScheduleDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );
    

    // 指定日のレギュラーバンド予定と時間帯が重複するか確認
    boolean existsByScheduleDateAndStartTimeLessThanAndEndTimeGreaterThan(
            LocalDate scheduleDate,
            java.time.LocalTime endTime,
            java.time.LocalTime startTime
    );

    // 編集対象の予定IDを除外して重複確認
    boolean existsByScheduleDateAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
            LocalDate scheduleDate,
            java.time.LocalTime endTime,
            java.time.LocalTime startTime,
            Long id
    );

}
