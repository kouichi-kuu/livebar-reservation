
package com.livebar.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RegularBandScheduleRequest {

    @NotBlank(message = "バンド名を入力してください")
    @Size(max = 150, message = "バンド名は150文字以内で入力してください")
    private String bandName;

    @NotNull(message = "利用日を入力してください")
    private LocalDate scheduleDate;

    @NotNull(message = "開始時刻を入力してください")
    private LocalTime startTime;

    @NotNull(message = "終了時刻を入力してください")
    private LocalTime endTime;

    private String notes;

    public String getBandName() {
        return bandName;
    }

    public void setBandName(String bandName) {
        this.bandName = bandName;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(LocalDate scheduleDate) {
        this.scheduleDate = scheduleDate;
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
