package com.hospital.dto;

import com.hospital.entity.Holiday;

import java.time.LocalDate;

public record HolidayDto(LocalDate date, String localName) {

    public static HolidayDto from(Holiday holiday) {
        return new HolidayDto(holiday.getDate(), holiday.getLocalName());
    }
}
