package com.alvafusion.attendance.dto;

import java.util.List;
import com.alvafusion.attendance.model.ContactInfo;
import com.alvafusion.attendance.model.OrganisationMember;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrganisationMemberDTO {

    private long id;
    private String surname;
    private String otherNames;
    private String imageToStore;
    private String mobile;
    private String sex;
    private String dob;

    private List<ContactInfo> contactNumbers;

    private String category;
    private String level;

    private String file64;

    public OrganisationMemberDTO(OrganisationMember member) {
        this.id = member.getId();
        this.surname = member.getSurname();
        this.otherNames = member.getOtherNames();
        this.imageToStore = member.getImageToStore();
        this.mobile = member.getMobile();
        this.sex = member.getSex();
        this.dob = member.getDob();
         this.contactNumbers = member.getContactNumbers();
        System.err.println(member.getCategory().getCategory()+"00000000");
        this.category=member.getCategory().getCategory();
        this.level=member.getLevel().getLevel();
        
    }
}
