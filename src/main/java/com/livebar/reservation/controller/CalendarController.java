package com.livebar.reservation.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.livebar.reservation.dto.CalendarResponse;
import com.livebar.reservation.service.CalendarService;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController{
	private final CalendarService calendarService;
	
	public CalendarController(CalendarService calendarService) {
		this.calendarService = calendarService;
	}
	
	@GetMapping
	public List<CalendarResponse> getCalendar(
			@RequestParam int year,
			@RequestParam int month
			){
		return calendarService.getCalendar(year, month);
	}
}
