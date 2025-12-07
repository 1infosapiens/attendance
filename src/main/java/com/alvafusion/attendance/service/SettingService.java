package com.alvafusion.attendance.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.alvafusion.attendance.dto.CategoryDTO;
import com.alvafusion.attendance.dto.LevelDTO;
import com.alvafusion.attendance.dto.UserDTO;
import com.alvafusion.attendance.model.Category;
import com.alvafusion.attendance.model.Device;
import com.alvafusion.attendance.model.Level;
import com.alvafusion.attendance.model.Role;
import com.alvafusion.attendance.model.Settings;
import com.alvafusion.attendance.model.User;
import com.alvafusion.attendance.repository.*;

@Service

public class SettingService {
    @Autowired
    RoleRepository roleRepository;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    LevelRepository levelRepository;

    @Autowired
    UserRepository userRepository;

   @Autowired
    private DeviceRepository deviceRepository;

  public record AttendanceResponse(int code,String message,Object data) {
  }
    public AttendanceResponse saveCategory(CategoryDTO category){
        System.err.println(category.getCategory()); 

        if(categoryRepository.findByCategory(category.getCategory()).isPresent()){
            AttendanceResponse response = new AttendanceResponse(0, "Category already exist", null);
            return response;
        }else{
        Category cat = new Category();
        cat.setCategory(category.getCategory());
        cat.setStartTime(LocalTime.parse(category.getStartTime()));
        cat.setClosingTime(LocalTime.parse(category.getClosingTime()));
        cat.setHasGuardian(category.isHasGuardian());
        cat.setSupervisor(null);
        categoryRepository.save(cat);
        AttendanceResponse response = new AttendanceResponse(0, "Category Saved Succesfully", null);
       
       System.err.println(response.message); 
       return response;
        }
    }


     public Settings saveSettings(Settings settings){
        redisTemplate.opsForHash().put("settings", "setting", settings);
        return settings;
    }

     public Settings getSettings(){
        return (Settings) redisTemplate.opsForHash().get("settings", "settings");
    }

    


     public Device saveDevice(Device device){
        return deviceRepository.save(device);
    }
    
      public List<Device> getDevices(){
        return deviceRepository.findAll();
    }

    public Level saveLevel(Level level){
        return levelRepository.save(level);
    }

    public List<LevelDTO> getLevels(){
        return levelRepository.findAll().stream().map(e -> new LevelDTO(e)).toList();
    }

       
    public List<CategoryDTO> getCategories(){
        return categoryRepository.findAll().stream().map(e -> new CategoryDTO(e.getId(), e.getCategory(),e.getStartTime().toString(),e.getClosingTime().toString(),e.isHasGuardian())).toList();
    }


    public User saveUser(User user){
        return userRepository.save(user);
    }

     public List<UserDTO> getUsers(){
        return userRepository.findAll().stream().map(e -> new UserDTO(e.getId(), e.getUsername(), e.getFullName())).toList();
    }
 

 @Bean
public UserDetailsService userDetailsService(UserRepository userRepository) {
    return username -> userRepository.findByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
}


        public Role saveRole(Role role){
        return roleRepository.save(role);
    }

    public List<Role> getRoles(){
        return roleRepository.findAll();
    }



   
}
