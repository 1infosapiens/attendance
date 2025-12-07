package com.alvafusion.attendance.dto;

public interface MemberAttendanceStat {
    Integer getTotalMinutesLate();
    Integer getTotalLateDays();
    Integer getTotalAbsentDays();
    Double getAverageMinutesLate();
}
