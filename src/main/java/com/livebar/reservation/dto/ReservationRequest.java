
package com.livebar.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReservationRequest {

    // 利用日
    @NotNull(message = "利用日を入力してください。")
    @FutureOrPresent(message = "過去の日付は指定できません。")
    private LocalDate reservationDate;

    // 開始時刻
    @NotNull(message = "開始時刻を入力してください。")
    private LocalTime startTime;

    // 終了時刻
    @NotNull(message = "終了時刻を入力してください。")
    private LocalTime endTime;

    // イベント名
    @NotBlank(message = "イベント名を入力してください。")
    @Size(max = 150, message = "イベント名は150文字以内で入力してください。")
    private String eventName;

    // 代表者名
    @NotBlank(message = "代表者名を入力してください。")
    @Size(max = 100, message = "代表者名は100文字以内で入力してください。")
    private String representativeName;

    // 連絡先
    @NotBlank(message = "連絡先を入力してください。")
    @Size(max = 255, message = "連絡先は255文字以内で入力してください。")
    private String contactInfo;

    // 備考（任意）
    private String note;

    // Getter / Setter
    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getRepresentativeName() {
        return representativeName;
    }

    public void setRepresentativeName(String representativeName) {
        this.representativeName = representativeName;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
