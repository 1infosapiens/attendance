package com.alvafusion.attendance.model;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Table
@Entity
public class OrganisationMember implements Serializable{
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private long id;
private String surname;
private String otherNames;
private String imageToStore;
private String mobile;
@OneToMany(cascade = CascadeType.PERSIST)
@JsonManagedReference
private List<ContactInfo> contactNumbers;
@ManyToOne
@JoinColumn(name = "category_id",updatable = true,insertable = true)
private Category category;
@ManyToOne
@JoinColumn(name = "level_id",updatable = true,insertable = true)
private Level level;
@Transient
private String file64;

}
