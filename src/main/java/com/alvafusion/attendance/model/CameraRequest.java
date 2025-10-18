package com.alvafusion.attendance.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@SuperBuilder

public class CameraRequest extends GenericRequest{

    public CameraRequest() {
        //TODO Auto-generated constructor stub
    }

    @JsonProperty("resp_type")
    private String respType;

    @JsonProperty("device_id")
    private String deviceId;

    @JsonProperty("code")
    private int code;

    @JsonProperty("log")
    private String log;

    @JsonProperty("hb_interval")
    private int hbInterval;
}
