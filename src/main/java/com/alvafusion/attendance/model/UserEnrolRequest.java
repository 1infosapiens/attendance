package com.alvafusion.attendance.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
public class UserEnrolRequest extends GenericRequest{

    
   
    @JsonProperty("user_id")
    private String userId;

      @JsonProperty("user_name")
    private String userName;

    @JsonProperty("image_content")
    private String imageContent;

    @JsonProperty("image_type")
    private String imageType;

    @JsonProperty("user_info")
    private UserInfo userInfo;

  @JsonProperty("user_sex")
    private int userSex;
    
    public static class UserInfo {
        private String name;

        @JsonProperty("phone_number")
        private String phoneNumber;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    }

    public UserEnrolRequest(OrganisationMember organisationMember){
      this.userName=organisationMember.getSurname()+" "+organisationMember.getOtherNames();
      this.setUserId(String.valueOf(organisationMember.getId()));
    }
}
