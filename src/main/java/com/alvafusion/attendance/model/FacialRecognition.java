package com.alvafusion.attendance.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@Table
@Entity

@ToString
public class FacialRecognition {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private long id;

  private String deviceIp;

  private String deviceId;

  private long timestamp;
  private long snapTime;

  private long snapTimeMs;

  private String frpicName;

  private String timeStatus;

  @ManyToOne
  @JoinColumn(name = "member_id", updatable = true, insertable = true)
  private OrganisationMember organisationMember;

  @JsonProperty("comp_score")
  private double compScore;

  private String image;
private long userId;
  private int faceId;

  private long exitTime;
private int minutesLate;
  private String timeIn;
  @CreationTimestamp
  private LocalDate dateRecorded;

}
