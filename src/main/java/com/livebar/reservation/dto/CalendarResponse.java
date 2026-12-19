package com.livebar.reservation.dto;

public class CalendarResponse {
	private String date;
	private String startTime;
	private String endTime;
	private String name;
	private String status;
	
	public CalendarResponse() {
	}
	
	public CalendarResponse(
			String date,
			String startTime,
			String endTime,
			String name,
			String status
			) {
		this.date = date;
		this.startTime = startTime;
		this.endTime = endTime;
		this.name = name;
		this.status = status;
	}
	
	public String getDate() {
		return date;
	}
	
	public void setDate(String date) {
		this.date = date;
	}
	
	public String getStartTime() {
		return startTime;
	}
	
	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}
	
	public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
