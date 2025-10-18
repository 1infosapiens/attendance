package com.alvafusion.attendance.dto;

import java.util.ArrayList;
import java.util.List;

import com.alvafusion.attendance.model.ContactInfo;
import com.alvafusion.attendance.model.OrganisationMember;

import jakarta.annotation.Generated;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MemberDTO {
private String surname;
private String otherNames;
private String dateOfBirth;
private String imageToStore;
private String occupation;
private String title;
private String gpsCoordinate;
private String area;
private String contactMain;
private String otherContact;
private String guardian;
private boolean hasGuardian;

public OrganisationMember generateMember(){
OrganisationMember member = new OrganisationMember();
//member.setImageToStore(imageToStore);
member.setSurname(surname);
member.setOtherNames(otherNames);

ContactInfo contactInfo  = new ContactInfo();
contactInfo.setTelephone(contactMain);
ContactInfo contactInfo2  = new ContactInfo();
contactInfo.setTelephone(otherContact);
List<ContactInfo> contacts = new ArrayList<>();
contacts.add(contactInfo2);
contacts.add(contactInfo);
member.setContactNumbers(contacts);
return member;
}

}
