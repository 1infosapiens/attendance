package com.alvafusion.attendance.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Table
@Entity
@Setter
@Getter

public class ExtentionRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private String extention;
    private String password;
    private String userName;

}
