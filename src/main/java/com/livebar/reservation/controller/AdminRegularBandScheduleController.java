
package com.livebar.reservation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.livebar.reservation.dto.RegularBandScheduleRequest;
import com.livebar.reservation.dto.RegularBandScheduleResponse;
import com.livebar.reservation.service.RegularBandScheduleService;

@RestController
@RequestMapping("/api/admin/regular-band-schedules")
public class AdminRegularBandScheduleController {

    private final RegularBandScheduleService regularBandScheduleService;

    // コンストラクタインジェクション
    public AdminRegularBandScheduleController(
            RegularBandScheduleService regularBandScheduleService) {
        this.regularBandScheduleService = regularBandScheduleService;
    }

    // レギュラーバンド予定一覧取得
    @GetMapping
    public ResponseEntity<List<RegularBandScheduleResponse>> getAllSchedules() {

        List<RegularBandScheduleResponse> schedules =
                regularBandScheduleService.getAllSchedules();

        return ResponseEntity.ok(schedules);
    }

    // レギュラーバンド予定詳細取得
    @GetMapping("/{id}")
    public ResponseEntity<RegularBandScheduleResponse> getSchedule(
            @PathVariable Long id) {

        RegularBandScheduleResponse schedule =
                regularBandScheduleService.getSchedule(id);

        return ResponseEntity.ok(schedule);
    }

    // レギュラーバンド予定登録
    @PostMapping
    public ResponseEntity<RegularBandScheduleResponse> createSchedule(
            @RequestBody RegularBandScheduleRequest request) {

        RegularBandScheduleResponse schedule =
                regularBandScheduleService.createSchedule(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(schedule);
    }

    // レギュラーバンド予定編集
    @PutMapping("/{id}")
    public ResponseEntity<RegularBandScheduleResponse> updateSchedule(
            @PathVariable Long id,
            @RequestBody RegularBandScheduleRequest request) {

        RegularBandScheduleResponse schedule =
                regularBandScheduleService.updateSchedule(id, request);

        return ResponseEntity.ok(schedule);
    }

    // レギュラーバンド予定削除
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long id) {

        regularBandScheduleService.deleteSchedule(id);

        return ResponseEntity.noContent().build();
    }
}
