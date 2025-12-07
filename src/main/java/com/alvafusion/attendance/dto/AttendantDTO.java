package com.alvafusion.attendance.dto;

import com.alvafusion.attendance.model.OrganisationMember;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class AttendantDTO {
private long id;
private String fullName;
private String picture;
private String level;
private String category;
private String sex;

public AttendantDTO (OrganisationMember  member){
    id= member.getId();
    fullName = member.getOtherNames() +" "+ member.getSurname();
    picture=member.getImageToStore();
    level=member.getLevel().getLevel();
    category=member.getCategory().getCategory();
    sex=member.getSex();

}

}
