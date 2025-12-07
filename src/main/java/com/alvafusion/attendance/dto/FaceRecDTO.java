package com.alvafusion.attendance.dto;

import java.io.Serializable;

import com.alvafusion.attendance.model.FacialRecognition;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class FaceRecDTO implements Serializable {
 
  @JsonProperty("request_type")
    private String requestType;

    @JsonProperty("IP")
    private String ip;

    @JsonProperty("device_ip")
    private String deviceIp;

    @JsonProperty("device_id")
    private String deviceId;

    private long timestamp;
    @JsonProperty("snap_time")
    private long snapTime;

    @JsonProperty("snap_time_ms")
    private long snapTimeMs;

    @JsonProperty("frpic_name")
    private String frpicName;

    @JsonProperty("user_list")
    private int userList;

    private int mask;

    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("access_card")
    private int accessCard;

    private int group;

    @JsonProperty("comp_score")
    private double compScore;

    private int sex;
    private int channel;
    private String image;

    @JsonProperty("face_yaw")
    private int faceYaw;

    @JsonProperty("face_pitch")
    private int facePitch;

    @JsonProperty("face_roll")
    private int faceRoll;

    @JsonProperty("face_id")
    private int faceId;
 
    @JsonProperty("face_quality")
    private int faceQuality;

    @JsonProperty("eva_age")
    private int evaAge;

    @JsonProperty("eva_sex")
    private String evaSex;

    @JsonProperty("eva_coatstyle")
    private int evaCoatstyle;

    @JsonProperty("eva_pans")
    private int evaPans;

    @JsonProperty("eva_bag")
    private int evaBag;

    @JsonProperty("eva_rxstaus")
    private int evaRxstaus;

    @JsonProperty("eva_hair")
    private int evaHair;

    @JsonProperty("car_label")
    private int carLabel;

    @JsonProperty("car_type")
    private int carType;

    @JsonProperty("car_color")
    private int carColor;

    @JsonProperty("rfid_fail")
    private int rfidFail;

    @JsonProperty("capture_area_index")
    private int captureAreaIndex;

    @JsonProperty("capture_area_top")
    private int captureAreaTop;

    @JsonProperty("capture_area_bottom")
    private int captureAreaBottom;

    @JsonProperty("capture_area_left")
    private int captureAreaLeft;

    @JsonProperty("capture_area_right")
    private int captureAreaRight; 

    public FacialRecognition generateFacialRecognition(){
        FacialRecognition facialRecognition = new  FacialRecognition();
        facialRecognition.setDeviceId(deviceId);
        facialRecognition.setFaceId(faceId);
        facialRecognition.setTimestamp(timestamp);
        facialRecognition.setDeviceIp(deviceIp);
        facialRecognition.setFrpicName(frpicName);
        facialRecognition.setSnapTime(snapTime);
        facialRecognition.setUserId(Long.parseLong(userId));
        facialRecognition.setDeviceIp(deviceIp);
        facialRecognition.setCompScore(compScore);
        return facialRecognition;        
    }
}
