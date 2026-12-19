package com.livebar.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/*
title：出演バンド名、または本予約確定済みの利用者名
date：出演日・利用日
startTime / endTime：ステージ利用時間
status：通常出演、本予約などの状態
*/
public record CalendarEventResponse(
		String title,
		LocalDate date,
		LocalTime startTime,
		LocalTime endTime,
		String status
		) {

}
