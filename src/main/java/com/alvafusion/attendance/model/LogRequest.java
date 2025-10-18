package com.alvafusion.attendance.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
public class LogRequest extends GenericRequest{

    @JsonProperty("device_id")
    private String deviceId;
    @JsonProperty(value = "start_time")
    private long startTime;        

    @JsonProperty(value = "end_time")
    private long endTime;
@JsonProperty(value = "max_number")
    private int numberOfRecords;
}
