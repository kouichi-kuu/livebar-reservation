
package com.livebar.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class RegularBandScheduleResponse {

    private Long id;
    private String bandName;
    private LocalDate scheduleDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String notes;

    public RegularBandScheduleResponse(
            Long id,
            String bandName,
            LocalDate scheduleDate,
            LocalTime startTime,
            LocalTime endTime,
            String notes) {

        this.id = id;
        this.bandName = bandName;
        this.scheduleDate = scheduleDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public String getBandName() {
        return bandName;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getNotes() {
        return notes;
    }
}
