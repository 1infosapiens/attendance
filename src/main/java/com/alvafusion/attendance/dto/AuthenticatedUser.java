package com.alvafusion.attendance.dto;

import com.alvafusion.attendance.model.User;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AuthenticatedUser {
private String fullName;
private String userName;
private String token;
private long expiryTime;
private String email;

public AuthenticatedUser(User user){
    this.fullName= user.getFullName();
    this.userName=user.getUsername();
    token=user.getToken();
    expiryTime = user.getExpiryTime();
    email=user.getEmail();

}
}
