package com.alvafusion.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceDTO {

    private long id;
    private String timeStatus;
    private String image;
    private String timeIn;
    private double compScore;
    private String memberName;
}
