
package com.livebar.reservation.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.livebar.reservation.dto.RegularBandScheduleRequest;
import com.livebar.reservation.dto.RegularBandScheduleResponse;
import com.livebar.reservation.entity.RegularBandSchedule;
import com.livebar.reservation.repository.RegularBandScheduleRepository;
import com.livebar.reservation.repository.ReservationRepository;

@Service
@Transactional
public class RegularBandScheduleService {

    private final RegularBandScheduleRepository regularBandScheduleRepository;
    private final ReservationRepository reservationRepository;

    public RegularBandScheduleService(
            RegularBandScheduleRepository regularBandScheduleRepository,
            ReservationRepository reservationRepository) {

        this.regularBandScheduleRepository = regularBandScheduleRepository;
        this.reservationRepository = reservationRepository;
    }

    // レギュラーバンド予定一覧取得
    @Transactional(readOnly = true)
    public List<RegularBandScheduleResponse> getAllSchedules() {

        return regularBandScheduleRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // レギュラーバンド予定詳細取得
    @Transactional(readOnly = true)
    public RegularBandScheduleResponse getSchedule(Long id) {

        RegularBandSchedule schedule = findSchedule(id);

        return toResponse(schedule);
    }

    // レギュラーバンド予定登録
    public RegularBandScheduleResponse createSchedule(
            RegularBandScheduleRequest request) {

        validateRequest(request, null);

        RegularBandSchedule schedule = new RegularBandSchedule();

        applyRequest(schedule, request);

        regularBandScheduleRepository.save(schedule);

        return toResponse(schedule);
    }

    // レギュラーバンド予定編集
    public RegularBandScheduleResponse updateSchedule(
            Long id,
            RegularBandScheduleRequest request) {

        validateRequest(request, id);

        RegularBandSchedule schedule = findSchedule(id);

        applyRequest(schedule, request);

        regularBandScheduleRepository.save(schedule);

        return toResponse(schedule);
    }

    // レギュラーバンド予定削除
    public void deleteSchedule(Long id) {

        RegularBandSchedule schedule = findSchedule(id);

        regularBandScheduleRepository.delete(schedule);
    }

    // 入力内容と重複チェック
    private void validateRequest(RegularBandScheduleRequest request, Long excludeId) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "入力内容がありません");
        }

        if (request.getBandName() == null
                || request.getBandName().isBlank()
                || request.getBandName().length() > 150) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "バンド名は1～150文字で入力してください");
        }

        LocalDate date = request.getScheduleDate();
        LocalTime start = request.getStartTime();
        LocalTime end = request.getEndTime();

        if (date == null || start == null || end == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "利用日と開始・終了時刻を入力してください");
        }

        LocalTime minTime = LocalTime.of(17, 0);
        LocalTime maxTime = LocalTime.of(23, 0);

        if (start.isBefore(minTime) || start.isAfter(maxTime)
                || end.isBefore(minTime) || end.isAfter(maxTime)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "利用時間は17:00～23:00の範囲で入力してください");
        }

        if (!start.isBefore(end)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "終了時刻は開始時刻より後にしてください");
        }

        // 承認済み一般予約との重複確認
        boolean reservationConflict =
                reservationRepository
                .existsByReservationDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                        date,
                        "CONFIRMED",
                        end,
                        start
                );

        if (reservationConflict) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "承認済み予約と時間帯が重複しています");
        }

     // 他のレギュラーバンド予定との重複確認
        boolean scheduleConflict;

        if (excludeId == null) {

            // 新規登録の場合
            scheduleConflict =
                    regularBandScheduleRepository
                    .existsByScheduleDateAndStartTimeLessThanAndEndTimeGreaterThan(
                            date,
                            end,
                            start
                    );

        } else {

            // 編集の場合、自分自身の予定を除外
            scheduleConflict =
                    regularBandScheduleRepository
                    .existsByScheduleDateAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
                            date,
                            end,
                            start,
                            excludeId
                    );
        }

        if (scheduleConflict) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "他のレギュラーバンド予定と時間帯が重複しています");
        }
    }

    // Entityへ入力内容を反映
    private void applyRequest(
            RegularBandSchedule schedule,
            RegularBandScheduleRequest request) {

        schedule.setBandName(request.getBandName().trim());
        schedule.setScheduleDate(request.getScheduleDate());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setNotes(request.getNotes());
    }

    // IDから予定を取得
    private RegularBandSchedule findSchedule(Long id) {

        return regularBandScheduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "レギュラーバンド予定が見つかりません"));
    }

    // EntityからResponse DTOへ変換
    private RegularBandScheduleResponse toResponse(
            RegularBandSchedule schedule) {

        return new RegularBandScheduleResponse(
                schedule.getId(),
                schedule.getBandName(),
                schedule.getScheduleDate(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getNotes()
        );
    }
}
