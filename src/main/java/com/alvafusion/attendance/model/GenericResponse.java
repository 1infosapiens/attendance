package com.alvafusion.attendance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)

public class GenericResponse {

    @JsonProperty("resp_type")
    private String respType;

     @JsonProperty("request_type")
    private String requestType;

    @JsonProperty("request_id")
    private String requestId;

    private int code;

    @JsonProperty("device_mac")
    private String deviceMac;

    @JsonProperty("device_id")
    private String deviceID;
}
