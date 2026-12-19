
package com.livebar.reservation.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReservationResponse {

    // 予約ID
    private Long reservationId;

    // 利用日
    private LocalDate reservationDate;

    // 開始時刻
    private LocalTime startTime;

    // 終了時刻
    private LocalTime endTime;

    // イベント名
    private String eventName;

    // 代表者名
    private String representativeName;

    // 連絡先
    private String contactInfo;

    // 備考
    private String note;

    // 予約状態
    private String status;

    // 予約受付日時
    private LocalDateTime requestedAt;

    // コンストラクタ
    public ReservationResponse(
            Long reservationId,
            LocalDate reservationDate,
            LocalTime startTime,
            LocalTime endTime,
            String eventName,
            String representativeName,
            String contactInfo,
            String note,
            String status,
            LocalDateTime requestedAt) {

        this.reservationId = reservationId;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.eventName = eventName;
        this.representativeName = representativeName;
        this.contactInfo = contactInfo;
        this.note = note;
        this.status = status;
        this.requestedAt = requestedAt;
    }

    // Getter
    public Long getReservationId() {
        return reservationId;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getEventName() {
        return eventName;
    }

    public String getRepresentativeName() {
        return representativeName;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public String getNote() {
        return note;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }
}
