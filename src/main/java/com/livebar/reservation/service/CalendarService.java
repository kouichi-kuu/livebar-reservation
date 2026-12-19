
package com.livebar.reservation.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.livebar.reservation.dto.CalendarResponse;
import com.livebar.reservation.entity.RegularBandSchedule;
import com.livebar.reservation.entity.Reservation;
import com.livebar.reservation.repository.RegularBandScheduleRepository;
import com.livebar.reservation.repository.ReservationRepository;

@Service
public class CalendarService {

    private final ReservationRepository reservationRepository;
    private final RegularBandScheduleRepository regularBandScheduleRepository;

    public CalendarService(
            ReservationRepository reservationRepository,
            RegularBandScheduleRepository regularBandScheduleRepository) {
        this.reservationRepository = reservationRepository;
        this.regularBandScheduleRepository = regularBandScheduleRepository;
    }

    public List<CalendarResponse> getCalendar(int year, int month) {

        // 指定された年月の開始日と最終日を取得
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // 日付ごとに表示データを管理
        Map<LocalDate, CalendarResponse> calendarMap = new LinkedHashMap<>();

        // ① 指定年月の本予約を取得
        List<Reservation> confirmedReservations =
                reservationRepository
                        .findByReservationDateBetweenAndStatusOrderByReservationDateAscStartTimeAsc(
                                startDate,
                                endDate,
                                "CONFIRMED"
                        );

        // 本予約をカレンダーに登録
        for (Reservation reservation : confirmedReservations) {

            LocalDate date = reservation.getReservationDate();

            CalendarResponse response = new CalendarResponse(
                    date.toString(),
                    reservation.getStartTime().toString(),
                    reservation.getEndTime().toString(),
                    reservation.getEventName(),
                    "CONFIRMED"
            );

            calendarMap.put(date, response);
        }

        // ② 指定年月のレギュラーバンド予定を取得
        List<RegularBandSchedule> regularSchedules =
                regularBandScheduleRepository
                        .findByScheduleDateBetween(startDate, endDate);

        // 本予約がない日だけ通常バンド予定を登録
        for (RegularBandSchedule schedule : regularSchedules) {

            LocalDate date = schedule.getScheduleDate();

            CalendarResponse response = new CalendarResponse(
                    date.toString(),
                    schedule.getStartTime().toString(),
                    schedule.getEndTime().toString(),
                    schedule.getBandName(),
                    "REGULAR"
            );

            // 本予約が登録済みの日は上書きしない
            calendarMap.putIfAbsent(date, response);
        }

        // ③ カレンダー表示用のリストに変換
        return new ArrayList<>(calendarMap.values());
    }
}
