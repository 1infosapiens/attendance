package com.alvafusion.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
private long id;
private String userName;
private String fullName;


public UserDTO(String username,String fullName){
    this.userName=username;
    this.fullName=fullName;


}
}
