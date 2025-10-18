package com.alvafusion.attendance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Setter
@Getter
@Entity
@Table(name = "snap_data")
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)

public class SnapData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @JsonProperty("snap_time")
    @Column(name = "snap_time")
    private String snapTime;

    @JsonProperty("frpic_name")
    private String frpicName;

    @JsonProperty("pic_face")
    private String picFace;

    @JsonProperty("user_id")
    private int userId;

    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("comp_score")
    private int compScore;

  
}
