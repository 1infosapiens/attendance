package com.alvafusion.attendance.model;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
public class HeartBeat {
    @JsonProperty("device_id")
    private String deviceId;

     @JsonProperty("resp_type")
    private String responseType;

    @JsonProperty("ip")
    private String ip;

    @JsonProperty("timestamp")
    private long timestamp;

    //@JsonProperty("user_num")
    //private long userNumber;

    private String log;
    private int code;

   public HeartBeat(){

   }


   
   public HeartBeat(Device device){
super();
    this.deviceId="ID12345678901234";
    this.ip=device.getIp();
    code=0;
    log="heartbeat success";

    timestamp=Instant.now().getEpochSecond();
    this.setResponseType("heartbeat");
    
   }
}
