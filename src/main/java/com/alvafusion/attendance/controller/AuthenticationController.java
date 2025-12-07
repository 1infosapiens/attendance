package com.alvafusion.attendance.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alvafusion.attendance.configuration.JwtService;
import com.alvafusion.attendance.dto.AuthenticatedUser;
import com.alvafusion.attendance.dto.UserDTO;
import com.alvafusion.attendance.model.User;
import com.alvafusion.attendance.service.AuthenticationService;
import com.alvafusion.attendance.service.AuthenticationService.LoginUser;


@RequestMapping("/auth")
@RestController
public class AuthenticationController {
    private final JwtService jwtService;
    
    private final AuthenticationService authenticationService;

    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
    }

   
    @GetMapping("/users")
    public ResponseEntity<List<User>> getUSers() {
       

        return ResponseEntity.ok(authenticationService.getUsers());
    }


   

    @PostMapping("/login")
    public ResponseEntity<AuthenticatedUser> authenticate(@RequestBody LoginUser loginUserDto) {
        User authenticatedUser = authenticationService.authenticate(loginUserDto);

        String jwtToken = jwtService.generateToken(authenticatedUser);
        authenticatedUser.setToken(jwtToken);
      
        authenticatedUser.setExpiryTime(jwtService.getExpirationTime());

        return ResponseEntity.ok(new AuthenticatedUser(authenticatedUser) );
    }
}