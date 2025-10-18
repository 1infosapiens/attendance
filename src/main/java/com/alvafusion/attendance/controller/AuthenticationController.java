package com.alvafusion.attendance.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alvafusion.attendance.model.User;
import com.alvafusion.attendance.model.UserEnrolRequest.UserInfo;
import com.alvafusion.attendance.service.AuthenticationService;
import com.alvafusion.attendance.service.AuthenticationService.LoginUserDTO;
import com.alvafusion.attendance.service.JwtService;
import com.alvafusion.attendance.service.UserService;


@RequestMapping("/auth")
@RestController
public class AuthenticationController {
   private UserService service;

    private JwtService jwtService;

    private AuthenticationManager authenticationManager;

    

    
    // Removed the role checks here as they are already managed in SecurityConfig

    @PostMapping("/generateToken")
    public String authenticateAndGetToken(@RequestBody User authRequest) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
        );
        if (authentication.isAuthenticated()) {
            return jwtService.generateToken(authRequest.getUsername());
        } else {
            throw new UsernameNotFoundException("Invalid user request!");
        }
    }
}