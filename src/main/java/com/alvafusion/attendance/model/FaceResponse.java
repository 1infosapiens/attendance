package com.alvafusion.attendance.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
public class FaceResponse extends GenericResponse{
 @JsonProperty("frpic_name")
    private String frPicName;
}
