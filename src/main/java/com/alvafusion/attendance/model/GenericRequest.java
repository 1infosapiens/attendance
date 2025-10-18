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
public class GenericRequest {
    @JsonProperty("request_type")
    private String requestType;

    @JsonProperty("request_id")
     private long requestId;

      @JsonProperty("pass")
     private String pass;

}
