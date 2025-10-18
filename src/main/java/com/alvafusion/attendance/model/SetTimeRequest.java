package com.alvafusion.attendance.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SetTimeRequest extends GenericRequest implements Serializable{
    @JsonProperty(value = "time_stamp")
    private long setDevTime;
}
