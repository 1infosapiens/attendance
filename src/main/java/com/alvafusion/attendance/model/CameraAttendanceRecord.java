package com.alvafusion.attendance.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)

public class CameraAttendanceRecord {
    
    
    @JsonProperty("snap_list")
    private List<SnapData> snapList; 

}
