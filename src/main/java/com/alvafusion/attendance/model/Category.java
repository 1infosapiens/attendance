package com.alvafusion.attendance.model;

import java.time.LocalTime;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Table
@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;
    private String category;
    private LocalTime startTime;
    private LocalTime closingTime;
    private boolean hasGuardian;
    @OneToOne
    @JoinColumn(name = "supervisor_id",updatable = true,insertable = true)
    private OrganisationMember supervisor;
}
