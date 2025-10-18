package com.alvafusion.attendance.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
@Table
@Entity
public class Device {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private long id;
private String deviceId;
private LocalDateTime dateAdded;
private String location;
private String ip;
private String topic;
private String status;
private String password;
}
