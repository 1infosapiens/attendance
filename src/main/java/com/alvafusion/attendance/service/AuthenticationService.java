package com.alvafusion.attendance.service;
import java.util.List;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.alvafusion.attendance.dto.UserDTO;
import com.alvafusion.attendance.model.User;
import com.alvafusion.attendance.repository.UserRepository;


@Service
public class AuthenticationService {

     private final UserRepository userRepository;
    
    private final PasswordEncoder passwordEncoder;
    
    private final AuthenticationManager authenticationManager;

    public AuthenticationService(
        UserRepository userRepository,
        AuthenticationManager authenticationManager,
        PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

 public record LoginUser(String email,String password){
    
 }


    public User signup(User input) {
        User user = new User();
                user.setFullName(input.getFullName());
                user.setEmail(input.getEmail());
              user.setPassword(passwordEncoder.encode(input.getPassword()));

        return userRepository.save(user);
    }

    public List<User> getUsers() {
      
        return userRepository.findAll();
    }

    public User authenticate(LoginUser input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.email(),
                        input.password()
                )
        );

        return userRepository.findByEmail(input.email())
                .orElseThrow();
    }
}
